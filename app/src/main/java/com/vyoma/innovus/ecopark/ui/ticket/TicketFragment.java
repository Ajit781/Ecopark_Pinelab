package com.vyoma.innovus.ecopark.ui.ticket;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.ftpos.library.smartpos.errcode.ErrCode.ERR_SUCCESS;
import static com.ftpos.library.smartpos.printer.AlignStyle.PRINT_STYLE_CENTER;
import static com.ftpos.library.smartpos.printer.AlignStyle.PRINT_STYLE_LEFT;
import static com.ftpos.library.smartpos.printer.AlignStyle.PRINT_STYLE_RIGHT;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.FragmentTransaction;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eze.api.EzeAPI;
import com.ftpos.apiservice.aidl.printer.StatusPrinter;
import com.ftpos.library.smartpos.buzzer.Buzzer;
import com.ftpos.library.smartpos.crypto.Crypto;
import com.ftpos.library.smartpos.device.Device;
import com.ftpos.library.smartpos.errcode.ErrCode;
import com.ftpos.library.smartpos.icreader.IcReader;
import com.ftpos.library.smartpos.keymanager.KeyManager;
import com.ftpos.library.smartpos.led.Led;
import com.ftpos.library.smartpos.magreader.MagReader;
import com.ftpos.library.smartpos.memoryreader.MemoryReader;
import com.ftpos.library.smartpos.nfcreader.NfcReader;
import com.ftpos.library.smartpos.printer.OnPrinterCallback;
import com.ftpos.library.smartpos.printer.PrintStatus;
import com.ftpos.library.smartpos.printer.Printer;
import com.ftpos.library.smartpos.psamreader.PsamReader;
import com.ftpos.library.smartpos.servicemanager.OnServiceConnectCallback;
import com.ftpos.library.smartpos.servicemanager.ServiceManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.sunmi.peripheral.printer.InnerPrinterCallback;
import com.sunmi.peripheral.printer.InnerPrinterException;
import com.sunmi.peripheral.printer.InnerPrinterManager;
import com.sunmi.peripheral.printer.InnerResultCallback;
import com.sunmi.peripheral.printer.SunmiPrinterService;
import com.sunmi.peripheral.printer.TransBean;
import com.vyoma.innovus.ecopark.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//import javax.net.ssl.KeyManager;

import adapters.TicketTypeRecyclerAdapter;
import data_object.EcoParkModel;
import data_object.Viewmodels.TicketBookingDetailsViewModelBean;
import data_object.Viewmodels.TicketTypesViewModelBean;
import data_object.Viewmodels.UserViewModelBean;
import data_object.bean.GrandRefundtotalBean;
import data_object.bean.GrandtotalBean;
import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.bean.TicketTypeBean;
import data_object.bean.TotalreportBean;
import data_object.bean.UserBean;
import dmax.dialog.SpotsDialog;
import io.reactivex.Observable;
import io.reactivex.disposables.CompositeDisposable;
import it.sephiroth.android.library.numberpicker.NumberPicker;
import shared_pref.SharedStorage;
import utilities.ShowAlertDialog;
import utilities.androidTopSheet.TopSheetBehavior;
import utilities.androidTopSheet.TopSheetDialog;
import utilities.androidTopSheet.TopSheetDialogFragment;
import utilities.async_tasks.AsyncResponse;
import utilities.async_tasks.RemoteAsync;
import utilities.constants.Constants;
import utilities.constants.Urls;
import utilities.eazytap.FloatView;
import utilities.eazytap.PrinterTester;
import utilities.listnerofRecyclerView.CustomItemClickListener;
import utilities.others.CToast;
import utilities.service.Delegate;

public class TicketFragment extends Fragment implements AsyncResponse {

    private TicketViewModel ticketViewModel;
    private RecyclerView rv_ticketType_list;
    private TextView tv_payble_adult, tv_payble_children, tv_payble_total;
    private CheckBox check_pass_VIP_Entry;
    private FloatView floatView;
    private boolean isOutOfPaper = false;
    private NumberPicker numberPicker_adult, numberPicker_children;
    private BottomSheetDialog bottomsheet_ticketDetails;
    private TopSheetDialog topsheet_ticketDetails, topsheet_ticketDetailsForReprint;
    private TopSheetBehavior topSheetBehavior;
    private TicketBookingDetails ticketBookingDetails_forreprint;
    public static final int NOT_FOUND = -1;
    boolean isReprint = false;
    private Button btnRePrint, btnPrint;
    private Button btnOne;
    private Button btnTwo;
    private Button btnThree;
    private Button btnFour;
    private Button btnFive;
    private Button btnSix;
    private Button btnSeven;
    private Button btnEight;
    private Button btnNine;
    private Button btnTen;
    TicketTypeRecyclerAdapter ticketTypeRecyclerAdapter;
    ArrayList<TicketTypeBean> ticketTypeBeanArrayList = new ArrayList<TicketTypeBean>();
    int ticket_price, ticket_qty, opr;
    double amt_payable = 0.0;
    private SpotsDialog progressDialog;
    RemoteAsync remoteAsync;
    private String bookingNumber = "";
    private Integer entry_user;
    private Integer pos_id;
    private String ticket_number;
    String pos_device_code = "";
    private String entry_userName = "";
    String status = "";
    int total_adult = 0;
    int total_child = 0;
    int total_amnt_adlt = 0;
    int total_amnt_chld = 0;
    int reprint_count = 0;
    String VIPCheck = "0";
    private boolean isFooterBatch = false;
    private boolean totalRsPrinted = false;
    private JSONArray footerPrintData = null;
    boolean isPrintingPaused = false;

    List<TotalreportBean> totalreportBeanListForReprint;
    UserBean userBeanForReprint;
    GrandtotalBean grandtotalBeansForReprint;
    String ratePerUnitRateForReprint = "";
    String rePrintCountForReport = "";
    String activityNameForReprint = "";
    String fromDateForReprint = "";
    String toDateForReprint = "";

    public static Messenger mService;
    public static boolean isBound = false;

    private CompositeDisposable disposablesnew = new CompositeDisposable();
    private static final String TAG = "backgroundworkerthread";

    EcoParkModel datamodel = EcoParkModel.getInstance();
    TicketBookingDetailsViewModelBean ticketBookingDetailsViewModelBean;
    TicketTypesViewModelBean ticketTypesViewModelBean;
    UserViewModelBean userViewModelBean;
    private UserBean userBean;
    private Queue<String> printQueue = new LinkedList<>();

    /******** udayama printer *********/
    public static KeyManager keyManager = null;
    public static Led led = null;
    public static Buzzer buzzer = null;
    public static PsamReader psamReader = null;
    public static NfcReader nfcReader = null;
    public static IcReader icReader = null;
    public static MagReader magReader = null;
    public static Printer printer = null;
    public static Device device = null;
    public static Crypto crypto = null;
    public static MemoryReader memoryReader = null;

    Date date = null;

    /******** sunmi printer **********/
    private SunmiPrinterService smsuiservice = null;
    InnerPrinterCallback innerPrinterCallback;

    private Context mContext;
    // pax initialization code// pax initialization code

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        Log.e("!!!REPRINT_CHECK!!!", "onCreateView STARTED");
        ticketViewModel = ViewModelProviders.of(getActivity()).get(TicketViewModel.class);

        View root = inflater.inflate(R.layout.fragment_ticket, container, false);
        rv_ticketType_list = root.findViewById(R.id.rv_ticketType_list);
        Delegate.ticketFragment = this;
        // getTicketTypeList();
        floatView = FloatView.getInstance(getActivity());

        /******** sunmi printer initialization **********/
        try {
            innerPrinterCallback = new InnerPrinterCallback() {
                @Override
                protected void onConnected(SunmiPrinterService service) {
                    // here namely to obtain the remote service interface handle after the
                    smsuiservice = service;
                }

                @Override
                protected void onDisconnected() {
                    // when the service exception is disconnected, this method will be called back
                    smsuiservice = null;
                }
            };
            InnerPrinterManager.getInstance().bindService(getActivity(), innerPrinterCallback);
        } catch (InnerPrinterException e) {
            e.printStackTrace();
        }
        String dateTime[] = getDateTime();
        // try {
        // date = new SimpleDateFormat("yyyy-MM-dd").parse(dateTime[0]);
        // } catch (ParseException e) {
        // Log.e("Exception: ", e.toString());
        // }
        try {
            if (dateTime[0] != null && !dateTime[0].isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                date = sdf.parse(dateTime[0]);
                Log.e("Date", String.valueOf(date));
            } else {
                Log.e("Date", "Input date string is null or empty");
            }
        } catch (ParseException e) {
            Log.e("Date", "Date parsing failed: " + e.getMessage());
        }
        // initalizePaxAPI();
        initalizePineLab();

