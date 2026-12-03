package academy.tochkavhoda.competition.domain.database;

import academy.tochkavhoda.competition.domain.models.Expert;
import academy.tochkavhoda.competition.domain.models.Participant;

import java.util.HashMap;
import java.util.Map;

public class Database {
    private static Database instance;

    private final Map<String, Participant> participants = new HashMap<>();
    private final Map<String, Expert> experts = new HashMap<>();
    private final Map<String, Participant> participantTokens = new HashMap<>();
    private final Map<String, Expert> expertTokens = new HashMap<>();


    private Database(){

    }

    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Participant getParticipantByLogin(String login){
        return participants.get(login);
    }

    public void insertParticipant(Participant participant){
        participants.put(participant.getLogin(), participant);
    }

    public void linkParticipantToken(String token, Participant participant){
        participantTokens.put(token, participant);
    }

    public Participant getParticipantByToken(String token){
        return participantTokens.get(token);
    }

    public void removeParticipantToken(String token){
        participantTokens.remove(token);
    }

    public Expert getExpertByLogin(String login){
        return experts.get(login);
    }

    public void insertExpert(Expert expert){
        experts.put(expert.getLogin(), expert);
    }

    public void linkExpertToken(String token, Expert expert){
        expertTokens.put(token, expert);
    }

    public Expert getExpertByToken(String token){
        return expertTokens.get(token);
    }

    public void removeExpertToken(String token){
        expertTokens.remove(token);
    }
}
