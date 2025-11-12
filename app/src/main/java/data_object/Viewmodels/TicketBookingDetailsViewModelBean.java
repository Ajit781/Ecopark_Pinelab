package data_object.Viewmodels;

import android.app.Application;
import android.content.Context;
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

import com.google.gson.Gson;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import data_object.EcoParkModel;
import data_object.Repository.Transactionsrepository;
import data_object.bean.GrandtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TotalreportBean;
import data_object.serviceresp.Root;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import utilities.constants.Constants;
import utilities.others.ConnectionStatus;
import utilities.retrofit.ServiceGenerator;
import utilities.worker.BackgroundWorkerThread;

public class TicketBookingDetailsViewModelBean extends AndroidViewModel {
    private Transactionsrepository repository;
    private LiveData<List<TicketBookingDetails>> allusers;
    private List<TicketBookingDetails> allusersNew;
    private LiveData<Integer> allusersUnsynced;
    private int unsyncedDataCount;
    private LiveData<List<TotalreportBean>> allusers_totalreport;
    private LiveData<GrandtotalBean> allusers_grandtotal;
    private LiveData<List<TicketBookingDetails>> allusers_dates;
    private LiveData<List<TicketBookingDetails>> allusers_sync;
    private LiveData<TicketBookingDetails> userData_Bean;

    EcoParkModel datamodel = EcoParkModel.getInstance();
    private CompositeDisposable disposablesnew = new CompositeDisposable();
    private static final String TAG = "backgroundworkerthread";
    TicketBookingDetailsViewModelBean ticketBookingDetailsViewModelBean;
    Context context;



    public TicketBookingDetailsViewModelBean(@NonNull Application application) {
        super(application);
        repository = new Transactionsrepository(application);
        allusers = repository.getallTicketTypesData();
        this.context = application.getApplicationContext();

    }


    public void insert(TicketBookingDetails note) {
        repository.insert(note);
    }
    public void update(TicketBookingDetails userBean) {
        repository.update(userBean);
    }
    public void updateReprint(String booking_no,int reprint_count) {
        repository.updateReprint(booking_no,reprint_count);
    }
    public void delete(TicketBookingDetails userBean) {
        repository.delete(userBean);
    }
    public void deleteAllNotes() {
        repository.deleteAllNotes();
    }
//    public void deleteAllNotesDates(String date_time) {
//        repository.deleteAllNotesDates(date_time);
//    }
    public void deleteAllNotesDates() {
        repository.deleteAllNotesDates();
    }
    public LiveData<List<TicketBookingDetails>> getAllNotes() {
        return allusers;
    }
    public LiveData<List<TotalreportBean>> getsumtotalFromToDate(String fromDate, String toDate) {
        allusers_totalreport = repository.getsumtotalFromToDate(fromDate,toDate);
        return allusers_totalreport;
    }
    public LiveData<GrandtotalBean> getgrandtotalFromToDate(String fromDate, String toDate) {
        allusers_grandtotal = repository.getgrandtotalFromToDate(fromDate,toDate);
        return allusers_grandtotal;
    }
    public LiveData<List<TotalreportBean>> getsumtotal(String date_time) {
        allusers_totalreport = repository.getsumtotal(date_time);
        return allusers_totalreport;
    }
    public LiveData<GrandtotalBean> getgrandtotal(String date_time) {
        allusers_grandtotal = repository.getgrandtotal(date_time);
        return allusers_grandtotal;
    }
    public LiveData<List<TotalreportBean>> getsumtotalNew() {
        allusers_totalreport = repository.getsumtotalNew();
        return allusers_totalreport;
    }
    public LiveData<GrandtotalBean> getgrandtotalNew() {
        allusers_grandtotal = repository.getgrandtotalNew();
        return allusers_grandtotal;
    }

    public LiveData<Integer> getunSyncedDataCount() {
        allusersUnsynced = repository.getunSyncedDataCount();
        return allusersUnsynced;
    }
    public Integer getunSyncedDataCountForClearData() {
        unsyncedDataCount = repository.getunSyncedDataCountForClearData();
        return unsyncedDataCount;
    }

    public LiveData<TicketBookingDetails> getTicketTypes(String Userid) {
        userData_Bean = repository.getTicketTypes(Userid);
        return userData_Bean;
    }

    public LiveData<List<TicketBookingDetails>> getTicketTypes_withdate(int is_synced) {
        return allusers = repository.getTicketTypes_withsync(is_synced);
    }

    public List<TicketBookingDetails> getTicketTypes_withdateNew(int is_synced) {
        return allusersNew = repository.getTicketTypes_withsyncNew(is_synced);
    }

    public LiveData<List<TicketBookingDetails>> getTicketTypeswithdates(String bookingdates) {
        Log.e("bookingdate",bookingdates);
        return allusers = repository.getTicketTypes_withdates(bookingdates);
    }

