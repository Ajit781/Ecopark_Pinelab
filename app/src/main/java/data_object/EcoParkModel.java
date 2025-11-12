

package data_object;


import java.util.ArrayList;
import java.util.Date;

import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.bean.TicketTypeBean;

public class EcoParkModel {

    private static EcoParkModel ourInstance = new EcoParkModel();


    public static EcoParkModel getInstance() {
        return ourInstance;
    }

    private EcoParkModel() {

    }

    // Instances of the bean classes are following
    public String details_shown = "";
    public String mobile_no = "";
    public String advbookingcount = "";
    public int about_web_view = 0;
    public int about_advanced_dash = 0;
    public int is_asked_report = 0;
    public int is_asked_refund = 0;
    public int isbluetoothon = 0;
    public int check_in = 0;
    public int check_in_remove = 0;
    public String url = "";
    public String base_token = "";
    public int isReprint=0;
    public boolean isOutOfPaper=false;
    public Date login_date;



    // public UserBean userBean = new UserBean();
     public TicketBookingDetails ticketBookingDetails_forreprint = new TicketBookingDetails();

    public ArrayList<TicketTypeBean> ticketTypeBeanArrayList = new ArrayList<TicketTypeBean>();
    public ArrayList<TicketBookingDetails> ticketBookingDetailsArrayList = new ArrayList<TicketBookingDetails>();
    public ArrayList<TicketRefundDetails> ticketRefundDetailsArrayList = new ArrayList<TicketRefundDetails>();
  //  public ArrayList<UnderSectionDetailsBean> underSectionDetailsBeanArrayList = new ArrayList<UnderSectionDetailsBean>();

}
