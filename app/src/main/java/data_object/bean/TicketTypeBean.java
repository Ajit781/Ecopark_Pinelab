package data_object.bean;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity(tableName = "ticket_type")
public class TicketTypeBean {

    @PrimaryKey(autoGenerate = true)
    @JsonIgnore
    private int id;

    private Integer activity_id;
    private String activity_name;
    private String activity_code;
    private String activity_desc;
    private Integer fare_adult;
    private Integer fare_child;
    private String icon_path;
    private Integer entry_user;
    private String show_time;
    private String footer_message;
    @JsonIgnore
    private int background_card;
    @JsonIgnore
    private int text_card;

    public TicketTypeBean() {
    }

    public TicketTypeBean(int id, Integer activity_id, String activity_name, String activity_code, String activity_desc, Integer fare_adult, Integer fare_child, String icon_path, Integer entry_user, String show_time, String footer_message, int background_card, int text_card) {
        this.id = id;
        this.activity_id = activity_id;
        this.activity_name = activity_name;
        this.activity_code = activity_code;
        this.activity_desc = activity_desc;
        this.fare_adult = fare_adult;
        this.fare_child = fare_child;
        this.icon_path = icon_path;
        this.entry_user = entry_user;
        this.show_time = show_time;
        this.footer_message = footer_message;
        this.background_card = background_card;
        this.text_card = text_card;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getActivity_id() {
        return activity_id;
    }

    public void setActivity_id(Integer activity_id) {
        this.activity_id = activity_id;
    }

    public String getActivity_name() {
        return activity_name;
    }

    public void setActivity_name(String activity_name) {
        this.activity_name = activity_name;
    }

    public String getActivity_code() {
        return activity_code;
    }

    public void setActivity_code(String activity_code) {
        this.activity_code = activity_code;
    }

    public String getActivity_desc() {
        return activity_desc;
    }

    public void setActivity_desc(String activity_desc) {
        this.activity_desc = activity_desc;
    }

    public Integer getFare_adult() {
        return fare_adult;
    }

    public void setFare_adult(Integer fare_adult) {
        this.fare_adult = fare_adult;
    }

    public Integer getFare_child() {
        return fare_child;
    }

    public void setFare_child(Integer fare_child) {
        this.fare_child = fare_child;
    }

    public String getIcon_path() {
        return icon_path;
    }

    public void setIcon_path(String icon_path) {
        this.icon_path = icon_path;
    }

    public Integer getEntry_user() {
        return entry_user;
    }

    public void setEntry_user(Integer entry_user) {
        this.entry_user = entry_user;
    }

    public int getBackground_card() {
        return background_card;
    }

    public void setBackground_card(int background_card) {
        this.background_card = background_card;
    }

    public int getText_card() {
        return text_card;
    }

    public void setText_card(int text_card) {
        this.text_card = text_card;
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
}
