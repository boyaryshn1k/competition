package academy.tochkavhoda.competition.domain.dao;

import academy.tochkavhoda.competition.domain.models.Expert;

public interface ExpertDao {
    Expert getByLogin(String login);
    void insert(Expert expert);
    void linkToken(String token, Expert expert);
    Expert getByToken(String token);
    void removeToken(String token);
}
