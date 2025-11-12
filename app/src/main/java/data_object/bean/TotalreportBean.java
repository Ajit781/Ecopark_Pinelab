package data_object.bean;

public class TotalreportBean {

    private Integer ActivityID;
    private Integer TotalAmount;
    private Integer VisitorCount;
    private Integer VipCount;
    private Integer ReprintCount;
    private Integer ActivityUnitRate;
    private String ActtivityName;

    public TotalreportBean(Integer activityID, Integer totalAmount,
                           Integer visitorCount,Integer VipCount,Integer ReprintCount, Integer activityUnitRate, String acttivityName) {
        ActivityID = activityID;
        TotalAmount = totalAmount;
        VisitorCount = visitorCount;
        VipCount = VipCount;
        ReprintCount = ReprintCount;
        ActivityUnitRate = activityUnitRate;
        ActtivityName = acttivityName;
    }

    public TotalreportBean() {
    }

    public Integer getActivityID() {
        return ActivityID;
    }

    public void setActivityID(Integer activityID) {
        ActivityID = activityID;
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

    public String getActtivityName() {
        return ActtivityName;
    }

    public void setActtivityName(String acttivityName) {
        ActtivityName = acttivityName;
    }

    public Integer getActivityUnitRate() {
        return ActivityUnitRate;
    }

    public void setActivityUnitRate(Integer activityUnitRate) {
        ActivityUnitRate = activityUnitRate;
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
