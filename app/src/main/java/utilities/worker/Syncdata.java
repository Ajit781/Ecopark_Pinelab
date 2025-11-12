package utilities.worker;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

import java.util.List;
import java.util.Random;

import data_object.EcoParkModel;
import data_object.Viewmodels.TicketBookingDetailsViewModelBean;
import data_object.bean.TicketBookingDetails;
import data_object.serviceresp.Root;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import shared_pref.SharedStorage;
import utilities.constants.Constants;
import utilities.retrofit.ServiceGenerator;
import utilities.service.Delegate;

public class Syncdata {
    private static final String TAG = "backgroundworkerthread";




    public Observable<TicketBookingDetails> saveBookingDetails(final TicketBookingDetails post) {
        return ServiceGenerator.getRequestApi()
                .saveBookingDetails(post)
                .map(new Function<Root, TicketBookingDetails>() {
                    @Override
                    public TicketBookingDetails apply(Root root) throws Exception {

                        int delay = ((new Random()).nextInt(5) + 1) * 1000; // sleep thread for x ms
                        Thread.sleep(delay);
                        Log.d(TAG, "apply: sleeping thread " + Thread.currentThread().getName() + " for " + String.valueOf(delay) + "ms");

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
}
