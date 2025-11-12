package utilities.fcmpush;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.vyoma.innovus.ecopark.DashboardActivity;
import com.vyoma.innovus.ecopark.R;

import java.util.Map;


/**
 * Created by RMV-IT on 18-07-2016.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";
    String value;

    private Context context;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        //Displaying data in log
        //It is optional
        Log.d(TAG, "From: " + remoteMessage.getFrom());
       /* if(remoteMessage.getNotification().getBody()!=null && !remoteMessage.getNotification().getBody().isEmpty())
        Log.d(TAG, "NotificationActivity Message Body: " + remoteMessage.getNotification().getBody());*/

        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message_data_payload: " + remoteMessage.getData());
            for (Map.Entry<String, String> entry : remoteMessage.getData().entrySet()) {
                String key = entry.getKey();
                value = entry.getValue();
                Log.d(TAG, "key: " + key + "\n value: " + value);

                try {
                   // JSONObject obj = new JSONObject(value);
                   // String type = obj.getString("type");

                   // if(type.equals("test_push") && obj.getString("test_push")!=null){

                           // String msg = obj.getString("MsgNotification");
                            sendNotification(value);
                        Intent RTReturn = new Intent("UPDATE_NOTIFY");
                    Log.e("value_json",value);
                        LocalBroadcastManager.getInstance(MyFirebaseMessagingService.this).sendBroadcast(RTReturn);

                   // }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void sendNotification(String messageBody) {

        Intent intent = new Intent(this, DashboardActivity.class);


        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
        Uri defaultSoundUri= RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this)
               // .setSmallIcon(R.mipmap.ic_launcher)//R.drawable.ic_stat_tion_logo
                .setSmallIcon(R.mipmap.ic_launcher)//R.drawable.ic_stat_tion_logo
                .setContentTitle("sParkingAgent")
                .setContentText(messageBody)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(0, notificationBuilder.build());
    }
}