    public void loadDataFromWorker(LifecycleOwner lifecycleOwner) {
        PeriodicWorkRequest periodicWorkRequest1 = new PeriodicWorkRequest.Builder(BackgroundWorkerThread.class,15,TimeUnit.MINUTES,5, TimeUnit.MINUTES)
//                .setInitialDelay(6000,TimeUnit.MILLISECONDS)
                .build();

        WorkManager workManager =  WorkManager.getInstance();

        workManager.enqueue(periodicWorkRequest1);

        workManager.getWorkInfoByIdLiveData(periodicWorkRequest1.getId())
                .observe(lifecycleOwner, new Observer<WorkInfo>() {
                    @Override
                    public void onChanged(@Nullable WorkInfo workInfo) {
                        if (workInfo != null) {
                            Log.d("periodicWorkRequest", "Status changed to : " + workInfo.getState());

                            getTicketTypes_withdate(1).observe(lifecycleOwner, new Observer<List<TicketBookingDetails>>() {
                                @Override
                                public void onChanged(List<TicketBookingDetails> ticketBookingDetails) {
                                    if(ticketBookingDetails.size()>0){
                                        //schedule ticket booking dialog after perticluar time
                                        disposablesnew.clear();
                                        datamodel.ticketBookingDetailsArrayList.removeAll(datamodel.ticketBookingDetailsArrayList);
                                        datamodel.ticketBookingDetailsArrayList.addAll(ticketBookingDetails);
                                        if(datamodel.ticketBookingDetailsArrayList.size()>0){
                                            Log.e("TicketBookingDetails", String.valueOf(datamodel.ticketBookingDetailsArrayList.size()));
                                            Observable<TicketBookingDetails> taskObservable = Observable // create a new Observable object
                                                    .fromIterable(datamodel.ticketBookingDetailsArrayList) // apply 'fromIterable' operator
                                                    .subscribeOn(Schedulers.io()) // designate worker thread (background)
                                                    .concatMap(new Function<TicketBookingDetails, ObservableSource<TicketBookingDetails>>() {
                                                        @Override
                                                        public ObservableSource<TicketBookingDetails> apply(TicketBookingDetails googleAddressBean) throws Exception {
                                                            Gson gson = new Gson();
                                                            Log.e("values_json",gson.toJson(googleAddressBean).toString());
                                                            Log.e("values_tosync",String.valueOf(googleAddressBean.getIs_synced())+"-------"+googleAddressBean.getBooking_no()+"---"+
                                                                    googleAddressBean.getActivity_name()+"--------"+googleAddressBean.getTotal_amt()+"-----"+googleAddressBean.getIs_synced());
                                                            return saveBookingDetails(googleAddressBean);
                                                        }
                                                    })
                                                    .observeOn(AndroidSchedulers.mainThread());

                                            taskObservable.subscribe(new io.reactivex.Observer<TicketBookingDetails>() {
                                                @Override
                                                public void onSubscribe(Disposable d) {
                                                    disposablesnew.add(d);
                                                }

                                                @Override
                                                public void onNext(TicketBookingDetails googleAddressBean) {

                                                    if(googleAddressBean.getIs_synced()!=0){
                                                        update(googleAddressBean);//update bean class as per search result
                                                    }
                                                }

                                                @Override
                                                public void onError(Throwable e) {
                                                    Log.e(TAG, "onError: ", e);
                                                }

                                                @Override
                                                public void onComplete() {

                                                }
                                            });
                                        }
                                    }
                                }
                            });
                        }
                    }
                });


    }





    public Observable<TicketBookingDetails> saveBookingDetails(TicketBookingDetails post) {
        Gson gson = new Gson();
        Log.e("valuesyncing---->",gson.toJson(post).toString());
        if(ConnectionStatus.checkConnectionStatus(context)){
            return ServiceGenerator.getRequestApi()
                    .saveBookingDetails(post)
                    .map(new Function<Root, TicketBookingDetails>() {
                        @Override
                        public TicketBookingDetails apply(Root root) throws Exception {

                            int delay = ((new Random()).nextInt(5) + 1) * 1000; // sleep thread for x ms
                            Thread.sleep(delay);
                            Log.d(TAG, "apply: sleeping thread " + Thread.currentThread().getName() + " for " + String.valueOf(delay) + "ms");

                            Log.e("value_return",gson.toJson(root).toString());
                            if(root.getStatus().equals(Constants.SUCCESS)){
                                post.setIs_synced(1);
                            }else {
                                post.setIs_synced(0);
                            }
                            return post;
                        }
                    })
                    .subscribeOn(Schedulers.io());
        }else {
            return Observable.just(post);
        }

    }
}