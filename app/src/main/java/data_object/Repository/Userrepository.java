package data_object.Repository;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.List;

import data_object.bean.UserBean;
import db.Database.UserDataBase;
import db.dao.UserDao;

public class Userrepository {

    private UserDao userDao;
    private LiveData<List<UserBean>> userData;
    private LiveData<UserBean> userData_Bean;
    public Userrepository(Application application) {
        UserDataBase database = UserDataBase.getInstance(application);
        userDao = database.userDao();
        userData = userDao.getAllUser();
    }
    public void insert(UserBean userBean) {
        new InsertNoteAsyncTask(userDao).execute(userBean);
    }
    public void update(UserBean userBean) {
        new UpdateNoteAsyncTask(userDao).execute(userBean);
    }
    public void delete(UserBean userBean) {
        new DeleteNoteAsyncTask(userDao).execute(userBean);
    }
    public void deleteAllNotes() {
        new DeleteAllNotesAsyncTask(userDao).execute();
    }
    public LiveData<List<UserBean>> getallusData() {
        return userData;
    }
    public LiveData<UserBean> getUser(String Userid) {
        userData_Bean = userDao.getUser(Userid);
        return userData_Bean;
    }
    private static class InsertNoteAsyncTask extends AsyncTask<UserBean, Void, Void> {
        private UserDao noteDao;
        private InsertNoteAsyncTask(UserDao noteDao) {
            this.noteDao = noteDao;
        }
        @Override
        protected Void doInBackground(UserBean... notes) {
            noteDao.insert(notes[0]);
            return null;
        }
    }
    private static class UpdateNoteAsyncTask extends AsyncTask<UserBean, Void, Void> {
        private UserDao userDao;
        private UpdateNoteAsyncTask(UserDao userDao) {
            this.userDao = userDao;
        }
        @Override
        protected Void doInBackground(UserBean... notes) {
            userDao.update(notes[0]);
            return null;
        }
    }
    private static class DeleteNoteAsyncTask extends AsyncTask<UserBean, Void, Void> {
        private UserDao userDao;
        private DeleteNoteAsyncTask(UserDao userDao) {
            this.userDao = userDao;
        }
        @Override
        protected Void doInBackground(UserBean... notes) {
            userDao.delete(notes[0]);
            return null;
        }
    }
    private static class DeleteAllNotesAsyncTask extends AsyncTask<Void, Void, Void> {
        private UserDao userDao;
        private DeleteAllNotesAsyncTask(UserDao userDao) {
            this.userDao = userDao;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            userDao.deleteAllUser();
            return null;
        }
    }
}