package academy.tochkavhoda.competition.api.dto.requests;
public class DeleteEvaluationRequest {
    private String applicationId;


    public  DeleteEvaluationRequest(){

    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
}