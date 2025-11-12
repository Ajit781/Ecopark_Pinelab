package data_object.bean;

public class GrandRefundtotalBean {

    private Integer TotalAmount;

    public GrandRefundtotalBean(Integer totalAmount, Integer visitorCount) {
        TotalAmount = totalAmount;
    }

    public GrandRefundtotalBean() {
    }

    public Integer getTotalAmount() {
        return TotalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        TotalAmount = totalAmount;
    }
}
