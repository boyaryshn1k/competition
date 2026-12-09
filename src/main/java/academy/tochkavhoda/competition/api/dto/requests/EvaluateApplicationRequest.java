package academy.tochkavhoda.competition.api.dto.requests;
public class EvaluateApplicationRequest {
    private String applicationId;
    private int score;

    public EvaluateApplicationRequest(){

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
}