package academy.tochkavhoda.competition;

import academy.tochkavhoda.competition.api.Server;
import academy.tochkavhoda.competition.api.dto.requests.*;
import academy.tochkavhoda.competition.api.dto.responses.ServerResponse;
import academy.tochkavhoda.competition.domain.database.Database;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TestServer {
    private Server server;
    private Gson gson;

    @BeforeEach
    void setUp() {
        server = new Server();
        gson = new Gson();
        Database.getInstance().clearAll();
    }

    @Test
    void testFullScenario() {
        // регистрация
        RegisterParticipantRequest partReq = new RegisterParticipantRequest();
        partReq.setFirstName("Иван");
        partReq.setLastName("Иванов");
        partReq.setCompanyName("ООО Старт");
        partReq.setLogin("ivan");
        partReq.setPassword("pass123");
        assertEquals(200, server.registerParticipant(gson.toJson(partReq)).getResponseCode());

        RegisterExpertRequest expReq = new RegisterExpertRequest();
        expReq.setFirstName("Петр");
        expReq.setLastName("Петров");
        expReq.setLogin("petr");
        expReq.setPassword("expert123");
        expReq.setDirections(Set.of("IT", "Наука"));
        assertEquals(200, server.registerExpert(gson.toJson(expReq)).getResponseCode());

        // логин
        LoginRequest partLogin = new LoginRequest();
        partLogin.setLogin("ivan");
        partLogin.setPassword("pass123");
        ServerResponse partLoginResp = server.login(gson.toJson(partLogin));
        String participantToken = gson.fromJson(partLoginResp.getResponseData(), JsonObject.class).get("token").getAsString();

        LoginRequest expLogin = new LoginRequest();
        expLogin.setLogin("petr");
        expLogin.setPassword("expert123");
        ServerResponse expLoginResp = server.login(gson.toJson(expLogin));
        String expertToken = gson.fromJson(expLoginResp.getResponseData(), JsonObject.class).get("token").getAsString();

        assertNotNull(participantToken);
        assertNotNull(expertToken);

        // добавление заявки
        AddApplicationRequest appReq = new AddApplicationRequest();
        appReq.setTitle("Нейросеть для бизнеса");
        appReq.setDescription("Описание");
        appReq.setDirections(Set.of("IT"));
        appReq.setRequestedAmount(1000);

        ServerResponse addAppResp = server.addApplication(participantToken, gson.toJson(appReq));
        assertEquals(200, addAppResp.getResponseCode());
        String appId = gson.fromJson(addAppResp.getResponseData(), JsonObject.class).get("applicationId").getAsString();

        // оценка
        EvaluateApplicationRequest evalReq = new EvaluateApplicationRequest();
        evalReq.setApplicationId(appId);
        evalReq.setScore(5);

        assertEquals(200, server.evaluateApplication(expertToken, gson.toJson(evalReq)).getResponseCode());

        ServerResponse dirAppsResp = server.getApplicationsByDirections(expertToken);
        assertTrue(dirAppsResp.getResponseData().contains("Нейросеть"));

        // итоги
        SummarizeRequest sumReq = new SummarizeRequest();
        sumReq.setTotalFund(5000);
        sumReq.setThreshold(2.0);

        ServerResponse sumResp = server.summarize(expertToken, gson.toJson(sumReq));
        assertEquals(200, sumResp.getResponseCode());

        JsonArray grantedApps = gson.fromJson(sumResp.getResponseData(), JsonArray.class);
        assertEquals(1, grantedApps.size());
        assertEquals(appId, grantedApps.get(0).getAsJsonObject().get("applicationId").getAsString());
    }

    @Test
    void testRegisterWithEmptyPassword() {
        RegisterParticipantRequest req = new RegisterParticipantRequest();
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setCompanyName("ООО Старт");
        req.setLogin("ivan2");
        req.setPassword("");

        ServerResponse resp = server.registerParticipant(gson.toJson(req));

        assertEquals(400, resp.getResponseCode());
        assertTrue(resp.getResponseData().contains("error"));
    }

    @Test
    void testAddApplicationWithInvalidToken() {
        AddApplicationRequest req = new AddApplicationRequest();
        req.setTitle("Тест");
        req.setDirections(Set.of("IT"));
        req.setRequestedAmount(1000);

        ServerResponse resp = server.addApplication("fake-token-123", gson.toJson(req));

        assertEquals(400, resp.getResponseCode());
        assertTrue(resp.getResponseData().contains("Неверный токен"));
    }

    @Test
    void testEvaluateWithInvalidScore() {
        EvaluateApplicationRequest req = new EvaluateApplicationRequest();
        req.setApplicationId("id");
        req.setScore(6);

        ServerResponse resp = server.evaluateApplication("fake-token", gson.toJson(req));

        assertEquals(400, resp.getResponseCode());
    }
}