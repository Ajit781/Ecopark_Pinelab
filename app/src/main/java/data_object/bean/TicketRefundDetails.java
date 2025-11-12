package data_object.bean;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;

import db.converter.DateConverter;

@Entity(tableName = "refund")
public class TicketRefundDetails {

    @PrimaryKey(autoGenerate = true)
    private int booking_id;

    private String booking_no;
    private Integer pos_id;
    private Integer activity_id;
    private Integer refund_amt;
    private Integer entry_user;

    @JsonIgnore
    private Date booking_date;
    private String refund_time;
    @JsonIgnore
    private int is_synced_refund;


    public TicketRefundDetails(int booking_id, String booking_no, Integer pos_id, Integer activity_id,
                               Integer refund_amt, Integer entry_user, Date booking_date, String refund_time,
                               int is_synced_refund) {
        this.booking_id = booking_id;
        this.booking_no = booking_no;
        this.pos_id = pos_id;
        this.activity_id = activity_id;
        this.refund_amt = refund_amt;
        this.entry_user = entry_user;
        this.booking_date = booking_date;
        this.refund_time = refund_time;
        this.is_synced_refund = is_synced_refund;
    }

    public TicketRefundDetails() {
    }

    public int getBooking_id() {
        return booking_id;
    }

    public void setBooking_id(int booking_id) {
        this.booking_id = booking_id;
    }

    public String getBooking_no() {
        return booking_no;
    }

    public void setBooking_no(String booking_no) {
        this.booking_no = booking_no;
    }


    public Integer getActivity_id() {
        return activity_id;
    }

    public void setActivity_id(Integer activity_id) {
        this.activity_id = activity_id;
    }


    public Integer getEntry_user() {
        return entry_user;
    }

    public void setEntry_user(Integer entry_user) {
        this.entry_user = entry_user;
    }

    public Date getBooking_date() {
        return booking_date;
    }

    public void setBooking_date(Date booking_date) {
        this.booking_date = booking_date;
    }

    public int getIs_synced_refund() {
        return is_synced_refund;
    }

    public void setIs_synced_refund(int is_synced_refund) {
        this.is_synced_refund = is_synced_refund;
    }

    public Integer getPos_id() {
        return pos_id;
    }

    public void setPos_id(Integer pos_id) {
        this.pos_id = pos_id;
    }

    public Integer getRefund_amt() {
        return refund_amt;
    }

    public void setRefund_amt(Integer refund_amt) {
        this.refund_amt = refund_amt;
    }

    public String getRefund_time() {
        return refund_time;
    }

    public void setRefund_time(String refund_time) {
        this.refund_time = refund_time;
    }
}
