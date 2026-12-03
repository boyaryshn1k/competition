package academy.tochkavhoda.competition.domain.models;

import java.util.Objects;
import java.util.Set;

public class Expert {
    private String firstName;
    private String lastName;
    private String login;
    private String password;
    private Set<String> directions;

    public String getFirstName() {return firstName;}
    public String getLastName() {return lastName;}
    public String getLogin() {return login;}
    public String getPassword() {return password;}
    public Set<String> getDirections() {return directions;}

    public Expert(){}

    public Expert(String firstName, String lastName, String login, String password, Set<String> direction){
        this.firstName = firstName;
        this.lastName = lastName;
        this.login = login;
        this.password = password;
        this.directions = direction;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Expert expert = (Expert) o;
        return Objects.equals(login, expert.login);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(login);
    }
}
