package academy.tochkavhoda.competition.domain.models;

import java.util.Objects;

public class Participant {
    private String firstName;
    private String lastName;
    private String companyName;
    private String login;
    private String password;

    public String getFirstName(){return firstName;}
    public String getLastName(){return lastName;}
    public String getCompanyName(){return companyName;}
    public String getLogin(){return login;}
    public String getPassword(){return password;}


    public Participant(){

    }

    public Participant(String firstName, String lastName, String companyName, String login, String password){
        this.firstName = firstName;
        this.lastName = lastName;
        this.companyName = companyName;
        this.login = login;
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Participant that = (Participant) o;
        return Objects.equals(login, that.login);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(login);
    }
}
