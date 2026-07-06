package com.vyoma.innovus.ecopark;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.os.Bundle;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import android.os.Handler;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;

import androidx.drawerlayout.widget.DrawerLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.Menu;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import data_object.EcoParkModel;
import data_object.Viewmodels.RefundViewModelBean;
import data_object.Viewmodels.TicketBookingDetailsViewModelBean;
import data_object.Viewmodels.TicketTypesViewModelBean;
import data_object.Viewmodels.UserViewModelBean;
import data_object.bean.GrandRefundtotalBean;
import data_object.bean.GrandtotalBean;
import data_object.bean.LoginServiceBean;
import data_object.bean.LogoutBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.bean.TotalreportBean;
import data_object.bean.UserBean;

import data_object.serviceresp.AdminLoginBean;
import data_object.serviceresp.Root;
import dmax.dialog.SpotsDialog;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import shared_pref.SharedStorage;
import utilities.ShowAlertDialog;
import utilities.androidTopSheet.TopSheetBehavior;
import utilities.androidTopSheet.TopSheetDialog;
import utilities.async_tasks.AsyncResponse;
import utilities.async_tasks.RemoteAsync;
import utilities.constants.Constants;
import utilities.constants.SessionManager;
import utilities.constants.Urls;
import utilities.others.CToast;
import utilities.others.ConnectionStatus;
import utilities.retrofit.ServiceGenerator;
import utilities.service.Delegate;
import utilities.service.NetworkStateChecker;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, DatePickerDialog.OnDateSetListener, AsyncResponse {

    private AppBarConfiguration mAppBarConfiguration;
    boolean presstwice = false;
    private SessionManager session;
    private TextView header_UserEmail,headerUserName,header_UserLocation;
    private EditText et_bookingId,et_password;
    TextView tv_fromDate,tv_toDate;
    DrawerLayout drawer;
    private String selectDateFrom="";
    Date date_login1,current;
    private CompositeDisposable disposablesnew = new CompositeDisposable();
    private ConstraintLayout container_dash;
    private BroadcastReceiver broadcastReceiver;
    TicketBookingDetailsViewModelBean ticketBookingDetailsViewModelBean;
    RefundViewModelBean refundViewModelBean;
    private Date booking_dates;
    private SpotsDialog progressDialog;
    RemoteAsync remoteAsync;
    EcoParkModel datamodel = EcoParkModel.getInstance();
    TicketTypesViewModelBean ticketTypesViewModelBean;
    UserViewModelBean userViewModelBean;
    private UserBean userBean;
    NavController navController;
    private ProgressBar progressBar;
    private TopSheetDialog topSheet_sync;
    private TopSheetBehavior topSheetBehavior;
    int unsyncedCount =0;
    int unsyncedCountUpdate =0;
    int unsyncedCountRefund =0;
    String pos_device_id;
    String ratePerUnitRate="";
    String activityName="";
    String newMonth="";
    String newDay ="";
    int day, month, year, hour, minute, second;
    int myday, myMonth, myYear, myHour, myMinute,mySecond;
    private int progressStatus = 0;
    private TextView tv_progressCount,tv_unSyncData;
    Button btnClose,btnSync;
    private Handler handler = new Handler();
    int reprint=1;
    int pos_id=0;
    int agent_id=0;
    private CompositeDisposable disposablesnewrefund = new CompositeDisposable();


    private static final String TAG = "dashboard";
    ScheduledExecutorService scheduler;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Delegate.dashboardActivity = this;
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });



        container_dash= findViewById(R.id.container_dash);
        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        View header = navigationView.getHeaderView(0);
        headerUserName = (TextView) header.findViewById(R.id.header_UserName);
        header_UserEmail = (TextView) header.findViewById(R.id.header_UserEmail);
        header_UserLocation = (TextView) header.findViewById(R.id.header_UserLocation);

        // headerUserName.setText(SharedStorage.getValue(getApplicationContext(),"Userame"));
        // header_UserEmail.setText("abc.com");
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_syncnow,R.id.nav_refund,R.id.nav_clear_data,R.id.nav_report,R.id.nav_deviceId,
                R.id.nav_logout,R.id.nav_about,R.id.nav_Reprint,
                R.id.nav_share, R.id.nav_send)
                .setDrawerLayout(drawer)
                .build();

        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        navigationView.setNavigationItemSelectedListener(this);



        //data fetching from local database
        ticketBookingDetailsViewModelBean = ViewModelProviders.of(this).get(TicketBookingDetailsViewModelBean.class);
        refundViewModelBean = ViewModelProviders.of(this).get(RefundViewModelBean.class);
        ticketTypesViewModelBean = ViewModelProviders.of(this).get(TicketTypesViewModelBean.class);
        userViewModelBean = ViewModelProviders.of(this).get(UserViewModelBean.class);

        userViewModelBean.getAllNotes().observe(this, new Observer<List<UserBean>>() {
            @Override
            public void onChanged(List<UserBean> userBeans) {
                if(userBeans.size()>0){
                    headerUserName.setText(userBeans.get(0).getAgent_full_name());
                    header_UserEmail.setText(userBeans.get(0).getPos_code());
                    header_UserLocation.setText(userBeans.get(0).getLocation_name());
                    pos_id= userBeans.get(0).pos_id;
                    agent_id= userBeans.get(0).agent_id;
                    userBean= userBeans.get(0);
                    userBean= userBeans.get(0);
                }
            }
        });
        ticketBookingDetailsViewModelBean.loadDataFromWorker(DashboardActivity.this);
        refundViewModelBean.loadDataFromWorker(DashboardActivity.this);
        //workerthread code

        session = new SessionManager(getApplicationContext());
        if (!session.isLoggedIn()) {
            LogoutBean logoutBean = new LogoutBean();
            logoutBean.setPos_id(userBean.pos_id);
            logoutBean.setAgent_id(userBean.agent_id);

            logout(logoutBean);
        }
        //Package Information
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            Log.e("packageInfo", String.valueOf(packageInfo));
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        int version_code = packageInfo.versionCode;
        final String version_name = packageInfo.versionName;
        navigationView = (NavigationView) findViewById(R.id.nav_view);
        Menu nav_Menu = navigationView.getMenu();
        nav_Menu.findItem(R.id.nav_about).setTitle("v-"+version_name);
        //the broadcast receiver to update sync status
//        broadcastReceiver = new BroadcastReceiver() {
//            @Override
//            public void onReceive(Context context, Intent intent) {
//
//                //loading the names again
//
//
//            }
//        };
//        broadcastReceiver = new NetworkStateChecker();
        // Register a BroadcastReceiver to be run in the main activity thread.
