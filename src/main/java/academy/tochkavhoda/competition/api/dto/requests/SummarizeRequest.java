package academy.tochkavhoda.competition.api.dto.requests;
public class SummarizeRequest {
    private int totalFund;
    private double threshold;

    public SummarizeRequest(){

    }

    public int getTotalFund() {
        return totalFund;
    }

    public void setTotalFund(int totalFund) {
        this.totalFund = totalFund;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }


}
