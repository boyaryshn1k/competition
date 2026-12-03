package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.model.Expert;

public interface ExpertDao {
    Expert getByLogin(String login);
    void insert(Expert expert);
    void linkToken(String token, Expert expert);
    Expert getByToken(String token);
    void removeToken(String token);
}
