package academy.tochkavhoda.competition.api.dto.requests;

public class DeleteApplicationRequest {
    private String applicationId;

    public DeleteApplicationRequest() {
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
}