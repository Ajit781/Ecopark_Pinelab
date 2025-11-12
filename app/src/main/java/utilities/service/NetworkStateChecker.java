package utilities.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.util.Log;


import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import data_object.EcoParkModel;
import data_object.Viewmodels.RefundViewModelBean;
import data_object.Viewmodels.TicketBookingDetailsViewModelBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.serviceresp.Root;
import db.DatabaseHandler;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import shared_pref.SharedStorage;
import utilities.async_tasks.AsyncResponse;
import utilities.async_tasks.RemoteAsync;
import utilities.constants.Constants;
import utilities.constants.Urls;
import utilities.others.ConnectionStatus;
import utilities.retrofit.ServiceGenerator;

/**
 * Created by server1 on 10/8/2018.
 */

public class NetworkStateChecker extends BroadcastReceiver {

    //context and database helper object
    private Context context;
    RemoteAsync remoteAsync;
    EcoParkModel datamodel = EcoParkModel.getInstance();
    ScheduledExecutorService scheduler;
    private boolean isactive = true;
    private boolean isactivecheckout = true;
    private boolean isactivecheckin = true;
    private CompositeDisposable disposablesnew = new CompositeDisposable();
    private CompositeDisposable disposablesnewrefund = new CompositeDisposable();
    private static final String TAG = "NetWorkstateChecker";
    TicketBookingDetailsViewModelBean ticketBookingDetailsViewModelBean;

    RefundViewModelBean refundViewModelBean;


    @Override
    public void onReceive(final Context context, Intent intent) {

        this.context = context;

        /****************** Ticket Booking Details Viewmodel ***************************/
        ticketBookingDetailsViewModelBean = ViewModelProviders.of(Delegate.dashboardActivity).get(TicketBookingDetailsViewModelBean.class);
        refundViewModelBean = ViewModelProviders.of(Delegate.dashboardActivity).get(RefundViewModelBean.class);
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

        //if there is a network
        if (activeNetwork != null) {
            //if connected to wifi or mobile data plan
            if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI || activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {

                //getting all the unsynced names
//                db1 = new DatabaseHandler(context);

                scheduler = Executors.newSingleThreadScheduledExecutor();
                scheduler.scheduleAtFixedRate
                        (new Runnable() {
                            public void run() {
                                //at the time of VEHICLECHECKIN service call
                                //get list of offline checkin list
                                saveBookingDetails();
                                saveRefundViewmodelDetails();
//                                saveTicketdetails();
//                                saveRefundDetailsforworkerthread();

                            }
                        }, 0, 15, TimeUnit.SECONDS);
            }
        }
    }

    private void saveRefundViewmodelDetails() {
        refundViewModelBean. getTicketTypes_withdate(1).observe(Delegate.dashboardActivity, new Observer<List<TicketRefundDetails>>() {
            @Override
            public void onChanged(List<TicketRefundDetails> ticketBookingDetails) {
                if(ticketBookingDetails.size()>0){
                    //schedule ticket booking dialog after perticluar time
                    disposablesnewrefund.clear();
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
                                disposablesnewrefund.add(d);
                            }

                            @Override
                            public void onNext(TicketRefundDetails googleAddressBean) {
                                if(googleAddressBean.getIs_synced_refund()!=0){
                                    updaterefund(googleAddressBean);//update bean class as per search result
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

    private void updaterefund(TicketRefundDetails googleAddressBean) {
        refundViewModelBean.update(googleAddressBean);
    }

    private void saveTicketdetails() {
        ticketBookingDetailsViewModelBean.loadDataFromWorker(Delegate.dashboardActivity);
    }

    private void saveRefundDetailsforworkerthread() {
        refundViewModelBean.loadDataFromWorker(Delegate.dashboardActivity);
    }

    private void saveBookingDetails() {
        /************ Applied RX Java in android realtime data update   ********************/

        ticketBookingDetailsViewModelBean.getTicketTypes_withdate(1).observe(Delegate.dashboardActivity, new Observer<List<TicketBookingDetails>>() {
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

    private void update(TicketBookingDetails googleAddressBean) {
        ticketBookingDetailsViewModelBean.update(googleAddressBean);
    }


    public Observable<TicketBookingDetails> saveBookingDetails(TicketBookingDetails post) {
        Gson gson = new Gson();
        Log.e("valuesyncing---->",gson.toJson(post).toString());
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

    }

    public Observable<TicketRefundDetails> saveRefundDetails(TicketRefundDetails post) {
        Gson gson = new Gson();
        Log.e("value---->",gson.toJson(post).toString());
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


}