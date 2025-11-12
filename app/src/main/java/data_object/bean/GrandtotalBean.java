package data_object.bean;

public class GrandtotalBean {

    private Integer TotalAmount;
    private Integer VisitorCount;
    private Integer VipCount;
    private Integer ReprintCount;

    public GrandtotalBean(Integer totalAmount, Integer visitorCount, Integer ReprintCount) {
        TotalAmount = totalAmount;
        VisitorCount = visitorCount;
        VipCount = VipCount;
        ReprintCount = ReprintCount;
    }

    public GrandtotalBean() {
    }

    public Integer getTotalAmount() {
        return TotalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        TotalAmount = totalAmount;
    }

    public Integer getVisitorCount() {
        return VisitorCount;
    }

    public void setVisitorCount(Integer visitorCount) {
        VisitorCount = visitorCount;
    }

    public Integer getVipCount() {
        return VipCount;
    }

    public void setVipCount(Integer vipCount) {
        VipCount = vipCount;
    }

    public Integer getReprintCount() {
        return ReprintCount;
    }

    public void setReprintCount(Integer reprintCount) {
        ReprintCount = reprintCount;
    }
}
