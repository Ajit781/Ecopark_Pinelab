package data_object.Repository;

import android.app.Application;
import android.os.AsyncTask;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

import data_object.bean.GrandtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketTypeBean;
import data_object.bean.TotalreportBean;
import db.Database.UserDataBase;
import db.dao.TicketsTypeDao;
import db.dao.TransactionDao;

public class Transactionsrepository {

    private TransactionDao transactionDao;
    private LiveData<List<TicketBookingDetails>> userData;
    private List<TicketBookingDetails> userDataNew;
    private LiveData<Integer> unSunceduserDataCount;
    private int unsyncedDataCount;
    private LiveData<List<TicketBookingDetails>> userData_booking;
    private LiveData<List<TicketBookingDetails>> userData_sync;
    private LiveData<TicketBookingDetails> userData_Bean;
    private LiveData<List<TotalreportBean>> userData_Total_report;
    private LiveData<GrandtotalBean> userData_grand_total;
    public Transactionsrepository(Application application) {
        UserDataBase database = UserDataBase.getInstance(application);
        transactionDao = database.transactionDao();
        userData = transactionDao.getAllTransactions();
    }
    public void insert(TicketBookingDetails transactionBean) {
        new InsertNoteAsyncTask(transactionDao).execute(transactionBean);
    }
    public void update(TicketBookingDetails transactionBean) {
        new UpdateNoteAsyncTask(transactionDao).execute(transactionBean);
    }
    public void updateReprint(String booking_no,int reprint_count) {
        new UpdateReprintNoteAsyncTask(transactionDao,booking_no,reprint_count).execute();
    }
    public void delete(TicketBookingDetails transactionBean) {
        new DeleteNoteAsyncTask(transactionDao).execute(transactionBean);
    }
    public void deleteAllNotes() {
        new DeleteAllNotesAsyncTask(transactionDao).execute();
    }
//    public void deleteAllNotesDates(String date_time) {
//        new DeleteAllDatesNotesAsyncTask(transactionDao,date_time).execute();
//    }
    public void deleteAllNotesDates() {
        new DeleteAllSyncedNotesAsyncTask(transactionDao).execute();
    }

    public LiveData<List<TicketBookingDetails>> getallTicketTypesData() {
        return userData;
    }
    public LiveData<List<TotalreportBean>> getsumtotalFromToDate(String fromDate, String toDate) {
        userData_Total_report = transactionDao.getsumtotalFromToDate(fromDate,toDate);
        return userData_Total_report;
    }
    public LiveData<GrandtotalBean> getgrandtotalFromToDate(String fromDate, String toDate) {
        userData_grand_total = transactionDao.getgrandtotalFromToDate(fromDate,toDate);
        return userData_grand_total;
    }
    public LiveData<List<TotalreportBean>> getsumtotal(String date_time) {
        userData_Total_report = transactionDao.getsumtotal(date_time);
        return userData_Total_report;
    }
    public LiveData<GrandtotalBean> getgrandtotal(String date_time) {
        userData_grand_total = transactionDao.getgrandtotal(date_time);
        return userData_grand_total;
    }
    public LiveData<List<TotalreportBean>> getsumtotalNew() {
        userData_Total_report = transactionDao.getsumtotalNew();
        return userData_Total_report;
    }
    public LiveData<GrandtotalBean> getgrandtotalNew() {
        userData_grand_total = transactionDao.getgrandtotalNew();
        return userData_grand_total;
    }
    public LiveData<TicketBookingDetails> getTicketTypes(String Booking_id) {
        userData_Bean = transactionDao.getTransactions(Booking_id);
        return userData_Bean;
    }
    public LiveData<List<TicketBookingDetails>> getTicketTypes_withsync(int is_synced) {
        userData = transactionDao.getTransactions_synced(is_synced);
        return userData;
    }
    public List<TicketBookingDetails> getTicketTypes_withsyncNew(int is_synced) {
        userDataNew = transactionDao.getTransactions_syncedNew(is_synced);
        return userDataNew;
    }
    public LiveData<Integer> getunSyncedDataCount() {
        unSunceduserDataCount = transactionDao.getunSyncedDataCount();
        return unSunceduserDataCount;
    }
    public Integer getunSyncedDataCountForClearData() {

        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                unsyncedDataCount = transactionDao.getunSyncedDataCountForClearData();
                // Handle the result here or use a callback to return the result to the main thread
            }
        });

      //  unsyncedDataCount=transactionDao.getunSyncedDataCountForClearData();
        //new getUnsyncedDataCount(transactionDao);
        return unsyncedDataCount;
    }
    public LiveData<List<TicketBookingDetails>> getTicketTypes_withdates(String bookingdate) {
        Log.e("bookingdate",bookingdate);
        userData = transactionDao.getTransactionswithdates(bookingdate);
        return userData;
    }
    private static class InsertNoteAsyncTask extends AsyncTask<TicketBookingDetails, Void, Void> {
        private TransactionDao transactionDao;
        private InsertNoteAsyncTask(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }
        @Override
        protected Void doInBackground(TicketBookingDetails... notes) {
            transactionDao.insert(notes[0]);
            return null;
        }
    }
    private static class UpdateNoteAsyncTask extends AsyncTask<TicketBookingDetails, Void, Void> {
        private TransactionDao transactionDao;
        private UpdateNoteAsyncTask(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }
        @Override
        protected Void doInBackground(TicketBookingDetails... notes) {
            transactionDao.update(notes[0]);
            return null;
        }
    }
    private static class UpdateReprintNoteAsyncTask extends AsyncTask<Void, Void, Void> {
        private TransactionDao transactionDao;
        private int reprint_count;
        private String booking_no;
        private UpdateReprintNoteAsyncTask(TransactionDao transactionDao,String booking_no,int reprint_count ) {
            this.transactionDao = transactionDao;
            this.booking_no = booking_no;
            this.reprint_count = reprint_count;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            if (transactionDao != null) {
                transactionDao.updateReprint(booking_no, reprint_count);
            }
            return null;
        }
    }
    private static class DeleteNoteAsyncTask extends AsyncTask<TicketBookingDetails, Void, Void> {
        private TransactionDao transactionDao;
        private DeleteNoteAsyncTask(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }
        @Override
        protected Void doInBackground(TicketBookingDetails... notes) {
            transactionDao.delete(notes[0]);
            return null;
        }
    }
    private static class DeleteAllNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private TransactionDao transactionDao;
        private DeleteAllNotesAsyncTask(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            transactionDao.deleteAllTransactions();
            return null;
        }
    }
    private static class DeleteAllDatesNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private TransactionDao transactionDao;
        private String date;
        private DeleteAllDatesNotesAsyncTask(TransactionDao transactionDao,String date) {
            this.transactionDao = transactionDao;
            this.date = date;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            transactionDao.getTransactionswithdates_todelete(date);
            return null;
        }
    }


    private static  class  getUnsyncedDataCount extends AsyncTask<Void, Void, Integer> {
        private TransactionDao transactionDao;

        private getUnsyncedDataCount(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }

        @Override
        protected Integer doInBackground(Void... voids) {
            return transactionDao.getunSyncedDataCountForClearData();
        }
    }

    private static class DeleteAllSyncedNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private TransactionDao transactionDao;
        private DeleteAllSyncedNotesAsyncTask(TransactionDao transactionDao) {
            this.transactionDao = transactionDao;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            transactionDao.getTransactionswithatesisSynced_todelete();
            return null;
        }
    }

}