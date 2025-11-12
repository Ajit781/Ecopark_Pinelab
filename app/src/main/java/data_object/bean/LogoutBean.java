package data_object.bean;

public class LogoutBean {
   int  pos_id;
   int agent_id;

    public LogoutBean() {
    }

    public LogoutBean(int pos_id, int agent_id) {
        this.pos_id = pos_id;
        this.agent_id = agent_id;
    }

    public int getPos_id() {
        return pos_id;
    }

    public void setPos_id(int pos_id) {
        this.pos_id = pos_id;
    }

    public int getAgent_id() {
        return agent_id;
    }

    public void setAgent_id(int agent_id) {
        this.agent_id = agent_id;
    }
}