//        registerReceiver(broadcastReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));




    }


    private void delete_allpreviousdata(List<TicketBookingDetails> ticketBookingDetails) {
        if(ticketBookingDetails.size()>0){
            for(TicketBookingDetails bookingDetails : ticketBookingDetails){
                ticketBookingDetailsViewModelBean.delete(bookingDetails);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.dashboard, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
    @Override
    protected void onResume() {
        super.onResume();
        try {
            // 1. Aaj ki date nikal lo (Internal format hamesha yyyy-MM-dd rahega logic ke liye)
            SimpleDateFormat sdfInternal = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String todayDateStr = sdfInternal.format(new Date());

            // 2. Legacy date format (MM/dd/yyyy) jo tumhare login session ke liye zaroori hai
            SimpleDateFormat sdfLegacy = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            String legacyTodayStr = sdfLegacy.format(new Date());

            // 3. Storage se last reset date uthao
            String lastResetDate = SharedStorage.getValue(this, "reprint_last_reset_date");

            // 4. Case: Agar pehli baar hai (fresh install ya clear cache), toh aaj ki date save karo aur exit
            if (lastResetDate == null || lastResetDate.isEmpty()) {
                SharedStorage.setValue(this, "reprint_last_reset_date", todayDateStr);
                return;
            }

            // 5. LOGIC: Agar stored date aaj se alag hai (Matlab midnight cross ho gayi)
            if (!lastResetDate.equals(todayDateStr)) {

                Log.e("!!!REPRINT_CHECK!!!", "MIDNIGHT DETECTED: Resetting count for " + todayDateStr);

                // A. Reprint count storage mein 0 karo
                SharedStorage.setValue(this, "reprint_count", "0");
                Log.e("REPRINT_DEBUG", "Dashboard onResume ne reset kiya (Logout case)");
                // B. Reset logic key update karo taaki agle din tak phir reset na ho
                SharedStorage.setValue(this, "reprint_last_reset_date", todayDateStr);

                // C. login_date (Legacy key) ko update karo consistency ke liye
                SharedStorage.setValue(this, "login_date", legacyTodayStr);

                // D. Logout Logic (Wait check for DB loading)
                if (pos_id != 0 && agent_id != 0) {
                    LogoutBean logoutBean = new LogoutBean();
                    logoutBean.setPos_id(pos_id);
                    logoutBean.setAgent_id(agent_id);

                    Log.e("POS_LOGOUT", "Date changed. Logging out agent: " + agent_id);
                    logout(logoutBean);
                } else {
                    // DB load hone se pehle date badal gayi? Force Logout with clean state
                    Log.e("POS_LOGOUT", "Agent data missing during date change. Forcing Session Clear.");
                    if (session != null) {
                        session.setLogin(false);
                    }
                    if (userViewModelBean != null) {
                        userViewModelBean.deleteAllNotes();
                    }
                    Intent i = new Intent(this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                }
            }
        } catch (Exception e) {
            Log.e("!!!REPRINT_CHECK!!!", "Error in onResume Reset: " + e.getMessage());
            e.printStackTrace();
        }
    }

//    @Override
//    protected void onResume() {
//        super.onResume();
//        try{
//            String date_login = SharedStorage.getValue(this,"login_date");
//            Date date = new Date();
//            SimpleDateFormat dates = new SimpleDateFormat("MM/dd/yyyy");
//            String date_current = dates.format(date);
//            date_login1= dates.parse(date_login);
//            current= dates.parse(date_current);
//            Log.e("date_login1", String.valueOf(date_login1));
//            Log.e("current", String.valueOf(current));
//            long difference = Math.abs(current.getTime()- date_login1.getTime());
//            long differenceDates = difference / (24 * 60 * 60 * 1000);
//            String dayDifference = Long.toString(differenceDates);
//            if (dayDifference.equals("1")){
//                int reprint =0;
//                SharedStorage.setValue(this,"reprint_count", String.valueOf(reprint));
//                LogoutBean logoutBean = new LogoutBean();
//                Log.e("pos_id", String.valueOf(pos_id));
//                Log.e("agent_id", String.valueOf(agent_id));
//                logoutBean.setPos_id(pos_id);
//                logoutBean.setAgent_id(agent_id);
//                logout(logoutBean);
//
//            }
//
//        }catch(Exception e){
//            e.printStackTrace();
//        }
//    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        // noinspection  SimplifiableIfStatement
        if (id == R.id.action_settings) {


            if(ConnectionStatus.checkConnectionStatus(getApplicationContext())){

                Delegate.ticketFragment.getAllActivityDetails();

            }else {
                ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.NoInternetConnection));
            }

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    private void logout(LogoutBean logoutBean) {
        start_progress_dialog();
        String login_url = Urls.agent_logout;
        remoteAsync = new RemoteAsync(login_url);
        remoteAsync.type = RemoteAsync.AGENT_LOGOUT;
        remoteAsync.delegate = this;

        Gson gson = new Gson();
        String urlParams =  "";
        try {

            urlParams =gson.toJson(logoutBean);
        } catch (Exception e) {
            Log.e("ParamsException-->", e.getMessage());
        }

        Log.e("urlParams",urlParams);
        remoteAsync.execute(urlParams);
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
                .make(container_dash, msg, Snackbar.LENGTH_LONG);

        snackbar.show();
    }
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_logout) {
            datamodel.ticketBookingDetails_forreprint=null;
            LogoutBean logoutBean = new LogoutBean();
            logoutBean.setPos_id(userBean.pos_id);
            logoutBean.setAgent_id(userBean.agent_id);
            logout(logoutBean);// Agent Logout

        } if (item.getItemId() == R.id.nav_Reprint) {
            if (datamodel.ticketBookingDetails_forreprint!=null){
                Delegate.ticketFragment.printBillnewforReprint(datamodel.ticketBookingDetails_forreprint);
                //  Delegate.ticketFragment.printEazytapBillUsingSDKForReprint(datamodel.ticketBookingDetails_forreprint);
                datamodel.isOutOfPaper=false;
            }else{
                CToast.show(this,"Please select entry ticket First");
            }



        }
        if (item.getItemId() == R.id.nav_deviceId) {

            drawer.closeDrawer(GravityCompat.START);
            final AlertDialog alertDialog = new AlertDialog.Builder(DashboardActivity.this).create();
            LayoutInflater inflater = this.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.customdialog_deviceid_layout, null);
            alertDialog.setView(dialogView);
            TextView tv_device_id = (TextView) dialogView.findViewById(R.id.tv_device_id);
            Button btn_ok = (Button) dialogView.findViewById(R.id.btn_ok);
            try {

                pos_device_id = Settings.Secure.getString(getContentResolver(),
                        Settings.Secure.ANDROID_ID);
                Log.e("deviceId==>>", pos_device_id);
            }catch (Exception e){
                e.printStackTrace();
            }

            tv_device_id.setText(pos_device_id);
            btn_ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alertDialog.dismiss();
                }
            });
            //Animate alert dialog box
            FragmentTransaction ft = this.getFragmentManager().beginTransaction();
            ft.setCustomAnimations(android.R.animator.fade_in,
                    android.R.animator.fade_out);
            // Showing Alert Message
            alertDialog.show();
            alertDialog.setCancelable(false);

        }
        if (item.getItemId() == R.id.nav_syncnow) {

            drawer.closeDrawer(GravityCompat.START);
            topSheet_sync = new TopSheetDialog(this);
            unsyncedCount=0;
            unsyncedCountUpdate=0;
            progressStatus=0;
            View sheetView = getLayoutInflater().inflate(R.layout.content_syncdialog_layout, null);
            tv_unSyncData = (TextView) sheetView.findViewById(R.id.tv_unSyncData);
            tv_progressCount = (TextView) sheetView.findViewById(R.id.tv_progressCount);
            btnSync = (Button) sheetView.findViewById(R.id.btnSync);
            btnSync.setEnabled(false);
            btnSync.setBackgroundColor(Color.RED);
            btnClose = (Button) sheetView.findViewById(R.id.btnClose);
            progressBar = (ProgressBar) sheetView.findViewById(R.id.progressBar);
            //get UnsyncedDataCount for ticketBookingDetails

            LiveData<Integer> ticketbookingData = ticketBookingDetailsViewModelBean.getunSyncedDataCount();
            ticketbookingData.observe(this, new Observer<Integer>() {
                // ticketBookingDetailsViewModelBean.getunSyncedDataCount().observe(this, new Observer<Integer>() {
                @Override
                public void onChanged(Integer count) {
                    ticketbookingData.removeObserver(this);
                    unsyncedCount += count;
                    unsyncedCountUpdate+=count;
                    Log.e("unsyncedCountTicket1", String.valueOf(count));
                    Log.e("unsyncedCountTicket2", String.valueOf(unsyncedCount));
                    tv_unSyncData.setText(String.valueOf(unsyncedCount));
                    progressBar.setMax(unsyncedCount);
                    progressBar.setProgress(progressStatus);
                    tv_progressCount.setText(progressStatus+"/"+unsyncedCount);

                    if(unsyncedCount > 0){
                        btnSync.setEnabled(true);
                        btnSync.setBackgroundColor(Color.parseColor("#00c85d"));
                    }
                }
            });
            //get UnsyncedDataCount for Refund
            LiveData<Integer> refundData = refundViewModelBean.getUnsyncedRefundCount();
            refundData.observe(this, new Observer<Integer>() {
                // refundViewModelBean.getUnsyncedRefundCount().observe(this, new Observer<Integer>() {
                @Override
                public void onChanged( Integer count) {
                    refundData.removeObserver(this);
                    unsyncedCount += count;
                    unsyncedCountUpdate +=count;
                    unsyncedCountRefund = count;
                    Log.e("unsyncedRefundTicket1", String.valueOf(count));
                    Log.e("unsyncedRefundTicket2", String.valueOf(unsyncedCount));
                    tv_unSyncData.setText(String.valueOf(unsyncedCount));
                    progressBar.setMax(unsyncedCount);
                    progressBar.setProgress(progressStatus);
                    tv_progressCount.setText(progressStatus+"/"+unsyncedCount);

                    if(unsyncedCount > 0){
                        btnSync.setEnabled(true);
                        btnSync.setBackgroundColor(Color.parseColor("#00c85d"));
                    }
                }
            });
            btnClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    topSheet_sync.dismiss();
                }
            });
            btnSync.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        pos_device_id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
                        Log.e("deviceId==>>", pos_device_id);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    btnSync.setText("SYNCING");
                    saveBookingDetails();
                }

            });
            topSheet_sync.setContentView(sheetView);
            TopSheetBehavior<View> topSheetBehavior = TopSheetBehavior.from((View) sheetView.getParent());
            topSheetBehavior.setState(TopSheetBehavior.STATE_EXPANDED);
            topSheetBehavior.setHideable(false);
            topSheetBehavior.setPeekHeight(getWindowHeight());
            topSheetBehavior.setSkipCollapsed(false);
            topSheet_sync.show();

        }


