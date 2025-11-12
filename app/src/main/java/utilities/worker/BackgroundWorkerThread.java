package utilities.worker;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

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

public class BackgroundWorkerThread extends Worker {

    public BackgroundWorkerThread(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {

        Log.d("periodicWorkRequest","Uploading photos in background");

        return Result.retry();
    }




}
