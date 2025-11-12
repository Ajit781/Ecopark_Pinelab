//package utilities.fcmpush;
//
//import android.content.Context;
//import android.content.SharedPreferences;
//
//import com.google.firebase.iid.FirebaseInstanceId;
//import com.google.firebase.iid.FirebaseInstanceIdService;
//
///**
// * Created by RMV-IT on 18-07-2016.
// */
//public class MyFirebaseInstanceIDService extends FirebaseInstanceIdService {
//
//    private static final String TAG = "MyFirebaseIIDService";
//    private SharedPreferences pref;
//
//    @Override
//    public void onTokenRefresh() {
//
//        //Getting registration token
//        String refreshedToken = FirebaseInstanceId.getInstance().getToken();
//
//
//        //Displaying token on logcat
//        System.out.println("sammy_token_id "+refreshedToken);
//        pref = getSharedPreferences("MyPREFERENCES", Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = pref.edit();
//        editor.putString("tokenid", refreshedToken);
//        editor.apply();
//
//        /*shraredpreferenceclass = new SharedPreferenceClass(MyFirebaseInstanceIDService.this);
//        shraredpreferenceclass.setValue_string(SharePreferenceSetValue.device_token_id,refreshedToken);
//        Log.d(TAG, "Refreshed token: " + refreshedToken);*/
//    }
//
//
//    private void sendRegistrationToServer(String token) {
//        //You can implement this method to store the token on your server
//        //Not required for current project
//    }
//}