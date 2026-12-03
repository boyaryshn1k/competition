package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.api.dto.requests.LoginRequest;
import academy.tochkavhoda.competition.api.dto.requests.RegisterExpertRequest;
import academy.tochkavhoda.competition.api.dto.requests.RegisterParticipantRequest;
import academy.tochkavhoda.competition.api.dto.responses.LoginResponse;
import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.domain.dao.ExpertDao;
import academy.tochkavhoda.competition.domain.dao.ParticipantDao;
import academy.tochkavhoda.competition.domain.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.domain.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.domain.models.Expert;
import academy.tochkavhoda.competition.domain.models.Participant;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.UUID;

public class UserService {
    private final Gson gson = new Gson();
    private final ParticipantDao participantDao = new ParticipantDaoImpl();
    private final ExpertDao expertDao = new ExpertDaoImpl();

    // register
    public ServerResponse registerParticipant(String requestJsonString) {
        try {
            RegisterParticipantRequest request = gson.fromJson(requestJsonString, RegisterParticipantRequest.class);

            String error = validateRegistration(request.getFirstName(), request.getLastName(),
                    request.getCompanyName(), request.getLogin(), request.getPassword(), true);
            if (error != null) return errorResponse(error);

            if (participantDao.getByLogin(request.getLogin()) != null) {
                return errorResponse("Участник с таким логином уже существует");
            }

            Participant participant = new Participant(request.getFirstName(), request.getLastName(),
                    request.getCompanyName(), request.getLogin(), request.getPassword());
            participantDao.insert(participant);

            return new ServerResponse(200, "");
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    public ServerResponse registerExpert(String requestJsonString) {
        try {
            RegisterExpertRequest request = gson.fromJson(requestJsonString, RegisterExpertRequest.class);

            String error = validateRegistration(request.getFirstName(), request.getLastName(),
                    null, request.getLogin(), request.getPassword(), false);
            if (error != null) return errorResponse(error);

            if (request.getDirections() == null || request.getDirections().isEmpty()) {
                return errorResponse("Список направлений не может быть пустым");
            }

            if (expertDao.getByLogin(request.getLogin()) != null) {
                return errorResponse("Эксперт с таким логином уже существует");
            }

            Expert expert = new Expert(request.getFirstName(), request.getLastName(),
                    request.getLogin(), request.getPassword(), request.getDirections());
            expertDao.insert(expert);

            return new ServerResponse(200, "");
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    // login
    public ServerResponse login(String requestJsonString) {
        try {
            LoginRequest request = gson.fromJson(requestJsonString, LoginRequest.class);

            Participant participant = participantDao.getByLogin(request.getLogin());
            Expert expert = expertDao.getByLogin(request.getLogin());

            String token = UUID.randomUUID().toString();

            if (participant != null && participant.getPassword().equals(request.getPassword())) {
                participantDao.linkToken(token, participant);
                LoginResponse loginResponse = new LoginResponse(token);
                return new ServerResponse(200, gson.toJson(loginResponse));

            } else if (expert != null && expert.getPassword().equals(request.getPassword())) {
                expertDao.linkToken(token, expert);
                LoginResponse loginResponse = new LoginResponse(token);
                return new ServerResponse(200, gson.toJson(loginResponse));

            } else {
                return errorResponse("Неверный логин или пароль");
            }
        } catch (Exception e) {
            return errorResponse("Неверный формат JSON");
        }
    }

    // logout
    public ServerResponse logout(String token) {
        Participant participant = participantDao.getByToken(token);
        if (participant != null) {
            participantDao.removeToken(token);
            return new ServerResponse(200, "");
        }
        Expert expert = expertDao.getByToken(token);
        if (expert != null) {
            expertDao.removeToken(token);
            return new ServerResponse(200, "");
        }
        return errorResponse("Токен недействителен");
    }

    // validation
    private String validateRegistration(String firstName, String lastName, String companyName, String login, String password, boolean isParticipant) {
        if (isBlank(firstName) || isBlank(lastName) || isBlank(login) || isBlank(password)) {
            return "Имя, фамилия, логин и пароль не могут быть пустыми";
        }
        if (isParticipant && isBlank(companyName)) {
            return "Название компании не может быть пустым";
        }
        if (login.length() < 3) return "Логин должен быть не менее 3 символов";
        if (password.length() < 6) return "Пароль должен быть не менее 6 символов";
        return null;
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    private ServerResponse errorResponse(String message) {
        JsonObject errorJson = new JsonObject();
        errorJson.addProperty("error", message);
        return new ServerResponse(400, errorJson.toString());
    }
}
