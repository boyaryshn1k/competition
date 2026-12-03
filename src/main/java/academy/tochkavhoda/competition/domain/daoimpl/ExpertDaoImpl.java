package academy.tochkavhoda.competition.domain.daoimpl;

import academy.tochkavhoda.competition.domain.dao.ExpertDao;
import academy.tochkavhoda.competition.domain.database.Database;
import academy.tochkavhoda.competition.domain.models.Expert;

public class ExpertDaoImpl implements ExpertDao {
    private final Database database = Database.getInstance();

    @Override
    public Expert getByLogin(String login){
        return database.getExpertByLogin(login);
    }

    @Override
    public void insert(Expert expert){
        database.insertExpert(expert);
    }

    @Override
    public void linkToken(String token, Expert expert){
        database.linkExpertToken(token, expert);
    }

    @Override
    public Expert getByToken(String token){
        return database.getExpertByToken(token);
    }

    @Override
    public void removeToken(String token){
        database.removeExpertToken(token);
    }
}
