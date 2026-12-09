package academy.tochkavhoda.competition.domain.models;

import java.util.Objects;

public class Evaluation {
    private String expertLogin;
    private String applicationId;
    private int score;

    public Evaluation() {}

    public Evaluation(String expertLogin, String applicationId, int score) {
        this.expertLogin = expertLogin;
        this.applicationId = applicationId;
        this.score = score;
    }

    public String getExpertLogin() {
        return expertLogin;
    }

    public void setExpertLogin(String expertLogin) {
        this.expertLogin = expertLogin;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Evaluation that = (Evaluation) o;
        return score == that.score && Objects.equals(expertLogin, that.expertLogin) && Objects.equals(applicationId, that.applicationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expertLogin, applicationId, score);
    }
}