package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.model.Participant;

public interface ParticipantDao {
    Participant getByLogin(String login);
    void insert(Participant participant);
    void linkToken(String token, Participant participant);
    Participant getByToken(String token);
    void removeToken(String token);
}
