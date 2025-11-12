package utilities.retrofit;


import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.serviceresp.Root;
import io.reactivex.Observable;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface RequestApi {


    @POST("saveBookingDetails")
    Observable<Root> saveBookingDetails(
            @Body TicketBookingDetails transactionBean
    );

    @POST("saveRefundDetails")
    Observable<Root> saveRefundDetails(
            @Body TicketRefundDetails ticketRefundDetails
    );

    @POST("saveBookingDetails")
    Root saveBookingDetailsNew(
            @Body TicketBookingDetails transactionBean
    );
}