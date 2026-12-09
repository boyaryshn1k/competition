package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.api.dto.requests.AddApplicationRequest;
import academy.tochkavhoda.competition.api.dto.requests.DeleteApplicationRequest;
import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.domain.dao.ParticipantDao;
import academy.tochkavhoda.competition.domain.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Application;
import academy.tochkavhoda.competition.domain.models.Participant;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.UUID;

public class ApplicationService {
    private final Gson gson = new Gson();
    private final ParticipantDao participantDao = new ParticipantDaoImpl();
    private final Database database = Database.getInstance();

    public ServerResponse addApplication(String token, String requestJsonString) {
        Participant participant = participantDao.getByToken(token);
        if (participant == null) return errorResponse("Неверный токен");

        try {
            AddApplicationRequest request = gson.fromJson(requestJsonString, AddApplicationRequest.class);
            if (request.getTitle() == null || request.getTitle().isEmpty()) return errorResponse("Пустое название");
            if (request.getRequestedAmount() <= 0) return errorResponse("Сумма должна быть > 0");

            String id = UUID.randomUUID().toString();
            Application app = new Application(id, request.getTitle(), request.getDescription(),
                    request.getDirections(), request.getRequestedAmount(), participant.getLogin());
            database.insertApplication(app);

            JsonObject resp = new JsonObject();
            resp.addProperty("applicationId", id);
            return new ServerResponse(200, resp.toString());
        } catch (Exception e) {
            return errorResponse("Ошибка JSON");
        }
    }

    public ServerResponse deleteApplication(String token, String requestJsonString) {
        Participant participant = participantDao.getByToken(token);
        if (participant == null) return errorResponse("Неверный токен");

        try {
            DeleteApplicationRequest request = gson.fromJson(requestJsonString, DeleteApplicationRequest.class);
            Application app = database.getApplicationById(request.getApplicationId());
            if (app == null) return errorResponse("Заявка не найдена");
            if (!app.getParticipantLogin().equals(participant.getLogin())) return errorResponse("Это чужая заявка");

            database.removeApplication(app.getId());
            return new ServerResponse(200, "");
        } catch (Exception e) {
            return errorResponse("Ошибка JSON");
        }
    }

    private ServerResponse errorResponse(String msg) {
        JsonObject json = new JsonObject();
        json.addProperty("error", msg);
        return new ServerResponse(400, json.toString());
    }
}