//
        // OLD ONE
        /*if (item.getItemId() == R.id.nav_clear_data) {
//            ticketBookingDetailsViewModelBean.getTicketTypeswithdates(booking_dates).observe(this, new Observer<List<TicketBookingDetails>>() {
//                @Override
//                public void onChanged(List<TicketBookingDetails> ticketBookingDetails) {
//                    if(ticketBookingDetails.size()>0){
//                        delete_allpreviousdata(ticketBookingDetails);
//                    }
//                }
//            });
            drawer.closeDrawer(GravityCompat.START);
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(System.currentTimeMillis());
            String date_time = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
            Log.e("date_time",date_time);
            ticketBookingDetailsViewModelBean.deleteAllNotesDates(date_time);
            refundViewModelBean.deleteAllNotesDates(date_time);
        }*/
        // NEW ONE
        if (item.getItemId() == R.id.nav_clear_data) {
            drawer.closeDrawer(GravityCompat.START);
//            ticketBookingDetailsViewModelBean.getTicketTypeswithdates(booking_dates).observe(this, new Observer<List<TicketBookingDetails>>() {
//                @Override
//                public void onChanged(List<TicketBookingDetails> ticketBookingDetails) {
//                    if(ticketBookingDetails.size()>0){
//                        delete_allpreviousdata(ticketBookingDetails);
//                    }
//                }
//            });
            // TODO - PASSWORD DIALOG BOX OPENS
            final AlertDialog alertDialog = new AlertDialog.Builder(DashboardActivity.this).create();
            LayoutInflater inflater = this.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.customdialog_clear_data_layout, null);
            alertDialog.setView(dialogView);
            et_password = (EditText) dialogView.findViewById(R.id.et_password);
            Button btn_submit = (Button) dialogView.findViewById(R.id.btn_submit);
            ImageView iv_close = (ImageView) dialogView.findViewById(R.id.iv_close);
            iv_close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertDialog.dismiss();
                }
            });
            btn_submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alertDialog.dismiss();

                    if (validateReport()) {

                        int getUnsyncedDataCount= ticketBookingDetailsViewModelBean.getunSyncedDataCountForClearData();
                        Log.e("getUnsyncedDataCount", String.valueOf(getUnsyncedDataCount));
                        if(getUnsyncedDataCount==0){
                            getUnsyncedDataCount= ticketBookingDetailsViewModelBean.getunSyncedDataCountForClearData();

                        }else{
                            drawer.closeDrawer(GravityCompat.START);

                        }

                        if (getUnsyncedDataCount>0) {
                            if (ConnectionStatus.checkConnectionStatus(getApplicationContext())) {
                                // TODO - CODE FOR CHECKING UNSYNCED DATA
                                final AlertDialog newAlertDialog = new AlertDialog.Builder(DashboardActivity.this).create();
                                LayoutInflater inflater = getLayoutInflater();
                                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                                newAlertDialog.setView(dialogView);
                                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                                Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                                msg_txt.setText("UnSynced Data Count= " + getUnsyncedDataCount + "\n" +
                                        "Please do sync all data first then clear the data");

                                btnOk.setText("OK");
                                btnOk.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        btnOk.setText("SYNCING...");
                                        if (ConnectionStatus.checkConnectionStatus(getApplicationContext())) {
                                            ticketBookingDetailsViewModelBean.loadDataFromWorker(DashboardActivity.this);


                                            btnOk.setText("clearing the data");

                                            ticketBookingDetailsViewModelBean.deleteAllNotesDates();
                                            // ticketBookingDetailsViewModelBean.deleteAllNotes();
//                        refundViewModelBean.deleteAllNotesDates(date_time);
                                            SharedStorage.setValue(DashboardActivity.this, "reprint_count", "");
                                            ShowAlertDialog.showAlertDialog(DashboardActivity.this, "Previous records cleared");
                                            Log.e("After report call", "After report call");

                                            try {
                                                Thread.sleep(200);
                                            } catch (InterruptedException e) {
                                                throw new RuntimeException(e);
                                            }
                                            newAlertDialog.dismiss();
                                            Intent intent= new Intent(DashboardActivity.this, DashboardActivity.class);
                                            startActivity(intent);
                                            finish();
                                        } else {

                                            msg_txt.setText("Please connect to the internet to clear the data");
                                            newAlertDialog.dismiss();
                                        }

                                    }
                                });
                                //Animate alert dialog box
                                FragmentTransaction ft = DashboardActivity.this.getFragmentManager().beginTransaction();
                                ft.setCustomAnimations(android.R.animator.fade_in,
                                        android.R.animator.fade_out);
                                // Showing Alert Message
                                newAlertDialog.show();
                                newAlertDialog.setCancelable(false);
                            } else {
                                ShowAlertDialog.showAlertDialog(DashboardActivity.this, "Please connect to the internet to clear the data");
                            }
                        }
                        else{
                            CToast.show(getApplicationContext(),"Previous Synced Data Cleared");
                            ticketBookingDetailsViewModelBean.deleteAllNotesDates();
                            SharedStorage.setValue(DashboardActivity.this, "reprint_count", "");

                            if (drawer.isDrawerOpen(GravityCompat.START)) {
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTimeInMillis(System.currentTimeMillis());
                                String date_time = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
                                // LOG TO HANDLE CLEAR DATA
                                Log.e("date_time", date_time);
                                //ticketBookingDetailsViewModelBean.deleteAllNotesDates(date_time);

                                // ticketBookingDetailsViewModelBean.deleteAllNotes();
//                        refundViewModelBean.deleteAllNotesDates(date_time);
                                SharedStorage.setValue(DashboardActivity.this, "reprint_count", "");
                                CToast.show(getApplicationContext(),"Previous Synced Data Cleared");
                                drawer.closeDrawer(GravityCompat.START);
                                Log.d("DrawerStatus", "Navigation Drawer is OPEN");
                            }


                        }
                    }

                }
            });
            //Animate alert dialog box
            FragmentTransaction ft = this.getFragmentManager().beginTransaction();
            ft.setCustomAnimations(android.R.animator.fade_in,
                    android.R.animator.fade_out);
            // Showing Alert Message
            alertDialog.show();
            alertDialog.setCancelable(false);
            // The drawer is closed
            Log.d("DrawerStatus", "Navigation Drawer is CLOSED");




            // TODO - PASSWORD DIALOG BOX CLOSES

        }

        if (item.getItemId() == R.id.nav_report) {
            drawer.closeDrawer(GravityCompat.START);
//            CToast.show(getApplicationContext(),"report");

            final AlertDialog alertDialog = new AlertDialog.Builder(DashboardActivity.this).create();
            LayoutInflater inflater = this.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.customdialog_report_layout, null);
            alertDialog.setView(dialogView);
            et_password = (EditText) dialogView.findViewById(R.id.et_password);
            Button btn_submit = (Button) dialogView.findViewById(R.id.btn_submit);
            Button btn_calenderto = (Button) dialogView.findViewById(R.id.btn_calenderto);
            Button btn_calenderfrom = (Button) dialogView.findViewById(R.id.btn_calenderfrom);
            tv_fromDate = (TextView) dialogView.findViewById(R.id.tv_fromDate);
            tv_toDate = (TextView) dialogView.findViewById(R.id.tv_toDate);

            // Show placeholder text - user must select dates via calendar buttons
            tv_fromDate.setText("From Date");
            tv_toDate.setText("To Date");
            ImageView iv_close = (ImageView) dialogView.findViewById(R.id.iv_close);
            iv_close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertDialog.dismiss();
                }
            });
            btn_calenderfrom.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectDateFrom = "fromDate";
                    openDateTimePickerDialog();
                }
            });
            btn_calenderto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectDateFrom = "toDate";
                    openDateTimePickerDialog();
                }
            });
            btn_submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    drawer.closeDrawer(GravityCompat.START);
                    if (validateReport()){
                        if (validateDate()){

//                        AdminLoginBean adminLoginBean = new AdminLoginBean("Spatra",et_password.getText().toString().trim());
//                        admn_login(adminLoginBean);

                            getReport(tv_fromDate.getText().toString(),tv_toDate.getText().toString());
                            alertDialog.dismiss();
                            // CToast.show(getApplicationContext(),"After report call");
                            Log.e("After report call","After report call");
                        }

                    }
                }
            });
            //Animate alert dialog box
            FragmentTransaction ft = this.getFragmentManager().beginTransaction();
            ft.setCustomAnimations(android.R.animator.fade_in,
                    android.R.animator.fade_out);
            // Showing Alert Message
            alertDialog.show();
            alertDialog.setCancelable(false);

        }
        if (item.getItemId()==R.id.nav_refund){
            drawer.closeDrawer(GravityCompat.START);
            final AlertDialog alertDialog = new AlertDialog.Builder(DashboardActivity.this).create();
            LayoutInflater inflater = this.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.customdialog_refund_layout, null);
            alertDialog.setView(dialogView);
            et_bookingId = (EditText) dialogView.findViewById(R.id.et_booking_id);
            Button btn_submit = (Button) dialogView.findViewById(R.id.btn_submit);
            ImageView iv_close = (ImageView) dialogView.findViewById(R.id.iv_close);
            iv_close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertDialog.dismiss();
                }
            });
            btn_submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //alertDialog.dismiss();
                    datamodel.is_asked_refund = 1;
                    drawer.closeDrawer(GravityCompat.START);
                    if (validateRefund()){
                        LiveData<TicketRefundDetails> refDetails = refundViewModelBean.getTicketTypes(et_bookingId.getText().toString().trim());
                        Observer<TicketRefundDetails> observer = new Observer<TicketRefundDetails>() {
                            @Override
                            public void onChanged(TicketRefundDetails ticketRefundDetails) {
                                refDetails.removeObserver(this);
                                alertDialog.dismiss();
                                if(datamodel.is_asked_refund !=0){
                                    if(ticketRefundDetails!=null){
                                        if(ticketRefundDetails.getIs_synced_refund()!=1){
                                            ShowAlertDialog.showAlertDialog(DashboardActivity.this,getResources().getString(R.string.refund_done));
                                            datamodel.is_asked_report = 0;
                                            datamodel.is_asked_refund = 0;
                                        }
                                    }else{
                                        LiveData<TicketBookingDetails> bookDetails = ticketBookingDetailsViewModelBean.getTicketTypes(et_bookingId.getText().toString().trim());
                                        Observer<TicketBookingDetails> observerBook = new Observer<TicketBookingDetails>(){
                                            @Override
                                            public void onChanged(TicketBookingDetails ticketBookingDetails) {
                                                bookDetails.removeObserver(this);
                                                if(datamodel.is_asked_refund !=0){
                                                    if(ticketBookingDetails !=null){
                                                        String dateTime[] = getDateTime();
                                                        TicketRefundDetails ticketRefundDetails = new TicketRefundDetails();
                                                        ticketRefundDetails.setBooking_no(ticketBookingDetails.getBooking_no());
                                                        ticketRefundDetails.setPos_id(ticketBookingDetails.getPos_id());
                                                        ticketRefundDetails.setActivity_id(ticketBookingDetails.getActivity_id());
                                                        ticketRefundDetails.setRefund_amt(ticketBookingDetails.getTotal_amt());
                                                        ticketRefundDetails.setEntry_user(ticketBookingDetails.getEntry_user());
                                                        Date date= null;
                                                        try {
                                                            date = new SimpleDateFormat("yyyy-MM-dd").parse(dateTime[0]);
                                                        } catch (ParseException e) {
                                                            e.printStackTrace();
                                                        }
                                                        ticketRefundDetails.setBooking_date(date);
                                                        ticketRefundDetails.setRefund_time(dateTime[0]+" "+dateTime[1]);
                                                        ticketRefundDetails.setIs_synced_refund(0);

                                                        datamodel.is_asked_report = 0;
                                                        datamodel.is_asked_refund = 0;
                                                        refundViewModelBean.insert(ticketRefundDetails);
                                                        Delegate.ticketFragment.printRefund(ticketRefundDetails);

                                                    }else {
                                                        //if(ConnectionStatus.checkConnectionStatus(getApplicationContext())){
                                                        //    getBookingDetailsByBookingNo(et_bookingId.getText().toString().trim());
                                                        //    alertDialog.dismiss();
                                                        // }
                                                        //else {
                                                        ShowAlertDialog.showAlertDialog(DashboardActivity.this,getResources().getString(R.string.no_booking_found));
                                                        //}
                                                    }
                                                }
                                            }
                                        };
                                        bookDetails.observe(DashboardActivity.this, observerBook);
                                    }
                                }
                            }
                        };
                        refDetails.observe(DashboardActivity.this, observer);
                        ////////////////////////////////////////
                        /*refundViewModelBean.getTicketTypes(et_bookingId.getText().toString().trim()).observe(DashboardActivity.this, new Observer<TicketRefundDetails>() {
                            @Override
                            public void onChanged(TicketRefundDetails ticketRefundDetails) {
                                alertDialog.dismiss();
                                if(datamodel.is_asked_refund !=0){
                                    if(ticketRefundDetails!=null){
                                        if(ticketRefundDetails.getIs_synced_refund()!=1){
                                            ShowAlertDialog.showAlertDialog(DashboardActivity.this,getResources().getString(R.string.refund_done));
                                            datamodel.is_asked_report = 0;
                                            datamodel.is_asked_refund = 0;
                                        }
                                    }
                                    else {
                                        ticketBookingDetailsViewModelBean.getTicketTypes(et_bookingId.getText().toString().trim()).observe(DashboardActivity.this, new Observer<TicketBookingDetails>() {
                                            @Override
                                            public void onChanged(TicketBookingDetails ticketBookingDetails) {
                                                if(datamodel.is_asked_refund !=0){
                                                    if(ticketBookingDetails !=null){
                                                        String dateTime[] = getDateTime();
                                                        TicketRefundDetails ticketRefundDetails = new TicketRefundDetails();
                                                        ticketRefundDetails.setBooking_no(ticketBookingDetails.getBooking_no());
                                                        ticketRefundDetails.setPos_id(ticketBookingDetails.getPos_id());
                                                        ticketRefundDetails.setActivity_id(ticketBookingDetails.getActivity_id());
                                                        ticketRefundDetails.setRefund_amt(ticketBookingDetails.getTotal_amt());
                                                        ticketRefundDetails.setEntry_user(ticketBookingDetails.getEntry_user());
                                                        Date date= null;
                                                        try {
                                                            date = new SimpleDateFormat("yyyy-MM-dd").parse(dateTime[0]);
                                                        } catch (ParseException e) {
                                                            e.printStackTrace();
                                                        }
                                                        ticketRefundDetails.setBooking_date(date);
                                                        ticketRefundDetails.setRefund_time(dateTime[0]+" "+dateTime[1]);
                                                        ticketRefundDetails.setIs_synced_refund(0);

                                                        datamodel.is_asked_report = 0;
                                                        datamodel.is_asked_refund = 0;
                                                        refundViewModelBean.insert(ticketRefundDetails);
                                                        Delegate.ticketFragment.printRefund(ticketRefundDetails);

                                                    }else {
                                                        //if(ConnectionStatus.checkConnectionStatus(getApplicationContext())){
                                                        //    getBookingDetailsByBookingNo(et_bookingId.getText().toString().trim());
                                                        //    alertDialog.dismiss();
                                                        // }
                                                        //else {
                                                            ShowAlertDialog.showAlertDialog(DashboardActivity.this,getResources().getString(R.string.no_booking_found));
                                                        //}
                                                    }
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        });*/

                    }
                }
            });
            //Animate alert dialog box
            FragmentTransaction ft = this.getFragmentManager().beginTransaction();
            ft.setCustomAnimations(android.R.animator.fade_in,
                    android.R.animator.fade_out);
            // Showing Alert Message
            alertDialog.show();
            alertDialog.setCancelable(false);

        }
