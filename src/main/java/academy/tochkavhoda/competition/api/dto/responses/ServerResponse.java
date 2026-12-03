package academy.tochkavhoda.competition.api.dto.responses;

public class ServerResponse {

    private int responseCode;
    private String responseData;

    public int getResponseCode() {return responseCode;}
    public void setResponseCode(int responseCode) {this.responseCode = responseCode;}

    public String getResponseData() {return responseData;}
    public void setResponseData(String responseData) {this.responseData = responseData;}

    public ServerResponse(){

    }
    public ServerResponse(int responseCode, String responseData){
        this.responseCode = responseCode;
        this.responseData = responseData;
    }
}

