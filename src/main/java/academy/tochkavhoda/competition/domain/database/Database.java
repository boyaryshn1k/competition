package academy.tochkavhoda.competition.domain.database;

import academy.tochkavhoda.competition.domain.models.Application;
import academy.tochkavhoda.competition.domain.models.Expert;
import academy.tochkavhoda.competition.domain.models.Participant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import academy.tochkavhoda.competition.domain.models.Evaluation;

public class Database {
    private static Database instance;

    private final Map<String, Participant> participants = new HashMap<>();
    private final Map<String, Expert> experts = new HashMap<>();
    private final Map<String, Participant> participantTokens = new HashMap<>();
    private final Map<String, Expert> expertTokens = new HashMap<>();
    private final Map<String, Application> applications = new HashMap<>();
    private final Map<String, Evaluation> evaluations = new HashMap<>();


    private Database(){

    }

    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Participant getParticipantByLogin(String login){
        return participants.get(login);
    }

    public void insertParticipant(Participant participant){
        participants.put(participant.getLogin(), participant);
    }

    public void linkParticipantToken(String token, Participant participant){
        participantTokens.put(token, participant);
    }

    public Participant getParticipantByToken(String token){
        return participantTokens.get(token);
    }

    public void removeParticipantToken(String token){
        participantTokens.remove(token);
    }

    public Expert getExpertByLogin(String login){
        return experts.get(login);
    }

    public void insertExpert(Expert expert){
        experts.put(expert.getLogin(), expert);
    }

    public void linkExpertToken(String token, Expert expert){
        expertTokens.put(token, expert);
    }

    public Expert getExpertByToken(String token){
        return expertTokens.get(token);
    }

    public void removeExpertToken(String token){
        expertTokens.remove(token);
    }

    public void insertOrUpdateEvaluation(Evaluation evaluation) {
        String key = evaluation.getExpertLogin() + ":" + evaluation.getApplicationId();
        evaluations.put(key, evaluation);
    }

    public Evaluation getEvaluation(String expertLogin, String applicationId) {
        return evaluations.get(expertLogin + ":" + applicationId);
    }

    public void removeEvaluation(String expertLogin, String applicationId) {
        evaluations.remove(expertLogin + ":" + applicationId);
    }

    public List<Evaluation> getEvaluationsByApplication(String applicationId) {
        return evaluations.values().stream()
                .filter(eval -> eval.getApplicationId().equals(applicationId))
                .collect(Collectors.toList());
    }

    public List<Evaluation> getEvaluationsByExpert(String expertLogin) {
        return evaluations.values().stream()
                .filter(eval -> eval.getExpertLogin().equals(expertLogin))
                .collect(Collectors.toList());
    }

    public void insertApplication(Application application) {
        applications.put(application.getId(), application);
    }

    public Application getApplicationById(String id) {
        return applications.get(id);
    }

    public void removeApplication(String id) {
        applications.remove(id);
    }

    public List<Application> getApplicationsByParticipant(String login) {
        return applications.values().stream()
                .filter(app -> app.getParticipantLogin().equals(login))
                .collect(Collectors.toList());
    }

    public List<Application> getAllApplications() {
        return new ArrayList<>(applications.values());
    }

    public void clearAll() {
        participants.clear();
        experts.clear();
        participantTokens.clear();
        expertTokens.clear();
        applications.clear();
        evaluations.clear();
    }
}
