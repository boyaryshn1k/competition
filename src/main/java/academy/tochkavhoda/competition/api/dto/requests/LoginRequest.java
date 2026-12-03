package academy.tochkavhoda.competition.api.dto.requests;

public class LoginRequest {
    private String login;
    private String password;

    public LoginRequest(){
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}