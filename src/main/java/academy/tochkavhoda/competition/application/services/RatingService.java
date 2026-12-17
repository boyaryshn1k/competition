package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.application.exceptions.ServiceException;
import academy.tochkavhoda.competition.domain.dao.ExpertDao;
import academy.tochkavhoda.competition.domain.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Application;
import academy.tochkavhoda.competition.domain.models.Evaluation;
import academy.tochkavhoda.competition.domain.models.Expert;

import java.util.*;
import java.util.stream.Collectors;

public class RatingService {
    private final ExpertDao expertDao = new ExpertDaoImpl();
    private final Database database = Database.getInstance();

    public static class GrantResult {
        private final String applicationId;
        private final int amount;
        private final double averageScore;

        public GrantResult(String applicationId, int amount, double averageScore) {
            this.applicationId = applicationId;
            this.amount = amount;
            this.averageScore = averageScore;
        }

        public String getApplicationId() {
            return applicationId;
        }

        public int getAmount() {
            return amount;
        }

        public double getAverageScore() {
            return averageScore;
        }
    }

    public void evaluateApplication(String token, String applicationId, int score) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) throw new ServiceException("Неверный токен или вы не эксперт");
        if (score < 1 || score > 5) throw new ServiceException("Оценка должна быть от 1 до 5");
        if (database.getApplicationById(applicationId) == null) throw new ServiceException("Заявка не найдена");

        database.insertOrUpdateEvaluation(new Evaluation(expert.getLogin(), applicationId, score));
    }

    public void deleteEvaluation(String token, String applicationId) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) throw new ServiceException("Неверный токен или вы не эксперт");
        if (database.getEvaluation(expert.getLogin(), applicationId) == null) {
            throw new ServiceException("Вы не ставили оценку этой заявке");
        }
        database.removeEvaluation(expert.getLogin(), applicationId);
    }

    public List<Application> getApplicationsByDirections(String token) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) throw new ServiceException("Неверный токен или вы не эксперт");

        return database.getAllApplications().stream()
                .filter(app -> app.getDirections().stream().anyMatch(expert.getDirections()::contains))
                .collect(Collectors.toList());
    }

    public List<Application> getEvaluatedApplications(String token) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) throw new ServiceException("Неверный токен или вы не эксперт");

        return database.getEvaluationsByExpert(expert.getLogin()).stream()
                .map(eval -> database.getApplicationById(eval.getApplicationId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<GrantResult> summarize(String token, int totalFund, double threshold) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) throw new ServiceException("Неверный токен");

        List<Application> allApps = database.getAllApplications();
        Map<Application, Double> avgScores = new HashMap<>();

        for (Application app : allApps) {
            List<Evaluation> evals = database.getEvaluationsByApplication(app.getId());
            if (evals.isEmpty()) {
                avgScores.put(app, 0.0);
            } else {
                double sum = evals.stream().mapToInt(Evaluation::getScore).sum();
                avgScores.put(app, sum / evals.size());
            }
        }

        List<Application> sortedApps = new ArrayList<>(allApps);
        Collections.shuffle(sortedApps);
        sortedApps.sort((a1, a2) -> {
            int scoreCmp = Double.compare(avgScores.get(a2), avgScores.get(a1));
            if (scoreCmp != 0) return scoreCmp;
            return Integer.compare(a1.getRequestedAmount(), a2.getRequestedAmount());
        });

        int remainingFund = totalFund;
        List<GrantResult> result = new ArrayList<>();
        for (Application app : sortedApps) {
            double score = avgScores.get(app);
            if (score <= threshold) break;

            if (app.getRequestedAmount() <= remainingFund) {
                remainingFund -= app.getRequestedAmount();
                result.add(new GrantResult(app.getId(), app.getRequestedAmount(), score));
            }
        }
        return result;
    }
}