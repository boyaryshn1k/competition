package academy.tochkavhoda.competition.application.services;

import academy.tochkavhoda.competition.application.exceptions.ServiceException;
import academy.tochkavhoda.competition.domain.dao.ExpertDao;
import academy.tochkavhoda.competition.domain.dao.ParticipantDao;
import academy.tochkavhoda.competition.domain.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.domain.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.domain.models.Expert;
import academy.tochkavhoda.competition.domain.models.Participant;

import java.util.Set;
import java.util.UUID;

public class UserService {
    private final ParticipantDao participantDao = new ParticipantDaoImpl();
    private final ExpertDao expertDao = new ExpertDaoImpl();

    public void registerParticipant(String firstName, String lastName, String companyName, String login, String password) {
        String error = validateRegistration(firstName, lastName, companyName, login, password, true);
        if (error != null) throw new ServiceException(error);

        if (participantDao.getByLogin(login) != null || expertDao.getByLogin(login) != null) {
            throw new ServiceException("Пользователь с таким логином уже существует");
        }

        Participant participant = new Participant(firstName, lastName, companyName, login, password);
        participantDao.insert(participant);
    }

    public void registerExpert(String firstName, String lastName, String login, String password, Set<String> directions) {
        String error = validateRegistration(firstName, lastName, null, login, password, false);
        if (error != null) throw new ServiceException(error);

        if (directions == null || directions.isEmpty()) {
            throw new ServiceException("Список направлений не может быть пустым");
        }
        if (expertDao.getByLogin(login) != null || participantDao.getByLogin(login) != null) {
            throw new ServiceException("Пользователь с таким логином уже существует");
        }

        Expert expert = new Expert(firstName, lastName, login, password, directions);
        expertDao.insert(expert);
    }

    public String login(String login, String password) {
        Participant participant = participantDao.getByLogin(login);
        Expert expert = expertDao.getByLogin(login);
        String token = UUID.randomUUID().toString();

        if (participant != null && participant.getPassword().equals(password)) {
            participantDao.linkToken(token, participant);
            return token;
        } else if (expert != null && expert.getPassword().equals(password)) {
            expertDao.linkToken(token, expert);
            return token;
        } else {
            throw new ServiceException("Неверный логин или пароль");
        }
    }

    public void logout(String token) {
        Participant participant = participantDao.getByToken(token);
        if (participant != null) {
            participantDao.removeToken(token);
            return;
        }
        Expert expert = expertDao.getByToken(token);
        if (expert != null) {
            expertDao.removeToken(token);
            return;
        }
        throw new ServiceException("Токен недействителен");
    }

    private String validateRegistration(String firstName, String lastName, String companyName,
                                        String login, String password, boolean isParticipant) {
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
}