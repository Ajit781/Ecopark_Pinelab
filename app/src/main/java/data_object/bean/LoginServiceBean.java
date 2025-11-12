package data_object.bean;

public class LoginServiceBean {

    public String agent_name;
    public String agent_pwd;
    public String pos_code;

    public LoginServiceBean(String agent_name, String agent_pwd, String pos_code) {
        this.agent_name = agent_name;
        this.agent_pwd = agent_pwd;
        this.pos_code = pos_code;
    }

    public LoginServiceBean() {
    }

    public String getAgent_name() {
        return agent_name;
    }

    public void setAgent_name(String agent_name) {
        this.agent_name = agent_name;
    }

    public String getAgent_pwd() {
        return agent_pwd;
    }

    public void setAgent_pwd(String agent_pwd) {
        this.agent_pwd = agent_pwd;
    }

    public String getPos_code() {
        return pos_code;
    }

    public void setPos_code(String pos_code) {
        this.pos_code = pos_code;
    }
}
