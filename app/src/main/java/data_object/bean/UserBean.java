package data_object.bean;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user")
public class UserBean {

    @PrimaryKey(autoGenerate = true)
    private int id;

    public int agent_id;
    public String agent_code;
    public String agent_full_name;
    public String agent_contact;
    public int pos_id;
    public String pos_code;
    public String pos_serial_no;
    public Integer location_id;
    public String location_name;
    public String location_address;
    public String location_desc;
    public String location_url;
    public String location_gst;
    public String admin_name;
    public String admin_pwd;

    public UserBean() {
    }

    public UserBean(int id, int agent_id, String agent_code, String agent_full_name, String agent_contact,
                    int pos_id, String pos_code, String pos_serial_no, Integer location_id, String location_name,
                    String location_address, String location_desc,
                    String location_url, String location_gst, String admin_name, String admin_pwd) {
        this.id = id;
        this.agent_id = agent_id;
        this.agent_code = agent_code;
        this.agent_full_name = agent_full_name;
        this.agent_contact = agent_contact;
        this.pos_id = pos_id;
        this.pos_code = pos_code;
        this.pos_serial_no = pos_serial_no;
        this.location_id = location_id;
        this.location_name = location_name;
        this.location_address = location_address;
        this.location_desc = location_desc;
        this.location_url = location_url;
        this.location_gst = location_gst;
        this.admin_name = admin_name;
        this.admin_pwd = admin_pwd;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAgent_id() {
        return agent_id;
    }

    public void setAgent_id(int agent_id) {
        this.agent_id = agent_id;
    }

    public String getAgent_code() {
        return agent_code;
    }

    public void setAgent_code(String agent_code) {
        this.agent_code = agent_code;
    }

    public String getAgent_full_name() {
        return agent_full_name;
    }

    public void setAgent_full_name(String agent_full_name) {
        this.agent_full_name = agent_full_name;
    }

    public String getAgent_contact() {
        return agent_contact;
    }

    public void setAgent_contact(String agent_contact) {
        this.agent_contact = agent_contact;
    }

    public int getPos_id() {
        return pos_id;
    }

    public void setPos_id(int pos_id) {
        this.pos_id = pos_id;
    }

    public String getPos_code() {
        return pos_code;
    }

    public void setPos_code(String pos_code) {
        this.pos_code = pos_code;
    }

    public String getPos_serial_no() {
        return pos_serial_no;
    }

    public void setPos_serial_no(String pos_serial_no) {
        this.pos_serial_no = pos_serial_no;
    }

    public Integer getLocation_id() {
        return location_id;
    }

    public void setLocation_id(Integer location_id) {
        this.location_id = location_id;
    }

    public String getLocation_name() {
        return location_name;
    }

    public void setLocation_name(String location_name) {
        this.location_name = location_name;
    }

    public String getLocation_address() {
        return location_address;
    }

    public void setLocation_address(String location_address) {
        this.location_address = location_address;
    }

    public String getLocation_desc() {
        return location_desc;
    }

    public void setLocation_desc(String location_desc) {
        this.location_desc = location_desc;
    }

    public String getLocation_url() {
        return location_url;
    }

    public void setLocation_url(String location_url) {
        this.location_url = location_url;
    }

    public String getLocation_gst() {
        return location_gst;
    }

    public void setLocation_gst(String location_gst) {
        this.location_gst = location_gst;
    }

    public String getAdmin_name() {
        return admin_name;
    }

    public void setAdmin_name(String admin_name) {
        this.admin_name = admin_name;
    }

    public String getAdmin_pwd() {
        return admin_pwd;
    }

    public void setAdmin_pwd(String admin_pwd) {
        this.admin_pwd = admin_pwd;
    }
}