        /******** udayama printer *********/
        mContext = getActivity();
        try {
            ServiceManager.bindPosServer(getActivity(), new OnServiceConnectCallback() {

                @Override
                public void onSuccess() {
                    led = Led.getInstance(mContext);
                    buzzer = Buzzer.getInstance(mContext);
                    psamReader = PsamReader.getInstance(mContext);
                    nfcReader = NfcReader.getInstance(mContext);
                    icReader = IcReader.getInstance(mContext);
                    magReader = MagReader.getInstance(mContext);
                    printer = Printer.getInstance(mContext);
                    device = Device.getInstance(mContext);
                    crypto = Crypto.getInstance(mContext);
                    memoryReader = MemoryReader.getInstance(mContext);

                    keyManager = KeyManager.getInstance(mContext);
                    String packageName = getActivity().getPackageName();

                    // After connecting to the Service, it must be called once to init the
                    // KeyManager, no need to call repeatedly
                    int ret = keyManager.setKeyGroupName(packageName);
                    if (ret != ERR_SUCCESS) {
                        logMsg("setKeyGroupName(" + packageName + String.format(")failed,  errCode =0x%x", ret));
                    }
                }

                @Override
                public void onFail(int var1) {
                    Log.e("binding", "onFail");
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        ticketBookingDetailsViewModelBean = ViewModelProviders.of(Delegate.ticketFragment)
                .get(TicketBookingDetailsViewModelBean.class);
        ticketTypesViewModelBean = ViewModelProviders.of(Delegate.ticketFragment).get(TicketTypesViewModelBean.class);
        userViewModelBean = ViewModelProviders.of(Delegate.ticketFragment).get(UserViewModelBean.class);
        userViewModelBean.getAllNotes().observe(Delegate.ticketFragment.getViewLifecycleOwner(),
                new Observer<List<UserBean>>() {
                    @Override
                    public void onChanged(List<UserBean> userBeans) {
                        if (userBeans.size() > 0) {
                            entry_user = userBeans.get(0).getAgent_id();
                            pos_device_code = userBeans.get(0).getPos_code();
                            entry_userName = userBeans.get(0).getAgent_full_name();
                            pos_id = userBeans.get(0).getPos_id();
                            userBean = userBeans.get(0);
                            getAllActivityDetails();
                        }
                    }
                });

        // === MIDNIGHT REPRINT COUNT RESET LOGIC (Bina kisi miss ke) ===

        // 1. Aaj ki date fixed format mein nikal lo (12h/24h setting se ye nahi badlega)
        SimpleDateFormat sdfInternal = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String todayDateStr = sdfInternal.format(new Date());

        // 2. Storage se data uthao (Don't change these keys, use them in DashboardActivity too)
        String savedReprintCount = SharedStorage.getValue(getActivity(), "reprint_count");
        String lastResetDate = SharedStorage.getValue(getActivity(), "reprint_last_reset_date");

        // Reset Logic:
        if (lastResetDate == null || !lastResetDate.equals(todayDateStr)) {
            // Matlab tarikh badal chuki hai ya pehli baar setup ho raha hai
            reprint_count = 0;
            SharedStorage.setValue(getActivity(), "reprint_count", "0");
            SharedStorage.setValue(getActivity(), "reprint_last_reset_date", todayDateStr);
            Log.e("REPRINT_DEBUG", "Fragment onCreateView ne reset kiya (Screen Load case)");
             Log.e("!!!REPRINT_CHECK!!!", "MIDNIGHT RESET EXECUTED: Count 0 for " + todayDateStr);
        } else {
            // Wahi din hai, storage se purana count loading
            if (savedReprintCount != null && !savedReprintCount.trim().isEmpty()) {
                try {
                    reprint_count = Integer.parseInt(savedReprintCount);
                    Log.e("!!!REPRINT_CHECK!!!", "TODAY'S COUNT LOADED: " + reprint_count);
                } catch (NumberFormatException e) {
                    reprint_count = 0; // Backup safety
                }
            } else {
                reprint_count = 0;
            }
        }

        return root;
    }

    private void checkMidnightResetAndReloadCount() {
        Context context = getContext();
        if (context == null) {
            Log.e("REPRINT_SYNC", "Context is null, skipping reset check.");
            return;
        }

        try {
            // 1. Date Format: Locale.US sabse zaruri hai production mein
            // Taaki numbers hamesha 0-9 mein aayein (Arabic/Hindi numbers na aayein)
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String todayDateStr = sdf.format(new Date());

            // 2. Storage se purani reset date uthao
            String lastResetDate = SharedStorage.getValue(context, "reprint_last_reset_date");

            // 3. COMPARISON LOGIC (The Bulletproof Part)
            if (lastResetDate == null || lastResetDate.isEmpty() || !lastResetDate.equals(todayDateStr)) {

                // --- CASE: DATE CHANGE HUI HAI (MIDNIGHT HIT) ---
                reprint_count = 0;
                SharedStorage.setValue(context, "reprint_count", "0");
                SharedStorage.setValue(context, "reprint_last_reset_date", todayDateStr);
                Log.e("REPRINT_DEBUG", "Button Click Function ne reset kiya (Active User case)");
                Log.d("REPRINT_SYNC", "Midnight Reset Done. New Date: " + todayDateStr);

            } else {

                // --- CASE: WAHI DIN HAI (SYNC VARIABLE WITH STORAGE) ---
                String savedCountStr = SharedStorage.getValue(context, "reprint_count");

                if (savedCountStr != null && !savedCountStr.trim().isEmpty()) {
                    try {
                        // Extra Space trim karke parse karo safety ke liye
                        reprint_count = Integer.parseInt(savedCountStr.trim());
                    } catch (NumberFormatException nfe) {
                        Log.e("REPRINT_SYNC", "Invalid count in storage, defaulting to 0");
                        reprint_count = 0;
                        SharedStorage.setValue(context, "reprint_count", "0");
                    }
                } else {
                    reprint_count = 0;
                }
                Log.d("REPRINT_SYNC", "Same day. Loaded Count: " + reprint_count);
            }
        } catch (Exception e) {
            // Production mein exception catch karna zaruri hai taaki app crash na ho
            Log.e("REPRINT_SYNC", "Critical error in reset function: " + e.getMessage());
        }
    }

    // initialising pine lab
    private void initalizePineLab() {

        Intent intent = new Intent();
        intent.setAction("com.pinelabs.masterapp.SERVER");
        intent.setPackage("com.pinelabs.masterapp");
        getActivity().bindService(intent, connection, BIND_AUTO_CREATE);

    }

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mService = new Messenger(service);
            isBound = true;
            Log.d("tag", "connected");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mService = null;
            isBound = false;
            Log.e("tag", "disconnected");
        }
    };

    private void initalizePaxAPI() {
        // Debug Key

        JSONObject jsonRequest = new JSONObject();
        try {
            jsonRequest.put("demoAppKey", "a8b2bcdd-0a39-497e-9a41-73d68a77ffa7");

            // jsonRequest.put("prodAppKey","F6E5395E-E403-4925-A823-E63FF494DBDA");
            jsonRequest.put("prodAppKey", "a8b2bcdd-0a39-497e-9a41-73d68a77ffa7");
            jsonRequest.put("prodAppKey", "");
            jsonRequest.put("merchantName", "VYOMA_INNOVUS_GLOBEL_PVT");
            // jsonRequest.put("userName",SharedStorage.getValue(getApplicationContext(),"Userame"));
            jsonRequest.put("userName", "9836700645");
            jsonRequest.put("currencyCode", "INR");
            jsonRequest.put("appMode", "PROD");
            jsonRequest.put("captureSignature", "false");
            jsonRequest.put("prepareDevice", "false");

            Log.e("request_init", jsonRequest.toString());
            // EzeApi initialization
            EzeAPI.initialize(getActivity(), 10001, jsonRequest);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // JSONObject jsonRequest = new JSONObject();
        // try {
        // jsonRequest.put("demoAppKey","f95df7fe-9088-4fac-92f2-5db99792af53");
        ////
        // //jsonRequest.put("prodAppKey","F6E5395E-E403-4925-A823-E63FF494DBDA");
        // jsonRequest.put("prodAppKey","f95df7fe-9088-4fac-92f2-5db99792af53");
        //// jsonRequest.put("prodAppKey","");
        // jsonRequest.put("merchantName","VYOMA INNOVUS");
        // //jsonRequest.put("userName",SharedStorage.getValue(getApplicationContext(),"Userame"));
        // jsonRequest.put("userName","1000010123");
        // jsonRequest.put("currencyCode","INR");
        // jsonRequest.put("appMode","PROD");
        // jsonRequest.put("captureSignature","false");
        // jsonRequest.put("prepareDevice","false");
        //
        // Log.e("request_init",jsonRequest.toString());
        // // EzeApi initialization
        // EzeAPI.initialize(this, REQUEST_CODE_INITIALIZE, jsonRequest);
        // } catch (JSONException e) {
        // e.printStackTrace();
        // }
    }

    // this method is for getting Special Pass list
    public void getAllActivityDetails() {
        start_progress_dialog();
        Urls Urls = new Urls();
        String start_parking_url = Urls.getAllActivityDetails;
        remoteAsync = new RemoteAsync(start_parking_url);
        remoteAsync.type = RemoteAsync.GETALLACTIVITYDETAILS;
        remoteAsync.delegate = this;

        String urlParams = "";
        try {
            urlParams = "PosID=" + URLEncoder.encode(String.valueOf(pos_id), "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
        }
        remoteAsync.execute(urlParams);
        Log.e("params>>", urlParams);
    }

    void start_progress_dialog() {
        try {
            progressDialog = new SpotsDialog(getActivity(), R.style.CustomWaitDialog);
            progressDialog.setCancelable(false);
            progressDialog.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void stop_progress_dialog() {
        if (progressDialog != null) {
            try {
                progressDialog.dismiss();
                progressDialog = null;
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    @SuppressLint("NewApi")
    private void getTicketTypeList() {

        // surveyTypeBeanArrayList.add(new SurveyTypeBean(5, 0,
        // getResources().getString(R.string.polygonDataCollection)));

        if (datamodel.ticketTypeBeanArrayList.size() > 0) {
            rv_ticketType_list.setVisibility(View.VISIBLE);
            // rv_ticketType_list.resetPivot();
            rv_ticketType_list.removeAllViews();
            RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getActivity(), 2);
            rv_ticketType_list.setLayoutManager(mLayoutManager);
            rv_ticketType_list.hasFixedSize();
            // rv_ticketType_list.addItemDecoration(new GridSpacingItemDecoration(2, 10,
            // true));
            // rv_ticketType_list.setItemAnimator(new DefaultItemAnimator());
            ticketTypeRecyclerAdapter = new TicketTypeRecyclerAdapter(datamodel.ticketTypeBeanArrayList,
                    getActivity(), new CustomItemClickListener() {
                @Override
                public void onItemClick(View v, int position) {
                    if (datamodel.isOutOfPaper) {
                        datamodel.isOutOfPaper = false;
                        final AlertDialog alertDialog = new AlertDialog.Builder(
                                getActivity()).create();

                        LayoutInflater inflater = getLayoutInflater();
                        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                        alertDialog.setView(dialogView);
                        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                        heading.setText(R.string.app_name);
                        msg_txt.setText("Out of Paper");
                        btnOk.setText(getResources().getString(R.string.rePrint));
                        btnOk.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                alertDialog.dismiss();
                                reprint_count = reprint_count + 1;
                                SharedStorage.setValue(getActivity(), "reprint_count",
                                        String.valueOf(reprint_count));
                                SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                        String.valueOf(System.currentTimeMillis()));
                                Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                                printBillnew(topsheet_ticketDetails, ticketBookingDetails_forreprint);

                                // try {
                                // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
                                // } catch (Exception e) {
                                //
                                // e.printStackTrace();
                                //
                                // }
                            }
                        });
                        // Animate alert dialog box
                        androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                        ft.setCustomAnimations(android.R.animator.fade_in,
                                android.R.animator.fade_out);
                        // Showing Alert Message
                        alertDialog.show();
                        alertDialog.setCancelable(false);
                    } else {
                        // openTicketBottomsheet(datamodel.ticketTypeBeanArrayList.get(position));
                        openTicketTopsheet(datamodel.ticketTypeBeanArrayList.get(position));
                    }

                }
            });
            rv_ticketType_list.invalidate();
            ticketTypeRecyclerAdapter.notifyItemRangeChanged(0, datamodel.ticketTypeBeanArrayList.size());
            rv_ticketType_list.setAdapter(ticketTypeRecyclerAdapter);
            ticketTypeRecyclerAdapter.notifyDataSetChanged();
        } else {
            rv_ticketType_list.setVisibility(View.GONE);
        }

    }

    @SuppressLint("NewApi")
    private void openTicketTopsheet(TicketTypeBean ticketTypeBean) {
        isReprint = false;
        topsheet_ticketDetails = new TopSheetDialog(getActivity());

        View sheetView = getLayoutInflater().inflate(R.layout.content_bottomsheet_ticket_countlayout, null);

        // numberPicker_adult = (NumberPicker)
        // sheetView.findViewById(R.id.numberPicker_adult);
        // numberPicker_children = (NumberPicker)
        // sheetView.findViewById(R.id.numberPicker_children);
        // LinearLayout ll_amt_payable_children = (LinearLayout)
        // sheetView.findViewById(R.id.ll_amt_payable_children);
        LinearLayout ll_amt_payable_adult = (LinearLayout) sheetView.findViewById(R.id.ll_amt_payable_adult);
        tv_payble_adult = (TextView) sheetView.findViewById(R.id.tv_payble_adult);
        // tv_payble_children = (TextView)
        // sheetView.findViewById(R.id.tv_payble_children);
        check_pass_VIP_Entry = (CheckBox) sheetView.findViewById(R.id.check_pass_VIP_Entry);
        LinearLayout ll_total_payable_ = (LinearLayout) sheetView.findViewById(R.id.ll_total_payable_);
        tv_payble_total = (TextView) sheetView.findViewById(R.id.tv_payble_total);
        btnPrint = (Button) sheetView.findViewById(R.id.btnPrint);
        btnRePrint = (Button) sheetView.findViewById(R.id.btnRePrint);
        btnOne = (Button) sheetView.findViewById(R.id.button1);
        btnTwo = (Button) sheetView.findViewById(R.id.button2);
        btnThree = (Button) sheetView.findViewById(R.id.button3);
        btnFour = (Button) sheetView.findViewById(R.id.button4);
        btnFive = (Button) sheetView.findViewById(R.id.button5);
        btnSix = (Button) sheetView.findViewById(R.id.button6);
        btnSeven = (Button) sheetView.findViewById(R.id.button7);
        btnEight = (Button) sheetView.findViewById(R.id.button8);
        btnNine = (Button) sheetView.findViewById(R.id.button9);
        btnTen = (Button) sheetView.findViewById(R.id.button10);

        btnOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(1, ticketTypeBean);
                btnOne.setBackgroundColor(Color.GREEN);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(2, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundColor(Color.GREEN);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(3, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundColor(Color.GREEN);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnFour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(4, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundColor(Color.GREEN);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnFive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(5, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundColor(Color.GREEN);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnSix.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(6, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundColor(Color.GREEN);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnSeven.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(7, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundColor(Color.GREEN);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnEight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(8, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundColor(Color.GREEN);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnNine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(9, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundColor(Color.GREEN);
                btnTen.setBackgroundResource(android.R.drawable.btn_default);
            }
        });

        btnTen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setTotalPayable(10, ticketTypeBean);
                btnOne.setBackgroundResource(android.R.drawable.btn_default);
                btnTwo.setBackgroundResource(android.R.drawable.btn_default);
                btnThree.setBackgroundResource(android.R.drawable.btn_default);
                btnFour.setBackgroundResource(android.R.drawable.btn_default);
                btnFive.setBackgroundResource(android.R.drawable.btn_default);
                btnSix.setBackgroundResource(android.R.drawable.btn_default);
                btnSeven.setBackgroundResource(android.R.drawable.btn_default);
                btnEight.setBackgroundResource(android.R.drawable.btn_default);
                btnNine.setBackgroundResource(android.R.drawable.btn_default);
                btnTen.setBackgroundColor(Color.GREEN);
            }
        });
        // numberPicker_adult.resetPivot();
        // numberPicker_children.resetPivot();

        // numberPicker_adult.setMaxValue(10);
        // numberPicker_adult.setMinValue(0);
        // numberPicker_adult.setProgress(0);

        // numberPicker_children.setMaxValue(10);
        // numberPicker_children.setMinValue(0);
        // numberPicker_children.setProgress(0);

        total_adult = 0;
        total_amnt_adlt = 0;
        total_amnt_chld = 0;
        VIPCheck = "0";

        tv_payble_adult.setText(getResources().getString(R.string.adult) + "  "
                + String.valueOf(ticketTypeBean.getFare_adult()) + "X" + total_adult + "= " + total_amnt_adlt);
        // tv_payble_children.setText(getResources().getString(R.string.children)+"
        // "+String.valueOf(ticketTypeBean.getFare_child())+"X"+total_child+"=
        // "+total_amnt_chld);
        if (VIPCheck.equals("0")) {

            tv_payble_total.setText(String.valueOf(total_amnt_adlt + total_amnt_chld));

        } else {
            tv_payble_total.setText(String.valueOf(total_amnt_adlt + total_amnt_chld));

        }

        /*
         * numberPicker_adult.setNumberPickerChangeListener(new
         * NumberPicker.OnNumberPickerChangeListener() {
         * numberPicker_adult.setNumberPickerChangeListener(new
         * NumberPicker.OnNumberPickerChangeListener() {
         * final InputMethodManager imm = (InputMethodManager)
         * getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
         * numberPicker_adult.setNumberPickerChangeListener(new
         * NumberPicker.OnNumberPickerChangeListener() {
         *
         *
         * @Override
         * public void onProgressChanged(@NonNull NumberPicker numberPicker, int i,
         * boolean b) {
         * if(b){
         *
         * Log.e("b", String.valueOf(b));
         * total_adult = numberPicker.getProgress();
         * Log.e("total_adult==", String.valueOf(total_adult));
         * Log.e("total_child==", String.valueOf(total_child));
         * Log.e("total_amnt_adlt==", String.valueOf(total_amnt_adlt));
         * Log.e("total_amnt_chld==", String.valueOf(total_amnt_chld));
         * // total_amnt_adlt =
         * (ticketTypeBean.getFare_adult()*total_adult)+total_amnt_chld;
         * if (VIPCheck.equals("0")){
         * total_amnt_adlt = (ticketTypeBean.getFare_adult()*total_adult);
         * tv_payble_total.setText(String.valueOf(total_amnt_adlt+total_amnt_chld));
         * tv_payble_adult.setText(getResources().getString(R.string.adult)+"  "+String.
         * valueOf(ticketTypeBean.getFare_adult())+"X"+total_adult+"= "+total_amnt_adlt)
         * ;
         * tv_payble_children.setText(getResources().getString(R.string.children)+"  "
         * +String.valueOf(ticketTypeBean.getFare_child())+"X"+total_child+"= "
         * +total_amnt_chld);
         *
         * }else{
         * total_amnt_adlt = 0;
         * tv_payble_total.setText(String.valueOf(total_amnt_adlt));
         * tv_payble_adult.setText(getResources().getString(R.string.adult)+"  "+String.
         * valueOf(0)+"X"+total_adult+"= "+total_amnt_adlt);
         * tv_payble_children.setText(getResources().getString(R.string.children)+"  "
         * +String.valueOf(0)+"X"+total_child+"= "+total_amnt_chld);
         *
         * }
         * sheetView.findViewById(R.id.numberPicker_adult).requestFocusFromTouch();
         * imm.hideSoftInputFromWindow(numberPicker_adult.getWindowToken(), 0);
         * // Log.e("total_adult", String.valueOf(total_adult));
         * // Log.e("Total Amt_adult", String.valueOf(total_amnt_adlt));
         * }
         * }
         *
         * @Override
         * public void onStopTrackingTouch(@NotNull NumberPicker numberPicker) {
         * }
         *
         * @Override
         * public void onStartTrackingTouch(@NotNull NumberPicker numberPicker) {
         * }
         *
         * });
         *
         * numberPicker_children.setNumberPickerChangeListener(new
         * NumberPicker.OnNumberPickerChangeListener() {
         *
         * @Override
         * public void onProgressChanged(@NonNull NumberPicker numberPicker, int i,
         * boolean b) {
         * if(b){
         * total_child = numberPicker.getProgress();
         * // total_amnt_chld =
         * (ticketTypeBean.getFare_child()*total_child)+total_amnt_adlt;
         *
         * if (VIPCheck.equals("0")){
         * total_amnt_chld = (ticketTypeBean.getFare_child()*total_child);
         * tv_payble_total.setText(String.valueOf(total_amnt_adlt+total_amnt_chld));
         * tv_payble_adult.setText(getResources().getString(R.string.adult)+"  "+String.
         * valueOf(ticketTypeBean.getFare_adult())+"*"+total_adult+"= "+total_amnt_adlt)
         * ;
         * tv_payble_children.setText(getResources().getString(R.string.children)+"  "
         * +String.valueOf(ticketTypeBean.getFare_child())+"*"+total_child+"= "
         * +total_amnt_chld);
         *
         * }else{
         * total_amnt_chld = 0;
         * tv_payble_total.setText(String.valueOf(total_amnt_chld));
         * tv_payble_adult.setText(getResources().getString(R.string.adult)+"  "+String.
         * valueOf(0)+"*"+total_adult+"= "+total_amnt_adlt);
         * tv_payble_children.setText(getResources().getString(R.string.children)+"  "
         * +String.valueOf(0)+"*"+total_child+"= "+total_amnt_chld);
         *
         * }
         *
         * Log.e("Total Amt_chlders", String.valueOf(total_amnt_chld));
         * }
         * }
         *
         * @Override
         * public void onStartTrackingTouch(@NonNull NumberPicker numberPicker) {
         *
         * }
         *
         * @Override
         * public void onStopTrackingTouch(@NonNull NumberPicker numberPicker) {
         *
         * }
         * });
         */

        check_pass_VIP_Entry.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    VIPCheck = "1";
                    total_amnt_adlt = 0;
                    total_amnt_chld = 0;
                    tv_payble_total.setText(String.valueOf(0));
                    tv_payble_adult.setText(getResources().getString(R.string.adult) + "  " + String.valueOf(0) + "*"
                            + total_adult + "= " + total_amnt_adlt);
                    // tv_payble_children.setText(getResources().getString(R.string.children)+"
                    // "+String.valueOf(0)+"*"+total_child+"= "+total_amnt_chld);

                } else {
                    VIPCheck = "0";
                    total_amnt_adlt = (ticketTypeBean.getFare_adult() * total_adult);
                    tv_payble_total.setText(String.valueOf(total_amnt_adlt + total_amnt_chld));
                    tv_payble_adult.setText(getResources().getString(R.string.adult) + "  "
                            + String.valueOf(ticketTypeBean.getFare_adult()) + "X" + total_adult + "= "
                            + total_amnt_adlt);
                    // tv_payble_children.setText(getResources().getString(R.string.children)+"
                    // "+String.valueOf(ticketTypeBean.getFare_child())+"X"+total_child+"=
                    // "+total_amnt_chld);
                }
            }
        });

        btnRePrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkMidnightResetAndReloadCount();
                // printTickets(ticketBookingDetails_forreprint);
                isReprint = true;
                // printEazytapBillUsingSDK(topsheet_ticketDetails,
                // ticketBookingDetails_forreprint);
                printRecieptUsingPineLab(topsheet_ticketDetails, ticketBookingDetails_forreprint);
                // printBillnew(topsheet_ticketDetails,ticketBookingDetails_forreprint);
            }
        });
        btnPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkMidnightResetAndReloadCount();
                isReprint = false;
                String dateTime[] = getDateTime();
                try {
                    if (dateTime[0] != null && !dateTime[0].isEmpty()) {
                        // SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                        // date = sdf.parse(dateTime[0]);
                        // Log.e("Date", String.valueOf(date));

                        // start_progress_dialog();
                        // if((total_adult>0)||(check_pass_VIP_Entry.isChecked())){

                        if (total_adult > 0) {
                            btnPrint.setEnabled(false);
                            btnPrint.setText("PRINTING");
                            btnPrint.setBackgroundColor(Color.RED);

                            int totalamt = total_amnt_adlt + total_amnt_chld;

                            // int visitor_count =
                            // numberPicker_adult.getStepSize()+numberPicker_children.getStepSize();

                            long millis = System.currentTimeMillis();

                            // Divide millis by 1000 to get the number of seconds.

                            long seconds = millis / 1000;
                            bookingNumber = pos_device_code + "-" + insertString(String.valueOf(seconds),
                                    "-", 4);
                            ticket_number = getTicketNumber();

                            Log.e("ticket_number", String.valueOf(ticket_number));
                            TicketBookingDetails ticketBookingDetails = new TicketBookingDetails();
                            ticketBookingDetails.setBooking_no(bookingNumber);
                            ticketBookingDetails.setActivity_id(ticketTypeBean.getActivity_id());
                            ticketBookingDetails.setActivity_fare_adult(ticketTypeBean.getFare_adult());
                            ticketBookingDetails.setActivity_fare_child(ticketTypeBean.getFare_child());
                            ticketBookingDetails.setVisitor_count_adult(total_adult);
                            ticketBookingDetails.setActivity_name(ticketTypeBean.getActivity_name());
                            ticketBookingDetails.setVisitor_count_child(total_child);
                            ticketBookingDetails.setShow_time(ticketTypeBean.getShow_time());
                            ticketBookingDetails.setFooter_message(ticketTypeBean.getFooter_message());
                            ticketBookingDetails.setReprint_count(reprint_count);
                            ticketBookingDetails.setPos_id(pos_id);
                            ticketBookingDetails.setEntry_user(entry_user);
                            ticketBookingDetails.setTotal_amt(totalamt);
                            ticketBookingDetails.setIs_synced(0);
                            ticketBookingDetails.setIs_vip(Integer.parseInt(VIPCheck));
                            ticketBookingDetails.setBooking_date(dateTime[0]);
                            ticketBookingDetails.setBooking_time(dateTime[0] + " " + dateTime[2]);
                            ticketBookingDetails.setTime_of_booking(dateTime[1]);
                            Log.e("Reprint count", String.valueOf(reprint_count));

                            try {
                                ticketBookingDetailsViewModelBean.insert(ticketBookingDetails);
                                datamodel.is_asked_report = 0;
                                datamodel.is_asked_refund = 0;
                                ticketBookingDetails_forreprint = ticketBookingDetails;
                                datamodel.ticketBookingDetails_forreprint = ticketBookingDetails;

                                // printTickets(ticketBookingDetails);

                                // printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails);
                                printRecieptUsingPineLab(topsheet_ticketDetails, ticketBookingDetails);
                                // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
                                // bottomsheet_ticketDetails.dismiss();

                                total_adult = 0;
                                total_child = 0;
                                total_amnt_adlt = 0;
                                total_amnt_chld = 0;

                                Log.e("total_adult", String.valueOf(total_adult));
                                Log.e("total_child", String.valueOf(total_child));
                                Log.e("total_amnt_adlt", String.valueOf(total_amnt_adlt));
                                Log.e("total_amnt_chld", String.valueOf(total_amnt_chld));
                                Log.e("BookingId", bookingNumber);
                                reset_fields(ticketTypeBean, total_adult, total_child, total_amnt_adlt,
                                        total_amnt_chld);

                            } catch (Exception e) {
                                Log.e("Exception:", e.toString());
                            }

                        } else {
                            ShowAlertDialog.showAlertDialogFailure(getActivity(),
                                    getResources().getString(R.string.validate_ticket));
                        }
                    } else {
                        Log.e("Date", "Input date string is null or empty");
                        CToast.show(getActivity(), "Please try again");
                        topsheet_ticketDetails.dismiss();
                    }
                } catch (Exception e) {
                    Log.e("Date", "Date parsing failed: " + e.getMessage());
                    CToast.show(getActivity(), "Please try again");
                    topsheet_ticketDetails.dismiss();
                }

            }
        });

        topsheet_ticketDetails.setContentView(sheetView);
        TopSheetBehavior<View> topSheetBehavior = TopSheetBehavior.from((View) sheetView.getParent());
        topSheetBehavior.setState(TopSheetBehavior.STATE_EXPANDED);
        topSheetBehavior.setHideable(false);
        topSheetBehavior.setPeekHeight(getWindowHeight());
        topSheetBehavior.setSkipCollapsed(false);
        topsheet_ticketDetails.show();

    }

    // Calculates window height for fullscreen use
    private int getWindowHeight() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((Activity) requireContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;

    }

    @SuppressLint("NewApi")
    private void reset_fields(TicketTypeBean ticketTypeBean, int total_adult, int total_child, int total_amnt_adlt,
                              int total_amnt_chld) {
        isReprint = false;
        tv_payble_adult.setText(
                getResources().getString(R.string.adult) + "  " + String.valueOf(ticketTypeBean.getFare_adult()) + "X"
                        + this.total_adult + "= " + this.total_amnt_adlt);

        // tv_payble_children.setText(getResources().getString(R.string.children)+"
        // "+String.valueOf(ticketTypeBean.getFare_child())+"X"+ this.total_child +"= "+
        // this.total_amnt_chld);

        tv_payble_total.setText(String.valueOf(total_amnt_adlt + total_amnt_chld));

        // bottomsheet_ticketDetails.dismiss();
        // topsheet_ticketDetails.dismiss();

        check_pass_VIP_Entry.setChecked(false);
        VIPCheck = "0";
        try {
            // numberPicker_adult.resetPivot();
            // numberPicker_children.resetPivot();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String insertString(
            String originalString,
            String stringToBeInserted,
            int index) {

        // Create a new string
        String newString = new String();

        for (int i = 0; i < originalString.length(); i++) {

            // Insert the original string character
            // into the new string
            newString += originalString.charAt(i);

            if (i == index) {

                // Insert the string to be inserted
                // into the new string
                newString += stringToBeInserted;
            }
        }

        // return the modified String
        return newString;
    }

    private void setTotalPayable(Integer iCount, TicketTypeBean ticketTypeBean) {
        try {
            total_adult = iCount;

            if (VIPCheck.equals("0")) {
                total_amnt_adlt = (ticketTypeBean.getFare_adult() * total_adult);
                tv_payble_total.setText(String.valueOf(total_amnt_adlt + total_amnt_chld));
                tv_payble_adult.setText(getResources().getString(R.string.adult) + "  "
                        + String.valueOf(ticketTypeBean.getFare_adult()) + "X" + total_adult + "= " + total_amnt_adlt);
            } else {
                total_amnt_adlt = 0;
                tv_payble_total.setText(String.valueOf(total_amnt_adlt));
                tv_payble_adult.setText(getResources().getString(R.string.adult) + "  " + String.valueOf(0) + "X"
                        + total_adult + "= " + total_amnt_adlt);
                tv_payble_adult.setText(getResources().getString(R.string.adult) + "  " + String.valueOf(0) + "X"
                        + total_adult + "= " + total_amnt_adlt);
            }

            Log.e("total_adult", String.valueOf(total_adult));
            Log.e("Total Amt_adult", String.valueOf(total_amnt_adlt));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void printTickets(TicketBookingDetails ticketBookingDetails) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                PrintStatus printStatus = new PrintStatus();
                if (ret != ERR_SUCCESS) {

                    logMsg_for_lowbattery(getResources().getString(R.string.lowbattery));

                    // if (ret==ErrCode.ERR_BT_DISCONNECT_ERR){
                    //
                    // logMsg_for_lowbattery(getResources().getString(R.string.lowbattery));
                    // }
                    // logMsg("open failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    // logMsgfail("open failed"+ String.format(" errCode = 0x%x\n" , ret) );

                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    // logMsg("startCaching failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgfail("startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                ret = printer.getStatus(printStatus);
                if (ret != ERR_SUCCESS) {
                    // logMsg("getStatus failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgfail("getStatus failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                Log.e("booking no:", String.valueOf(ret) + "-------" + ticketBookingDetails.getBooking_no() + "---" +
                        ticketBookingDetails.getActivity_name() + "--------" + ticketBookingDetails.getTotal_amt());

                logMsg("battery = " + printStatus.getmIsLowBattery() + "\n");
                logMsg("Temperature = " + printStatus.getmTemperature() + "\n");
                if (printStatus.getmIsLowBattery() != 0) {
                    logMsg_for_lowbattery(getResources().getString(R.string.lowbattery));
                    return;
                }
                // if(printStatus.getmTemperature() !=0){
                // logMsg_for_lowbattery(getResources().getString(R.string.temperaturehigh));
                // return;
                // }

                if (printStatus.getmIsHavePaper() != null) {
                    if (!printStatus.getmIsHavePaper()) {
                        logMsgfail(
                                "No paper found please add paper to print." + String.format(" errCode = 0x%x\n", ret));
                        return;
                    }
                }

                if (userBean.getLocation_name() != null) {
                    if (!userBean.getLocation_name().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_name(), 28, 1, true);

                    }
                }
                if (userBean.getLocation_address() != null) {
                    if (!userBean.getLocation_address().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_address(), 22, 1, true);

                    }
                }

                // printcustomnewpos(ret,"INDEPENDENCE MUSEUM",28,1,true);
                // printcustomnewpos(ret,"ALIPORE ,KOLKATA",22,1,true);
                String heading_activity = "";
                if (ticketBookingDetails.getActivity_name().contains("LIGHT")) {
                    // heading_activity = removeLastChar(ticketBookingDetails.getActivity_name());
                    heading_activity = ticketBookingDetails.getActivity_name();
                } else {
                    heading_activity = ticketBookingDetails.getActivity_name();
                }
                printcustomnewpos(ret, heading_activity, 20, 1, true);

                if (userBean.getLocation_gst() != null) {
                    if (!userBean.getLocation_gst().trim().equals("")) {
                        printcustomnewpos(ret,
                                userBean.getLocation_gst() + " \n" + "B.No :" + ticketBookingDetails.getBooking_no(),
                                18, 1, true);
                    } else {
                        printcustomnewpos(ret, "B.No :" + ticketBookingDetails.getBooking_no(), 20, 1, true);
                    }
                } else {
                    printcustomnewpos(ret, "B.No :" + ticketBookingDetails.getBooking_no(), 20, 1, true);
                }

                printcustomnewpos(ret, "Ticket Number : " + ticket_number, 20, 1, true);

                if (ticketBookingDetails.getShow_time() == null) {
                    printcustomnewpos(ret, "CheckIn Time : " + ticketBookingDetails.getBooking_time() + "\n", 23, 1,
                            true);
                } else if (ticketBookingDetails.getShow_time().equals("")) {
                    printcustomnewpos(ret, "CheckIn Time : " + ticketBookingDetails.getBooking_time() + "\n", 23, 1,
                            true);

                } else {
                    printcustomnewpos(ret, "Show Time : " + ticketBookingDetails.getShow_time() + "\n", 23, 1, true);
                    printcustomnewpos(ret, "CheckIn Time : " + ticketBookingDetails.getBooking_time() + "\n", 23, 1,
                            true);

                }

                printcustomnewpos(ret, "OPR : " + entry_userName + "\n", 23, 0, true);

                // printcustomnewpos(ret,"CheckIn Time :
                // "+ticketBookingDetails.getBooking_time()+"\n",20,0,true);
                // printcustomnewpos("OPR :
                // "+ticketBookingDetails.getEntry_user()+"\n",20,0,true);
                // printcustomnewpos(ret,"OPR : "+entry_userName+"\n",20,0,true);

                // printcustomnewpos(ret,dt1.format(date)+" "+time.format(date),20,1,true);
                // printcustomnewpos(ret,"----------------------------------\n",20,1,true);
                // printcustomnewpos(ret,"ITM"+" "+"RATE"+" "+"QT"+" "+"AMOUNT",22,1,true);
                // printcustomnewpos(ret,"\n----------------------------------",20,1,true);

                // printcustomnewpos("Rs\n",20,0,true);
                // printcustomnewpos(ret,heading_activity+"
                // Rs."+ticketBookingDetails.getActivity_fare_adult()+"
                // "+ticketBookingDetails.getVisitor_count_adult()+"
                // Rs."+ticketBookingDetails.getTotal_amt(),20,1,true);
                // printcustomnewpos(ret,"\n---------------------------------",20,1,true);

                printcustomnewpos(ret, "----------------------------------------------", 20, 1, true);
                // GST Calculation
                double fare = 0.00;
                double gst_fare = 0.00;
                double sgst_calc = 0.00;
                double cgst_calc = 0.00;
                fare = ticketBookingDetails.getTotal_amt() * 100;
                gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));

                sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
                cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

                // printcustomnewpos(ret,"RATE : RS.
                // "+ticketBookingDetails.getActivity_fare_adult(),40,1,true);
                printcustomnewpos(ret, "RATE :  RS. " + gst_fare, 40, 1, true);
                printcustomnewpos(ret, "TOTAL QTY :  " + ticketBookingDetails.getVisitor_count_adult(), 40, 1, true);
                printcustomnewpos(ret, "GST :  " + "18%", 23, 1, true);

                printcustomnewpos(ret, "CGST :  " + cgst_calc, 23, 1, true);
                printcustomnewpos(ret, "SGST :  " + sgst_calc, 23, 1, true);
                // printcustomnewpos(ret,"TOTAL : RS.
                // "+ticketBookingDetails.getTotal_amt()+gst_calc+gst_calc,40,1,true);

                printcustomnewpos(ret, "TOTAL : RS. " + ticketBookingDetails.getTotal_amt(), 40, 1, true);
                printcustomnewpos(ret, "----------------------------------------------", 20, 1, true);

                if (ticketBookingDetails.getFooter_message() != null) {
                    if (!ticketBookingDetails.getFooter_message().equals("")) {

                        printcustomnewpos(ret, ticketBookingDetails.getFooter_message(), 20, 1, true);

                    }
                }

                if (userBean.getLocation_url() != null) {
                    if (!userBean.getLocation_url().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_url(), 20, 1, true);
                    }
                }
                // printcustomnewpos(ret,"www.independencemuseum.in",20,1,true);
                // printcustomnewpos(ret,"\n",20,0,true);

                //
                // ret = printer.getUsedPaperLenManage();
                // if(ret < 0){
                // // logMsg("getUsedPaperLenManage failed"+ String.format(" errCode = 0x%x\n" ,
                // ret) );
                // logMsgfail("getUsedPaperLenManage failed"+ String.format(" errCode = 0x%x\n"
                // , ret) );
                // }

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);

                        topsheet_ticketDetails.dismiss();
                    }

                    @Override
                    public void onError(int i) {
                        logMsgfail(getResources().getString(R.string.kindlyreprint_yourBill));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                // logMsg("print failed_from PrintTicket"+ e.toString()+"\n");
                // logMsgfail("print failed_from PrintTicket"+ e.toString()+"\n");
            }

        }

    }

    private void logMsgfail(String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                openAlertDialogforReprint(msg + "\n" + getResources().getString(R.string.kindlyreprint_yourBill));
            }
        });
        // CToast.show(getActivity(),msg);
    }

    private void openAlertDialogforReprint(String message) {

        final AlertDialog alertDialog = new AlertDialog.Builder(
                getActivity()).create();

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
        btnReprint.setText(getResources().getString(R.string.rePrint));
        // Setting Dialog Title

        heading.setText(R.string.app_name);

        // Setting Dialog Message
        msg_txt.setText(message);

        btnReprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                reprint_count = reprint_count + 1;
                ticketBookingDetails_forreprint.setReprint_count(reprint_count);
                SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                        String.valueOf(System.currentTimeMillis()));
                Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                try {
                    ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails_forreprint.getBooking_no(),
                            reprint_count);
                    // printTickets(ticketBookingDetails_forreprint);
                    printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails_forreprint);
                    // printBillnew(topsheet_ticketDetails,ticketBookingDetails_forreprint);
                } catch (Exception e) {
                    Log.e("Exception:", e.toString());
                }

            }
        });
        // Animate alert dialog box
        FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.animator.fade_in,
                android.R.animator.fade_out);
        // Showing Alert Message
        alertDialog.show();
        alertDialog.setCancelable(false);
    }

    public void printRefund(TicketRefundDetails ticketBookingDetails) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                PrintStatus printStatus = new PrintStatus();
                if (ret != ERR_SUCCESS) {
                    logMsgFailRefundbattery(ticketBookingDetails,
                            getResources().getString(R.string.lowbattery) + String.format(" errCode = 0x%x\n", ret));

                    // logMsg("open failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    // logMsgFailRefund(ticketBookingDetails,"open failed"+ String.format(" errCode
                    // = 0x%x\n" , ret) );
                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    // logMsg("startCaching failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgFailRefund(ticketBookingDetails,
                            "startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }
                ret = printer.getStatus(printStatus);
                if (ret != ERR_SUCCESS) {
                    // logMsg("getStatus failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgFailRefund(ticketBookingDetails,
                            "getStatus failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                logMsg("battery = " + printStatus.getmIsLowBattery() + "\n");
                logMsg("Temperature = " + printStatus.getmTemperature() + "\n");
                if (printStatus.getmIsLowBattery() != 0) {
                    // logMsg_for_lowbattery(getResources().getString(R.string.lowbattery));
                    logMsgFailRefundbattery(ticketBookingDetails,
                            getResources().getString(R.string.lowbattery) + String.format(" errCode = 0x%x\n", ret));

                    return;
                }

                if (printStatus.getmIsHavePaper() != null) {
                    if (!printStatus.getmIsHavePaper()) {
                        logMsgFailRefund(ticketBookingDetails,
                                "print no paper" + String.format(" errCode = 0x%x\n", ret));
                        return;
                    }
                }
                Log.e("booking no:", String.valueOf(ret) + "-------" + ticketBookingDetails.getBooking_no() + "---");

                if (userBean.getLocation_name() != null) {
                    if (!userBean.getLocation_name().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_name(), 28, 1, true);

                    }
                }
                if (userBean.getLocation_address() != null) {
                    if (!userBean.getLocation_address().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_address(), 22, 1, true);

                    }
                }

                // printcustomnewpos(ret,"INDEPENDENCE MUSEUM",28,1,true);
                // printcustomnewpos(ret,"ALIPORE ,KOLKATA",22,1,true);
                printcustomnewpos(ret, "REFUND", 22, 1, true);

                if (userBean.getLocation_gst() != null) {
                    if (!userBean.getLocation_gst().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_gst(), 18, 1, true);
                    }
                }
                printcustomnewpos(ret, "B.No :" + ticketBookingDetails.getBooking_no(), 18, 0, true);
                // printcustomnewpos( ret,"19AACW4115F1ZJ"+" "+"B.No
                // :"+ticketBookingDetails.getBooking_no(),18,0,true);

                printcustomnewpos(ret, "Refund Time   : " + ticketBookingDetails.getRefund_time() + "\n", 20, 0, true);

                // printcustomnewpos(ret,"CheckIn Time :
                // "+ticketBookingDetails.getBooking_time()+"\n",20,0,true);
                // printcustomnewpos("OPR :
                // "+ticketBookingDetails.getEntry_user()+"\n",20,0,true);
                printcustomnewpos(ret, "OPR : " + entry_userName + "\n", 20, 0, true);

                // printcustomnewpos(ret,dt1.format(date)+" "+time.format(date),20,1,true);
                printcustomnewpos(ret, "----------------------------------\n", 20, 1, true);
                printcustomnewpos(ret,
                        "REFUND" + "    " + "    " + "       " + "  " + "   RS." + ticketBookingDetails.getRefund_amt(),
                        22, 1, true);
                printcustomnewpos(ret, "\n----------------------------------", 20, 1, true);
                printcustomnewpos(ret, "Total :RS. " + ticketBookingDetails.getRefund_amt(), 40, 1, true);
                printcustomnewpos(ret, "------------------------------------", 20, 1, true);

                if (userBean.getLocation_url() != null) {
                    if (!userBean.getLocation_url().trim().equals("")) {
                        printcustomnewpos(ret, userBean.getLocation_url(), 20, 1, true);

                    }
                }
                // printcustomnewpos(ret,"www.independencemuseum.in",20,1,true);
                printcustomnewpos(ret, "\n", 20, 0, true);

                // ret = printer.getUsedPaperLenManage();
                // if(ret < 0){
                // // logMsg("getUsedPaperLenManage failed"+ String.format(" errCode = 0x%x\n" ,
                // ret) );
                // logMsgFailRefund(ticketBookingDetails,"getUsedPaperLenManage failed"+
                // String.format(" errCode = 0x%x\n" , ret) );
                // }

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);
                    }

                    @Override
                    public void onError(int i) {
                        logMsgFailRefund(ticketBookingDetails,
                                getResources().getString(R.string.kindlyreprint_yourBill));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                // logMsg("print failed_from PrintTicket"+ e.toString()+"\n");
                logMsgFailRefund(ticketBookingDetails, "print failed_from PrintTicket" + e.toString() + "\n");
            }

        }

    }

    private void logMsg_for_lowbattery(String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {

                // ShowAlertDialog.showAlertDialogFailure(getActivity(),msg);
                final AlertDialog alertDialog = new AlertDialog.Builder(
                        getActivity()).create();

                LayoutInflater inflater = getActivity().getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                alertDialog.setView(dialogView);
                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
                btnReprint.setText(getResources().getString(R.string.rePrint));
                // Setting Dialog Title

                heading.setText(R.string.app_name);

                // Setting Dialog Message
                msg_txt.setText(msg);

                btnReprint.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        reprint_count = reprint_count + 1;
                        SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
                        SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                String.valueOf(System.currentTimeMillis()));
                        Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                        // printTickets(ticketBookingDetails_forreprint);
                        printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails_forreprint);
                        // printBillnew( topsheet_ticketDetails,ticketBookingDetails_forreprint);

                    }
                });
                // Animate alert dialog box
                FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
                ft.setCustomAnimations(android.R.animator.fade_in,
                        android.R.animator.fade_out);
                // Showing Alert Message
                alertDialog.show();
                alertDialog.setCancelable(false);
            }
        });
    }

    // for Refund Reprint
    private void logMsgFailRefundbattery(TicketRefundDetails ticketBookingDetails, String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                final AlertDialog alertDialog = new AlertDialog.Builder(
                        getActivity()).create();

                LayoutInflater inflater = getActivity().getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                alertDialog.setView(dialogView);
                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
                btnReprint.setText(getResources().getString(R.string.rePrint));
                // Setting Dialog Title

                heading.setText(R.string.app_name);

                // Setting Dialog Message
                msg_txt.setText(msg);

                btnReprint.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        printRefund(ticketBookingDetails);

                    }
                });
                // Animate alert dialog box
                FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
                ft.setCustomAnimations(android.R.animator.fade_in,
                        android.R.animator.fade_out);
                // Showing Alert Message
                alertDialog.show();
                alertDialog.setCancelable(false);
            }
        });

    }

    // for Refund Reprint
    private void logMsgFailRefund(TicketRefundDetails ticketBookingDetails, String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                openAlertDialogforReprintRefund(ticketBookingDetails,
                        getResources().getString(R.string.kindlyreprint_yourRefund));
            }
        });

    }

    // alert dialog for Refund Reprint
    private void openAlertDialogforReprintRefund(TicketRefundDetails ticketBookingDetails, String message) {
        final AlertDialog alertDialog = new AlertDialog.Builder(
                getActivity()).create();

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
        btnReprint.setText(getResources().getString(R.string.rePrint));
        // Setting Dialog Title

        heading.setText(R.string.app_name);

        // Setting Dialog Message
        msg_txt.setText(message);

        btnReprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                printRefund(ticketBookingDetails);

            }
        });
        // Animate alert dialog box
        FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.animator.fade_in,
                android.R.animator.fade_out);
        // Showing Alert Message
        alertDialog.show();
        alertDialog.setCancelable(false);

    }

    public String removeLastChar(String s) {
        // returns the string after removing the last character
        return s.substring(0, s.length() - 4);
    }

    public Observable<TotalreportBean> printticketReport(TotalreportBean totalreportBean) {
        Gson gson = new Gson();
        Log.e("value---->", gson.toJson(totalreportBean).toString());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                if (ret != ERR_SUCCESS) {
                    logMsg("open failed" + String.format(" errCode = 0x%x\n", ret));
                    return Observable.just(totalreportBean);
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    logMsg("startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return Observable.just(totalreportBean);
                }
                Log.e("booking no:", String.valueOf(ret) + "-------" + totalreportBean.getVisitorCount() + "---" +
                        totalreportBean.getActtivityName() + "--------" + totalreportBean.getTotalAmount());
                String date_time[] = getDateTime();
                // CToast.show(getApplicationContext(),String.valueOf(printStatus));
                printcustomnewpos(ret,
                        totalreportBean.getActtivityName() + "      "
                                + String.valueOf(totalreportBean.getVisitorCount()) + "        " +
                                String.valueOf(totalreportBean.getActivityUnitRate()) + "        "
                                + String.valueOf(totalreportBean.getTotalAmount()) + "\n",
                        20, 1, false);

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);
                    }

                    @Override
                    public void onError(int i) {
                        logMsg("printBmp failed" + String.format(" errCode = 0x%x\n", i));
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                logMsg("print failed_Report" + e.toString() + "\n");

                return Observable.just(totalreportBean);
            }

        }

        return Observable.just(totalreportBean).delay(600, TimeUnit.MILLISECONDS);
    }

    public String printinitialformatPart1(UserBean userBean_init) {
        StringBuilder stringBuilder = new StringBuilder();
        if (userBean_init.getLocation_name() != null) {
            if (!userBean_init.getLocation_name().trim().equals("")) {
                stringBuilder.append(userBean_init.getLocation_name() + "\n");

            }
        }
        if (userBean_init.getLocation_address() != null) {
            if (!userBean_init.getLocation_address().trim().equals("")) {
                stringBuilder.append(userBean_init.getLocation_address() + "\n");

            }
        }
        // stringBuilder.append("INDEPENDENCE MUSEUM"+"\n");
        // stringBuilder.append("ALIPORE ,KOLKATA"+"\n");
        stringBuilder.append("REPORT" + "\n");

        return stringBuilder.toString();

    }

    public String printinitialformatPart2(UserBean userBean_init) {
        String date_time[] = getDateTime();
        StringBuilder stringBuilder = new StringBuilder();
        if (userBean_init.getLocation_gst() != null) {
            if (!userBean_init.getLocation_gst().trim().equals("")) {
                stringBuilder.append("GSTIN " + userBean_init.getLocation_gst() + "       " + "PID: "
                        + String.valueOf(pos_device_code) + "\n");

            } else {
                stringBuilder.append("PID: " + String.valueOf(pos_device_code) + "\n");
            }
        } else {
            stringBuilder.append("PID: " + String.valueOf(pos_device_code) + "\n");
        }
        // stringBuilder.append("GSTIN 19AACW4115F1ZJ"+" "+"PID:
        // "+String.valueOf(pos_device_code)+"\n");
        stringBuilder.append(date_time[0] + "                            " + date_time[1] + "\n");
        stringBuilder.append("--------------------------------------------------" + "\n");
        stringBuilder.append("SALES REPORT ON                     " + date_time[0] + "\n");
        stringBuilder.append("--------------------------------------------------" + "\n");
        // stringBuilder.append("Item/PLU Name"+" "+"Qty"+" "+"Unitrate Amt."+"\n");
        // stringBuilder.append("--------------------------------------------------"+"\n");

        return stringBuilder.toString();

    }

    public void printTickets_initialreport() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                if (ret != ERR_SUCCESS) {
                    logMsg("open failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    logMsg("startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }
                String date_time[] = getDateTime();
                // CToast.show(getApplicationContext(),String.valueOf(printStatus));
                printcustomnewpos(ret, "INDEPENDENCE MUSEUM", 28, 1, true);
                printcustomnewpos(ret, "ALIPORE ,KOLKATA", 22, 1, true);
                printcustomnewpos(ret, "REPORT", 20, 1, true);
                printcustomnewpos(ret,
                        "GSTIN 19AACW4115F1ZJ" + "            " + "PID: " + String.valueOf(pos_device_code), 20, 1,
                        true);
                // printcustomnewpos(String.valueOf(entry_user)+" PID:
                // "+String.valueOf(pos_device_code),14,0,true);
                printcustomnewpos(ret, date_time[0] + "              " + date_time[1], 20, 1, true);
                printcustomnewpos(ret, "------------------------------------------------------", 20, 1, true);
                printcustomnewpos(ret, "SALES REPORT ON " + date_time[0], 20, 1, true);
                printcustomnewpos(ret, "------------------------------------------------------", 20, 1, true);
                printcustomnewpos(ret, "Item/PLU Name" + "      " + "Qty" + "      " + "Unitrate  Amt.", 20, 1, true);
                printcustomnewpos(ret, "\n", 20, 0, true);
                printcustomnewpos(ret, "  ", 20, 0, true);
                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n", 1);
                        // printer.feed(32);
                        datamodel.is_asked_report = 0;
                        datamodel.is_asked_refund = 0;
                    }

                    @Override
                    public void onError(int i) {
                        logMsg("printBmp failed" + String.format(" errCode = 0x%x\n", i));

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();

            }

        }

    }

    private void logMsg(String msg, int i) {
        Log.e("msg", msg);
        datamodel.is_asked_report = 0;
        datamodel.is_asked_refund = 0;
    }

    // generateTicketNumber
    private String getTicketNumber() {
        Integer iTicketNumber = 0;
        final Calendar c = Calendar.getInstance();
        String strCurrentDate = "";

        try {
            strCurrentDate = c.get(Calendar.YEAR) + "-" + String.valueOf(c.get(Calendar.MONTH) + 1) + "-"
                    + c.get(Calendar.DAY_OF_MONTH);

            SharedPreferences sharedPref = getActivity().getPreferences(Context.MODE_PRIVATE);
            String strTicketDate = sharedPref.getString("ticketDate", "");
            Integer iTicketNo = sharedPref.getInt("ticketNo", 0);

            if (strTicketDate.equals("")) {
                iTicketNumber = 1;
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putString("ticketDate", strCurrentDate);
                editor.putInt("ticketNo", iTicketNumber);
                editor.apply();
            } else if (iTicketNo.equals(0)) {

            } else {
                if (strTicketDate.equals(strCurrentDate)) {
                    iTicketNumber = iTicketNo + 1;
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putInt("ticketNo", iTicketNumber);
                    editor.apply();
                } else {
                    iTicketNumber = 1;
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putString("ticketDate", strCurrentDate);
                    editor.putInt("ticketNo", iTicketNumber);
                    editor.apply();
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        // add 3 leading zeros in this number
        String paddediTicketNumber = String.format("%05d", iTicketNumber);
        return paddediTicketNumber;
    }

    public void printgrandtotal(GrandtotalBean grandtotalBean, GrandRefundtotalBean grandRefundtotalBean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                if (ret != ERR_SUCCESS) {
                    logMsg("open failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    logMsg("startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }
                String date_time[] = getDateTime();
                Log.e("booking no:", String.valueOf(ret) + "-------" + grandtotalBean.getVisitorCount() + "---" +
                        "--------" + grandtotalBean.getTotalAmount());
                // CToast.show(getApplicationContext(),String.valueOf(printStatus));
                printcustomnewpos(ret, "INDEPENDENCE MUSEUM", 28, 1, true);
                printcustomnewpos(ret, "ALIPORE ,KOLKATA", 22, 1, true);
                printcustomnewpos(ret, "REFUND", 20, 1, true);

                printcustomnewpos(ret, "Total QTY:" + String.valueOf(grandtotalBean.getVisitorCount()) + " " + "Amt.  "
                        + String.valueOf(grandtotalBean.getTotalAmount()), 22, 0, true);
                if (grandRefundtotalBean != null) {
                    printcustomnewpos(ret,
                            "Total Refund:" + " Amt.  " + String.valueOf(grandRefundtotalBean.getTotalAmount()), 22, 1,
                            true);
                }
                printcustomnewpos(ret, "(NOT VALID FOR LIGHT AND SOUND SHOW)", 20, 1, true);

                printcustomnewpos(ret, "www.independencemuseum.in", 20, 1, true);
                // printcustomnewpos("Smartpower.co.in\n",20,1,true);
                printcustomnewpos(ret, "\n", 20, 0, true);
                printcustomnewpos(ret, "  ", 20, 0, true);

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);
                    }

                    @Override
                    public void onError(int i) {
                        logMsg("printBmp failed" + String.format(" errCode = 0x%x\n", i));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                logMsg("print failed_grandTotal" + e.toString() + "\n");

            }

        }

    }

    public void printrefundtotal(GrandtotalBean grandtotalBean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                if (ret != ERR_SUCCESS) {
                    logMsg("open failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    logMsg("startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }
                Log.e("booking no:", String.valueOf(ret) + "-------" + grandtotalBean.getVisitorCount() + "---" +
                        "--------" + grandtotalBean.getTotalAmount());
                // CToast.show(getApplicationContext(),String.valueOf(printStatus));
                printcustomnewpos(ret, "--------------------------------------------------------", 14, 1, true);
                printcustomnewpos(ret, "Total QTY" + String.valueOf(grandtotalBean.getVisitorCount()) + "Amt. "
                        + String.valueOf(grandtotalBean.getTotalAmount()), 22, 0, true);
                printcustomnewpos(ret, "\n", 10, 0, true);
                printcustomnewpos(ret, "  ", 20, 0, true);

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);
                    }

                    @Override
                    public void onError(int i) {
                        logMsg("printBmp failed" + String.format(" errCode = 0x%x\n", i));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                logMsg("print failed" + e.toString() + "\n");

            }

        }

    }

    private String[] getDateTime() {
        final Calendar c = Calendar.getInstance();
        String dateTime[] = new String[3];
        int day = c.get(Calendar.DAY_OF_MONTH);
        int month = c.get(Calendar.MONTH) + 1;
        String sday = "";
        String sMonth = "";

        if (month < 10) {
            sMonth = "0" + String.valueOf(month);
        } else {
            sMonth = String.valueOf(month);
        }
        if (day < 10) {
            sday = "0" + String.valueOf(day);
        } else {
            sday = String.valueOf(day);
        }
        dateTime[0] = c.get(Calendar.YEAR) + "-" + sMonth + "-" + sday;
        // dateTime[1] = c.get(Calendar.HOUR_OF_DAY) +":"+ c.get(Calendar.MINUTE);
        String curTimeSec = String.format("%02d:%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE),
                c.get(Calendar.SECOND));
        String curTime = String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        dateTime[1] = curTime;
        dateTime[2] = curTimeSec;
        return dateTime;
    }

    @RequiresApi(api = Build.VERSION_CODES.P)
    @SuppressLint("NewApi")
    private void printcustomnewpos(int ret, String msg, int size, int align, boolean isbold) {

        if (align == 1) {
            printer.setAlignStyle(PRINT_STYLE_CENTER);

        } else if (align == 2) {
            printer.setAlignStyle(PRINT_STYLE_RIGHT);

        } else if (align == 0) {
            printer.setAlignStyle(PRINT_STYLE_LEFT);

        }

        Bundle bundle1 = new Bundle();
        bundle1.putString("font", "DEFAULT");
        if (isbold) {
            bundle1.putInt("format", Typeface.BOLD);

        } else {
            bundle1.putInt("format", Typeface.NORMAL);
        }
        bundle1.putInt("style", 0);
        bundle1.putInt("size", size);
        ret = printer.setFont(bundle1);
        if (ret != ERR_SUCCESS) {
            logMsg("Set default font fail " + String.format(" errCode = 0x%x\n", ret));
            return;
        }

        // setting.prnStr(msg, prnStrFormat);

        printer.printStr(msg + "\n");

    }

    @Override
    public void processFinish(String type, String output) {
        if (type.equals(RemoteAsync.GETALLACTIVITYDETAILS)) {
            stop_progress_dialog();
            try {
                JSONObject obj = new JSONObject(output);
                Log.e("Response-->", obj.toString());

                if (obj.getString("status").equals(Constants.SUCCESS)) {

                    JSONArray SpecialPassList = obj.getJSONArray("data");
                    ArrayList<TicketTypeBean> ticketTypeBeanArrayList = new ArrayList<TicketTypeBean>();

                    if (SpecialPassList.length() > 0) {
                        int card_pos = -1;
                        ticketTypesViewModelBean.deleteAllNotes();
                        SpecialPassList = sort(SpecialPassList, new Comparator() {
                            @Override
                            public int compare(Object o, Object t1) {
                                JSONObject ja = (JSONObject) o;
                                JSONObject jb = (JSONObject) t1;
                                return ja.optInt("activity_id", 0) - (jb.optInt("activity_id", 0));
                            }
                        });
                        for (int i = 0; i < SpecialPassList.length(); i++) {

                            JSONObject object = SpecialPassList.getJSONObject(i);
                            Log.e("ActivityID", object.getString("activity_id"));
                            Gson gson = new Gson();
                            TicketTypeBean ticketTypeBean = gson.fromJson(object.toString(), TicketTypeBean.class);
                            int diff = 0;
                            diff = i - card_pos;
                            Log.e("difference--->", String.valueOf(diff));

                            if (diff == 1 || diff == 4) {

                                if (card_pos == -1) {
                                    if (diff == 4) {
                                        Log.e("difference before--->", String.valueOf(card_pos));
                                        card_pos = i;

                                        Log.e("difference after--->", String.valueOf(card_pos));
                                        ticketTypeBean
                                                .setBackground_card(getResources().getColor(R.color.colorPrimaryDark));
                                        ticketTypeBean.setText_card(getResources().getColor(R.color.white));
                                    } else {
                                        ticketTypeBean
                                                .setBackground_card(getResources().getColor(R.color.colorPrimaryDark));
                                        ticketTypeBean.setText_card(getResources().getColor(R.color.white));
                                    }
                                } else if (card_pos > -1) {
                                    if (diff == 4) {
                                        card_pos = i;
                                        ticketTypeBean
                                                .setBackground_card(getResources().getColor(R.color.colorPrimaryDark));
                                        ticketTypeBean.setText_card(getResources().getColor(R.color.white));
                                    } else {
                                        ticketTypeBean
                                                .setBackground_card(getResources().getColor(R.color.colorPrimaryDark));
                                        ticketTypeBean.setText_card(getResources().getColor(R.color.white));
                                    }

                                }

                            } else {
                                ticketTypeBean.setBackground_card(getResources().getColor(R.color.white));
                                ticketTypeBean.setText_card(getResources().getColor(R.color.colorPrimaryDark));

                            }

                            ticketTypesViewModelBean.insert(ticketTypeBean);
                            ticketTypeBeanArrayList.add(ticketTypeBean);
                        }
                        datamodel.ticketTypeBeanArrayList.removeAll(datamodel.ticketTypeBeanArrayList);
                        datamodel.ticketTypeBeanArrayList.addAll(ticketTypeBeanArrayList);
                    } else {
                        ticketTypesViewModelBean.deleteAllNotes();
                    }

                    getTicketsTypeFromLocal();
                } else if (obj.getString("status").equals(Constants.NOT_SUCCESS)) {
                    getTicketsTypeFromLocal();

                    // ShowAlertDialog.showAlertDialog(getActivity(), obj.getString("message"));

                }

                else {
                    getTicketsTypeFromLocal();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public static JSONArray sort(JSONArray array, Comparator c) {
        List asList = new ArrayList(array.length());
        for (int i = 0; i < array.length(); i++) {
            asList.add(array.opt(i));
        }
        Collections.sort(asList, c);
        JSONArray res = new JSONArray();
        for (Object o : asList) {
            res.put(o);
        }
        return res;
    }

    public void getTicketsTypeFromLocal() {
        ticketTypesViewModelBean.getAllNotes().observe(Delegate.ticketFragment.getViewLifecycleOwner(),
                new Observer<List<TicketTypeBean>>() {
                    @Override
                    public void onChanged(List<TicketTypeBean> ticketTypeBeans) {
                        if (ticketTypeBeans.size() > 0) {
                            for (int i = 0; i < ticketTypeBeans.size(); i++) {
                                Log.e("ActivityList", String.valueOf(ticketTypeBeans.get(i).getActivity_id()));
                            }

                            datamodel.ticketTypeBeanArrayList.removeAll(datamodel.ticketTypeBeanArrayList);
                            datamodel.ticketTypeBeanArrayList.addAll(ticketTypeBeans);
                        } else {
                            datamodel.ticketTypeBeanArrayList.removeAll(datamodel.ticketTypeBeanArrayList);
                        }
                        getTicketTypeList();
                    }
                });
    }

    public void printTickets_report(StringBuilder builder, StringBuilder stringBuilder, int size, String footer,
                                    String initialpart1, String initialpart2) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            try {
                int ret;
                ret = printer.open();
                PrintStatus printStatus = new PrintStatus();
                if (ret != ERR_SUCCESS) {
                    logMsgfailReportBattery(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                            getResources().getString(R.string.lowbattery));

                    // logMsg("open failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    return;
                }

                ret = printer.startCaching();
                if (ret != ERR_SUCCESS) {
                    // logMsg("startCaching failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgfailReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                            "startCaching failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }
                ret = printer.getStatus(printStatus);
                if (ret != ERR_SUCCESS) {
                    // logMsg("getStatus failed"+ String.format(" errCode = 0x%x\n" , ret) );
                    logMsgfailReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                            "getStatus failed" + String.format(" errCode = 0x%x\n", ret));
                    return;
                }

                logMsg("battery = " + printStatus.getmIsLowBattery() + "\n");
                logMsg("Temperature = " + printStatus.getmTemperature() + "\n");
                if (printStatus.getmIsLowBattery() != 0) {
                    // logMsg_for_lowbattery(getResources().getString(R.string.lowbattery));
                    logMsgfailReportBattery(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                            getResources().getString(R.string.lowbattery));

                    return;
                }
                if (printStatus.getmIsHavePaper() != null) {
                    if (!printStatus.getmIsHavePaper()) {
                        logMsgfailReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                                " no print paper" + String.format(" errCode = 0x%x\n", ret));
                        return;
                    }
                }

                Log.e("booking no:", stringBuilder.toString());
                String date_time[] = getDateTime();
                // CToast.show(getApplicationContext(),String.valueOf(printStatus));
                printcustomnewpos(ret, initialpart1, 28, 1, false);
                printcustomnewpos(ret, initialpart2, 20, 1, false);
                printcustomnewpos(ret, builder.toString(), 20, 1, false);
                // printcustomnewpos(ret,"------------------------------------",20,1,true);
                printcustomnewpos(ret, stringBuilder.toString(), size, 1, false);

                if (footer != null) {
                    if (!footer.trim().equals("")) {
                        printcustomnewpos(ret, footer, 20, 1, false);
                    }
                }
                printcustomnewpos(ret, "\n", 10, 0, true);
                printcustomnewpos(ret, "  ", 20, 0, true);

                printer.print(new OnPrinterCallback() {
                    @Override
                    public void onSuccess() {
                        logMsg("print success\n");
                        printer.feed(32);
                    }

                    @Override
                    public void onError(int i) {
                        logMsgfailReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                                getResources().getString(R.string.kindlyreprint_yourBill));

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                logMsgfailReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                        "print failed_Report" + e.toString() + "\n");
                // logMsg("print failed_Report"+ e.toString()+"\n");

            }

        }
    }

    // Reprint Report
    public void printEazytapBillUsingSDK(List<TotalreportBean> totalreportBeanList, UserBean userBean,
                                         GrandtotalBean grandtotalBeans, String ratePerUnitRate, String rePrintCount, String activityName,
                                         String fromDate, String toDate) {

        new Thread(new Runnable() {
            public void run() {

                PrinterTester.getInstance().init();
                Bitmap bitmap = null;
                Bitmap bitmap1 = null;
                Bitmap bitmap2 = null;
                JSONObject jsonRequest = new JSONObject();
                JSONObject jsonImageObj = new JSONObject();
                int totalItems = totalreportBeanList.size();
                int dynamicHeight = 770 + (totalItems * 180);
                String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
                if (arrLocName.length <= 1) {
                    // bitmap = Bitmap.createBitmap(400, 770, Bitmap.Config.ARGB_8888);
                    bitmap = Bitmap.createBitmap(400, dynamicHeight, Bitmap.Config.ARGB_8888);
                } else {
                    Integer bitmapHeight = dynamicHeight + ((arrLocName.length - 1) * 24);
                    bitmap = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }

                bitmap.eraseColor(Color.WHITE);

                String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(), 35);
                if (arrLocAddress.length <= 1) {
                    bitmap1 = Bitmap.createBitmap(400, dynamicHeight, Bitmap.Config.ARGB_8888);
                } else {
                    Integer bitmapHeight = dynamicHeight + ((arrLocAddress.length - 1) * 24);
                    bitmap1 = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }
                bitmap1.eraseColor(Color.WHITE);

                Canvas canvas = new Canvas(bitmap);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                Typeface typeface = Typeface.createFromAsset(getActivity().getAssets(), "fonts/OpenSans-Bold.ttf");
                paint.setTypeface(typeface);
                paint.setColor(Color.rgb(0, 0, 0));
                Rect bounds = new Rect();
                String strText = "";
                int x = 0;
                int y = 0;
                // Set first line in Bitmap
                paint.setTextSize((int) (38));
                // strText =
                // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
                // String[] arrLocName = breakStringToLines(strText,35);

                paint.setTextSize((int) (28));
                strText = userBean.getLocation_name();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                // Set sixth line in Bitmap
                paint.setTextSize((int) (33));
                strText = userBean.getLocation_address();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 40;
                canvas.drawText(strText, x, y, paint);
                if (isReprint) {
                    paint.setTextSize((int) (28));
                    strText = "Duplicate Ticket";
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }

                paint.setTextSize((int) (28));
                strText = "REPORT";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "GSTIN  " + userBean.getLocation_gst();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "PID: " + userBean.getPos_code();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                String date_time[] = getDateTime();

                paint.setTextSize((int) (28));
                strText = date_time[0] + "             " + date_time[1];
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (20));
                strText = "SALES REPORT ON   " + date_time[0];
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                x = 20;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (22));
                strText = "From Date         " + fromDate;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                x = 20;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (22));
                strText = "To Date           " + toDate;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                x = 20;
                y += 32;
                canvas.drawText(strText, x, y, paint);
                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                for (TotalreportBean totalreportBean : totalreportBeanList) {
                    paint.setTextSize((int) (28));
                    strText = totalreportBean.getActtivityName();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 32;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (24));
                    strText = "-------------------------------------------------------";
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = 25;
                    y += 30;

                    paint.setTextSize((int) (28));
                    strText = "Visitors Count : " + totalreportBean.getVisitorCount();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 28;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (28));
                    strText = "Vip Count : " + totalreportBean.getVipCount();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 28;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (28));
                    strText = "Rate : " + totalreportBean.getActivityUnitRate();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 28;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (28));
                    strText = "Amount : " + totalreportBean.getTotalAmount();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 28;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (24));
                    strText = "-------------------------------------------------------";
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = 25;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }
                canvas.drawText(strText, x, y, paint);
                paint.setTextSize((int) (28));
                strText = "Total Reprint Count : " + rePrintCount;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 28;
                canvas.drawText(strText, x, y, paint);
                paint.setTextSize((int) (28));
                strText = "Amount : " + grandtotalBeans.getTotalAmount();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 28;
                canvas.drawText(strText, x, y, paint);
                paint.setTextSize((int) (28));
                strText = " Total Visitor : " + grandtotalBeans.getVisitorCount();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 28;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);
                paint.setTextSize((int) (28));
                strText = "Total Amount : " + grandtotalBeans.getTotalAmount() + ".00";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 28;
                canvas.drawText(strText, x, y, paint);

                y += 10;
                if (userBean.getLocation_url() != null) {
                    if (!userBean.getLocation_url().trim().equals("")) {
                        paint.setTextSize((int) (24));
                        strText = userBean.getLocation_url();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                        // printcustomnewpos(ret,userBean.getLocation_url(),20,1,true);
                    }
                }

                PrinterTester.getInstance().printBitmap(bitmap);

                PrinterTester.getInstance().step(2);
                final String status = PrinterTester.getInstance().start();
                // int status_code = Integer.parseInt(PrinterTester.getInstance().getStatus());
                rv_ticketType_list.post(new Runnable() {
                    public void run() {
                        // CToast.show(getApplicationContext(),status);
                        if (status.equals("Out of paper ")) {
                            final AlertDialog alertDialog = new AlertDialog.Builder(
                                    getActivity()).create();

                            LayoutInflater inflater = getLayoutInflater();
                            View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                            alertDialog.setView(dialogView);
                            TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                            TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                            Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                            heading.setText(R.string.app_name);
                            msg_txt.setText(status);
                            btnOk.setText(getResources().getString(R.string.rePrint));
                            btnOk.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    alertDialog.dismiss();
                                    try {
                                        isReprint = true;
                                        printEazytapBillUsingSDK(totalreportBeanList, userBean, grandtotalBeans,
                                                ratePerUnitRate, rePrintCount, activityName, fromDate, toDate);
                                    } catch (Exception e) {

                                        e.printStackTrace();

                                    }
                                }
                            });
                            // Animate alert dialog box
                            androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                            ft.setCustomAnimations(android.R.animator.fade_in,
                                    android.R.animator.fade_out);
                            // Showing Alert Message
                            alertDialog.show();
                            alertDialog.setCancelable(false);

                        } else {
                            isReprint = false;

                            // try {
                            // topsheet_ticketDetails.dismiss();
                            // } catch (Exception e) {
                            // e.printStackTrace();
                            // }

                            // callBT_forboom api call on separate thread
                            // new Thread(new Runnable() {
                            //
                            // @Override
                            // public void run() {
                            // try{
                            // // callBT_forboom();
                            // }catch(Exception e){
                            // e.printStackTrace();
                            // }
                            // }
                            // }).start();

                            // btn_checkin.setClickable(true);
                            // btn_checkin.setEnabled(true);
                        }

                    }
                });
            }
        }).start();
        // btnPrint.setEnabled(true);
        // btnPrint.setText("PRINT");
        // btnPrint.setBackgroundColor(Color.GREEN);

    }

    public static String getYearMonth(String dateString) {
        if (dateString == null || dateString.isEmpty())
            return "";
        try {
            int lastDash = dateString.lastIndexOf("-");
            if (lastDash != -1) {
                return dateString.substring(0, lastDash); // "2025-11"
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getDay(String dateString) {
        if (dateString == null || dateString.isEmpty())
            return "";
        try {
            int lastDash = dateString.lastIndexOf("-");
            if (lastDash != -1 && lastDash + 1 < dateString.length()) {
                return dateString.substring(lastDash + 1); // "03"
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public void printReportUsingPineLab(List<TotalreportBean> totalreportBeanList, UserBean userBean,
                                        GrandtotalBean grandtotalBeans, String ratePerUnitRate, String rePrintCount, String activityName,
                                        String fromDate, String toDate) {
        totalreportBeanListForReprint = totalreportBeanList;
        userBeanForReprint = userBean;
        grandtotalBeansForReprint = grandtotalBeans;
        ratePerUnitRateForReprint = ratePerUnitRate;
        rePrintCountForReport = rePrintCount;
        activityNameForReprint = activityName;
        fromDateForReprint = fromDate;
        toDateForReprint = toDate;

        if (!isBound || mService == null) {
            Log.e("PrintService", "Service is not bound or is null");
            return;
        }

        Message message = Message.obtain(null, 1001); // PrintData method code
        Bundle data = new Bundle();

        JSONObject printRequest = new JSONObject();
        try {
            // Header
            JSONObject header = new JSONObject();
            header.put("ApplicationId", "8fd4456000f646e4b14ce5384e4b20ad"); // Your Application ID
            header.put("UserId", "user1234");
            header.put("MethodId", "1002"); // PrintData method ID
            header.put("VersionNo", "1.0");
            printRequest.put("Header", header);

            // Detail
            JSONObject detail = new JSONObject();
            detail.put("PrintRefNo", "123456"); // Unique reference number
            detail.put("SavePrintData", true); // Save print data on device

            // Print Data Array
            JSONArray printData = new JSONArray();

            String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
            String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(), 35);

            String strText = "";

            strText = userBean.getLocation_name();

            JSONObject Location = new JSONObject();
            Location.put("PrintDataType", 0); // Text
            Location.put("PrinterWidth", 24);
            Location.put("IsCenterAligned", true);
            Location.put("DataToPrint", strText);
            printData.put(Location);

            strText = userBean.getLocation_address();
            JSONObject address = new JSONObject();
            address.put("PrintDataType", 0); // Text
            address.put("PrinterWidth", 24);
            address.put("IsCenterAligned", true);
            address.put("DataToPrint", strText);
            printData.put(address);

            if (isReprint) {

                strText = "Duplicate Ticket";
                JSONObject Duplicate = new JSONObject();
                Duplicate.put("PrintDataType", 0); // Text
                Duplicate.put("PrinterWidth", 24);
                Duplicate.put("IsCenterAligned", true);
                Duplicate.put("DataToPrint", strText);
                printData.put(Duplicate);
            }

            strText = "REPORT";

            JSONObject REPORT = new JSONObject();
            REPORT.put("PrintDataType", 0); // Text
            REPORT.put("PrinterWidth", 24);
            REPORT.put("IsCenterAligned", true);
            REPORT.put("DataToPrint", strText);
            printData.put(REPORT);

            strText = "GSTIN " + userBean.getLocation_gst();

            JSONObject GSTIN = new JSONObject();
            GSTIN.put("PrintDataType", 0); // Text
            GSTIN.put("PrinterWidth", 24);
            GSTIN.put("IsCenterAligned", true);
            GSTIN.put("DataToPrint", strText);
            printData.put(GSTIN);

            strText = "PID: " + userBean.getPos_code();

            JSONObject PID = new JSONObject();
            PID.put("PrintDataType", 0); // Text
            PID.put("PrinterWidth", 24);
            PID.put("IsCenterAligned", true);
            PID.put("DataToPrint", strText);
            printData.put(PID);

            String date_time[] = getDateTime();
            strText = date_time[0] + "         " + date_time[1];

            JSONObject Date = new JSONObject();
            Date.put("PrintDataType", 0); // Text
            Date.put("PrinterWidth", 24);
            Date.put("IsCenterAligned", true);
            Date.put("DataToPrint", strText);
            printData.put(Date);

            strText = "------------------------";

            JSONObject newline = new JSONObject();
            newline.put("PrintDataType", 0); // Text
            newline.put("PrinterWidth", 24);
            newline.put("IsCenterAligned", true);
            newline.put("DataToPrint", strText);
            printData.put(newline);

            strText = "SALES REPORT ON " + getYearMonth(date_time[0]);

            JSONObject SALES = new JSONObject();
            SALES.put("PrintDataType", 0); // Text
            SALES.put("PrinterWidth", 24);
            SALES.put("IsCenterAligned", true);
            SALES.put("DataToPrint", strText);
            printData.put(SALES);

            strText = "               -" + getDay(date_time[0]);

            JSONObject sale = new JSONObject();
            sale.put("PrintDataType", 0); // Text
            sale.put("PrinterWidth", 24);
            sale.put("IsCenterAligned", true);
            sale.put("DataToPrint", strText);
            printData.put(sale);

            strText = "From Date:" + fromDate;

            JSONObject From = new JSONObject();
            From.put("PrintDataType", 0); // Text
            From.put("PrinterWidth", 24);
            From.put("IsCenterAligned", true);
            From.put("DataToPrint", strText);
            printData.put(From);

            strText = "To Date:" + toDate;

            JSONObject ToDate = new JSONObject();
            ToDate.put("PrintDataType", 0); // Text
            ToDate.put("PrinterWidth", 24);
            ToDate.put("IsCenterAligned", true);
            ToDate.put("DataToPrint", strText);
            printData.put(ToDate);

            strText = "------------------------";

            JSONObject newline2 = new JSONObject();
            newline2.put("PrintDataType", 0); // Text
            newline2.put("PrinterWidth", 24);
            newline2.put("IsCenterAligned", true);
            newline2.put("DataToPrint", strText);
            printData.put(newline2);

            for (TotalreportBean totalreportBean : totalreportBeanList) {

                strText = totalreportBean.getActtivityName();
                JSONObject reportBean = new JSONObject();
                reportBean.put("PrintDataType", 0); // Text
                reportBean.put("PrinterWidth", 24);
                reportBean.put("IsCenterAligned", true);
                reportBean.put("DataToPrint", strText);
                printData.put(reportBean);

                strText = "------------------------";
                JSONObject newline3 = new JSONObject();
                newline3.put("PrintDataType", 0); // Text
                newline3.put("PrinterWidth", 24);
                newline3.put("IsCenterAligned", true);
                newline3.put("DataToPrint", strText);
                printData.put(newline3);

                strText = "Visitors Count : " + totalreportBean.getVisitorCount();
                JSONObject Visitors = new JSONObject();
                Visitors.put("PrintDataType", 0); // Text
                Visitors.put("PrinterWidth", 24);
                Visitors.put("IsCenterAligned", true);
                Visitors.put("DataToPrint", strText);
                printData.put(Visitors);

                strText = "Vip Count : " + totalreportBean.getVipCount();
                JSONObject Vip = new JSONObject();
                Vip.put("PrintDataType", 0); // Text
                Vip.put("PrinterWidth", 24);
                Vip.put("IsCenterAligned", true);
                Vip.put("DataToPrint", strText);
                printData.put(Vip);

                strText = "Rate : " + totalreportBean.getActivityUnitRate();
                JSONObject Rate = new JSONObject();
                Rate.put("PrintDataType", 0); // Text
                Rate.put("PrinterWidth", 24);
                Rate.put("IsCenterAligned", true);
                Rate.put("DataToPrint", strText);
                printData.put(Rate);

                strText = "Amount : " + totalreportBean.getTotalAmount();
                JSONObject Amount = new JSONObject();
                Amount.put("PrintDataType", 0); // Text
                Amount.put("PrinterWidth", 24);
                Amount.put("IsCenterAligned", true);
                Amount.put("DataToPrint", strText);
                printData.put(Amount);

                strText = "------------------------";
                JSONObject newline4 = new JSONObject();
                newline4.put("PrintDataType", 0); // Text
                newline4.put("PrinterWidth", 24);
                newline4.put("IsCenterAligned", true);
                newline4.put("DataToPrint", strText);
                printData.put(newline4);
            }

            strText = "Total Reprint Count : " + rePrintCount;

            JSONObject Reprint = new JSONObject();
            Reprint.put("PrintDataType", 0); // Text
            Reprint.put("PrinterWidth", 24);
            Reprint.put("IsCenterAligned", true);
            Reprint.put("DataToPrint", strText);
            printData.put(Reprint);

            strText = "Amount : " + grandtotalBeans.getTotalAmount();

            JSONObject Rep = new JSONObject();
            Rep.put("PrintDataType", 0); // Text
            Rep.put("PrinterWidth", 24);
            Rep.put("IsCenterAligned", true);
            Rep.put("DataToPrint", strText);
            printData.put(Rep);

            strText = " Total Visitor : " + grandtotalBeans.getVisitorCount();

            JSONObject Visitor = new JSONObject();
            Visitor.put("PrintDataType", 0); // Text
            Visitor.put("PrinterWidth", 24);
            Visitor.put("IsCenterAligned", true);
            Visitor.put("DataToPrint", strText);
            printData.put(Visitor);

            strText = "------------------------";

            JSONObject newline5 = new JSONObject();
            newline5.put("PrintDataType", 0); // Text
            newline5.put("PrinterWidth", 24);
            newline5.put("IsCenterAligned", true);
            newline5.put("DataToPrint", strText);
            printData.put(newline5);

            strText = "Total Amount : " + grandtotalBeans.getTotalAmount() + ".00";

            JSONObject tot = new JSONObject();
            tot.put("PrintDataType", 0); // Text
            tot.put("PrinterWidth", 24);
            tot.put("IsCenterAligned", true);
            tot.put("DataToPrint", strText);
            printData.put(tot);

            strText = "------------------------";

            JSONObject newline6 = new JSONObject();
            newline6.put("PrintDataType", 0); // Text
            newline6.put("PrinterWidth", 24);
            newline6.put("IsCenterAligned", true);
            newline6.put("DataToPrint", strText);
            printData.put(newline6);

            if (userBean.getLocation_url() != null) {
                if (!userBean.getLocation_url().trim().equals("")) {

                    strText = userBean.getLocation_url();
                    JSONObject text = new JSONObject();
                    text.put("PrintDataType", 0); // Text
                    text.put("PrinterWidth", 32);
                    text.put("IsCenterAligned", true);
                    text.put("DataToPrint", strText);
                    printData.put(text);

                }
            }

            for (int i = 0; i < 2; i++) {
                JSONObject feed = new JSONObject();
                feed.put("PrintDataType", 0);
                feed.put("PrinterWidth", 24);
                feed.put("IsCenterAligned", true);
                feed.put("DataToPrint", " ");
                printData.put(feed);
            }

            // Add array to detail
            detail.put("Data", printData);
            printRequest.put("Detail", detail);

            // Send request
            data.putString("MASTERAPPREQUEST", printRequest.toString());
            message.setData(data);
            message.replyTo = new Messenger(new IncomingHandlerReport()); // Handle response

            mService.send(message);

        } catch (JSONException | RemoteException e) {
            e.printStackTrace();
        }

    }


    private void logMsgfailReportBattery(StringBuilder builder, StringBuilder stringBuilder, int size, String footer,
                                         String initialpart1, String initialpart2, String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                final AlertDialog alertDialog = new AlertDialog.Builder(
                        getActivity()).create();

                LayoutInflater inflater = getActivity().getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                alertDialog.setView(dialogView);
                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
                btnReprint.setText(getResources().getString(R.string.rePrint));
                // Setting Dialog Title

                heading.setText(R.string.app_name);

                // Setting Dialog Message
                msg_txt.setText(msg);

                btnReprint.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        printTickets_report(builder, stringBuilder, size, footer, initialpart1, initialpart2);

                    }
                });
                // Animate alert dialog box
                FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
                ft.setCustomAnimations(android.R.animator.fade_in,
                        android.R.animator.fade_out);
                // Showing Alert Message
                alertDialog.show();
                alertDialog.setCancelable(false);
            }
        });

    }

    // Reprint Report
    private void logMsgfailReport(StringBuilder builder, StringBuilder stringBuilder, int size, String footer,
                                  String initialpart1, String initialpart2, String msg) {
        Log.e("msg--->", msg);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                openAlertDialogforReprintReport(builder, stringBuilder, size, footer, initialpart1, initialpart2,
                        getResources().getString(R.string.kindlyreprint_thereport));
            }
        });

    }

    // alert Dialog for Report Reprint
    private void openAlertDialogforReprintReport(StringBuilder builder, StringBuilder stringBuilder, int size,
                                                 String footer, String initialpart1, String initialpart2, String message) {
        final AlertDialog alertDialog = new AlertDialog.Builder(
                getActivity()).create();

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnReprint = (Button) dialogView.findViewById(R.id.btnOk);
        btnReprint.setText(getResources().getString(R.string.rePrint));
        // Setting Dialog Title

        heading.setText(R.string.app_name);

        // Setting Dialog Message
        msg_txt.setText(message);

        btnReprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                printTickets_report(builder, stringBuilder, size, footer, initialpart1, initialpart2);

            }
        });
        // Animate alert dialog box
        FragmentTransaction ft = getActivity().getFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.animator.fade_in,
                android.R.animator.fade_out);
        // Showing Alert Message
        alertDialog.show();
        alertDialog.setCancelable(false);

    }

    // FOR POSIFLEX REPORT
    public void printBillNew(UserBean userBean, GrandtotalBean grandtotalBeans, String ratePerUnitRate,
                             String rePrintCount, String activityName, String fromDate, String toDate) {
        new Thread(new Runnable() {
            public void run() {

                try {

                    // Printing configuration
                    printCustomnew(userBean.getLocation_name() + "\n", 33, 1, true);
                    printCustomnew(userBean.getLocation_address() + "\n", 33, 1, true);

                    // Print "REPORT" header
                    printCustomnew("REPORT\n", 33, 1, true);

                    // Print GST and PID
                    printCustomnew("GSTIN: " + userBean.getLocation_gst() + " PID: " + userBean.getPos_code() + "\n",
                            28, 1, true);

                    // Print Date and Time
                    String[] dateTime = getDateTime();
                    printCustomnew(dateTime[0] + " " + dateTime[1] + "\n", 28, 1, true);

                    // Print Divider
                    printCustomnew("------------------------------------------------------\n", 22, 1, true);

                    // Print Report Title
                    printCustomnew("SALES REPORT ON " + dateTime[0] + "\n", 24, 1, true);
                    printCustomnew("From Date       " + fromDate + "\n", 24, 1, true);
                    printCustomnew("To Date         " + toDate + "\n", 24, 1, true);

                    // Print Divider
                    printCustomnew("------------------------------------------------------\n", 22, 1, true);

                    // Print Activity Name
                    printCustomnew(activityName + "\n", 28, 1, true);

                    // Print Divider
                    printCustomnew("------------------------------------------------------\n", 22, 1, true);

                    // Print Grand Total Details
                    printCustomnew("Visitors Count: " + grandtotalBeans.getVisitorCount() + "\n", 24, 1, true);
                    printCustomnew("VIP Count: " + grandtotalBeans.getVipCount() + "\n", 24, 1, true);
                    printCustomnew("Rate: " + ratePerUnitRate + "\n", 24, 1, true);
                    printCustomnew("Amount: " + grandtotalBeans.getTotalAmount() + "\n", 24, 1, true);

                    // Print Divider
                    printCustomnew("------------------------------------------------------\n", 22, 1, true);

                    // Print Reprint Count
                    printCustomnew("Reprint Count: " + grandtotalBeans.getReprintCount() + "\n", 28, 1, true);
                    // printCustomnew("Reprint Count: " + rePrintCount + "\n", 28, 1, true);

                    // Print Visitors Count again
                    printCustomnew("Visitors Count: " + grandtotalBeans.getVisitorCount() + "\n", 28, 1, true);

                    // Print VIP Count again
                    printCustomnew("VIP Count: " + grandtotalBeans.getVipCount() + "\n", 28, 1, true);

                    // Print Amount again
                    printCustomnew("Amount: " + grandtotalBeans.getTotalAmount() + "\n", 28, 1, true);

                    // Print URL if present
                    if (userBean.getLocation_url() != null && !userBean.getLocation_url().trim().equals("")) {
                        printCustomnew(userBean.getLocation_url() + "\n", 24, 1, true);
                    }

                    // Add extra new lines
                    printCustomnew("\n", 27, 1, true);
                    printCustomnew("\n", 27, 1, true);

                    // Finalize print
                    try {
                        int status = smsuiservice.updatePrinterState();
                        if (status == 1) {
                            if (isOutOfPaper) {
                                isOutOfPaper = false;
                                printBillNew(userBean, grandtotalBeans, ratePerUnitRate, rePrintCount, activityName,
                                        fromDate, toDate);

                            } else {
                                // The printer works normally
                                try {
                                    // If there are actions to take after a successful print, do it here
                                    topsheet_ticketDetails.dismiss();
                                } catch (Exception e) {
                                    Log.e("Exception:", e.toString());
                                }
                            }

                        } else if (status == 4) {
                            isOutOfPaper = true;
                            // OUT OF PAPER
                            showAlertDialog("Out of Paper", userBean, grandtotalBeans, ratePerUnitRate, rePrintCount,
                                    activityName, fromDate, toDate);
                        } else {

                            // Other issues
                            showAlertDialog("Please try again", userBean, grandtotalBeans, ratePerUnitRate,
                                    rePrintCount, activityName, fromDate, toDate);
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }).start();
    }

    private void showAlertDialog(String message, UserBean userBean, GrandtotalBean grandtotalBeans,
                                 String ratePerUnitRate, String rePrintCount, String activityName, String fromDate, String toDate) {
        final AlertDialog alertDialog = new AlertDialog.Builder(getActivity()).create();
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

        heading.setText(R.string.app_name);
        msg_txt.setText(message);
        btnOk.setText(getResources().getString(R.string.rePrint));
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                printBillNew(userBean, grandtotalBeans, ratePerUnitRate, rePrintCount, activityName, fromDate, toDate);

                //
                // try {
                // printBillNew(userBean, grandtotalBeans, ratePerUnitRate, rePrintCount,
                // activityName,fromDate,toDate);
                // } catch (Exception e) {
                // e.printStackTrace();
                // }
            }
        });

        // Animate alert dialog box
        androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.animator.fade_in, android.R.animator.fade_out);
        // Show Alert Message
        alertDialog.show();
        alertDialog.setCancelable(false);
    }

    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing - column * ((1f / spanCount) *
                // spacing)
                outRect.right = (column + 1) * spacing / spanCount; // (column + 1) * ((1f / spanCount) * spacing)

                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount; // spacing - (column + 1) * ((1f /
                // spanCount) * spacing)
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }

    public synchronized void logMsg(String msg) {
        Log.e("msg--->", msg);
        // CToast.show(getActivity(),msg);
    }

    private void printEazytapBillUsingSDK(TopSheetDialog topsheet_ticketDetails,
                                          TicketBookingDetails ticketBookingDetails) {

        new Thread(new Runnable() {
            public void run() {

                PrinterTester.getInstance().init();
                Bitmap bitmap = null;
                Bitmap bitmap1 = null;
                JSONObject jsonRequest = new JSONObject();
                JSONObject jsonImageObj = new JSONObject();

                // Ajit: Bitmap ki height ko pehle hi badha diya gaya hai taaki extra gap fit ho
                // sake.
                final int EXTRA_GAP_FOR_FOOTER = 110;

                String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
                if (arrLocName.length <= 1) {
                    // Bitmap ki height mein extra gap joda gaya.
                    bitmap = Bitmap.createBitmap(400, 680 + EXTRA_GAP_FOR_FOOTER, Bitmap.Config.ARGB_8888);
                } else {
                    // Bitmap ki height mein extra gap joda gaya.
                    Integer bitmapHeight = 680 + ((arrLocName.length - 1) * 24) + EXTRA_GAP_FOR_FOOTER;
                    bitmap = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }

                bitmap.eraseColor(Color.WHITE);

                String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(), 35);
                if (arrLocAddress.length <= 1) {
                    bitmap1 = Bitmap.createBitmap(400, 680, Bitmap.Config.ARGB_8888);
                } else {
                    Integer bitmapHeight = 680 + ((arrLocAddress.length - 1) * 24);
                    bitmap1 = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }

                bitmap1.eraseColor(Color.WHITE);

                String heading_activity = "";
                if (ticketBookingDetails.getActivity_name().contains("LIGHT")) {
                    // heading_activity = removeLastChar(ticketBookingDetails.getActivity_name());
                    heading_activity = ticketBookingDetails.getActivity_name();
                } else {
                    heading_activity = ticketBookingDetails.getActivity_name();
                }

                Canvas canvas = new Canvas(bitmap);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                Typeface typeface = Typeface.createFromAsset(getActivity().getAssets(), "fonts/OpenSans-Bold.ttf");
                paint.setTypeface(typeface);
                paint.setColor(Color.rgb(0, 0, 0));
                Rect bounds = new Rect();
                String strText = "";
                int x = 0;
                int y = 0;
                // Set first line in Bitmap
                paint.setTextSize((int) (35));
                // strText =
                // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
                // String[] arrLocName = breakStringToLines(strText,35);
                for (String strLocName : arrLocName) {
                    if (null != strLocName && !strLocName.trim().equals("")) {
                        paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 40;
                        canvas.drawText(strLocName, x, y, paint);
                    }
                }

                paint.setTextSize((int) (33));
                // strText =
                // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
                // String[] arrLocName = breakStringToLines(strText,35);
                for (String strLocName : arrLocAddress) {
                    if (null != strLocName && !strLocName.trim().equals("")) {
                        paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 38;
                        canvas.drawText(strLocName, x, y, paint);
                    }
                }

                paint.setTextSize((int) (33));
                strText = heading_activity;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 38;
                canvas.drawText(strText, x, y, paint);

                if (isReprint) {
                    paint.setTextSize((int) (28));
                    strText = "Duplicate Ticket";
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }

                if (userBean.getLocation_gst() != null) {
                    if (!userBean.getLocation_gst().trim().equals("")) {
                        // printcustomnewpos( ret,userBean.getLocation_gst()+" \n"+"B.No
                        // :"+ticketBookingDetails.getBooking_no(),18,1,true);
                        paint.setTextSize((int) (28));
                        strText = userBean.getLocation_gst();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);

                        paint.setTextSize((int) (28));
                        strText = "B.No :" + ticketBookingDetails.getBooking_no();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                    } else {
                        // printcustomnewpos( ret,"B.No
                        // :"+ticketBookingDetails.getBooking_no(),20,1,true);
                        paint.setTextSize((int) (28));
                        strText = "B.No :" + ticketBookingDetails.getBooking_no();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                    }
                } else {
                    // printcustomnewpos( ret,"B.No
                    // :"+ticketBookingDetails.getBooking_no(),20,1,true);
                    paint.setTextSize((int) (28));
                    strText = "B.No :" + ticketBookingDetails.getBooking_no();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }

                paint.setTextSize((int) (28));
                strText = "Ticket Number : " + ticket_number;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                if (ticketBookingDetails.getShow_time() == null) {
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);
                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                } else if (ticketBookingDetails.getShow_time().equals("")) {
                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);

                } else {
                    paint.setTextSize((int) (20));
                    strText = "Show Time : " + ticketBookingDetails.getShow_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 25;
                    canvas.drawText(strText, x, y, paint);
                    // printcustomnewpos(ret,"Show Time :
                    // "+ticketBookingDetails.getShow_time()+"\n",23,1,true);
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);

                }

                // Set sixth line in Bitmap
                paint.setTextSize((int) (33));
                strText = "OPR : " + entry_userName;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                x = 25;
                y += 40;
                canvas.drawText(strText, x, y, paint);

                y += 20;
                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 24;
                canvas.drawText(strText, x, y, paint);
                double fare = 0.00;
                double gst_fare = 0.00;
                double sgst_calc = 0.00;
                double cgst_calc = 0.00;
                fare = ticketBookingDetails.getTotal_amt() * 100;
                gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));

                sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
                cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

                paint.setTextSize((int) (38));
                strText = "RATE :  RS. " + gst_fare;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 45;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (38));
                strText = "TOTAL QTY :  " + ticketBookingDetails.getVisitor_count_adult();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 45;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "GST :  18%";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "CGST :  " + cgst_calc;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "SGST :  " + sgst_calc;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (38));
                strText = "TOTAL : RS. " + ticketBookingDetails.getTotal_amt();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 40;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                // TODO - DONE
                // if(ticketBookingDetails.getFooter_message()!=null){
                // if(!ticketBookingDetails.getFooter_message().equals("")){
                // paint.setTextSize((int) (27));
                // strText = ticketBookingDetails.getFooter_message();
                // paint.getTextBounds(strText, 0, strText.length(), bounds);
                // x = 25;
                // y += 30;
                // canvas.drawText(strText, x, y, paint);
                //
                //
                // }
                // }
                if (ticketBookingDetails.getFooter_message() != null) {
                    if (!ticketBookingDetails.getFooter_message().equals("")) {
                        paint.setTextSize((int) (27));
                        strText = ticketBookingDetails.getFooter_message();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = 25;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);

                        // Ajit: Footer ke neeche 110 pixel ka gap add kiya gaya hai.
                        y += 110;
                    }
                }

                paint.setTextSize((int) (24));
                strText = "\n";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                // TODO - DONE
                if (userBean.getLocation_url() != null) {
                    if (!userBean.getLocation_url().trim().equals("")) {
                        paint.setTextSize((int) (24));
                        strText = userBean.getLocation_url();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                        // printcustomnewpos(ret,userBean.getLocation_url(),20,1,true);
                    }
                }

                PrinterTester.getInstance().printBitmap(bitmap);

                PrinterTester.getInstance().step(2);
                final String status = PrinterTester.getInstance().start();
                // int status_code = Integer.parseInt(PrinterTester.getInstance().getStatus());
                rv_ticketType_list.post(new Runnable() {
                    public void run() {
                        // CToast.show(getApplicationContext(),status);
                        if (status.equals("Out of paper ")) {
                            final AlertDialog alertDialog = new AlertDialog.Builder(
                                    getActivity()).create();

                            LayoutInflater inflater = getLayoutInflater();
                            View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                            alertDialog.setView(dialogView);
                            TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                            TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                            Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                            heading.setText(R.string.app_name);
                            msg_txt.setText(status);
                            btnOk.setText(getResources().getString(R.string.rePrint));
                            btnOk.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    alertDialog.dismiss();

                                    reprint_count = reprint_count + 1;
                                    isReprint = true;
                                    SharedStorage.setValue(getActivity(), "reprint_count",
                                            String.valueOf(reprint_count));
                                    SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                            String.valueOf(System.currentTimeMillis()));
                                    Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                                    ticketBookingDetailsViewModelBean.updateReprint(
                                            ticketBookingDetails_forreprint.getBooking_no(), reprint_count);
                                    try {
                                        printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails);
                                    } catch (Exception e) {
                                        e.printStackTrace();

                                    }
                                }
                            });
                            // Animate alert dialog box
                            androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                            ft.setCustomAnimations(android.R.animator.fade_in,
                                    android.R.animator.fade_out);
                            // Showing Alert Message
                            alertDialog.show();
                            alertDialog.setCancelable(false);

                        } else {

                            try {
                                isReprint = false;
                                // stop_progress_dialog();
                                // ticketBookingDetailsViewModelBean.insert(ticketBookingDetails);
                                topsheet_ticketDetails.dismiss();
                            } catch (Exception e) {
                                /* e.printStackTrace(); */
                                Log.e("Exception:", e.toString());
                            }

                            // callBT_forboom api call on separate thread
                            // new Thread(new Runnable() {
                            //
                            // @Override
                            // public void run() {
                            // try{
                            // // callBT_forboom();
                            // }catch(Exception e){
                            // e.printStackTrace();
                            // }
                            // }
                            // }).start();

                            // btn_checkin.setClickable(true);
                            // btn_checkin.setEnabled(true);
                        }

                    }
                });
            }
        }).start();

        // SEND

        // btnPrint.setEnabled(true);
        // btnPrint.setText("PRINT");
        // btnPrint.setBackgroundColor(Color.GREEN);
    }

    // private void printEazytapBillUsingSDK(TopSheetDialog topsheet_ticketDetails,
    // TicketBookingDetails ticketBookingDetails) {
    //
    // new Thread(new Runnable() {
    // public void run() {
    //
    // PrinterTester.getInstance().init();
    // Bitmap bitmap = null;
    // Bitmap bitmap1 = null;
    // JSONObject jsonRequest = new JSONObject();
    // JSONObject jsonImageObj = new JSONObject();
    //
    // String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
    // if (arrLocName.length <= 1) {
    // bitmap = Bitmap.createBitmap(400, 680, Bitmap.Config.ARGB_8888);
    // } else {
    // Integer bitmapHeight = 680 + ((arrLocName.length - 1) * 24);
    // bitmap = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
    // }
    //
    // bitmap.eraseColor(Color.WHITE);
    //
    //
    // String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(),
    // 35);
    // if (arrLocAddress.length <= 1) {
    // bitmap1 = Bitmap.createBitmap(400, 680, Bitmap.Config.ARGB_8888);
    // } else {
    // Integer bitmapHeight = 680 + ((arrLocAddress.length - 1) * 24);
    // bitmap1 = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
    // }
    //
    // bitmap1.eraseColor(Color.WHITE);
    //
    // String heading_activity="";
    // if(ticketBookingDetails.getActivity_name().contains("LIGHT")){
    // // heading_activity =
    // removeLastChar(ticketBookingDetails.getActivity_name());
    // heading_activity = ticketBookingDetails.getActivity_name();
    // }
    // else {
    // heading_activity = ticketBookingDetails.getActivity_name();
    // }
    //
    // Canvas canvas = new Canvas(bitmap);
    // Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    // Typeface typeface = Typeface.createFromAsset(getActivity().getAssets(),
    // "fonts/OpenSans-Bold.ttf");
    // paint.setTypeface(typeface);
    // paint.setColor(Color.rgb(0, 0, 0));
    // Rect bounds = new Rect();
    // String strText="";
    // int x=0;
    // int y=0;
    // // Set first line in Bitmap
    // paint.setTextSize((int) (35));
    // // strText =
    // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
    // // String[] arrLocName = breakStringToLines(strText,35);
    // for (String strLocName : arrLocName) {
    // if (null != strLocName && !strLocName.trim().equals("")) {
    // paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width()) / 2;
    // y += 40;
    // canvas.drawText(strLocName, x, y, paint);
    // }
    // }
    //
    // paint.setTextSize((int) (33));
    // // strText =
    // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
    // // String[] arrLocName = breakStringToLines(strText,35);
    // for (String strLocName : arrLocAddress) {
    // if (null != strLocName && !strLocName.trim().equals("")) {
    // paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width()) / 2;
    // y += 38;
    // canvas.drawText(strLocName, x, y, paint);
    // }
    // }
    //
    // paint.setTextSize((int) (33));
    // strText = heading_activity;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 38;
    // canvas.drawText(strText, x, y, paint);
    //
    // if(isReprint){
    // paint.setTextSize((int) (28));
    // strText = "Duplicate Ticket";
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // }
    //
    // if(userBean.getLocation_gst() != null){
    // if(!userBean.getLocation_gst().trim().equals("")){
    // // printcustomnewpos( ret,userBean.getLocation_gst()+" \n"+"B.No
    // :"+ticketBookingDetails.getBooking_no(),18,1,true);
    // paint.setTextSize((int) (28));
    // strText = userBean.getLocation_gst();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (28));
    // strText = "B.No :"+ticketBookingDetails.getBooking_no();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // }
    // else {
    // // printcustomnewpos( ret,"B.No
    // :"+ticketBookingDetails.getBooking_no(),20,1,true);
    // paint.setTextSize((int) (28));
    // strText = "B.No :"+ticketBookingDetails.getBooking_no();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // }
    // }
    // else {
    // // printcustomnewpos( ret,"B.No
    // :"+ticketBookingDetails.getBooking_no(),20,1,true);
    // paint.setTextSize((int) (28));
    // strText = "B.No :"+ticketBookingDetails.getBooking_no();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // }
    //
    // paint.setTextSize((int) (28));
    // strText = "Ticket Number : "+ticket_number;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    //
    // if(ticketBookingDetails.getShow_time()==null){
    // //printcustomnewpos(ret,"CheckIn Time :
    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);
    // paint.setTextSize((int) (20));
    // strText = "CheckIn Time : "+ticketBookingDetails.getBooking_time();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // }else
    // if (ticketBookingDetails.getShow_time().equals("")){
    // paint.setTextSize((int) (20));
    // strText = "CheckIn Time : "+ticketBookingDetails.getBooking_time();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // // printcustomnewpos(ret,"CheckIn Time :
    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);
    //
    // }else{
    // paint.setTextSize((int) (20));
    // strText = "Show Time : "+ticketBookingDetails.getShow_time();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (20));
    // strText = "CheckIn Time : "+ticketBookingDetails.getBooking_time();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 25;
    // canvas.drawText(strText, x, y, paint);
    // //printcustomnewpos(ret,"Show Time :
    // "+ticketBookingDetails.getShow_time()+"\n",23,1,true);
    // // printcustomnewpos(ret,"CheckIn Time :
    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);
    //
    // }
    //
    //
    // // Set sixth line in Bitmap
    // paint.setTextSize((int) (33));
    // strText = "OPR : "+entry_userName;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // x = 25;
    // y += 40;
    // canvas.drawText(strText, x, y, paint);
    //
    // y += 20;
    // paint.setTextSize((int) (24));
    // strText = "-------------------------------------------------------";
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = 25;
    // y += 24;
    // canvas.drawText(strText, x, y, paint);
    // double fare= 0.00;
    // double gst_fare= 0.00;
    // double sgst_calc=0.00;
    // double cgst_calc=0.00;
    // fare = ticketBookingDetails.getTotal_amt()*100;
    // gst_fare= Double.parseDouble(String.format("%.2f", fare/118));
    //
    // sgst_calc= Double.parseDouble(String.format("%.2f",(gst_fare*9)/100));
    // cgst_calc= Double.parseDouble(String.format("%.2f",(gst_fare*9)/100));
    //
    // paint.setTextSize((int) (38));
    // strText = "RATE : RS. "+gst_fare;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 45;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (38));
    // strText = "TOTAL QTY : "+ticketBookingDetails.getVisitor_count_adult();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 45;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (28));
    // strText = "GST : 18%";
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 32;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (28));
    // strText = "CGST : "+cgst_calc;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 32;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (28));
    // strText = "SGST : "+sgst_calc;
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width())/2;
    // y += 32;
    // canvas.drawText(strText, x, y, paint);
    //
    //
    // paint.setTextSize((int) (38));
    // strText = "TOTAL : RS. "+ticketBookingDetails.getTotal_amt();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width()) / 2;
    // y += 40;
    // canvas.drawText(strText, x, y, paint);
    //
    // paint.setTextSize((int) (24));
    // strText = "-------------------------------------------------------";
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = 25;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    //
    // // TODO - DONE
    // if(ticketBookingDetails.getFooter_message()!=null){
    // if(!ticketBookingDetails.getFooter_message().equals("")){
    // paint.setTextSize((int) (27));
    // strText = ticketBookingDetails.getFooter_message();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = 25;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // // printcustomnewpos(ret,ticketBookingDetails.getFooter_message(), 20, 1,
    // true);
    //
    // }
    // }
    //
    // // TODO - DONE
    // if(userBean.getLocation_url() != null){
    // if(!userBean.getLocation_url().trim().equals("")){
    // paint.setTextSize((int) (24));
    // strText = userBean.getLocation_url();
    // paint.getTextBounds(strText, 0, strText.length(), bounds);
    // x = (bitmap.getWidth() - bounds.width()) / 2;
    // y += 30;
    // canvas.drawText(strText, x, y, paint);
    // // printcustomnewpos(ret,userBean.getLocation_url(),20,1,true);
    // }
    // }
    //
    // PrinterTester.getInstance().printBitmap(bitmap);
    //
    // PrinterTester.getInstance().step(2);
    // final String status = PrinterTester.getInstance().start();
    // // int status_code =
    // Integer.parseInt(PrinterTester.getInstance().getStatus());
    // rv_ticketType_list.post(new Runnable() {
    // public void run() {
    // // CToast.show(getApplicationContext(),status);
    // if (status.equals("Out of paper ")){
    // final AlertDialog alertDialog = new AlertDialog.Builder(
    // getActivity()).create();
    //
    // LayoutInflater inflater = getLayoutInflater();
    // View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
    // alertDialog.setView(dialogView);
    // TextView heading = (TextView) dialogView.findViewById(R.id.heading);
    // TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
    // Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
    //
    // heading.setText(R.string.app_name);
    // msg_txt.setText(status);
    // btnOk.setText(getResources().getString(R.string.rePrint));
    // btnOk.setOnClickListener(new View.OnClickListener() {
    // @Override
    // public void onClick(View view) {
    // alertDialog.dismiss();
    //
    // reprint_count=reprint_count+1;
    // isReprint=true;
    // SharedStorage.setValue(getActivity(),"reprint_count",
    // String.valueOf(reprint_count));
    // LocalDate currentDate = null;
    // if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
    // currentDate = LocalDate.now();
    // }
    // SharedStorage.setValue(getActivity(),"reprint_count_date",
    // String.valueOf(currentDate));
    // ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails_forreprint.getBooking_no(),
    // reprint_count);
    // try {
    // printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails);
    // } catch (Exception e) {
    // e.printStackTrace();
    //
    // }
    // }
    // });
    // //Animate alert dialog box
    // androidx.fragment.app.FragmentTransaction ft =
    // getFragmentManager().beginTransaction();
    // ft.setCustomAnimations(android.R.animator.fade_in,
    // android.R.animator.fade_out);
    // // Showing Alert Message
    // alertDialog.show();
    // alertDialog.setCancelable(false);
    //
    // }
    // else{
    //
    // try {
    // isReprint=false;
    // // stop_progress_dialog();
    // //ticketBookingDetailsViewModelBean.insert(ticketBookingDetails);
    // topsheet_ticketDetails.dismiss();
    // } catch (Exception e) {
    // /*e.printStackTrace();*/
    // Log.e("Exception:", e.toString());
    // }
    //
    // // callBT_forboom api call on separate thread
    //// new Thread(new Runnable() {
    ////
    //// @Override
    //// public void run() {
    //// try{
    //// // callBT_forboom();
    //// }catch(Exception e){
    //// e.printStackTrace();
    //// }
    //// }
    //// }).start();
    //
    // // btn_checkin.setClickable(true);
    // //btn_checkin.setEnabled(true);
    // }
    //
    // }
    // });
    // }
    // }).start();
    //
    // // SEND
    //
    //// btnPrint.setEnabled(true);
    //// btnPrint.setText("PRINT");
    //// btnPrint.setBackgroundColor(Color.GREEN);
    //
    //
    //
    //
    // }

    public void printEazytapBillUsingSDKForReprint(TicketBookingDetails ticketBookingDetails) {
        reprint_count = reprint_count + 1;
        SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
        ticketBookingDetails.setReprint_count(reprint_count);
        ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails.getBooking_no(), reprint_count);

        new Thread(new Runnable() {
            public void run() {

                PrinterTester.getInstance().init();
                Bitmap bitmap = null;
                Bitmap bitmap1 = null;
                JSONObject jsonRequest = new JSONObject();
                JSONObject jsonImageObj = new JSONObject();

                String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
                if (arrLocName.length <= 1) {
                    bitmap = Bitmap.createBitmap(400, 680, Bitmap.Config.ARGB_8888);
                } else {
                    Integer bitmapHeight = 680 + ((arrLocName.length - 1) * 24);
                    bitmap = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }

                bitmap.eraseColor(Color.WHITE);

                String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(), 35);
                if (arrLocAddress.length <= 1) {
                    bitmap1 = Bitmap.createBitmap(400, 680, Bitmap.Config.ARGB_8888);
                } else {
                    Integer bitmapHeight = 680 + ((arrLocAddress.length - 1) * 24);
                    bitmap1 = Bitmap.createBitmap(400, bitmapHeight, Bitmap.Config.ARGB_8888);
                }

                bitmap1.eraseColor(Color.WHITE);

                String heading_activity = "";
                if (ticketBookingDetails.getActivity_name().contains("LIGHT")) {
                    // heading_activity = removeLastChar(ticketBookingDetails.getActivity_name());
                    heading_activity = ticketBookingDetails.getActivity_name();
                } else {
                    heading_activity = ticketBookingDetails.getActivity_name();
                }

                Canvas canvas = new Canvas(bitmap);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                Typeface typeface = Typeface.createFromAsset(getActivity().getAssets(), "fonts/OpenSans-Bold.ttf");
                paint.setTypeface(typeface);
                paint.setColor(Color.rgb(0, 0, 0));
                Rect bounds = new Rect();
                String strText = "";
                int x = 0;
                int y = 0;
                // Set first line in Bitmap
                paint.setTextSize((int) (35));
                // strText =
                // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
                // String[] arrLocName = breakStringToLines(strText,35);
                for (String strLocName : arrLocName) {
                    if (null != strLocName && !strLocName.trim().equals("")) {
                        paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 40;
                        canvas.drawText(strLocName, x, y, paint);
                    }
                }

                paint.setTextSize((int) (33));
                // strText =
                // SharedStorage.getValue(VehicleOwnerRegistrationActivity.this,"parkinglocation");
                // String[] arrLocName = breakStringToLines(strText,35);
                for (String strLocName : arrLocAddress) {
                    if (null != strLocName && !strLocName.trim().equals("")) {
                        paint.getTextBounds(strLocName, 0, strLocName.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 38;
                        canvas.drawText(strLocName, x, y, paint);
                    }
                }

                paint.setTextSize((int) (33));
                strText = heading_activity;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 38;
                canvas.drawText(strText, x, y, paint);
                if (isReprint) {
                    paint.setTextSize((int) (28));
                    strText = "Duplicate Ticket";
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }

                if (userBean.getLocation_gst() != null) {
                    if (!userBean.getLocation_gst().trim().equals("")) {
                        // printcustomnewpos( ret,userBean.getLocation_gst()+" \n"+"B.No
                        // :"+ticketBookingDetails.getBooking_no(),18,1,true);
                        paint.setTextSize((int) (28));
                        strText = userBean.getLocation_gst();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);

                        paint.setTextSize((int) (28));
                        strText = "B.No :" + ticketBookingDetails.getBooking_no();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                    } else {
                        // printcustomnewpos( ret,"B.No
                        // :"+ticketBookingDetails.getBooking_no(),20,1,true);
                        paint.setTextSize((int) (28));
                        strText = "B.No :" + ticketBookingDetails.getBooking_no();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                    }
                } else {
                    // printcustomnewpos( ret,"B.No
                    // :"+ticketBookingDetails.getBooking_no(),20,1,true);
                    paint.setTextSize((int) (28));
                    strText = "B.No :" + ticketBookingDetails.getBooking_no();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                }

                paint.setTextSize((int) (28));
                strText = "Ticket Number : " + ticket_number;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                if (ticketBookingDetails.getShow_time() == null) {
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);
                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                } else if (ticketBookingDetails.getShow_time().equals("")) {
                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);

                } else {
                    paint.setTextSize((int) (20));
                    strText = "Show Time : " + ticketBookingDetails.getShow_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);

                    paint.setTextSize((int) (20));
                    strText = "CheckIn Time : " + ticketBookingDetails.getBooking_time();
                    paint.getTextBounds(strText, 0, strText.length(), bounds);
                    x = (bitmap.getWidth() - bounds.width()) / 2;
                    y += 30;
                    canvas.drawText(strText, x, y, paint);
                    // printcustomnewpos(ret,"Show Time :
                    // "+ticketBookingDetails.getShow_time()+"\n",23,1,true);
                    // printcustomnewpos(ret,"CheckIn Time :
                    // "+ticketBookingDetails.getBooking_time()+"\n",23,1,true);

                }

                // Set sixth line in Bitmap
                paint.setTextSize((int) (33));
                strText = "OPR : " + entry_userName;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                x = 20;
                y += 40;
                canvas.drawText(strText, x, y, paint);

                y += 20;
                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 24;
                canvas.drawText(strText, x, y, paint);
                double fare = 0.00;
                double gst_fare = 0.00;
                double sgst_calc = 0.00;
                double cgst_calc = 0.00;
                fare = ticketBookingDetails.getTotal_amt() * 100;
                gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));

                sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
                cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

                paint.setTextSize((int) (38));
                strText = "RATE :  RS. " + gst_fare;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 45;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (38));
                strText = "TOTAL QTY :  " + ticketBookingDetails.getVisitor_count_adult();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 45;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "GST :  18%";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "CGST :  " + cgst_calc;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (28));
                strText = "SGST :  " + sgst_calc;
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 32;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (38));
                strText = "TOTAL : RS. " + ticketBookingDetails.getTotal_amt();
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = (bitmap.getWidth() - bounds.width()) / 2;
                y += 40;
                canvas.drawText(strText, x, y, paint);

                paint.setTextSize((int) (24));
                strText = "-------------------------------------------------------";
                paint.getTextBounds(strText, 0, strText.length(), bounds);
                x = 25;
                y += 30;
                canvas.drawText(strText, x, y, paint);

                // TODO - DONE
                if (ticketBookingDetails.getFooter_message() != null) {
                    if (!ticketBookingDetails.getFooter_message().equals("")) {
                        paint.setTextSize((int) (27));
                        strText = ticketBookingDetails.getFooter_message();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = 25;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                        // printcustomnewpos(ret,ticketBookingDetails.getFooter_message(), 20, 1, true);

                    }
                }

                // TODO - DONE
                if (userBean.getLocation_url() != null) {
                    if (!userBean.getLocation_url().trim().equals("")) {
                        paint.setTextSize((int) (24));
                        strText = userBean.getLocation_url();
                        paint.getTextBounds(strText, 0, strText.length(), bounds);
                        x = (bitmap.getWidth() - bounds.width()) / 2;
                        y += 30;
                        canvas.drawText(strText, x, y, paint);
                        // printcustomnewpos(ret,userBean.getLocation_url(),20,1,true);
                    }
                }

                PrinterTester.getInstance().printBitmap(bitmap);

                PrinterTester.getInstance().step(2);
                final String status = PrinterTester.getInstance().start();
                // int status_code = Integer.parseInt(PrinterTester.getInstance().getStatus());
                rv_ticketType_list.post(new Runnable() {
                    public void run() {
                        // CToast.show(getApplicationContext(),status);
                        if (status.equals("Out of paper ")) {
                            final AlertDialog alertDialog = new AlertDialog.Builder(
                                    getActivity()).create();

                            LayoutInflater inflater = getLayoutInflater();
                            View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                            alertDialog.setView(dialogView);
                            TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                            TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                            Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                            heading.setText(R.string.app_name);
                            msg_txt.setText(status);
                            btnOk.setText(getResources().getString(R.string.rePrint));
                            btnOk.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    alertDialog.dismiss();
                                    reprint_count = reprint_count + 1;
                                    isReprint = true;
                                    SharedStorage.setValue(getActivity(), "reprint_count",
                                            String.valueOf(reprint_count));
                                    SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                            String.valueOf(System.currentTimeMillis()));
                                    Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                                    ticketBookingDetailsViewModelBean
                                            .updateReprint(ticketBookingDetails.getBooking_no(), reprint_count);

                                    try {
                                        printEazytapBillUsingSDK(topsheet_ticketDetails, ticketBookingDetails);
                                    } catch (Exception e) {

                                        e.printStackTrace();

                                    }
                                }
                            });
                            // Animate alert dialog box
                            androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                            ft.setCustomAnimations(android.R.animator.fade_in,
                                    android.R.animator.fade_out);
                            // Showing Alert Message
                            alertDialog.show();
                            alertDialog.setCancelable(false);

                        } else {

                            try {
                                isReprint = false;
                                // stop_progress_dialog();
                                // ticketBookingDetailsViewModelBean.insert(ticketBookingDetails);
                                topsheet_ticketDetails.dismiss();
                            } catch (Exception e) {
                                /* e.printStackTrace(); */
                                Log.e("Exception:", e.toString());
                            }

                            // callBT_forboom api call on separate thread
                            // new Thread(new Runnable() {
                            //
                            // @Override
                            // public void run() {
                            // try{
                            // // callBT_forboom();
                            // }catch(Exception e){
                            // e.printStackTrace();
                            // }
                            // }
                            // }).start();

                            // btn_checkin.setClickable(true);
                            // btn_checkin.setEnabled(true);
                        }

                    }
                });
            }
        }).start();

        // SEND

        // btnPrint.setEnabled(true);
        // btnPrint.setText("PRINT");
        // btnPrint.setBackgroundColor(Color.GREEN);

    }

    public static String[] breakStringToLines(String str, int maxLength) {
        StringBuilder result = new StringBuilder();
        while (str.length() > maxLength) {
            // Attempt to break on whitespace first,
            int breakingIndex = lastIndexOfRegex(str, "\\s", maxLength);

            // Then on other non-alphanumeric characters,
            if (breakingIndex == NOT_FOUND)
                breakingIndex = lastIndexOfRegex(str, "[^a-zA-Z0-9]", maxLength);

            // And if all else fails, break in the middle of the word
            if (breakingIndex == NOT_FOUND)
                breakingIndex = maxLength;

            // Append each prepared line to the builder
            result.append(str.substring(0, breakingIndex + 1));
            result.append("\n");

            // And start the next line
            str = str.substring(breakingIndex + 1);
        }

        // Check if there are any residual characters left
        if (str.length() > 0) {
            result.append(str);
        }

        // Return the resulting string
        return result.toString().split("\n");
    }

    // lastIndexOfRegex
    public static int lastIndexOfRegex(String str, String toFind, int fromIndex) {
        // Limit the search by searching on a suitable substring
        return lastIndexOfRegex(str.substring(0, fromIndex), toFind);
    }

    // lastIndexOfRegex
    public static int lastIndexOfRegex(String str, String toFind) {
        Pattern pattern = Pattern.compile(toFind);
        Matcher matcher = pattern.matcher(str);

        // Default to the NOT_FOUND constant
        int lastIndex = NOT_FOUND;

        // Search for the given pattern
        while (matcher.find()) {
            lastIndex = matcher.start();
        }

        return lastIndex;
    }

    private void printBillnew(TopSheetDialog topsheet_ticketDetails, TicketBookingDetails ticketBookingDetails) {
        Log.e("!!!REPRINT_CHECK!!!", "printBillnew STARTED. Current reprint_count field: " + reprint_count);
        String saved = SharedStorage.getValue(getActivity(), "reprint_count");
        Log.e("!!!REPRINT_CHECK!!!", "printBillnew Storage Value: " + saved);

        // Ensure ticketBookingDetails and userBean are set before calling this method
        if (ticketBookingDetails == null || userBean == null) {
            throw new IllegalStateException("TicketBookingDetails and UserBean must be initialized.");
        }
        // Printing configuration
        printCustomnew(userBean.getLocation_name() + "\n", 33, 1, true);
        printCustomnew(userBean.getLocation_address() + "\n", 33, 1, true);

        // Activity Name
        String heading_activity = ticketBookingDetails.getActivity_name();
        printCustomnew(heading_activity + "\n", 33, 1, true);

        // GST and Booking No
        if (userBean.getLocation_gst() != null && !userBean.getLocation_gst().trim().equals("")) {
            printCustomnew(userBean.getLocation_gst() + "\n", 28, 1, true);
        }
        printCustomnew("B.No: " + ticketBookingDetails.getBooking_no() + "\n", 28, 1, true);

        // Ticket Number
        printCustomnew("Ticket Number: " + ticket_number + "\n", 28, 1, true);

        // Time Information
        if (ticketBookingDetails.getShow_time() == null || ticketBookingDetails.getShow_time().equals("")) {
            printCustomnew("CheckIn Time: " + ticketBookingDetails.getBooking_time() + "\n", 22, 0, false);
        } else {
            printCustomnew("Show Time: " + ticketBookingDetails.getShow_time() + "\n", 24, 0, true);
            printCustomnew("CheckIn Time: " + ticketBookingDetails.getBooking_time() + "\n", 24, 0, true);
        }

        // Operator
        printCustomnew("OPR: " + entry_userName + "\n", 33, 0, false);

        // Divider
        printCustomnew("------------------------------------------------------\n", 22, 1, true);

        // Fare Calculation
        double fare = ticketBookingDetails.getTotal_amt() * 100;
        double gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));
        double sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
        double cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

        printCustomnew("RATE: RS. " + gst_fare + "\n", 38, 1, false);
        printCustomnew("TOTAL QTY: " + ticketBookingDetails.getVisitor_count_adult() + "\n", 38, 1, false);
        printCustomnew("GST: 18%\n", 28, 1, false);
        printCustomnew("CGST: " + cgst_calc + "\n", 28, 1, false);
        printCustomnew("SGST: " + sgst_calc + "\n", 28, 1, false);
        printCustomnew("TOTAL: RS. " + ticketBookingDetails.getTotal_amt() + "\n", 38, 1, false);

        // Footer
        printCustomnew("------------------------------------------------------\n", 22, 1, true);

        if (ticketBookingDetails.getFooter_message() != null && !ticketBookingDetails.getFooter_message().equals("")) {
            printCustomnew(ticketBookingDetails.getFooter_message() + "\n", 27, 1, true);
        }

        if (userBean.getLocation_url() != null && !userBean.getLocation_url().trim().equals("")) {
            printCustomnew(userBean.getLocation_url() + "\n", 24, 1, true);
        }

        printCustomnew("\n", 27, 1, true);
        printCustomnew("\n", 27, 1, true);

        // // Finalize print
        // try {
        // // Assuming the implementation to send the print commands
        // // smsuiservice.cutPaper(null); // If there's a method to cut paper
        //
        // int status = smsuiservice.updatePrinterState();
        // // int status = smsuiservice.getPrinterPaper();
        //
        // if (status == 1) {
        //
        // topsheet_ticketDetails.dismiss();
        //
        // } else if (status == 4) {
        // // OUT OF PAPER
        // datamodel.isOutOfPaper=true;
        // isOutOfPaper = true;
        // final AlertDialog alertDialog = new AlertDialog.Builder(
        // getActivity()).create();
        //
        // LayoutInflater inflater = getLayoutInflater();
        // View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        // alertDialog.setView(dialogView);
        // TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        // TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        // Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        //
        // heading.setText(R.string.app_name);
        // msg_txt.setText("Out of Paper");
        // btnOk.setText(getResources().getString(R.string.rePrint));
        // btnOk.setOnClickListener(new View.OnClickListener() {
        // @Override
        // public void onClick(View view) {
        // alertDialog.dismiss();
        // reprint_count=reprint_count+1;
        // SharedStorage.setValue(getActivity(),"reprint_count",
        // String.valueOf(reprint_count));
        // ticketBookingDetails.setReprint_count(reprint_count);
        // ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails.getBooking_no(),
        // reprint_count);
        //
        // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
        //
        //
        //// try {
        //// printBillnew(topsheet_ticketDetails,ticketBookingDetails);
        //// } catch (Exception e) {
        ////
        //// e.printStackTrace();
        ////
        //// }
        // }
        // });
        // //Animate alert dialog box
        // androidx.fragment.app.FragmentTransaction ft =
        // getFragmentManager().beginTransaction();
        // ft.setCustomAnimations(android.R.animator.fade_in,
        // android.R.animator.fade_out);
        // // Showing Alert Message
        // alertDialog.show();
        // alertDialog.setCancelable(false);
        // } else {
        // final AlertDialog alertDialog = new AlertDialog.Builder(
        // getActivity()).create();
        //
        // LayoutInflater inflater = getLayoutInflater();
        // View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        // alertDialog.setView(dialogView);
        // TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        // TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        // Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        //
        // heading.setText(R.string.app_name);
        // msg_txt.setText("Please try again");
        // btnOk.setText(getResources().getString(R.string.rePrint));
        // btnOk.setOnClickListener(new View.OnClickListener() {
        // @Override
        // public void onClick(View view) {
        // alertDialog.dismiss();
        // reprint_count=reprint_count+1;
        // SharedStorage.setValue(getActivity(),"reprint_count",
        // String.valueOf(reprint_count));
        // ticketBookingDetails.setReprint_count(reprint_count);
        // ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails.getBooking_no(),
        // reprint_count);
        //
        // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
        //
        //
        //// try {
        //// printBillnew(topsheet_ticketDetails,ticketBookingDetails);
        //// } catch (Exception e) {
        ////
        //// e.printStackTrace();
        ////
        //// }
        // }
        // });
        // //Animate alert dialog box
        // androidx.fragment.app.FragmentTransaction ft =
        // getFragmentManager().beginTransaction();
        // ft.setCustomAnimations(android.R.animator.fade_in,
        // android.R.animator.fade_out);
        // // Showing Alert Message
        // alertDialog.show();
        // alertDialog.setCancelable(false);
        // }
        //
        // }
        // catch (RemoteException e) {
        // e.printStackTrace();
        // }

    }

    // for reprint from menu
    public void printBillnewforReprint(TicketBookingDetails ticketBookingDetails) {
        reprint_count = reprint_count + 1;
        Log.e("!!!REPRINT_CHECK!!!", "INCREMENT (Menu Reprint): " + reprint_count);
//        CToast.show(getActivity(), "Menu Reprint Count: " + reprint_count);
        SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
        ticketBookingDetails.setReprint_count(reprint_count);
        ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails.getBooking_no(), reprint_count);
        // Ensure ticketBookingDetails and userBean are set before calling this method
        if (ticketBookingDetails == null || userBean == null) {
            throw new IllegalStateException("TicketBookingDetails and UserBean must be initialized.");
        }
        // Printing configuration
        printCustomnew(userBean.getLocation_name() + "\n", 33, 1, true);
        printCustomnew(userBean.getLocation_address() + "\n", 33, 1, true);

        // Activity Name
        String heading_activity = ticketBookingDetails.getActivity_name();
        printCustomnew(heading_activity + "\n", 33, 1, true);

        // GST and Booking No
        if (userBean.getLocation_gst() != null && !userBean.getLocation_gst().trim().equals("")) {
            printCustomnew(userBean.getLocation_gst() + "\n", 28, 1, true);
        }
        printCustomnew("B.No: " + ticketBookingDetails.getBooking_no() + "\n", 28, 1, true);

        // Ticket Number
        printCustomnew("Ticket Number: " + ticket_number + "\n", 28, 1, true);

        // Time Information
        if (ticketBookingDetails.getShow_time() == null || ticketBookingDetails.getShow_time().equals("")) {
            printCustomnew("CheckIn Time: " + ticketBookingDetails.getBooking_time() + "\n", 22, 0, false);
        } else {
            printCustomnew("Show Time: " + ticketBookingDetails.getShow_time() + "\n", 24, 0, true);
            printCustomnew("CheckIn Time: " + ticketBookingDetails.getBooking_time() + "\n", 24, 0, true);
        }

        // Operator
        printCustomnew("OPR: " + entry_userName + "\n", 33, 0, false);

        // Divider
        printCustomnew("------------------------------------------------------\n", 22, 1, true);

        // Fare Calculation
        double fare = ticketBookingDetails.getTotal_amt() * 100;
        double gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));
        double sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
        double cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

        printCustomnew("RATE: RS. " + gst_fare + "\n", 38, 1, false);
        printCustomnew("TOTAL QTY: " + ticketBookingDetails.getVisitor_count_adult() + "\n", 38, 1, false);
        printCustomnew("GST: 18%\n", 28, 1, false);
        printCustomnew("CGST: " + cgst_calc + "\n", 28, 1, false);
        printCustomnew("SGST: " + sgst_calc + "\n", 28, 1, false);
        printCustomnew("TOTAL: RS. " + ticketBookingDetails.getTotal_amt() + "\n", 38, 1, false);

        // Footer
        printCustomnew("------------------------------------------------------\n", 22, 1, true);

        if (ticketBookingDetails.getFooter_message() != null && !ticketBookingDetails.getFooter_message().equals("")) {
            printCustomnew(ticketBookingDetails.getFooter_message() + "\n", 27, 1, true);
        }

        if (userBean.getLocation_url() != null && !userBean.getLocation_url().trim().equals("")) {
            printCustomnew(userBean.getLocation_url() + "\n", 24, 1, true);
        }

        printCustomnew("\n", 27, 1, true);
        printCustomnew("\n", 27, 1, true);

        // Finalize print
        try {
            // Assuming the implementation to send the print commands
            // smsuiservice.cutPaper(null); // If there's a method to cut paper

            int status = smsuiservice.updatePrinterState();

            if (status == 1) {
                datamodel.ticketBookingDetails_forreprint = null;

            } else if (status == 4) {
                // OUT OF PAPER
                datamodel.isOutOfPaper = true;
                isOutOfPaper = true;
                final AlertDialog alertDialog = new AlertDialog.Builder(
                        getActivity()).create();

                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                alertDialog.setView(dialogView);
                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                heading.setText(R.string.app_name);
                msg_txt.setText("Out of Paper");
                Log.e("!!!REPRINT_CHECK!!!", "Showing Dialog: Out of Paper (Sunmi/Udiyima)");
                btnOk.setText("RePrint");
                btnOk.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        reprint_count = reprint_count + 1;
                        Log.e("!!!REPRINT_CHECK!!!", "INCREMENT (Ticket Error OutofPaper): " + reprint_count);
//                        CToast.show(getActivity(), "Error Reprint Count: " + reprint_count);
                        SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
                        ticketBookingDetails.setReprint_count(reprint_count);
                        SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                String.valueOf(System.currentTimeMillis()));
                        Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                        ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails.getBooking_no(),
                                reprint_count);

                        printBillnew(topsheet_ticketDetails, ticketBookingDetails);

                        // try {
                        // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
                        // } catch (Exception e) {
                        //
                        // e.printStackTrace();
                        //
                        // }
                    }
                });
                // Animate alert dialog box
                androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                ft.setCustomAnimations(android.R.animator.fade_in,
                        android.R.animator.fade_out);
                // Showing Alert Message
                alertDialog.show();
                alertDialog.setCancelable(false);
            } else {
                final AlertDialog alertDialog = new AlertDialog.Builder(
                        getActivity()).create();

                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                alertDialog.setView(dialogView);
                TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                heading.setText(R.string.app_name);
                msg_txt.setText("Please try again");
                btnOk.setText(getResources().getString(R.string.rePrint));
                btnOk.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                        reprint_count = reprint_count + 1;
                        Log.e("!!!REPRINT_CHECK!!!", "INCREMENT (Ticket Error Retry): " + reprint_count);
//                        CToast.show(getActivity(), "Retry Reprint Count: " + reprint_count);
                        SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
                        SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                                String.valueOf(System.currentTimeMillis()));
                        Log.e("!!!REPRINT_CHECK!!!", "Timestamp saved: " + System.currentTimeMillis());
                        printBillnew(topsheet_ticketDetails, ticketBookingDetails);

                        // try {
                        // printBillnew(topsheet_ticketDetails,ticketBookingDetails);
                        // } catch (Exception e) {
                        //
                        // e.printStackTrace();
                        //
                        // }
                    }
                });

                // Animate alert dialog box
                androidx.fragment.app.FragmentTransaction ft = getFragmentManager()
                        .beginTransaction();
                ft.setCustomAnimations(android.R.animator.fade_in, android.R.animator.fade_out);
                // Showing Alert Message
                alertDialog.show();
                alertDialog.setCancelable(false);
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }

    }

    private void printCustomnew(String msg, int size, int align, boolean isBold) {
        /*
         * byte[] alignment = new byte[]{0x1B, 0x61, (byte) align}; // Align: 0=Left,
         * 1=Center, 2=Right
         * byte[] textSize;
         * byte[] fontStyle;
         *
         * // Set text size
         * switch (size) {
         * case 0:
         * textSize = new byte[]{0x1B, 0x21, 0x00}; // Normal size
         * break;
         * case 1:
         * textSize = new byte[]{0x1B, 0x21, 0x10}; // Medium size
         * break;
         * case 2:
         * textSize = new byte[]{0x1B, 0x21, 0x20}; // Large size
         * break;
         * default:
         * textSize = new byte[]{0x1B, 0x21, 0x00}; // Default to normal
         * }
         *
         * // Set font style
         * if (isBold) {
         * fontStyle = new byte[]{0x1B, 0x45, 0x01}; // Bold
         * } else {
         * fontStyle = new byte[]{0x1B, 0x45, 0x00}; // Normal
         * }
         *
         * try {
         * smsuiservice.sendRAWData(alignment, null);
         * smsuiservice.sendRAWData(textSize, null);
         * smsuiservice.sendRAWData(fontStyle, null);
         * smsuiservice.printText(msg, null);
         * } catch (RemoteException e) {
         * e.printStackTrace();
         * }
         */

        // Print config "mode"
        byte[] cc = new byte[] { 0x1B, 0x21, 0x03 }; // 0- normal size text
        // byte[] cc1 = new byte[]{0x1B,0x21,0x00}; // 0- normal size text
        byte[] bb = new byte[] { 0x1B, 0x21, 0x08 }; // 1- only bold text
        byte[] bb2 = new byte[] { 0x1B, 0x21, 0x20 }; // 2- bold with medium text
        byte[] bb3 = new byte[] { 0x1B, 0x21, 0x10 }; // 3- bold with large text
        byte[] bb3bold = new byte[] { 0x1B, 0x45, 0x1 }; // 3- bold with large text
        byte[] bb3bunold = new byte[] { 0x1B, 0x45, 0x0 }; // 3- bold with large text

        try {
            smsuiservice.setAlignment(align, null);
            if (isBold) {
                smsuiservice.sendRAWData(bb3bold, null);
            } else {
                smsuiservice.sendRAWData(bb3bunold, null);
            }

            // smsuiservice.setFontSize(size,null);
            // smsuiservice.printText(msg,null);
            // Typeface typeface = Typeface.createFromAsset(getActivity().getAssets(),
            // "fonts/OpenSans-Bold.ttf");
            smsuiservice.printTextWithFont(msg, "fonts/OpenSans-Bold.ttf", size, null);

            // // Finalize print
            // try {
            // // Assuming the implementation to send the print commands
            // // smsuiservice.cutPaper(null); // If there's a method to cut paper
            //
            // int status = smsuiservice.updatePrinterState();
            // // int status = smsuiservice.getPrinterPaper();
            //
            // if (status == 1) {
            //
            // topsheet_ticketDetails.dismiss();
            //
            // } else if (status == 4) {
            // // OUT OF PAPER
            // datamodel.isOutOfPaper=true;
            // isOutOfPaper = true;
            // final AlertDialog alertDialog = new AlertDialog.Builder(
            // getActivity()).create();
            //
            // LayoutInflater inflater = getLayoutInflater();
            // View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
            // alertDialog.setView(dialogView);
            // TextView heading = (TextView) dialogView.findViewById(R.id.heading);
            // TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
            // Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
            //
            // heading.setText(R.string.app_name);
            // msg_txt.setText("Out of Paper");
            // btnOk.setText(getResources().getString(R.string.rePrint));
            // btnOk.setOnClickListener(new View.OnClickListener() {
            // @Override
            // public void onClick(View view) {
            // alertDialog.dismiss();
            // reprint_count=reprint_count+1;
            // SharedStorage.setValue(getActivity(),"reprint_count",
            // String.valueOf(reprint_count));
            // datamodel.ticketBookingDetails_forreprint.setReprint_count(reprint_count);
            // ticketBookingDetailsViewModelBean.updateReprint(
            // datamodel.ticketBookingDetails_forreprint.getBooking_no(), reprint_count);
            //
            // printBillnew(topsheet_ticketDetails,
            // datamodel.ticketBookingDetails_forreprint);
            //
            //
            //// try {
            //// printBillnew(topsheet_ticketDetails,ticketBookingDetails);
            //// } catch (Exception e) {
            ////
            //// e.printStackTrace();
            ////
            //// }
            // }
            // });
            // //Animate alert dialog box
            // androidx.fragment.app.FragmentTransaction ft =
            // getFragmentManager().beginTransaction();
            // ft.setCustomAnimations(android.R.animator.fade_in,
            // android.R.animator.fade_out);
            // // Showing Alert Message
            // alertDialog.show();
            // alertDialog.setCancelable(false);
            // } else {
            // final AlertDialog alertDialog = new AlertDialog.Builder(
            // getActivity()).create();
            //
            // LayoutInflater inflater = getLayoutInflater();
            // View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
            // alertDialog.setView(dialogView);
            // TextView heading = (TextView) dialogView.findViewById(R.id.heading);
            // TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
            // Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
            //
            // heading.setText(R.string.app_name);
            // msg_txt.setText("Please try again");
            // btnOk.setText(getResources().getString(R.string.rePrint));
            // btnOk.setOnClickListener(new View.OnClickListener() {
            // @Override
            // public void onClick(View view) {
            // alertDialog.dismiss();
            // reprint_count=reprint_count+1;
            // SharedStorage.setValue(getActivity(),"reprint_count",
            // String.valueOf(reprint_count));
            // datamodel.ticketBookingDetails_forreprint.setReprint_count(reprint_count);
            // ticketBookingDetailsViewModelBean.updateReprint(
            // datamodel.ticketBookingDetails_forreprint.getBooking_no(), reprint_count);
            //
            // printBillnew(topsheet_ticketDetails,
            // datamodel.ticketBookingDetails_forreprint);
            //
            //
            //// try {
            //// printBillnew(topsheet_ticketDetails,ticketBookingDetails);
            //// } catch (Exception e) {
            ////
            //// e.printStackTrace();
            ////
            //// }
            // }
            // });
            // //Animate alert dialog box
            // androidx.fragment.app.FragmentTransaction ft =
            // getFragmentManager().beginTransaction();
            // ft.setCustomAnimations(android.R.animator.fade_in,
            // android.R.animator.fade_out);
            // // Showing Alert Message
            // alertDialog.show();
            // alertDialog.setCancelable(false);
            // }
            //
            // }
            // catch (RemoteException e) {
            // e.printStackTrace();
            // }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public static String getOnlyDate(String dateTime) {
        if (dateTime == null || dateTime.isEmpty())
            return "";
        try {
            String[] parts = dateTime.split(" ");
            return parts[0]; // "2025-11-03"
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getOnlyTime(String dateTime) {
        if (dateTime == null || dateTime.isEmpty())
            return "";
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat outputFormat = new SimpleDateFormat("hh:mm a"); // 12-hour with AM/PM
            Date date = inputFormat.parse(dateTime);
            return outputFormat.format(date); // "11:13 AM"
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getFirstPart(String bookingNumber) {
        if (bookingNumber == null || bookingNumber.isEmpty())
            return "";
        try {
            int lastDash = bookingNumber.lastIndexOf("-");
            if (lastDash != -1) {
                return bookingNumber.substring(0, lastDash); // "146-17621"
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getLastPart(String bookingNumber) {
        if (bookingNumber == null || bookingNumber.isEmpty())
            return "";
        try {
            int lastDash = bookingNumber.lastIndexOf("-");
            if (lastDash != -1 && lastDash + 1 < bookingNumber.length()) {
                return bookingNumber.substring(lastDash + 1); // "49053"
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private void printRecieptUsingPineLab(TopSheetDialog topsheet_ticketDetails,
                                          TicketBookingDetails ticketBookingDetails) {
        Log.e("!!!REPRINT_CHECK!!!", "printRecieptUsingPineLab STARTED. Current count: " + reprint_count);
        ticketBookingDetails_forreprint = ticketBookingDetails;

        topsheet_ticketDetailsForReprint = topsheet_ticketDetails;

        if (!isBound || mService == null) {
            Log.e("PrintService", "Service is not bound or is null");
            return;
        }

        isFooterBatch = false; // Reset for new print job

        try {
            // Batch 1: Critical Data (Header up to TOTAL RS)
            JSONArray criticalPrintData = new JSONArray();

            String[] arrLocName = breakStringToLines(userBean.getLocation_name(), 35);
            String[] arrLocAddress = breakStringToLines(userBean.getLocation_address(), 35);

            String heading_activity = "";
            if (ticketBookingDetails.getActivity_name().contains("LIGHT")) {
                heading_activity = ticketBookingDetails.getActivity_name();
            } else {
                heading_activity = ticketBookingDetails.getActivity_name();
            }

            for (String strLocName : arrLocName) {
                if (null != strLocName && !strLocName.trim().equals("")) {
                    JSONObject obj = new JSONObject();
                    obj.put("PrintDataType", 0);
                    obj.put("PrinterWidth", 24);
                    obj.put("IsCenterAligned", true);
                    obj.put("DataToPrint", strLocName);
                    criticalPrintData.put(obj);
                }
            }

            for (String strLocName : arrLocAddress) {
                if (null != strLocName && !strLocName.trim().equals("")) {
                    JSONObject obj = new JSONObject();
                    obj.put("PrintDataType", 0);
                    obj.put("PrinterWidth", 24);
                    obj.put("IsCenterAligned", true);
                    obj.put("DataToPrint", strLocName);
                    criticalPrintData.put(obj);
                }
            }

            String strText = heading_activity;
            JSONObject activityLine = new JSONObject();
            activityLine.put("PrintDataType", 0);
            activityLine.put("PrinterWidth", 24);
            activityLine.put("IsCenterAligned", true);
            activityLine.put("DataToPrint", strText);
            criticalPrintData.put(activityLine);

            if (isReprint) {
                JSONObject obj = new JSONObject();
                obj.put("PrintDataType", 0);
                obj.put("PrinterWidth", 24);
                obj.put("IsCenterAligned", true);
                obj.put("DataToPrint", "Duplicate Ticket");
                criticalPrintData.put(obj);
            }

            if (userBean.getLocation_gst() != null && !userBean.getLocation_gst().trim().equals("")) {
                JSONObject obj = new JSONObject();
                obj.put("PrintDataType", 0);
                obj.put("PrinterWidth", 24);
                obj.put("IsCenterAligned", true);
                obj.put("DataToPrint", userBean.getLocation_gst());
                criticalPrintData.put(obj);
            }

            JSONObject tNo = new JSONObject();
            tNo.put("PrintDataType", 0);
            tNo.put("PrinterWidth", 24);
            tNo.put("IsCenterAligned", false);
            tNo.put("DataToPrint", "Ticket Number : " + ticket_number);
            criticalPrintData.put(tNo);

            String checkInTimeStr = "";
            if (ticketBookingDetails.getShow_time() != null && !ticketBookingDetails.getShow_time().equals("")) {
                JSONObject st = new JSONObject();
                st.put("PrintDataType", 0);
                st.put("PrinterWidth", 24);
                st.put("IsCenterAligned", false);
                st.put("DataToPrint", "Show Time : " + ticketBookingDetails.getShow_time());
                criticalPrintData.put(st);
                checkInTimeStr = "CheckIn Time : " + getOnlyDate(ticketBookingDetails.getBooking_time());
            } else {
                checkInTimeStr = "CheckIn Time :" + getOnlyDate(ticketBookingDetails.getBooking_time());
            }

            JSONObject cit = new JSONObject();
            cit.put("PrintDataType", 0);
            cit.put("PrinterWidth", 24);
            cit.put("IsCenterAligned", false);
            cit.put("DataToPrint", checkInTimeStr);
            criticalPrintData.put(cit);

            JSONObject cit2 = new JSONObject();
            cit2.put("PrintDataType", 0);
            cit2.put("PrinterWidth", 24);
            cit2.put("IsCenterAligned", false);
            cit2.put("DataToPrint", "              " + getOnlyTime(ticketBookingDetails.getBooking_time()));
            criticalPrintData.put(cit2);

            JSONObject oprLine = new JSONObject();
            oprLine.put("PrintDataType", 0);
            oprLine.put("PrinterWidth", 24);
            oprLine.put("IsCenterAligned", false);
            oprLine.put("DataToPrint", "OPR : " + entry_userName);
            criticalPrintData.put(oprLine);

            JSONObject b1 = new JSONObject();
            b1.put("PrintDataType", 0);
            b1.put("PrinterWidth", 24);
            b1.put("IsCenterAligned", false);
            b1.put("DataToPrint", "Booking No. : " + getFirstPart(bookingNumber) + "-");
            criticalPrintData.put(b1);

            JSONObject b2 = new JSONObject();
            b2.put("PrintDataType", 0);
            b2.put("PrinterWidth", 24);
            b2.put("IsCenterAligned", false);
            b2.put("DataToPrint", "               " + getLastPart(bookingNumber));
            criticalPrintData.put(b2);

            JSONObject sep1 = new JSONObject();
            sep1.put("PrintDataType", 0);
            sep1.put("PrinterWidth", 24);
            sep1.put("IsCenterAligned", true);
            sep1.put("DataToPrint", "------------------------");
            criticalPrintData.put(sep1);

            double fare = ticketBookingDetails.getTotal_amt() * 100;
            double gst_fare = Double.parseDouble(String.format("%.2f", fare / 118));
            double cgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));
            double sgst_calc = Double.parseDouble(String.format("%.2f", (gst_fare * 9) / 100));

            JSONObject rate = new JSONObject();
            rate.put("PrintDataType", 0);
            rate.put("PrinterWidth", 24);
            rate.put("IsCenterAligned", true);
            rate.put("DataToPrint", "RATE :  RS. " + gst_fare);
            criticalPrintData.put(rate);

            JSONObject qty = new JSONObject();
            qty.put("PrintDataType", 0);
            qty.put("PrinterWidth", 24);
            qty.put("IsCenterAligned", true);
            qty.put("DataToPrint", "TOTAL QTY :  " + ticketBookingDetails.getVisitor_count_adult());
            criticalPrintData.put(qty);

            JSONObject sep2 = new JSONObject();
            sep2.put("PrintDataType", 0);
            sep2.put("PrinterWidth", 24);
            sep2.put("IsCenterAligned", true);
            sep2.put("DataToPrint", "------------------------");
            criticalPrintData.put(sep2);

            JSONObject gst = new JSONObject();
            gst.put("PrintDataType", 0);
            gst.put("PrinterWidth", 24);
            gst.put("IsCenterAligned", true);
            gst.put("DataToPrint", "GST :  18%");
            criticalPrintData.put(gst);

            JSONObject cgst = new JSONObject();
            cgst.put("PrintDataType", 0);
            cgst.put("PrinterWidth", 24);
            cgst.put("IsCenterAligned", true);
            cgst.put("DataToPrint", "CGST :  " + cgst_calc);
            criticalPrintData.put(cgst);

            JSONObject sgst = new JSONObject();
            sgst.put("PrintDataType", 0);
            sgst.put("PrinterWidth", 24);
            sgst.put("IsCenterAligned", true);
            sgst.put("DataToPrint", "SGST :  " + sgst_calc);
            criticalPrintData.put(sgst);

            // BATCH 2: Point of No Return (TOTAL RS and Footer)
            // Starting after SGST ensures reprint is suppressed if paper runs out during/after Total Rs.
            footerPrintData = new JSONArray();

            JSONObject totalRsLine = new JSONObject();
            totalRsLine.put("PrintDataType", 0);
            totalRsLine.put("PrinterWidth", 24);
            totalRsLine.put("IsCenterAligned", true);
            totalRsLine.put("DataToPrint", "TOTAL : RS. " + ticketBookingDetails.getTotal_amt());
            footerPrintData.put(totalRsLine);

            StringBuilder footerSb = new StringBuilder();
            footerSb.append("------------------------\n");

            if (ticketBookingDetails.getFooter_message() != null && !ticketBookingDetails.getFooter_message().equals("")) {
                footerSb.append(ticketBookingDetails.getFooter_message()).append("\n");
            }

            if (userBean.getLocation_url() != null && !userBean.getLocation_url().trim().equals("")) {
                footerSb.append(userBean.getLocation_url()).append("\n");
            }

            for (int i = 0; i < 2; i++) {
                footerSb.append(" \n");
            }

            JSONObject consolidatedFooter = new JSONObject();
            consolidatedFooter.put("PrintDataType", 0);
            consolidatedFooter.put("PrinterWidth", 24);
            consolidatedFooter.put("IsCenterAligned", true);
            consolidatedFooter.put("DataToPrint", footerSb.toString());
            footerPrintData.put(consolidatedFooter);

            // Reset flags and send Header batch (Batch 1)
            isFooterBatch = false;
            totalRsPrinted = false;
            Log.e("!!!PINELAB_TOTAL_TRACK!!!", "Starting Print Sequence: Sending Batch 1 (Header to CGST)");
            sendPinelabBatch(criticalPrintData);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendPinelabBatch(JSONArray batchData) {
        try {
            Message message = Message.obtain(null, 1001);
            Bundle bundle = new Bundle();
            JSONObject printRequest = new JSONObject();

            JSONObject header = new JSONObject();
            header.put("ApplicationId", "8fd4456000f646e4b14ce5384e4b20ad");
            header.put("UserId", "user1234");
            header.put("MethodId", "1002");
            header.put("VersionNo", "1.0");
            printRequest.put("Header", header);
            JSONObject detail = new JSONObject();
            detail.put("PrintRefNo", String.valueOf(System.currentTimeMillis())); // Unique ref
            detail.put("SavePrintData", true);
            detail.put("Data", batchData);
            printRequest.put("Detail", detail);
            bundle.putString("MASTERAPPREQUEST", printRequest.toString());
            message.setData(bundle);
            message.replyTo = new Messenger(new IncomingHandler());
            mService.send(message);
            Log.e("!!!PINELAB_TOTAL_TRACK!!!", "Batch sent to service. Batch size: " + batchData.length());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            String response = bundle.getString("MASTERAPPRESPONSE");
            Log.i("PrintService", "Received response: " + response);

            try {
                JSONObject responseObject = new JSONObject(response);
                JSONObject responseObj = responseObject.getJSONObject("Response");

                int responseCode = responseObj.getInt("ResponseCode");
                String responseMsg = responseObj.getString("ResponseMsg");
                Log.e("!!!REPRINT_CHECK!!!",
                        "Response: Code=" + responseCode + ", Msg=" + responseMsg + ", isFooterBatch=" + isFooterBatch);

                if (responseCode == 0) {
                    if (!isFooterBatch) {
                        // Batch 1 (Header to SGST) printed successfully
                        totalRsPrinted = true;
                        isFooterBatch = true;
                        Log.e("!!!PINELAB_TOTAL_TRACK!!!", "Batch 1 (Header/SGST) success. Sending Batch 2 (Total/Footer).");
                        sendPinelabBatch(footerPrintData);
                    } else {
                        // Batch 2 (Total/Footer) success - full done
                        isReprint = false;
                        topsheet_ticketDetailsForReprint.dismiss();
                        Log.d("PrintService", "Print Successful (both batches)");
                    }
                } else if (responseCode == 1002 || responseMsg.toLowerCase().contains("paper")) {
                    // Out of Paper Error
                    if (totalRsPrinted) {
                        // Paper Out at/after SGST - DO NOT show reprint dialog
                        Log.e("!!!PINELAB_TOTAL_TRACK!!!", "Paper Out at/after SGST. Suppressing reprint popup.");
                        isReprint = false;
                        topsheet_ticketDetailsForReprint.dismiss();
                    } else {
                        // Paper out BEFORE SGST - show reprint dialog
                        Log.e("!!!PINELAB_TOTAL_TRACK!!!", "Paper Out BEFORE SGST. Showing reprint dialog.");
                        showPineLabReprintDialog("Paper Out! SGST NOT printed. Reprint required.");
                    }
                } else {
                    showGeneralErrorDialog(responseMsg);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void showPineLabReprintDialog(String responseMsg) {
        final AlertDialog alertDialog = new AlertDialog.Builder(getActivity()).create();
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

        heading.setText(R.string.app_name);
        msg_txt.setText(responseMsg);
        btnOk.setText("RePrint");
        msg_txt.setText("Out of Paper");
        btnOk.setText(getResources().getString(R.string.rePrint));
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                reprint_count = reprint_count + 1;
                Log.e("!!!REPRINT_CHECK!!!", "INCREMENT (PineLab Ticket): " + reprint_count);
//                CToast.show(getActivity(), "PineLab Ticket Count: " + reprint_count);
                SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));
                SharedStorage.setValue(getActivity(), "reprint_count_timestamp",
                        String.valueOf(System.currentTimeMillis()));
                ticketBookingDetailsViewModelBean.updateReprint(ticketBookingDetails_forreprint.getBooking_no(),
                        reprint_count);
                printRecieptUsingPineLab(topsheet_ticketDetails, ticketBookingDetails_forreprint);
            }
        });

        // ADDING CANCEL BUTTON TO AVOID UNWANTED REPRINTS
//        Button btnCancel = (Button) dialogView.findViewById(R.id.btnCancel);
//        if (btnCancel != null) {
//            btnCancel.setVisibility(View.VISIBLE);
//           // btnCancel.setText("CANCEL (Done)");
//            btnCancel.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    alertDialog.dismiss();
//                    isReprint = false;
//                    topsheet_ticketDetails.dismiss();
//                    CToast.show(getActivity(), "Reprint Cancelled");
//                }
//            });
//        }

        alertDialog.show();
        alertDialog.setCancelable(false);
    }

    private void showGeneralErrorDialog(String responseMsg) {
        final AlertDialog alertDialog = new AlertDialog.Builder(getActivity()).create();
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
        alertDialog.setView(dialogView);
        TextView heading = (TextView) dialogView.findViewById(R.id.heading);
        TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

        heading.setText(R.string.app_name);
        msg_txt.setText(responseMsg + " Please contact to service provider");
        btnOk.setText("OK");
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isReprint = false;
                alertDialog.dismiss();
                topsheet_ticketDetails.dismiss();
            }
        });
        alertDialog.show();
        alertDialog.setCancelable(false);
    }

    // @Override
    // public void onDestroyView() {
    // CToast.show(getActivity(),"onDestroy Called!");
    //
    // super.onDestroyView();
    // }
    private class IncomingHandlerReport extends Handler {
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            String response = bundle.getString("MASTERAPPRESPONSE");
            Log.i("PrintService", "Received response: " + response);

            try {
                // Handle the JSON response
                JSONObject responseObject = new JSONObject(response);
                JSONObject responseObj = responseObject.getJSONObject("Response");

                int responseCode = responseObj.getInt("ResponseCode");
                String responseMsg = responseObj.getString("ResponseMsg");
                Log.e("!!!REPRINT_CHECK!!!",
                        "Actual ResponseCode (Report): " + responseCode + ", Message: " + responseMsg);

                if (responseCode == 0) {
                    try {
                        isReprint = false;
                        // stop_progress_dialog();
                        // ticketBookingDetailsViewModelBean.insert(ticketBookingDetails);
                        topsheet_ticketDetails.dismiss();
                    } catch (Exception e) {
                        /* e.printStackTrace(); */
                        Log.e("Exception:", e.toString());
                    }
                    Log.i("PrintService", "Print successful: " + responseMsg);
                }
                // checking out of paper
                else if (responseCode == 1002 || responseMsg.toLowerCase().contains("paper")) {
                    final AlertDialog alertDialog = new AlertDialog.Builder(
                            getActivity()).create();

                    LayoutInflater inflater = getLayoutInflater();
                    View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                    alertDialog.setView(dialogView);
                    TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                    TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                    Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                    heading.setText(R.string.app_name);
                    msg_txt.setText(responseMsg);
                    Log.e("!!!REPRINT_CHECK!!!", "Showing Dialog: " + responseMsg + " (PineLab Report)");
                    btnOk.setText("RePrint");
                    btnOk.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            alertDialog.dismiss();
                            try {
                                reprint_count = reprint_count + 1;
                                isReprint = true;
                                Log.e("!!!REPRINT_CHECK!!!", "INCREMENT (PineLab Report): " + reprint_count);
//                                CToast.show(getActivity(), "PineLab Report Count: " + reprint_count);
                                SharedStorage.setValue(getActivity(), "reprint_count", String.valueOf(reprint_count));

                                rePrintCountForReport = String.valueOf(reprint_count);
                                printReportUsingPineLab(totalreportBeanListForReprint, userBean,
                                        grandtotalBeansForReprint, ratePerUnitRateForReprint, rePrintCountForReport,
                                        activityNameForReprint, fromDateForReprint, toDateForReprint);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
                    // Animate alert dialog box
                    androidx.fragment.app.FragmentTransaction ft = getFragmentManager().beginTransaction();
                    ft.setCustomAnimations(android.R.animator.fade_in,
                            android.R.animator.fade_out);
                    // Showing Alert Message
                    alertDialog.show();
                    alertDialog.setCancelable(false);
                } else {

                    final AlertDialog alertDialog = new AlertDialog.Builder(
                            getActivity()).create();

                    LayoutInflater inflater = getLayoutInflater();
                    View dialogView = inflater.inflate(R.layout.customdialoglayout, null);
                    alertDialog.setView(dialogView);
                    TextView heading = (TextView) dialogView.findViewById(R.id.heading);
                    TextView msg_txt = (TextView) dialogView.findViewById(R.id.msg_txt);
                    Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);

                    heading.setText(R.string.app_name);
                    msg_txt.setText(responseMsg);
                    btnOk.setText("Ok");
                    btnOk.setOnClickListener(new View.OnClickListener() {

                        @Override
                        public void onClick(View view) {
                            isReprint = false;
                            alertDialog.dismiss();
                            topsheet_ticketDetails.dismiss();

                        }
                    });

                    // Animate alert dialog box
                    androidx.fragment.app.FragmentTransaction ft = getFragmentManager()
                            .beginTransaction();
                    ft.setCustomAnimations(android.R.animator.fade_in, android.R.animator.fade_out);
                    // Showing Alert Message
                    alertDialog.show();
                    alertDialog.setCancelable(false);

                    Log.e("PrintService", "Print failed: " + responseMsg);
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
