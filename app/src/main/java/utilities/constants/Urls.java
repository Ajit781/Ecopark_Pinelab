
package utilities.constants;


import data_object.EcoParkModel;

public class Urls {

    EcoParkModel dataModel = EcoParkModel.getInstance();

    /*********** production url ********************/
//    public  static final String url_product="http://166.62.36.174:8080/EPTSRestAPI/rs/v1/master/";

 //  public  static final String url_product="http://166.62.36.174:8080/STSRestAPI/rs/v1/master/";

            // Production Url
    public  static final String url_product="http://115.187.32.180:9090/STSRestAPI/rs/v1/master/";
    public String url=dataModel.url;


    public String GenerateAuthToken = url+"GenerateAuthToken";
    public String GetLoginUser = url+"GetLoginUser";
    public static final String getAllActivityDetails = url_product+"fetchPosActivityDetails";
    public static final String getBookingDetailsByBookingNo = url_product+"getBookingDetailsByBookingNo";
    public static final String admn_login = url_product+"admn_login";
    public static final String agent_login = url_product+"agent_login";
    public static final String agent_logout = url_product+"agent_logout";
    public String GetUnderSectionDetails = url+"GetUnderSectionDetails";
    public String SetParkingProsecutionDetails = url+"SetParkingProsecutionDetails";
    public  static final String CheckAppVersion = url_product + "CheckAppVersion";
    public  static final String saveBookingDetails = url_product + "saveBookingDetails";

}
