package db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.Date;
import java.util.List;

import data_object.bean.GrandtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketTypeBean;
import data_object.bean.TotalreportBean;


@Dao
public interface TransactionDao {

    @Insert
    void insert(TicketBookingDetails transactionBean);

    @Update
    void update(TicketBookingDetails transactionBean);

    @Delete
    void delete(TicketBookingDetails transactionBean);

    @Query("DELETE FROM booking_transactions")
    void deleteAllTransactions();

    @Query("SELECT * FROM booking_transactions ORDER BY booking_id DESC")
    LiveData<List<TicketBookingDetails>> getAllTransactions();

    @Query("UPDATE booking_transactions SET Reprint_count = :reprint_count,is_synced = 0 WHERE booking_no = :booking_id")
    void updateReprint(String booking_id,int reprint_count);

    @Query("SELECT * FROM booking_transactions WHERE booking_no = :booking_id")
    LiveData<TicketBookingDetails> getTransactions(String booking_id);

    @Query("SELECT * FROM booking_transactions WHERE is_synced != :is_synced")
    LiveData<List<TicketBookingDetails>> getTransactions_synced(int is_synced);

    @Query("SELECT * FROM booking_transactions WHERE is_synced != :is_synced")
    List<TicketBookingDetails> getTransactions_syncedNew(int is_synced);

    @Query("SELECT * FROM booking_transactions WHERE booking_date = Date(:booking_date)")
    LiveData<List<TicketBookingDetails>> getTransactionswithdates(String booking_date);

    @Query("SELECT * FROM booking_transactions T1 INNER JOIN refund T2 ON T1.booking_no = T2.booking_no AND T2.is_synced_refund != :refund_status")
    LiveData<List<TicketBookingDetails>> getrefundstatus(int refund_status);

    @Query("DELETE FROM booking_transactions WHERE booking_date != Date(:booking_date) AND is_synced= 1")
    void getTransactionswithdates_todelete(String booking_date);

   // @Query("SELECT activity_id AS ActivityID,activity_name AS ActtivityName, activity_fare_adult AS ActivityUnitRate,sum(total_amt) AS TotalAmount,sum(visitor_count_adult) + sum(visitor_count_child) AS VisitorCount FROM booking_transactions  WHERE booking_date = Date(:booking_date) GROUP BY activity_id;")
    //old
    //@Query("SELECT activity_id AS ActivityID,Reprint_count AS Reprint_count, activity_name AS ActtivityName,activity_fare_adult AS ActivityUnitRate,sum(total_amt) AS TotalAmount,sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount,sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount FROM booking_transactions WHERE booking_date = Date(:booking_date)GROUP BY activity_id;")
    @Query("SELECT activity_id AS ActivityID,Reprint_count AS Reprint_count, activity_name AS ActtivityName,activity_fare_adult AS ActivityUnitRate,sum(total_amt) AS TotalAmount,sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount,sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount FROM booking_transactions WHERE booking_date = :booking_date GROUP BY activity_id;")
    LiveData<List<TotalreportBean>> getsumtotal(String booking_date);
//
//   // @Query("SELECT sum(visitor_count_adult) + sum(visitor_count_child) AS VisitorCount,sum(total_amt) AS TotalAmount FROM booking_transactions WHERE booking_date = Date(:booking_date)")
//old
    // @Query("SELECT sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount, sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount,sum(total_amt) AS TotalAmount,reprint_count AS Reprint_count FROM booking_transactions WHERE booking_date = Date(:booking_date)")
    @Query("SELECT sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount, sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount,sum(total_amt) AS TotalAmount,reprint_count AS Reprint_count FROM booking_transactions WHERE booking_date = :booking_date")
    LiveData<GrandtotalBean> getgrandtotal(String booking_date);


    @Query("SELECT activity_id AS ActivityID,Reprint_count AS Reprint_count, activity_name AS ActtivityName,activity_fare_adult AS ActivityUnitRate,sum(total_amt) AS TotalAmount,sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount,sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount FROM booking_transactions GROUP BY activity_id;")
    LiveData<List<TotalreportBean>> getsumtotalNew();

//    @Query("SELECT sum(visitor_count_adult) + sum(visitor_count_child) AS VisitorCount,sum(total_amt) AS TotalAmount FROM booking_transactions WHERE booking_date = Date(:booking_date)")
    @Query("SELECT sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount, sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount,sum(total_amt) AS TotalAmount,reprint_count AS Reprint_count FROM booking_transactions")
    LiveData<GrandtotalBean> getgrandtotalNew();

    @Query("SELECT COUNT(*) AS UnsyncedCount  FROM booking_transactions WHERE is_synced = 0")
    LiveData<Integer> getunSyncedDataCount();

  @Query("SELECT COUNT(*) AS UnsyncedCount  FROM booking_transactions WHERE is_synced = 0")
   Integer getunSyncedDataCountForClearData();

    @Query("DELETE FROM booking_transactions WHERE is_synced= 1")
    void getTransactionswithatesisSynced_todelete();

    @Query("SELECT activity_id AS ActivityID,sum(Reprint_count) AS ReprintCount, activity_name AS ActtivityName,activity_fare_adult AS ActivityUnitRate,sum(total_amt) AS TotalAmount,sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount,sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount FROM booking_transactions WHERE booking_time BETWEEN :fromDate AND :toDate GROUP BY activity_id;")
    LiveData<List<TotalreportBean>> getsumtotalFromToDate(String fromDate, String toDate);

    @Query("SELECT sum(case when is_vip=0 then visitor_count_adult else 0 end) + sum(case when is_vip=0 then visitor_count_child else 0 end) AS VisitorCount, sum(case when is_vip=1 then visitor_count_adult else 0 end) + sum(case when is_vip=1 then visitor_count_child else 0 end) AS VipCount,sum(total_amt) AS TotalAmount,sum(Reprint_count) AS ReprintCount FROM booking_transactions WHERE booking_time BETWEEN :fromDate AND :toDate")
    LiveData<GrandtotalBean> getgrandtotalFromToDate(String fromDate, String toDate);

}
