package data_object.Repository;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.List;

import data_object.bean.TicketTypeBean;
import data_object.bean.UserBean;
import db.Database.UserDataBase;
import db.dao.TicketsTypeDao;
import db.dao.UserDao;

public class TicketTypesrepository {

    private TicketsTypeDao ticketsTypeDao;
    private LiveData<List<TicketTypeBean>> userData;
    private LiveData<TicketTypeBean> userData_Bean;
    public TicketTypesrepository(Application application) {
        UserDataBase database = UserDataBase.getInstance(application);
        ticketsTypeDao = database.ticketsTypeDao();
        userData = ticketsTypeDao.getAllTickettypes();
    }
    public void insert(TicketTypeBean ticketTypeBean) {
        new InsertNoteAsyncTask(ticketsTypeDao).execute(ticketTypeBean);
    }
    public void update(TicketTypeBean ticketTypeBean) {
        new UpdateNoteAsyncTask(ticketsTypeDao).execute(ticketTypeBean);
    }
    public void delete(TicketTypeBean ticketTypeBean) {
        new DeleteNoteAsyncTask(ticketsTypeDao).execute(ticketTypeBean);
    }
    public void deleteAllNotes() {
        new DeleteAllNotesAsyncTask(ticketsTypeDao).execute();
    }
    public LiveData<List<TicketTypeBean>> getallTicketTypesData() {
        return userData;
    }
    public LiveData<TicketTypeBean> getTicketTypes(int ticket_id) {
        userData_Bean = ticketsTypeDao.getTickettypes(ticket_id);
        return userData_Bean;
    }
    private static class InsertNoteAsyncTask extends AsyncTask<TicketTypeBean, Void, Void> {
        private TicketsTypeDao ticketsTypeDao;
        private InsertNoteAsyncTask(TicketsTypeDao ticketsTypeDao) {
            this.ticketsTypeDao = ticketsTypeDao;
        }
        @Override
        protected Void doInBackground(TicketTypeBean... notes) {
            ticketsTypeDao.insert(notes[0]);
            return null;
        }
    }
    private static class UpdateNoteAsyncTask extends AsyncTask<TicketTypeBean, Void, Void> {
        private TicketsTypeDao ticketsTypeDao;
        private UpdateNoteAsyncTask(TicketsTypeDao ticketsTypeDao) {
            this.ticketsTypeDao = ticketsTypeDao;
        }
        @Override
        protected Void doInBackground(TicketTypeBean... notes) {
            ticketsTypeDao.update(notes[0]);
            return null;
        }
    }
    private static class DeleteNoteAsyncTask extends AsyncTask<TicketTypeBean, Void, Void> {
        private TicketsTypeDao ticketsTypeDao;
        private DeleteNoteAsyncTask(TicketsTypeDao ticketsTypeDao) {
            this.ticketsTypeDao = ticketsTypeDao;
        }
        @Override
        protected Void doInBackground(TicketTypeBean... notes) {
            ticketsTypeDao.delete(notes[0]);
            return null;
        }
    }
    private static class DeleteAllNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private TicketsTypeDao ticketsTypeDao;
        private DeleteAllNotesAsyncTask(TicketsTypeDao ticketsTypeDao) {
            this.ticketsTypeDao = ticketsTypeDao;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            ticketsTypeDao.deleteAllTickettypes();
            return null;
        }
    }
}