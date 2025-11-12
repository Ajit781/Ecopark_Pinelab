package data_object.bean;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;

import db.converter.DateConverter;

@Entity(tableName = "booking_transactions")
public class TicketBookingDetails {
    @PrimaryKey(autoGenerate = true)
    private int booking_id;

    @JsonIgnore
    private String booking_date;
    private String booking_time;
    @JsonIgnore
    private String time_of_booking;
    private String activity_name;
    @JsonIgnore
    private int is_synced;
    private int is_vip;
    private String booking_no;
    private String show_time;
    private String footer_message;
    private Integer activity_id;
    private Integer activity_fare_adult;
    private Integer activity_fare_child;
    private Integer visitor_count_adult;
    private Integer visitor_count_child;
    private Integer total_amt;
    private Integer Reprint_count;
    private Integer pos_id;
    private Integer entry_user;
    private String pos_device_id;

    public TicketBookingDetails() {
    }

    public TicketBookingDetails(int booking_id, String booking_date, String booking_time, String time_of_booking,
                                String activity_name, int is_synced, int is_vip, String booking_no, String show_time,
                                String footer_message, Integer activity_id, Integer activity_fare_adult,
                                Integer activity_fare_child, Integer visitor_count_adult,
                                Integer visitor_count_child, Integer total_amt,Integer Reprint_count, Integer pos_id, Integer entry_user) {
        this.booking_id = booking_id;
        this.booking_date = booking_date;
        this.booking_time = booking_time;
        this.time_of_booking = time_of_booking;
        this.activity_name = activity_name;
        this.is_synced = is_synced;
        this.is_vip = is_vip;
        this.booking_no = booking_no;
        this.show_time = show_time;
        this.footer_message = footer_message;
        this.activity_id = activity_id;
        this.activity_fare_adult = activity_fare_adult;
        this.activity_fare_child = activity_fare_child;
        this.visitor_count_adult = visitor_count_adult;
        this.visitor_count_child = visitor_count_child;
        this.total_amt = total_amt;
        this.Reprint_count = Reprint_count;
        this.pos_id = pos_id;
        this.entry_user = entry_user;
    }

    public int getIs_vip() {
        return is_vip;
    }

    public void setIs_vip(int is_vip) {
        this.is_vip = is_vip;
    }

    public int getBooking_id() {
        return booking_id;
    }

    public void setBooking_id(int booking_id) {
        this.booking_id = booking_id;
    }

    @JsonIgnore
    public String getBooking_date() {
        return booking_date;
    }

    @JsonIgnore
    public void setBooking_date(String booking_date) {
        this.booking_date = booking_date;
    }

    public String getBooking_time() {
        return booking_time;
    }

    public void setBooking_time(String booking_time) {
        this.booking_time = booking_time;
    }

    public String getTime_of_booking() {
        return time_of_booking;
    }

    public void setTime_of_booking(String time_of_booking) {
        this.time_of_booking = time_of_booking;
    }

    public int getIs_synced() {
        return is_synced;
    }

    public void setIs_synced(int is_synced) {
        this.is_synced = is_synced;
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

    public Integer getActivity_fare_adult() {
        return activity_fare_adult;
    }

    public void setActivity_fare_adult(Integer activity_fare_adult) {
        this.activity_fare_adult = activity_fare_adult;
    }

    public Integer getActivity_fare_child() {
        return activity_fare_child;
    }

    public void setActivity_fare_child(Integer activity_fare_child) {
        this.activity_fare_child = activity_fare_child;
    }

    public Integer getVisitor_count_adult() {
        return visitor_count_adult;
    }

    public void setVisitor_count_adult(Integer visitor_count_adult) {
        this.visitor_count_adult = visitor_count_adult;
    }

    public Integer getVisitor_count_child() {
        return visitor_count_child;
    }

    public void setVisitor_count_child(Integer visitor_count_child) {
        this.visitor_count_child = visitor_count_child;
    }

    public Integer getTotal_amt() {
        return total_amt;
    }

    public void setTotal_amt(Integer total_amt) {
        this.total_amt = total_amt;
    }

    public Integer getPos_id() {
        return pos_id;
    }

    public void setPos_id(Integer pos_id) {
        this.pos_id = pos_id;
    }

    public Integer getEntry_user() {
        return entry_user;
    }

    public void setEntry_user(Integer entry_user) {
        this.entry_user = entry_user;
    }

    public String getActivity_name() {
        return activity_name;
    }

    public void setActivity_name(String activity_name) {
        this.activity_name = activity_name;
    }

    public String getShow_time() {
        return show_time;
    }

    public void setShow_time(String show_time) {
        this.show_time = show_time;
    }

    public String getFooter_message() {
        return footer_message;
    }

    public void setFooter_message(String footer_message) {
        this.footer_message = footer_message;
    }

    public String getPos_device_id() {
        return pos_device_id;
    }

    public void setPos_device_id(String pos_device_id) {
        this.pos_device_id = pos_device_id;
    }

    public Integer getReprint_count() {
        return Reprint_count;
    }

    public void setReprint_count(Integer reprint_count) {
        Reprint_count = reprint_count;
    }
}
