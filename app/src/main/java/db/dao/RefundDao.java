package db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.Date;
import java.util.List;

import data_object.bean.GrandRefundtotalBean;
import data_object.bean.GrandtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;


@Dao
public interface RefundDao {

    @Insert
    void insert(TicketRefundDetails transactionBean);

    @Update
    void update(TicketRefundDetails transactionBean);


    @Delete
    void delete(TicketRefundDetails transactionBean);

    @Query("DELETE FROM refund")
    void deleteAllTransactions();

    @Query("SELECT * FROM refund ORDER BY booking_id DESC")
    LiveData<List<TicketRefundDetails>> getAllTransactions();

    @Query("SELECT * FROM refund WHERE booking_no = :booking_id")
    LiveData<TicketRefundDetails> getTransactions(String booking_id);

    @Query("SELECT * FROM refund WHERE is_synced_refund != :is_synced")
    LiveData<List<TicketRefundDetails>> getTransactions_synced(int is_synced);

    @Query("SELECT sum(refund_amt) AS TotalAmount FROM refund WHERE refund_time BETWEEN :fromDate AND :toDate")
    LiveData<GrandRefundtotalBean> getrefundtotalFromToDate(String fromDate, String toDate);

    @Query("SELECT * FROM refund WHERE booking_date != :booking_date")
    LiveData<List<TicketRefundDetails>> getTransactionswithdates(Date booking_date);

    @Query("DELETE FROM refund WHERE booking_date < Date(:booking_date) AND is_synced_refund= 1")
    void getTransactionswithdates_todelete(String booking_date);

    @Query("SELECT sum(refund_amt) AS TotalAmount FROM refund WHERE booking_date = Date(:booking_date)")
    LiveData<GrandRefundtotalBean> getrefundtotal(String booking_date);

    @Query("SELECT COUNT(*) AS UnsyncedRefundCount FROM refund WHERE is_synced_refund = 0")
    LiveData<Integer> getUnsyncedRefundCount();
}