//        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
//        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private boolean validateDate() {
        boolean result = true;

        String from = tv_fromDate.getText().toString();
        String to = tv_toDate.getText().toString();

        if (from.equals("") || from.equals("From Date")) {
            requestFocus(tv_fromDate);
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this, getResources().getString(R.string.validfromDate));
            result = false;
            return result;
        }
        if (to.equals("") || to.equals("To Date")) {
            requestFocus(tv_toDate);
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this, getResources().getString(R.string.validToDate));
            result = false;
            return result;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date dateFrom = sdf.parse(from);
            Date dateTo = sdf.parse(to);
            if (dateFrom.after(dateTo)) {
                ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this, "From Date cannot be after To Date");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    private void openDateTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH);
        day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(DashboardActivity.this, DashboardActivity.this,year, month,day);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();

    }

    //Calculates window height for fullscreen use
    private int getWindowHeight() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;

    }

    void start_progress_dialog() {
        try{
            progressDialog = new SpotsDialog(this, R.style.CustomWaitDialog);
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
    private void getBookingDetailsByBookingNo(String booking_id) {
        start_progress_dialog();
        String start_parking_url = Urls.getBookingDetailsByBookingNo;
        remoteAsync = new RemoteAsync(start_parking_url);
        remoteAsync.type = RemoteAsync.GETBOOKINGDETAILSBYBOOKINGNO;
        remoteAsync.delegate = this;

        String urlParams = "";
        try {
            urlParams = "BookingNo=" + URLEncoder.encode(booking_id, "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
        }
        remoteAsync.execute(urlParams);
        Log.e("params>>",urlParams);
    }
    private void admn_login(AdminLoginBean adminLoginBean) {
        start_progress_dialog();
        String start_parking_url = Urls.admn_login;
        remoteAsync = new RemoteAsync(start_parking_url);
        remoteAsync.type = RemoteAsync.ADMIN_LOGIN;
        remoteAsync.delegate = this;

        String urlParams = "";
        Gson gson = new Gson();
        try {
            urlParams =gson.toJson(adminLoginBean);

        } catch (Exception e) {
            e.printStackTrace();
        }
        remoteAsync.execute(urlParams);
        Log.e("params>>",urlParams);
    }

    private String[] getDateTime() {
        final Calendar c = Calendar.getInstance();
        String dateTime [] = new String[3];
        int day =c.get(Calendar.DAY_OF_MONTH);
        int month =c.get(Calendar.MONTH)+1;
        String sday ="";
        String sMonth ="";

        if (month<10){
            sMonth="0"+String.valueOf(month);
        }else{
            sMonth=String.valueOf(month);
        }
        if (day < 10) {
            sday = "0"+String.valueOf(day);
        } else {
            sday = String.valueOf(day);
        }
        dateTime[0] = c.get(Calendar.YEAR) +"-"+ sMonth +"-"+ sday;
        //dateTime[1] = c.get(Calendar.HOUR_OF_DAY) +":"+ c.get(Calendar.MINUTE);
        String curTimeSec = String.format("%02d:%02d:%02d",c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), c.get(Calendar.SECOND));
        String curTime = String.format("%02d:%02d",c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        dateTime[1] = curTime;
        dateTime[2] = curTimeSec;
        return dateTime;
    }

    private boolean validateRefund(){
        boolean result = true;

        if (et_bookingId.getText().toString().equals("")){
            requestFocus(et_bookingId);
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validBookingID));
            result = false;
            return result;
        }

        return result;
    }
    private boolean validateReport(){
        boolean result = true;

        if (et_password.getText().toString().equals("")){
            requestFocus(et_password);
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validpassword));
            result = false;
            return result;
        }

        if (userBean.getAdmin_pwd()==null){
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validusername));
            result = false;
            return result;
        }
        if (userBean.getAdmin_pwd().equals("")){
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validusername));
            result = false;
            return result;
        }

        Log.e("password---->",userBean.getAdmin_pwd());
        if (!et_password.getText().toString().equals(userBean.getAdmin_pwd())){
            requestFocus(et_password);
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validpassword));
            result = false;
            return result;
        }
        if (userBean.getAdmin_name()==null){
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validusername));
            result = false;
            return result;
        }
        if (userBean.getAdmin_name().equals("")){
            ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,getResources().getString(R.string.validusername));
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

    @Override
    public void processFinish(String type, String output) {
        if (type.equals(RemoteAsync.GETBOOKINGDETAILSBYBOOKINGNO)) {
            stop_progress_dialog();
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {
                    Gson gson = new Gson();
                    JSONObject jsonObject = obj.getJSONObject("data");
                    TicketBookingDetails ticketBookingDetails = gson.fromJson(jsonObject.toString(),TicketBookingDetails.class);
                    String dateTime[] = getDateTime();
                    TicketRefundDetails ticketRefundDetails = new TicketRefundDetails();
                    ticketRefundDetails.setBooking_no(ticketBookingDetails.getBooking_no());
                    ticketRefundDetails.setPos_id(ticketBookingDetails.getPos_id());
                    ticketRefundDetails.setActivity_id(ticketBookingDetails.getActivity_id());
                    ticketRefundDetails.setRefund_amt(ticketBookingDetails.getTotal_amt());
                    ticketRefundDetails.setEntry_user(ticketBookingDetails.getEntry_user());
                    Date date= null;
                    try {
                        date = new SimpleDateFormat("yyyy-MM-dd").parse(dateTime[0]);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    ticketRefundDetails.setBooking_date(date);
                    ticketRefundDetails.setRefund_time(dateTime[0]+" "+dateTime[1]);
                    ticketRefundDetails.setIs_synced_refund(0);

                    Log.e("refund_state",gson.toJson(ticketRefundDetails).toString());
                    Log.e("booking_state",gson.toJson(ticketBookingDetails).toString());
                    refundViewModelBean.insert(ticketRefundDetails);

                    Delegate.ticketFragment.printRefund(ticketRefundDetails);

                    et_bookingId.setText("");

                }
                else if (obj.getString("status").equals(Constants.NOT_SUCCESS)){

                    ShowAlertDialog.showAlertDialogFailure(this, obj.getString("message"));

                }


            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (type.equals(RemoteAsync.ADMIN_LOGIN)) {
            stop_progress_dialog();
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {
                    ShowAlertDialog.showAlertDialog(DashboardActivity.this,obj.getString("message"));

                    getReport(tv_fromDate.getText().toString(),tv_toDate.getText().toString());

                }
                else {
                    JSONObject msg = new JSONObject(output);
                    // showMsg(msg.getString("message"));
                    ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,msg.getString("message"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (type.equals(RemoteAsync.AGENT_LOGOUT)) {
            stop_progress_dialog();
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {
                    //  ShowAlertDialog.showAlertDialog(DashboardActivity.this,obj.getString("message"));

                    userViewModelBean.deleteAllNotes();
//                  SharedStorage.setValue(getApplicationContext(),"LoginAuthorityID","");
//                  SharedStorage.setValue(getApplicationContext(),"Userame","");
                    // SharedStorage.setValue(getApplicationContext(),"pos_code", "");
                    SharedStorage.setValue(getApplicationContext(),"login_date", "");
                    session.setLogin(false);
                    startActivity(new Intent(this, LoginActivity.class));
                    overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
//                  unregisterReceiver(broadcastReceiver);
                    finish();

                }
                else {
                    JSONObject msg = new JSONObject(output);
                    // showMsg(msg.getString("message"));
                    ShowAlertDialog.showAlertDialogFailure(DashboardActivity.this,msg.getString("message"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    private void getReport(String fromDate, String toDate){
        datamodel.is_asked_report = 1;
//        Delegate.ticketFragment.printTickets_initialreport();

        Log.e("called getreport","After report call");
        String initialpart1 = Delegate.ticketFragment.printinitialformatPart1(userBean);
        String initialpart2 = Delegate.ticketFragment.printinitialformatPart2(userBean);
        Log.e("FILTER_DEBUG","fromDate: "+fromDate+" toDate: "+toDate);
        getsumtotal(initialpart1,initialpart2,fromDate,toDate);
    }

    public void getsumtotal(String initialpart1, String initialpart2,String fromDate, String toDate){
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTimeInMillis(System.currentTimeMillis());
//        String date_time = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
//        Log.e("date_time",date_time);
        String dateTime[] = getDateTime();
        LiveData<List<TotalreportBean>> totalrep = ticketBookingDetailsViewModelBean.getsumtotalFromToDate(fromDate,toDate);
        //LiveData<List<TotalreportBean>> totalrep = ticketBookingDetailsViewModelBean.getsumtotal(dateTime[0]);
        // LiveData<List<TotalreportBean>> totalrep = ticketBookingDetailsViewModelBean.getsumtotalNew();
        Log.e("totalrep", String.valueOf(totalrep));
        totalrep.observe(this, new Observer<List<TotalreportBean>>() {
            @Override
            public void onChanged(List<TotalreportBean> totalreportBeans) {
                totalrep.removeObserver(this);
                Log.e("DATA_DEBUG", "Rows returned: " + (totalreportBeans != null ? totalreportBeans.size() : 0));
                if(totalreportBeans != null && totalreportBeans.size() > 0){
                    disposablesnew.clear();
                    Gson gson = new Gson();
                    Log.e("DATA_DEBUG", "JSON Result: " + gson.toJson(totalreportBeans));
                    //perindexprintreport(totalreportBeans,dateTime[0],initialpart1,initialpart2);
                    perindexprintreport(totalreportBeans,dateTime[0],fromDate,toDate,initialpart1,initialpart2);
                }
            }
        });

    }

    private void perindexprintreport(List<TotalreportBean> totalreportBeans,String date_time ,String fromDate, String toDate, String initialpart1, String initialpart2) {
        StringBuilder stringBuilder = new StringBuilder();
        Observable<TotalreportBean> taskObservable = Observable // create a new Observable object
                .fromIterable(totalreportBeans) // apply 'fromIterable' operator
                .subscribeOn(Schedulers.io()) // designate worker thread (background)
                .flatMap(new Function<TotalreportBean, ObservableSource<TotalreportBean>>() {
                    @Override
                    public ObservableSource<TotalreportBean> apply(TotalreportBean googleAddressBean) throws Exception {
                        Log.e("values_to",String.valueOf(googleAddressBean.getActivityID())+"-------"+googleAddressBean.getActtivityName()+"---"+
                                googleAddressBean.getActtivityName()+"--------"+googleAddressBean.getTotalAmount());
                        return Observable.just(googleAddressBean);
                    }
                })
                .observeOn(AndroidSchedulers.mainThread());

        taskObservable.subscribe(new io.reactivex.Observer<TotalreportBean>() {
            @Override
            public void onSubscribe(Disposable d) {
                disposablesnew.add(d);
            }

            @Override
            public void onNext(TotalreportBean googleAddressBean) {
                Log.e("bookingdetails",googleAddressBean.getActtivityName());
                Log.e("Reprint Count", String.valueOf(googleAddressBean.getReprintCount()));
                String heading_activity="";
                if(googleAddressBean.getActtivityName().contains("LIGHT")){
                    heading_activity = Delegate.ticketFragment.removeLastChar(googleAddressBean.getActtivityName());
                }
                else {
                    heading_activity = googleAddressBean.getActtivityName();
                }
//                stringBuilder.append(heading_activity+"      "+String.valueOf(googleAddressBean.getVisitorCount())+"\n"+
//                        String.valueOf(googleAddressBean.getActivityUnitRate())+"        "+String.valueOf(googleAddressBean.getTotalAmount())+"\n"+"\n");
                stringBuilder.append(heading_activity+"\n");
                stringBuilder.append("--------------------------------------------------"+"\n");
                stringBuilder.append("Visitor Count : "+String.valueOf(googleAddressBean.getVisitorCount())+"\n");
                stringBuilder.append("Vip Count : "+String.valueOf(googleAddressBean.getVipCount())+"\n");
                stringBuilder.append("Rate : Rs. "+String.valueOf(googleAddressBean.getActivityUnitRate())+"\n");
                stringBuilder.append("Amount : Rs. "+String.valueOf(googleAddressBean.getTotalAmount())+"\n");
                stringBuilder.append("--------------------------------------------------"+"\n\n");
                ratePerUnitRate= String.valueOf(googleAddressBean.getActivityUnitRate());
                activityName= String.valueOf(googleAddressBean.getActtivityName());
                Log.e("Report_print",stringBuilder.toString());


            }

            @Override
            public void onError(Throwable e) {
                Log.e(TAG, "onError: ", e);
            }

            @Override
            public void onComplete() {
                LiveData<GrandtotalBean> grandTot = ticketBookingDetailsViewModelBean.getgrandtotalFromToDate(fromDate,toDate);
                //  LiveData<GrandtotalBean> grandTot = ticketBookingDetailsViewModelBean.getgrandtotal(date_time);
                //LiveData<GrandtotalBean> grandTot = ticketBookingDetailsViewModelBean.getgrandtotalNew();
                grandTot.observe(DashboardActivity.this, new Observer<GrandtotalBean>() {
                    @Override
                    public void onChanged(GrandtotalBean grandtotalBeans) {
                        grandTot.removeObserver(this);
                        if(grandtotalBeans!=null){
                            Log.e("DATA_DEBUG", "GrandTotal Amount: " + grandtotalBeans.getTotalAmount() + ", VisitorCount: " + grandtotalBeans.getVisitorCount());
                            Log.e("DATA_DEBUG", "GrandTotal JSON: " + new Gson().toJson(grandtotalBeans));
                            // Use range-based refund total instead of single-day
                            LiveData<GrandRefundtotalBean> grandRefTot = refundViewModelBean.getrefundtotalFromToDate(fromDate, toDate);
                            Observer<GrandRefundtotalBean> observer = new Observer<GrandRefundtotalBean>() {
                                @Override
                                public void onChanged(GrandRefundtotalBean grandRefundtotalBeans) {
                                    grandRefTot.removeObserver(this);
                                    StringBuilder builder_grandtotal = new StringBuilder();
                                    if(datamodel.is_asked_report!= 0){
                                        if (grandRefundtotalBeans.getTotalAmount() !=null){
                                            Log.e("refund", String.valueOf(grandRefundtotalBeans.getTotalAmount()));
//                                        Delegate.ticketFragment.printgrandtotal(grandtotalBeans,
//                                            builder_grandtotal.append("Total QTY:"+String.valueOf(grandtotalBeans.getVisitorCount())+" \n"+"Amt.  Rs."+String.valueOf(grandtotalBeans.getTotalAmount())+"\n"+
//                                                    "Total Refund:"+" Rs."+String.valueOf(grandRefundtotalBeans.getTotalAmount()));
//                                                grandRefundtotalBeans);
                                            builder_grandtotal.append("Reprint Count : "+String.valueOf(grandtotalBeans.getReprintCount())+"\n");
                                            builder_grandtotal.append("Visitor Count : "+String.valueOf(grandtotalBeans.getVisitorCount())+"\n");
                                            builder_grandtotal.append("Vip Count : "+String.valueOf(grandtotalBeans.getVipCount())+"\n");
                                            builder_grandtotal.append("Amount : Rs. "+String.valueOf(grandtotalBeans.getTotalAmount())+"\n");
                                            builder_grandtotal.append("Refund : Rs. "+String.valueOf(grandRefundtotalBeans.getTotalAmount())+"\n");
                                            //Delegate.ticketFragment.printTickets_report(stringBuilder,builder_grandtotal,40,userBean.getLocation_url(),initialpart1,initialpart2);
                                            String fromDate=tv_fromDate.getText().toString();
                                            String toDate=tv_toDate.getText().toString();

                                            String rePrintCout = SharedStorage.getValue(DashboardActivity.this,"reprint_count");
//                                           Delegate.ticketFragment.printEazytapBillUsingSDK(totalreportBeans,userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);
                                            Delegate.ticketFragment.printReportUsingPineLab(totalreportBeans,userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);
                                            // Delegate.ticketFragment.printBillNew(userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);

                                        }
                                        else {
                                            builder_grandtotal.append("Reprint Count : "+String.valueOf(grandtotalBeans.getReprintCount())+"\n");
                                            builder_grandtotal.append("Visitor Count : "+String.valueOf(grandtotalBeans.getVisitorCount())+"\n");
                                            builder_grandtotal.append("Vip Count : "+String.valueOf(grandtotalBeans.getVipCount())+"\n");
                                            builder_grandtotal.append("Amount : Rs. "+String.valueOf(grandtotalBeans.getTotalAmount())+"\n");
                                            //  builder_grandtotal.append("Total QTY:"+String.valueOf(grandtotalBeans.getVisitorCount())+" \n"+"Amt.  Rs."+String.valueOf(grandtotalBeans.getTotalAmount())+"\n");
                                            // Delegate.ticketFragment.printTickets_report(stringBuilder,builder_grandtotal,32,userBean.getLocation_url(),initialpart1,initialpart2);
//                                        Delegate.ticketFragment.printgrandtotal(grandtotalBeans,null);
                                            String rePrintCout=SharedStorage.getValue(DashboardActivity.this,"reprint_count");
                                            String fromDate=tv_fromDate.getText().toString();
                                            String toDate=tv_toDate.getText().toString();
//                                            Delegate.ticketFragment.printEazytapBillUsingSDK(totalreportBeans,userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);
                                            Delegate.ticketFragment.printReportUsingPineLab(totalreportBeans,userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);
                                            // Delegate.ticketFragment.printBillNew(userBean,grandtotalBeans,ratePerUnitRate,rePrintCout,activityName, fromDate,toDate);

                                        }
                                    }
                                }
                            };
                            grandRefTot.observe(DashboardActivity.this,observer);
                            /*grandRefTot.observe(DashboardActivity.this, new Observer<GrandRefundtotalBean>() {
                                @Override
                                public void onChanged(GrandRefundtotalBean grandRefundtotalBeans) {
                                    grandRefTot.removeObserver(this);
                                    StringBuilder builder_grandtotal = new StringBuilder();
                                    if(datamodel.is_asked_report!= 0){
                                        if (grandRefundtotalBeans.getTotalAmount() !=null){
                                            Log.e("refund", String.valueOf(grandRefundtotalBeans.getTotalAmount()));
//                                        Delegate.ticketFragment.printgrandtotal(grandtotalBeans,
                                            builder_grandtotal.append("Total QTY:"+String.valueOf(grandtotalBeans.getVisitorCount())+" \n"+"Amt.  Rs."+String.valueOf(grandtotalBeans.getTotalAmount())+"\n"+
                                                    "Total Refund:"+" Rs."+String.valueOf(grandRefundtotalBeans.getTotalAmount()));
//                                                grandRefundtotalBeans);

                                            Delegate.ticketFragment.printTickets_report(stringBuilder,builder_grandtotal,40,userBean.getLocation_url(),initialpart1,initialpart2);
                                        }
                                        else {
                                            builder_grandtotal.append("Total QTY:"+String.valueOf(grandtotalBeans.getVisitorCount())+" \n"+"Amt.  Rs."+String.valueOf(grandtotalBeans.getTotalAmount())+"\n");
                                            Delegate.ticketFragment.printTickets_report(stringBuilder,builder_grandtotal,32,userBean.getLocation_url(),initialpart1,initialpart2);
//                                        Delegate.ticketFragment.printgrandtotal(grandtotalBeans,null);
                                        }
                                    }
                                }
                            });*/
                        }else{
                            CToast.show(getApplicationContext(),"There is no data.");
                        }
                    }
                });
            }
        });
    }

    private void update(TicketBookingDetails googleAddressBean) {
        ticketBookingDetailsViewModelBean.update(googleAddressBean);
    }

    private void saveBookingDetailsNew() {
        /************ Applied RX Java in android realtime data update   ********************/
        //List<TicketBookingDetails> lstBookingDetails = ticketBookingDetailsViewModelBean.getTicketTypes_withdateNew(1);
        LiveData<List<TicketBookingDetails>> bookingData = ticketBookingDetailsViewModelBean.getTicketTypes_withdate(1);

        bookingData.observe(this, new Observer<List<TicketBookingDetails>>() {

            @Override
            public void onChanged(List<TicketBookingDetails> lstBookingDetails) {
                bookingData.removeObserver(this);
                if(null != lstBookingDetails && lstBookingDetails.size() > 0){
                    disposablesnew.clear();
                    datamodel.ticketBookingDetailsArrayList.removeAll(datamodel.ticketBookingDetailsArrayList);
                    datamodel.ticketBookingDetailsArrayList.addAll(lstBookingDetails);
                    if(datamodel.ticketBookingDetailsArrayList.size() > 0){
                        for(TicketBookingDetails bookingDetails : datamodel.ticketBookingDetailsArrayList){
                            if(null != bookingDetails){
                                TicketBookingDetails bookingResponse = saveBookingDetailsNew(bookingDetails);
                                update(bookingResponse);
                            }
                        }
                    }
                }
            }
        });

//        //if(null != lstBookingDetails && lstBookingDetails.size() > 0) {
//        if(null != lstBookingDetails) {
//            disposablesnew.clear();
//            datamodel.ticketBookingDetailsArrayList.removeAll(datamodel.ticketBookingDetailsArrayList);
//           // datamodel.ticketBookingDetailsArrayList.addAll(lstBookingDetails);
//            if(datamodel.ticketBookingDetailsArrayList.size() > 0){
//                for(TicketBookingDetails bookingDetails : datamodel.ticketBookingDetailsArrayList){
//                    if(null != bookingDetails){
//                        TicketBookingDetails bookingResponse = saveBookingDetailsNew(bookingDetails);
//                        update(bookingResponse);
//                    }
//                }
//            }
//        }
    }

    public TicketBookingDetails saveBookingDetailsNew(TicketBookingDetails bookingDetails) {
        Gson gson = new Gson();
        Log.e("valuesyncing---->",gson.toJson(bookingDetails).toString());

        Root resp = ServiceGenerator.getRequestApi().saveBookingDetailsNew(bookingDetails);
        Log.e("value_return",gson.toJson(resp).toString());
        if(null != resp && resp.getStatus().equals(Constants.SUCCESS)){
            bookingDetails.setIs_synced(1);
            progressStatus += 1;
            unsyncedCount=0;
            Log.e("progressStatus", String.valueOf(progressStatus));
            //  progressBar.setProgress(progressStatus);
            //  tv_progressCount.setText(progressStatus+"/"+unsyncedCount);

        }else{
            bookingDetails.setIs_synced(0);
        }

        return bookingDetails;
    }

    private void saveBookingDetails() {
        /************ Applied RX Java in android realtime data update   ********************/
        LiveData<List<TicketBookingDetails>> bookingData = ticketBookingDetailsViewModelBean.getTicketTypes_withdate(1);

        bookingData.observe(this, new Observer<List<TicketBookingDetails>>() {
            //ticketBookingDetailsViewModelBean.getTicketTypes_withdate(1).observe(this, new Observer<List<TicketBookingDetails>>() {
            @Override
            public void onChanged(List<TicketBookingDetails> ticketBookingDetails) {
                bookingData.removeObserver(this);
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

                                        googleAddressBean.setPos_device_id(pos_device_id);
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
                                if (unsyncedCountRefund!=0){
                                    saveRefundViewmodelDetails();
                                }else{
                                    btnClose.setVisibility(View.VISIBLE);
                                    btnSync.setVisibility(View.GONE);
                                }
                            }
                        });
                    }
                }

                //removeObserver(this);
            }

        });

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
                        //Thread.sleep(delay);
                        Log.d(TAG, "apply: sleeping thread " + Thread.currentThread().getName() + " for " + String.valueOf(delay) + "ms");

                        Log.e("value_return",gson.toJson(root).toString());
                        if(root.getStatus().equals(Constants.SUCCESS)){
                            post.setIs_synced(1);
                            progressStatus += 1;
                            unsyncedCountUpdate -= 1;
                            //unsyncedCount= 0;
                            Log.e("progressStatus", String.valueOf(progressStatus));

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    // Stuff that updates the UI
                                    progressBar.setProgress(progressStatus);
                                    tv_progressCount.setText(progressStatus+"/"+unsyncedCount);
                                    tv_unSyncData.setText(String.valueOf(unsyncedCountUpdate));
                                }
                            });



//                            // Start long running operation in a background thread
//                        new Thread(new Runnable() {
//                            public void run() {
//                                while (progressStatus < unsyncedCount) {
//                                    // Update the progress bar and display the
//                                    //current value in the text view
//                                    handler.post(new Runnable() {
//                                        public void run() {
//                                              progressBar.setProgress(progressStatus);
//                                              tv_progressCount.setText(progressStatus+"/"+unsyncedCount);
//
//                                        }
//                                    });
//                                    try {
//                                        // Sleep for 200 milliseconds.
//                                        Thread.sleep(200);
//                                    } catch (InterruptedException e) {
//                                        e.printStackTrace();
//                                    }
//                                }
//                            }
//                        }).start();

                        }else {
                            post.setIs_synced(0);
                        }
                        return post;
                    }
                })
                .subscribeOn(Schedulers.io());

    }
    private void saveRefundViewmodelDetails() {

        LiveData<List<TicketRefundDetails>> bookingRefundData =  refundViewModelBean.getTicketTypes_withdate(1);

        bookingRefundData.observe(this, new Observer<List<TicketRefundDetails>>() {
            //  refundViewModelBean.getTicketTypes_withdate(1).observe(Delegate.dashboardActivity, new Observer<List<TicketRefundDetails>>() {
            @Override
            public void onChanged(List<TicketRefundDetails> ticketBookingDetails) {
                bookingRefundData.removeObserver(this);
                if (ticketBookingDetails.size() > 0) {
                    //schedule ticket booking dialog after perticluar time
                    disposablesnewrefund.clear();
                    datamodel.ticketRefundDetailsArrayList.removeAll(datamodel.ticketRefundDetailsArrayList);
                    datamodel.ticketRefundDetailsArrayList.addAll(ticketBookingDetails);
                    if (datamodel.ticketRefundDetailsArrayList.size() > 0) {
                        Log.e("TicketBookingDetails", String.valueOf(datamodel.ticketRefundDetailsArrayList.size()));
                        Observable<TicketRefundDetails> taskObservable = Observable // create a new Observable object
                                .fromIterable(datamodel.ticketRefundDetailsArrayList) // apply 'fromIterable' operator
                                .subscribeOn(Schedulers.io()) // designate worker thread (background)
                                .concatMap(new Function<TicketRefundDetails, ObservableSource<TicketRefundDetails>>() {
                                    @Override
                                    public ObservableSource<TicketRefundDetails> apply(TicketRefundDetails googleAddressBean) throws Exception {
                                        Log.e("values_tosync", String.valueOf(googleAddressBean.getIs_synced_refund()) + "-------" + googleAddressBean.getBooking_no() + "---" +
                                                googleAddressBean.getRefund_amt() + "--------" + googleAddressBean.getRefund_time());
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
                                if (googleAddressBean.getIs_synced_refund() != 0) {
                                    updaterefund(googleAddressBean);//update bean class as per search result
                                }
                            }

                            @Override
                            public void onError(Throwable e) {
                                Log.e(TAG, "onError: ", e);
                            }

                            @Override
                            public void onComplete() {
                                btnClose.setVisibility(View.VISIBLE);
                                btnSync.setVisibility(View.GONE);
                            }
                        });
                    }
                }
            }
        });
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
                        //Thread.sleep(delay);
                        Log.d(TAG, "apply: sleeping thread " + Thread.currentThread().getName() + " for " + String.valueOf(delay) + "ms");
                        if(root.getStatus().equals(Constants.SUCCESS)){
                            post.setIs_synced_refund(1);
                            progressStatus += 1;
                            unsyncedCountUpdate -= 1;
                            //unsyncedCount= 0;
                            Log.e("progressStatus", String.valueOf(progressStatus));

                            runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    // Stuff that updates the UI
                                    progressBar.setProgress(progressStatus);
                                    tv_progressCount.setText(progressStatus+"/"+unsyncedCount);
                                    tv_unSyncData.setText(String.valueOf(unsyncedCountUpdate));


                                }
                            });

                        }else {
                            post.setIs_synced_refund(0);
                        }
                        return post;
                    }
                })
                .subscribeOn(Schedulers.io());

    }
    private void updaterefund(TicketRefundDetails googleAddressBean) {
        refundViewModelBean.update(googleAddressBean);
    }

    @Override
    public void onDateSet(DatePicker datePicker, int year, int month, int day) {
        myYear = year;
        myMonth = month+1;
        myday = day;
        Log.e("myMonth", String.valueOf(myMonth));
        if (myMonth<10){
            newMonth = "0"+String.valueOf(myMonth);
        }else{
            newMonth= String.valueOf(myMonth);
        }
        if(myday<10){
            newDay = "0" +String.valueOf(myday);
        }else{

            newDay = String.valueOf(day);
        }

        Calendar c = Calendar.getInstance();
        // c.set(Calendar.HOUR_OF_DAY, 12);
        if (selectDateFrom.equals("fromDate")) {
            hour = 00;
            minute =00;
            second = 00;
        }else{
            hour = c.get(Calendar.HOUR_OF_DAY);
            minute = c.get(Calendar.MINUTE);
            second = c.get(Calendar.SECOND);
        }


        TimePickerDialog timePickerDialog = new TimePickerDialog(DashboardActivity.this, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker timePicker, int hourOfDay, int minute) {
                myHour = hourOfDay;
                myMinute = minute;
                // mySecond = second;
                String current_date = String.format("%d-%s-%s %02d:%02d:%02d", myYear, newMonth, newDay, myHour, myMinute, second);

                if (selectDateFrom.equals("fromDate")) {
                    tv_fromDate.setText(current_date);
                } else {
                    tv_toDate.setText(current_date);

                }
            }
        },hour, minute, true);

        timePickerDialog.show();
    }
}
