package academy.tochkavhoda.competition.domain.models;

import java.util.Objects;
import java.util.Set;

public class Application {
    private String id;
    private String title;
    private String description;
    private Set<String> directions;
    private int requestedAmount;
    private String participantLogin;

    public Application() {}

    public Application(String id, String title, String description, Set<String> directions, int requestedAmount, String participantLogin) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.directions = directions;
        this.requestedAmount = requestedAmount;
        this.participantLogin = participantLogin;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getDirections() {
        return directions;
    }

    public void setDirections(Set<String> directions) {
        this.directions = directions;
    }

    public int getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(int requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public String getParticipantLogin() {
        return participantLogin;
    }

    public void setParticipantLogin(String participantLogin) {
        this.participantLogin = participantLogin;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Application that = (Application) o;
        return requestedAmount == that.requestedAmount && Objects.equals(id, that.id) && Objects.equals(title, that.title) && Objects.equals(description, that.description) && Objects.equals(directions, that.directions) && Objects.equals(participantLogin, that.participantLogin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, directions, requestedAmount, participantLogin);
    }
}