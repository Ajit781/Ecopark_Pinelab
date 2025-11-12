package data_object.Viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import data_object.Repository.Userrepository;
import data_object.bean.UserBean;

public class UserViewModelBean extends AndroidViewModel {
    private Userrepository repository;
    private LiveData<List<UserBean>> allusers;
    private LiveData<UserBean> userData_Bean;



    public UserViewModelBean(@NonNull Application application) {
        super(application);
        repository = new Userrepository(application);
        allusers = repository.getallusData();
    }


    public void insert(UserBean note) {
        repository.insert(note);
    }
    public void update(UserBean userBean) {
        repository.update(userBean);
    }
    public void delete(UserBean userBean) {
        repository.delete(userBean);
    }
    public void deleteAllNotes() {
        repository.deleteAllNotes();
    }
    public LiveData<List<UserBean>> getAllNotes() {
        return allusers;
    }

    public LiveData<UserBean> getuser(String Userid) {
        userData_Bean = repository.getUser(Userid);
        return userData_Bean;
    }
}