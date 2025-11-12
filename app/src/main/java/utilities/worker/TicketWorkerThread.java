package utilities.worker;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import utilities.others.ConnectionStatus;
import utilities.service.Delegate;

public class TicketWorkerThread extends Worker {

    Context context;
    public TicketWorkerThread(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        this.context = getApplicationContext();
    }

    @NonNull
    @Override
    public Result doWork() {

        Log.d("periodicWorkRequest","Uploading refund in background");
        if(ConnectionStatus.checkConnectionStatus(context)){
            Delegate.ticketFragment.getAllActivityDetails();
        }
        return Result.retry();
    }




}
