package academy.tochkavhoda.competition.domain.daoimpl;

import academy.tochkavhoda.competition.domain.dao.ParticipantDao;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Participant;

public class ParticipantDaoImpl implements ParticipantDao {
    private final Database database = Database.getInstance();

    @Override
    public Participant getByLogin(String login) {
        return database.getParticipantByLogin(login);
    }

    @Override
    public void insert(Participant participant) {
        database.insertParticipant(participant);
    }

    @Override
    public void linkToken(String token, Participant participant) {
        database.linkParticipantToken(token, participant);
    }

    @Override
    public Participant getByToken(String token) {
        return database.getParticipantByToken(token);
    }

    @Override
    public void removeToken(String token) {
        database.removeParticipantToken(token);
    }
}
