package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.application.exceptions.ServiceException;
import academy.tochkavhoda.competition.domain.dao.ParticipantDao;
import academy.tochkavhoda.competition.domain.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Application;
import academy.tochkavhoda.competition.domain.models.Participant;

import java.util.Set;
import java.util.UUID;

public class ApplicationService {
    private final ParticipantDao participantDao = new ParticipantDaoImpl();
    private final Database database = Database.getInstance();

    public String addApplication(String token, String title, String description,
                                 Set<String> directions, int requestedAmount) {
        Participant participant = participantDao.getByToken(token);
        if (participant == null) {
            throw new ServiceException("Неверный токен");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ServiceException("Пустое название");
        }
        if (requestedAmount <= 0) {
            throw new ServiceException("Сумма должна быть > 0");
        }
        if (directions == null || directions.isEmpty()) {
            throw new ServiceException("Список направлений не может быть пустым");
        }

        String id = UUID.randomUUID().toString();
        Application application = new Application(id, title, description,
                directions, requestedAmount, participant.getLogin());
        database.insertApplication(application);
        return id;
    }

    public void deleteApplication(String token, String applicationId) {
        Participant participant = participantDao.getByToken(token);
        if (participant == null) {
            throw new ServiceException("Неверный токен");
        }

        Application application = database.getApplicationById(applicationId);
        if (application == null) {
            throw new ServiceException("Заявка не найдена");
        }
        if (!application.getParticipantLogin().equals(participant.getLogin())) {
            throw new ServiceException("Вы не можете удалить чужую заявку");
        }
        database.removeApplication(applicationId);
    }
}