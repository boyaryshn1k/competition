package academy.tochkavhoda.competition.api;

import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.application.services.ApplicationService;
import academy.tochkavhoda.competition.application.services.RatingService;
import academy.tochkavhoda.competition.application.services.UserService;

public class Server {
    private final UserService userService = new UserService();
    private final ApplicationService applicationService = new ApplicationService();
    private final RatingService ratingService = new RatingService();

    // --- ПОЛЬЗОВАТЕЛИ ---
    public ServerResponse registerParticipant(String requestJsonString) {
        return userService.registerParticipant(requestJsonString);
    }

    public ServerResponse registerExpert(String requestJsonString) {
        return userService.registerExpert(requestJsonString);
    }

    public ServerResponse login(String requestJsonString) {
        return userService.login(requestJsonString);
    }

    public ServerResponse logout(String token) {
        return userService.logout(token);
    }

    // --- ЗАЯВКИ ---
    public ServerResponse addApplication(String token, String requestJsonString) {
        return applicationService.addApplication(token, requestJsonString);
    }

    public ServerResponse deleteApplication(String token, String requestJsonString) {
        return applicationService.deleteApplication(token, requestJsonString);
    }

    // --- ОЦЕНКИ И ИТОГИ ---
    public ServerResponse evaluateApplication(String token, String requestJsonString) {
        return ratingService.evaluateApplication(token, requestJsonString);
    }

    public ServerResponse deleteEvaluation(String token, String requestJsonString) {
        return ratingService.deleteEvaluation(token, requestJsonString);
    }

    public ServerResponse getApplicationsByDirections(String token) {
        return ratingService.getApplicationsByDirections(token);
    }

    public ServerResponse getEvaluatedApplications(String token) {
        return ratingService.getEvaluatedApplications(token);
    }

    public ServerResponse summarize(String token, String requestJsonString) {
        return ratingService.summarize(token, requestJsonString);
    }
}