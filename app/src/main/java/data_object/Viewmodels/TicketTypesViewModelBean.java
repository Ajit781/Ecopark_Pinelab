package data_object.Viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.List;
import java.util.concurrent.TimeUnit;

import data_object.Repository.TicketTypesrepository;
import data_object.Repository.Userrepository;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketTypeBean;
import data_object.bean.UserBean;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import utilities.service.Delegate;
import utilities.worker.BackgroundWorkerThread;
import utilities.worker.TicketWorkerThread;

public class TicketTypesViewModelBean extends AndroidViewModel {
    private TicketTypesrepository repository;
    private LiveData<List<TicketTypeBean>> allusers;
    private LiveData<TicketTypeBean> userData_Bean;



    public TicketTypesViewModelBean(@NonNull Application application) {
        super(application);
        repository = new TicketTypesrepository(application);
        allusers = repository.getallTicketTypesData();
    }


    public void insert(TicketTypeBean note) {
        repository.insert(note);
    }
    public void update(TicketTypeBean userBean) {
        repository.update(userBean);
    }
    public void delete(TicketTypeBean userBean) {
        repository.delete(userBean);
    }
    public void deleteAllNotes() {
        repository.deleteAllNotes();
    }
    public LiveData<List<TicketTypeBean>> getAllNotes() {
        return allusers;
    }

    public LiveData<TicketTypeBean> getTicketTypes(int Userid) {
        userData_Bean = repository.getTicketTypes(Userid);
        return userData_Bean;
    }
    public void loadDataFromWorker(LifecycleOwner lifecycleOwner) {
        PeriodicWorkRequest periodicWorkRequest1 = new PeriodicWorkRequest.Builder(TicketWorkerThread.class,15, TimeUnit.MINUTES,5, TimeUnit.MINUTES)
//                .setInitialDelay(6000,TimeUnit.MILLISECONDS)
                .build();

        WorkManager workManager =  WorkManager.getInstance();

        workManager.enqueue(periodicWorkRequest1);

//        workManager.getWorkInfoByIdLiveData(periodicWorkRequest1.getId())
//                .observe(lifecycleOwner, new Observer<WorkInfo>() {
//                    @Override
//                    public void onChanged(@Nullable WorkInfo workInfo) {
//                        if (workInfo != null) {
//                            Log.d("periodicWorkRequest", "Status changed to : " + workInfo.getState());
//
//
//
//                        }
//                    }
//                });


    }

}