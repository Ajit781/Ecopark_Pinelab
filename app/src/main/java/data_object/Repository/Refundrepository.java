package data_object.Repository;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.List;

import data_object.bean.GrandRefundtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import db.Database.UserDataBase;
import db.dao.RefundDao;

public class Refundrepository {

    private RefundDao refundDao;
    private LiveData<List<TicketRefundDetails>> userData;
    private LiveData<GrandRefundtotalBean> userData_refund;
    private LiveData<TicketRefundDetails> userData_Bean;
    private LiveData<Integer> userData_BeanUnSyncedCount;
    public Refundrepository(Application application) {
        UserDataBase database = UserDataBase.getInstance(application);
        refundDao = database.refundDao();
        userData = refundDao.getAllTransactions();
    }
    public void insert(TicketRefundDetails transactionBean) {
        new InsertNoteAsyncTask(refundDao).execute(transactionBean);
    }
    public void update(TicketRefundDetails transactionBean) {
        new UpdateNoteAsyncTask(refundDao).execute(transactionBean);
    }
    public void delete(TicketRefundDetails transactionBean) {
        new DeleteNoteAsyncTask(refundDao).execute(transactionBean);
    }
    public void deleteAllNotes() {
        new DeleteAllNotesAsyncTask(refundDao).execute();
    }
    public void deleteAllNotesDates(String bookingdate) {
        new DeleteAllDatesNotesAsyncTask(refundDao,bookingdate).execute();
    }
    public LiveData<List<TicketRefundDetails>> getallTicketTypesData() {
        return userData;
    }
    public LiveData<GrandRefundtotalBean> getallTicketTypesDatarefund(String bookingdate) {
        userData_refund = refundDao.getrefundtotal(bookingdate);
        return userData_refund;
    }
    public LiveData<TicketRefundDetails> getTicketTypes(String Booking_id) {
        userData_Bean = refundDao.getTransactions(Booking_id);
        return userData_Bean;
    }
    public LiveData<Integer> getUnsyncedRefundCount() {
        userData_BeanUnSyncedCount = refundDao.getUnsyncedRefundCount();
        return userData_BeanUnSyncedCount;
    }
    public LiveData<List<TicketRefundDetails>> getTicketTypes_withdates(Date bookingdate) {
        userData = refundDao.getTransactionswithdates(bookingdate);
        return userData;
    }

    public LiveData<List<TicketRefundDetails>> getTicketTypes_withsync(int is_synced) {
        userData = refundDao.getTransactions_synced(is_synced);
        return userData;
    }
    private static class InsertNoteAsyncTask extends AsyncTask<TicketRefundDetails, Void, Void> {
        private RefundDao refundDao;
        private InsertNoteAsyncTask(RefundDao refundDao) {
            this.refundDao = refundDao;
        }
        @Override
        protected Void doInBackground(TicketRefundDetails... notes) {
            refundDao.insert(notes[0]);
            return null;
        }
    }
    public LiveData<GrandRefundtotalBean> getrefundtotalFromToDate(String fromDate, String toDate) {
        userData_refund = refundDao.getrefundtotalFromToDate(fromDate, toDate);
        return userData_refund;
    }
    private static class UpdateNoteAsyncTask extends AsyncTask<TicketRefundDetails, Void, Void> {
        private RefundDao refundDao;
        private UpdateNoteAsyncTask(RefundDao refundDao) {
            this.refundDao = refundDao;
        }
        @Override
        protected Void doInBackground(TicketRefundDetails... notes) {
            refundDao.update(notes[0]);
            return null;
        }
    }
    private static class DeleteNoteAsyncTask extends AsyncTask<TicketRefundDetails, Void, Void> {
        private RefundDao refundDao;
        private DeleteNoteAsyncTask(RefundDao refundDao) {
            this.refundDao = refundDao;
        }
        @Override
        protected Void doInBackground(TicketRefundDetails... notes) {
            refundDao.delete(notes[0]);
            return null;
        }
    }
    private static class DeleteAllNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private RefundDao refundDao;
        private DeleteAllNotesAsyncTask(RefundDao refundDao) {
            this.refundDao = refundDao;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            refundDao.deleteAllTransactions();
            return null;
        }
    }
    private static class DeleteAllDatesNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private RefundDao refundDao;
        private String date;
        private DeleteAllDatesNotesAsyncTask(RefundDao refundDao,String date) {
            this.refundDao = refundDao;
            this.date = date;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            refundDao.getTransactionswithdates_todelete(date);
            return null;
        }
    }
}