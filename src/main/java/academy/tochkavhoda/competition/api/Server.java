package academy.tochkavhoda.competition.api;

import academy.tochkavhoda.competition.api.dto.requests.*;
import academy.tochkavhoda.competition.api.dto.responses.LoginResponse;
import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.application.exceptions.ServiceException;
import academy.tochkavhoda.competition.application.services.ApplicationService;
import academy.tochkavhoda.competition.application.services.RatingService;
import academy.tochkavhoda.competition.application.services.UserService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.Collections;

public class Server {
    private final Gson gson = new Gson();
    private final UserService userService = new UserService();
    private final ApplicationService applicationService = new ApplicationService();
    private final RatingService ratingService = new RatingService();

    public ServerResponse registerParticipant(String requestJsonString) {
        try {
            RegisterParticipantRequest req = gson.fromJson(requestJsonString, RegisterParticipantRequest.class);
            userService.registerParticipant(req.getFirstName(), req.getLastName(),
                    req.getCompanyName(), req.getLogin(), req.getPassword());
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse registerExpert(String requestJsonString) {
        try {
            RegisterExpertRequest req = gson.fromJson(requestJsonString, RegisterExpertRequest.class);
            userService.registerExpert(req.getFirstName(), req.getLastName(),
                    req.getLogin(), req.getPassword(), req.getDirections());
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse login(String requestJsonString) {
        try {
            LoginRequest req = gson.fromJson(requestJsonString, LoginRequest.class);
            String token = userService.login(req.getLogin(), req.getPassword());
            return new ServerResponse(200, gson.toJson(new LoginResponse(token)));
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse logout(String token) {
        try {
            userService.logout(token);
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        }
    }

    public ServerResponse addApplication(String token, String requestJsonString) {
        try {
            AddApplicationRequest req = gson.fromJson(requestJsonString, AddApplicationRequest.class);
            String id = applicationService.addApplication(token, req.getTitle(), req.getDescription(),
                    req.getDirections(), req.getRequestedAmount());
            return new ServerResponse(200, gson.toJson(Collections.singletonMap("applicationId", id)));
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse deleteApplication(String token, String requestJsonString) {
        try {
            DeleteApplicationRequest req = gson.fromJson(requestJsonString, DeleteApplicationRequest.class);
            applicationService.deleteApplication(token, req.getApplicationId());
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse evaluateApplication(String token, String requestJsonString) {
        try {
            EvaluateApplicationRequest req = gson.fromJson(requestJsonString, EvaluateApplicationRequest.class);
            ratingService.evaluateApplication(token, req.getApplicationId(), req.getScore());
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse deleteEvaluation(String token, String requestJsonString) {
        try {
            DeleteEvaluationRequest req = gson.fromJson(requestJsonString, DeleteEvaluationRequest.class);
            ratingService.deleteEvaluation(token, req.getApplicationId());
            return new ServerResponse(200, "");
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse getApplicationsByDirections(String token) {
        try {
            return new ServerResponse(200, gson.toJson(ratingService.getApplicationsByDirections(token)));
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        }
    }

    public ServerResponse getEvaluatedApplications(String token) {
        try {
            return new ServerResponse(200, gson.toJson(ratingService.getEvaluatedApplications(token)));
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
        }
    }

    public ServerResponse summarize(String token, String requestJsonString) {
        try {
            SummarizeRequest req = gson.fromJson(requestJsonString, SummarizeRequest.class);
            return new ServerResponse(200, gson.toJson(
                    ratingService.summarize(token, req.getTotalFund(), req.getThreshold())));
        } catch (ServiceException e) {
            return errorResponse(e.getMessage());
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