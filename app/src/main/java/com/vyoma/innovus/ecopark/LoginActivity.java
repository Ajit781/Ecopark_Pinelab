package com.vyoma.innovus.ecopark;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.ViewModelProviders;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import data_object.EcoParkModel;
import data_object.Viewmodels.TicketBookingDetailsViewModelBean;
import data_object.Viewmodels.UserViewModelBean;
import data_object.bean.LoginServiceBean;
import data_object.bean.UserBean;
import dmax.dialog.SpotsDialog;
import shared_pref.SharedStorage;
import utilities.ImageFile.MarshMallowPermission;
import utilities.ShowAlertDialog;
import utilities.async_tasks.AsyncResponse;
import utilities.async_tasks.RemoteAsync;
import utilities.constants.Constants;
import utilities.constants.SessionManager;
import utilities.constants.Urls;

public class LoginActivity extends AppCompatActivity implements AsyncResponse, View.OnClickListener {

    private EditText m_EditTextUserName,EditText_posValue;
    private EditText m_EditTextPassword;
    private FrameLayout frameLayout3;
    private TextView terms_condition_txt;
    SharedPreferences m_preferences;
    private Button loginn_btn;
    private SessionManager session;
    RemoteAsync remoteAsync;
    private SpotsDialog progressDialog;
    boolean presstwice = false;
    private ConstraintLayout login_contennt;
    private SharedPreferences pref;
    private static String device_id;
    boolean checkperm = true;
    EcoParkModel dataModel = EcoParkModel.getInstance();
    UserViewModelBean userViewModelBean;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        session = new SessionManager(getApplicationContext());
        pref = getSharedPreferences("MyPREFERENCES", Context.MODE_PRIVATE);
        Log.e("mono_share_home", "????" + pref.getString("tokenid", ""));
        initviews();
    }
    private void initviews() {

        m_EditTextUserName = (EditText) findViewById(R.id.EditText_UserName);
        m_EditTextPassword = (EditText) findViewById(R.id.EditText_Password);
        EditText_posValue = (EditText) findViewById(R.id.EditText_posValue);
        frameLayout3 = (FrameLayout) findViewById(R.id.frameLayout3);
        loginn_btn = (Button) findViewById(R.id.loginn_btn);
        login_contennt = (ConstraintLayout) findViewById(R.id.login_content);
        session = new SessionManager(getApplicationContext());
        loginn_btn.setOnClickListener(this);
        m_preferences = PreferenceManager.getDefaultSharedPreferences(this);
        if(SharedStorage.getValue(getApplicationContext(),"pos_code").equals("")){
            frameLayout3.setVisibility(View.VISIBLE);
            EditText_posValue.setVisibility(View.VISIBLE);
        }
        else {
            frameLayout3.setVisibility(View.GONE);
            EditText_posValue.setVisibility(View.GONE);

        }
        EditText_posValue.setText(SharedStorage.getValue(getApplicationContext(),"pos_code"));

        userViewModelBean = ViewModelProviders.of(this).get(UserViewModelBean.class);

    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.loginn_btn) {
            Date date = new Date();
            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy");
            String login_date = dates.format(date);
            SharedStorage.setValue(getApplicationContext(),"login_date", login_date);
            Log.e("login_date",login_date);
//            session.setLogin(true);
//            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
//            overridePendingTransition(R.anim.trans_left_in, R.anim.trans_left_out);
//            finish();

            if (validate()) {
                try {

                    device_id = Settings.Secure.getString(getContentResolver(),
                            Settings.Secure.ANDROID_ID);
                    Log.e("deviceId==>>", device_id);

                    if (device_id == null) {
                        device_id = "1111111";

                    } else {
                        Log.e("deviceId==>>", device_id);

                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                LoginServiceBean loginServiceBean = new LoginServiceBean(m_EditTextUserName.getText().toString().trim(),
                        m_EditTextPassword.getText().toString().trim(),EditText_posValue.getText().toString().trim());
                getLoginAccess(loginServiceBean);
            }
        }

    }
    private String[] getDateTime() {
        final Calendar c = Calendar.getInstance();
        String dateTime [] = new String[3];
        dateTime[0] = c.get(Calendar.YEAR) +"-"+ String.valueOf(c.get(Calendar.MONTH)+1) +"-"+ c.get(Calendar.DAY_OF_MONTH);
        //dateTime[1] = c.get(Calendar.HOUR_OF_DAY) +":"+ c.get(Calendar.MINUTE);
        String curTimeSec = String.format("%02d:%02d:%02d",c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), c.get(Calendar.SECOND));
        String curTime = String.format("%02d:%02d",c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        dateTime[1] = curTime;
        dateTime[2] = curTimeSec;
        return dateTime;
    }

    private boolean validate(){
        boolean result = true;

        if (m_EditTextUserName.getText().toString().equals("")){
            requestFocus(m_EditTextUserName);
            ShowAlertDialog.showAlertDialogFailure(LoginActivity.this,getResources().getString(R.string.username_vld));
            result = false;
            return result;
        }
        if (m_EditTextPassword.getText().toString().equals("")){
            requestFocus(m_EditTextPassword);
            ShowAlertDialog.showAlertDialogFailure(LoginActivity.this,getResources().getString(R.string.pass_vld));
            result = false;
            return result;
        }
        return result;
    }
    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }
    private void getLoginAccess(LoginServiceBean loginServiceBean) {
        start_progress_dialog();
        String login_url = Urls.agent_login;
        remoteAsync = new RemoteAsync(login_url);
        remoteAsync.type = RemoteAsync.AGENT_LOGIN;
        remoteAsync.delegate = this;

        Gson gson = new Gson();
        String urlParams =  "";
        try {

            urlParams =gson.toJson(loginServiceBean);
        } catch (Exception e) {
            Log.e("ParamsException-->", e.getMessage());
        }

        Log.e("urlParams",urlParams);
        remoteAsync.execute(urlParams);

    }
    void start_progress_dialog() {
        try {

            progressDialog = new SpotsDialog(LoginActivity.this, R.style.CustomWaitDialog);
            progressDialog.setCancelable(false);
            progressDialog.show();
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    void stop_progress_dialog() {
        if(progressDialog!=null){
            try{
                progressDialog.dismiss();
                progressDialog=null;
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
    // Request service for GenerateAuthToken checking
    private void GenerateAuthToken() {
        Urls Urls = new Urls();
        String login_url = Urls.GenerateAuthToken;

        remoteAsync = new RemoteAsync(login_url);
        remoteAsync.type = RemoteAsync.GENERATEAUTHTOKEN;
        remoteAsync.delegate = this;

        String urlParams = "";
        try {
            urlParams = "userid=" + URLEncoder.encode("AndroidApp", "UTF-8") +
                    "&password=" + URLEncoder.encode("vyoma@123", "UTF-8");
        }catch(Exception e){
        }

        remoteAsync.execute(urlParams);
        Log.e("params>>",urlParams);
    }
    @Override
    public void processFinish(String type, String output) {
        if (type.equals(RemoteAsync.AGENT_LOGIN)) {
            stop_progress_dialog();
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {
                    JSONObject jsonObject = obj.getJSONObject("data");
                    Gson gson = new Gson();
                    SharedStorage.setValue(getApplicationContext(),"pos_code", jsonObject.getString("pos_code"));
                    SharedStorage.setValue(getApplicationContext(),"pos_id", jsonObject.getString("pos_id"));
                    SharedStorage.setValue(getApplicationContext(),"agent_id", jsonObject.getString("agent_id"));
                    UserBean userBean = gson.fromJson(jsonObject.toString(),UserBean.class);
                    userViewModelBean.insert(userBean);


                    session.setLogin(true);
                    //Redirecting to dashboard screen

                    startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    overridePendingTransition(R.anim.trans_left_in, R.anim.trans_left_out);
                    finish();


                }
//                else if (obj.getString("status").equals(Constants.TOKEN_EXP)){
//
//                    GenerateAuthToken();
//                    Thread.sleep(300);
//                    getLoginAccess(loginServiceBean);
//
//                }
                else {
                    JSONObject msg = new JSONObject(output);
                    // showMsg(msg.getString("message"));
                    ShowAlertDialog.showAlertDialogFailure(LoginActivity.this,msg.getString("message"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (type.equals(RemoteAsync.GENERATEAUTHTOKEN)) {
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {

                    dataModel.base_token = obj.getString("access_token");
                    new Handler().postDelayed(new Runnable() {

                        @Override
                        public void run() {

                            if (session.isLoggedIn()) {
                                startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                                overridePendingTransition(R.anim.trans_left_in, R.anim.trans_left_out);
                                finish();
                            }else{
                                startActivity(new Intent(LoginActivity.this, LoginActivity.class));
                                overridePendingTransition(R.anim.trans_left_in, R.anim.trans_left_out);
                                finish();
                            }
                        }
                    }, 3000); //delayed by 3 second

                }
                else {
                    JSONObject msg = new JSONObject(output);
                    /*showMsg(msg.getString("message"));*/
                    ShowAlertDialog.showAlertDialogFailure(LoginActivity.this,msg.getString("message"));
                    GenerateAuthToken();

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void onBackPressed() {
        backexit();

        // super.onBackPressed();
    }
    private void backexit(){
        if (presstwice == true) {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
            System.exit(0);
        }
        this.presstwice = true;
        showMsg("Please click BACK again to exit!");

        new Handler().postDelayed(new Runnable() {

            @Override
            public void run() {
                // TODO Auto-generated method stub
                presstwice = false;
            }
        }, 2000);
    }

    private void showMsg(String msg) {
        Snackbar snackbar = Snackbar
                .make(login_contennt, msg, Snackbar.LENGTH_LONG);

        snackbar.show();
    }
    @Override
    protected void onResume() {
        // set and check device permission
        if (checkperm) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                MarshMallowPermission marshMallowPermission = new MarshMallowPermission(LoginActivity.this);

//                if (marshMallowPermission.checkPermissionForAccessLocation() == false) {
//                    checkperm = true;
//                    marshMallowPermission.requestPermissionAccessLocation();
//
//                } else {
//                    checkperm = false;
//                }
//                if (marshMallowPermission.checkPermissionForCamera() == false) {
//                    checkperm = true;
//                    marshMallowPermission.requestPermissionForCamera();
//                } else {
//                    checkperm = false;
//                }
                if (marshMallowPermission.checkPermissionForExternalStorage() == false) {
                    checkperm = true;
                    marshMallowPermission.requestPermissionForExternalStorage();
                } else {
                    checkperm = false;
                }
                if (marshMallowPermission.checkPermissionForReadExternalStorage() == false) {
                    checkperm = true;
                    marshMallowPermission.requestPermissionReadExternalStorage();
                } else {
                    checkperm = false;
                }
            }
        }
        super.onResume();
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }
}
