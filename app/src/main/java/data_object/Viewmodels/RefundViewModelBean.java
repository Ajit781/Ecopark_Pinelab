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

import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import data_object.EcoParkModel;
import data_object.Repository.Refundrepository;
import data_object.bean.GrandRefundtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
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
import utilities.worker.RefundWorkerThread;

public class RefundViewModelBean extends AndroidViewModel {
    private Refundrepository repository;
    private LiveData<List<TicketRefundDetails>> allusers;
    private LiveData<GrandRefundtotalBean> allusers_refund;
    private LiveData<TicketRefundDetails> userData_Bean;
    private LiveData<Integer> userData_BeanUnSyncedCount;

    EcoParkModel datamodel = EcoParkModel.getInstance();
    private CompositeDisposable disposablesnew = new CompositeDisposable();
    private static final String TAG = "backgroundworkerthread";
    TicketBookingDetailsViewModelBean ticketBookingDetailsViewModelBean;
    Context context;



    public RefundViewModelBean(@NonNull Application application) {
        super(application);
        repository = new Refundrepository(application);
        allusers = repository.getallTicketTypesData();
        this.context = application.getApplicationContext();
    }


    public void insert(TicketRefundDetails note) {
        repository.insert(note);
    }
    public void update(TicketRefundDetails userBean) {
        repository.update(userBean);
    }
    public void delete(TicketRefundDetails userBean) {
        repository.delete(userBean);
    }
    public void deleteAllNotes() {
        repository.deleteAllNotes();
    }
    public void deleteAllNotesDates(String booking_date) {
        repository.deleteAllNotesDates(booking_date);
    }
    public LiveData<List<TicketRefundDetails>> getAllNotes() {
        return allusers;
    }
    public LiveData<GrandRefundtotalBean> getAllNotesrefund(String booking_date) {
        allusers_refund = repository.getallTicketTypesDatarefund(booking_date);
        return allusers_refund;
    }
    public LiveData<GrandRefundtotalBean> getrefundtotalFromToDate(String fromDate, String toDate) {
        allusers_refund = repository.getrefundtotalFromToDate(fromDate, toDate);
        return allusers_refund;
    }

    public LiveData<TicketRefundDetails> getTicketTypes(String Userid) {
        userData_Bean = repository.getTicketTypes(Userid);
        return userData_Bean;
    }
    public LiveData<Integer> getUnsyncedRefundCount() {
        userData_BeanUnSyncedCount = repository.getUnsyncedRefundCount();
        return userData_BeanUnSyncedCount;
    }

    public LiveData<List<TicketRefundDetails>> getTicketTypes_withdate(int is_synced) {
        return allusers = repository.getTicketTypes_withsync(is_synced);
    }

    public LiveData<List<TicketRefundDetails>> getTicketTypeswithdates(Date bookingdates) {
        return allusers = repository.getTicketTypes_withdates(bookingdates);
    }

    public void loadDataFromWorker(LifecycleOwner lifecycleOwner) {
        PeriodicWorkRequest periodicWorkRequest1 = new PeriodicWorkRequest.Builder(RefundWorkerThread.class,15,TimeUnit.MINUTES,5, TimeUnit.MINUTES)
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

                            getTicketTypes_withdate(1).observe(lifecycleOwner, new Observer<List<TicketRefundDetails>>() {
                                @Override
                                public void onChanged(List<TicketRefundDetails> ticketBookingDetails) {
                                    if(ticketBookingDetails.size()>0){
                                        //schedule ticket booking dialog after perticluar time
                                        disposablesnew.clear();
                                        datamodel.ticketRefundDetailsArrayList.removeAll(datamodel.ticketRefundDetailsArrayList);
                                        datamodel.ticketRefundDetailsArrayList.addAll(ticketBookingDetails);
                                        if(datamodel.ticketRefundDetailsArrayList.size()>0){
                                            Log.e("TicketBookingDetails", String.valueOf(datamodel.ticketRefundDetailsArrayList.size()));
                                            Observable<TicketRefundDetails> taskObservable = Observable // create a new Observable object
                                                    .fromIterable(datamodel.ticketRefundDetailsArrayList) // apply 'fromIterable' operator
                                                    .subscribeOn(Schedulers.io()) // designate worker thread (background)
                                                    .concatMap(new Function<TicketRefundDetails, ObservableSource<TicketRefundDetails>>() {
                                                        @Override
                                                        public ObservableSource<TicketRefundDetails> apply(TicketRefundDetails googleAddressBean) throws Exception {
                                                            Log.e("values_tosync",String.valueOf(googleAddressBean.getIs_synced_refund())+"-------"+googleAddressBean.getBooking_no()+"---"+
                                                                    googleAddressBean.getRefund_amt()+"--------"+googleAddressBean.getRefund_time());
                                                            return saveRefundDetails(googleAddressBean);
                                                        }
                                                    })
                                                    .observeOn(AndroidSchedulers.mainThread());

                                            taskObservable.subscribe(new io.reactivex.Observer<TicketRefundDetails>() {
                                                @Override
                                                public void onSubscribe(Disposable d) {
                                                    disposablesnew.add(d);
                                                }

                                                @Override
                                                public void onNext(TicketRefundDetails googleAddressBean) {
                                                    if(googleAddressBean.getIs_synced_refund()!=0){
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

    public Observable<TicketRefundDetails> saveRefundDetails(TicketRefundDetails post) {
        Gson gson = new Gson();
        Log.e("value---->",gson.toJson(post).toString());
        if(ConnectionStatus.checkConnectionStatus(context)){
            return ServiceGenerator.getRequestApi()
                    .saveRefundDetails(post)
                    .map(new Function<Root, TicketRefundDetails>() {
                        @Override
                        public TicketRefundDetails apply(Root root) throws Exception {

                            int delay = ((new Random()).nextInt(5) + 1) * 1000; // sleep thread for x ms
                            Thread.sleep(delay);
                            Log.d(TAG, "apply: sleeping thread " + Thread.currentThread().getName() + " for " + String.valueOf(delay) + "ms");
                            if(root.getStatus().equals(Constants.SUCCESS)){
                                post.setIs_synced_refund(1);
                            }else {
                                post.setIs_synced_refund(0);
                            }
                            return post;
                        }
                    })
                    .subscribeOn(Schedulers.io());
        }
        else {
            return Observable.just(post);
        }

    }
}