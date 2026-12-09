package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.api.dto.requests.*;
import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.domain.dao.ExpertDao;
import academy.tochkavhoda.competition.domain.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Application;
import academy.tochkavhoda.competition.domain.models.Evaluation;
import academy.tochkavhoda.competition.domain.models.Expert;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.stream.Collectors;

public class RatingService {
    private final Gson gson = new Gson();
    private final ExpertDao expertDao = new ExpertDaoImpl();
    private final Database database = Database.getInstance();

    // 1. ВЫСТАВЛЕНИЕ / ИЗМЕНЕНИЕ ОЦЕНКИ
    public ServerResponse evaluateApplication(String token, String requestJsonString) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) return errorResponse("Неверный токен или вы не эксперт");

        try {
            EvaluateApplicationRequest request = gson.fromJson(requestJsonString, EvaluateApplicationRequest.class);
            if (request.getScore() < 1 || request.getScore() > 5) return errorResponse("Оценка должна быть от 1 до 5");
            if (database.getApplicationById(request.getApplicationId()) == null) return errorResponse("Заявка не найдена");

            database.insertOrUpdateEvaluation(new Evaluation(expert.getLogin(), request.getApplicationId(), request.getScore()));
            return new ServerResponse(200, "");
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    // 2. УДАЛЕНИЕ ОЦЕНКИ
    public ServerResponse deleteEvaluation(String token, String requestJsonString) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) return errorResponse("Неверный токен или вы не эксперт");

        try {
            DeleteEvaluationRequest request = gson.fromJson(requestJsonString, DeleteEvaluationRequest.class);
            if (database.getEvaluation(expert.getLogin(), request.getApplicationId()) == null) {
                return errorResponse("Вы не ставили оценку этой заявке");
            }
            database.removeEvaluation(expert.getLogin(), request.getApplicationId());
            return new ServerResponse(200, "");
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    // 3. ПОЛУЧЕНИЕ ЗАЯВОК ПО НАПРАВЛЕНИЯМ ЭКСПЕРТА
    public ServerResponse getApplicationsByDirections(String token) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) return errorResponse("Неверный токен или вы не эксперт");

        List<Application> matchingApps = database.getAllApplications().stream()
                .filter(app -> app.getDirections().stream().anyMatch(expert.getDirections()::contains))
                .collect(Collectors.toList());

        return new ServerResponse(200, gson.toJson(matchingApps));
    }

    // 4. ПОЛУЧЕНИЕ ОЦЕНЕННЫХ ЭКСПЕРТОМ ЗАЯВОК
    public ServerResponse getEvaluatedApplications(String token) {
        Expert expert = expertDao.getByToken(token);
        if (expert == null) return errorResponse("Неверный токен или вы не эксперт");

        List<Application> evaluatedApps = database.getEvaluationsByExpert(expert.getLogin()).stream()
                .map(eval -> database.getApplicationById(eval.getApplicationId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return new ServerResponse(200, gson.toJson(evaluatedApps));
    }

    // 5. ПОДВЕДЕНИЕ ИТОГОВ (Алгоритм из ТЗ)
    public ServerResponse summarize(String token, String requestJsonString) {
        Expert expert = expertDao.getByToken(token); // Предположим, запускает эксперт (или можно убрать проверку)
        if (expert == null) return errorResponse("Неверный токен");

        try {
            SummarizeRequest request = gson.fromJson(requestJsonString, SummarizeRequest.class);
            int remainingFund = request.getTotalFund();
            double threshold = request.getThreshold();

            List<Application> allApps = database.getAllApplications();
            Map<Application, Double> avgScores = new HashMap<>();

            // Считаем средний балл
            for (Application app : allApps) {
                List<Evaluation> evals = database.getEvaluationsByApplication(app.getId());
                if (evals.isEmpty()) {
                    avgScores.put(app, 0.0);
                } else {
                    double sum = evals.stream().mapToInt(Evaluation::getScore).sum();
                    avgScores.put(app, sum / evals.size());
                }
            }

            // Сортируем (Сначала shuffle для случайного порядка при равенстве)
            List<Application> sortedApps = new ArrayList<>(allApps);
            Collections.shuffle(sortedApps);
            sortedApps.sort((a1, a2) -> {
                int scoreCmp = Double.compare(avgScores.get(a2), avgScores.get(a1)); // по убыванию оценки
                if (scoreCmp != 0) return scoreCmp;
                return Integer.compare(a1.getRequestedAmount(), a2.getRequestedAmount()); // по возрастанию суммы
            });

            // Распределяем
            JsonArray result = new JsonArray();
            for (Application app : sortedApps) {
                double score = avgScores.get(app);
                if (score <= threshold) break; // Дошли до порога

                if (app.getRequestedAmount() <= remainingFund) {
                    remainingFund -= app.getRequestedAmount();
                    JsonObject granted = new JsonObject();
                    granted.addProperty("applicationId", app.getId());
                    granted.addProperty("amount", app.getRequestedAmount());
                    granted.addProperty("averageScore", score);
                    result.add(granted);
                }
            }
            return new ServerResponse(200, result.toString());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    private ServerResponse errorResponse(String message) {
        JsonObject errorJson = new JsonObject();
        errorJson.addProperty("error", message);
        return new ServerResponse(400, errorJson.toString());
    }
}