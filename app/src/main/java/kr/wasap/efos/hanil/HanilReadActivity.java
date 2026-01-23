package kr.wasap.efos.hanil;

import android.Manifest;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.os.Looper;
import android.widget.Toast;

import kr.wasap.efos.CameraActivity;
import kr.wasap.efos.company.EFosWiFiService;




import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.speech.RecognizerIntent;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;


import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.PopupMenu.OnMenuItemClickListener;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import kr.wasap.efos.ImagePreViewActivity;
import kr.wasap.efos.InjSayuDialog;
import kr.wasap.efos.MenuActivity;
import kr.wasap.efos.PasswordDialog;
import kr.wasap.efos.R;
import kr.wasap.efos.SearchDialog;
import kr.wasap.efos.SelectDialog;
import kr.wasap.efos.SignActivity;
import kr.wasap.efos.SortActivity;
import kr.wasap.efos.StatusActivity;
import kr.wasap.efos.UpdateDialog;
import kr.wasap.efos.WiFiActivity;
import kr.wasap.efos.company.AutoBackup;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.EFosWiFiService;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.company.SoftKeyboardDectectorView;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.dao.SuChenapDAO;
import kr.wasap.efos.dao.SuHistoryDAO;
import kr.wasap.efos.dao.SuMemoDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbHelper;
import kr.wasap.efos.db.DbInjCode;
import kr.wasap.efos.db.DbSuChenap;
import kr.wasap.efos.db.DbSuHistory;
import kr.wasap.efos.db.DbSuinfo;
import kr.wasap.efos.db.DbUser;
import java.net.InetSocketAddress;


@SuppressLint("SdCardPath")
public class HanilReadActivity extends FragmentActivity implements OnClickListener, OnLongClickListener, OnItemClickListener, OnItemSelectedListener, DialogInterface.OnClickListener
{
    private static final int TEXT_FROM_VOICE  = 2;
    private static final int MODIFY_HISTORY   = 3;

    private static final String TAG = "Read";
    private static final String TAG_CLASS = "HanilReadActivity";

    public static HanilReadActivity activity = null;

    private ImageView btnCapture;
    private Uri uri;
    private Bitmap photo;
    private ImageView mPhotoImageView;

    //검침코드
    private TextView txtReadCode; //선택한 검침코드 표시
    private Button btnReadCode; //검침코드선택 버튼
    private List<String> readCodeValues = new ArrayList<String>();
    private List<String > readCodeNames  = new ArrayList<String >();

    //20161208
    //AS코드
    private TextView txtASCode;
    private Button btnASCode;
    private String [] ASCodeValues;
    private String [] ASCodeNames;

    private ListView logListTable;
    private List<SuHistoryDAO> logList;
    private LogAdapter logAdapter;
    private Button btnSearch;
    private TextView readClientNum;
    private TextView readAddress;
    private TextView NewAddress;
    private TextView readAverage;
    private TextView readClientName;
    private TextView readTel;
    private TextView readGJob;
    private TextView readJob;
    private TextView readSize;
    private TextView readMeterNum;
    private TextView readFamilyNum;
    private TextView readPos;
    private TextView readMeterLoc;
    private EditText readMeterValue;
    private EditText readMeterAmount;

    private  TextView txtJawonGubun; //20170103 상수/지하수 구분 추가
    private  TextView txtPrevMemo;  //20170103 이전메모 추가
    private  TextView txtClock;

    private LinearLayout topMemo;
    private LinearLayout topChenap;
    private ImageView btnSave;
    private ImageView btnPrev;
    private ImageView btnNext;
    private ImageView btnDelete;
    private String MeterSize;
    private ImageView btnModify;
    private ImageView btnMenu; //20170123 메뉴추가
    LinearLayout linearLayout;

    private int position;
    private ScrollView scrollView;
    private  SuMemoDAO memo;
    //--------------------------------------------------------------------//
    GestureDetector mGestureDetector;
    private static final int SWIPE_MIN_DISTANCE = 120;
    private static final int SWIPE_THRESHOLD_VELOCITY = 200;

    private  SoundPool increasPool;
    private  SoundPool decreasePool;
    private int increasesound;
    private int decreasesound;
    //--------------------------------------------------------------------//
    //20260123 MeterPhoto 추가
    private static final int REQ_CAMERA_SAVE = 9201;
    private boolean passSaveAfterPhoto = false;
    private int pendingMeter;
    private int pendingAmount;
    private String pendingReadCode;
    private File pendingPhotoFile;
    private Button btnMeterPhotoEdit;

    SuinfoDAO suinfo;
    boolean isActivityCreate = false, isGumCodeClick = false;;
    InjSayuDialog dlg;
    //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////
    public static volatile Network currentNetwork;
    // ConnectivityManager도 공요
    public static ConnectivityManager sharedConnectivityManager;
    private boolean receiverRegistered = false;
    /** 와이파이 관련 변수
     *
     * @param savedInstanceState
     */
    private WifiManager mWifiManager;
    private EFosWiFiService mEFosWIFI = null;
    private WifiInfo wifiInfo;
    private String inSSID;
    private Thread EFosWifiThread;
    private boolean bThreadYN = false;

    private String WIFISSID;
    private String WIFIPASS;

    private ImageView WFImage;

    /**
     * Thread 관련
     * @param savedInstanceState
     */
    private int thread_step = 0;
    int Wifi_Main = WIFI_DEVICE_CHECK_PROCESS ;
    private final ReentrantLock _mutex = new ReentrantLock();

    private static final int WIFI_DELAY = 300;
    private static final int WIFI_DEVICE_CHECK_PROCESS = 2000;
    private static final int WIFI_ACTIVITY_START = 3000;
    private static final int WIFI_DEV_CHECK = 100;
    private static final int PLAYER_SUINFO_REQUEST = 102;
    private static final int PLAYER_IMAGE_REQUEST = 106;
    private static final int OMR_SUINFO_REQUEST = 200;  //구형통신추가
    private static final int OMR_IMAGE_REQUEST = 206;
    private static final int WIFI_ERROR =500;
    private static final int USER_CANCEL = 600;

    /**
     * 소켓 통신 관련 변수     *
     */
    InetAddress serverAddr;
    private DatagramSocket socket;
    private static final int PORT = 5001; //서버 PORT 번호
    String ipaddr="192.168.1.1"; //서버 IP주소..


    private byte[] buf_rcv = new byte[1024 * 100];
    private byte[] buf_rcv_temp = new byte[1024];
    int rcv_cnt = 0;
    private byte[] Tbuf_devchk;

    //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////
    BluetoothAdapter ba;

    private Boolean bChageSuNo; //수번변경
    Button btnChangeSuNo;       //수번변경

    private volatile boolean isWifiActivityLaunching = false;
    private boolean isNavigatingToAnotherHanilReadActivity = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hanil_read);
        setupPermission();

        try {

            activity = this;

            ba = BluetoothAdapter.getDefaultAdapter();
            //if(ba.getState() == BluetoothAdapter.STATE_TURNING_ON || ba.getState() == BluetoothAdapter.STATE_ON) ba.disable();

            //region 수번변경
            btnChangeSuNo = (Button)findViewById(R.id.btnChangeSuNo);
            btnChangeSuNo.setOnLongClickListener(this);
            //endregion


            Calendar cal = Calendar.getInstance();
            int month = cal.get(Calendar.MONTH) + 1;
            String checkMonth = "" + cal.get(Calendar.YEAR) + (month < 10 ? "0" + month : "" + month); //현재시스템월+1 //고지년월
            String date = DbUser.getInstance(this).getDate();  //경주의 경우 검침년월
            date = Helper.date2(date); // yyyy-MM

            ((TextView) findViewById(R.id.logDate)).setText(date);

            btnDelete = (ImageView) findViewById(R.id.btnDelete);
            btnDelete.setOnClickListener(this);

            findViewById(R.id.btnBack).setOnClickListener(this);
            findViewById(R.id.btnHome).setOnClickListener(this);

            btnMeterPhotoEdit = (Button) findViewById(R.id.btnMeterPhotoEdit);
            btnMeterPhotoEdit.setOnClickListener(this);   // (나중에 수정기능 만들 때 클릭 처리용)
            updateMeterPhotoEditButton();


            btnMenu = (ImageView)findViewById(R.id.menu); //20170123 메뉴
            btnMenu.setOnClickListener(this);

            readClientNum = (TextView) findViewById(R.id.readClientNum);
            txtJawonGubun = (TextView) findViewById(R.id.txtJawonGubun); //20170103 상수/지하수 구분 추가
            readAddress = (TextView) findViewById(R.id.readAddress);
            NewAddress = (TextView) findViewById(R.id.NewAddress);
            readAverage = (TextView) findViewById(R.id.readAverage);
            readClientName = (TextView) findViewById(R.id.readClientName);
            readTel = (TextView) findViewById(R.id.readTel);
            txtPrevMemo = (TextView) findViewById(R.id.txtPrevMemo); //20170103 이전메모추가
            readGJob = (TextView) findViewById(R.id.readGJob);
            readJob = (TextView) findViewById(R.id.readJob);
            readSize = (TextView) findViewById(R.id.readSize);
            readMeterNum = (TextView) findViewById(R.id.readMeterNum);
            readFamilyNum = (TextView) findViewById(R.id.readFamilyNum);
            readPos = (TextView) findViewById(R.id.readPos);
            readMeterLoc = (TextView) findViewById(R.id.readMeterLoc);
            readONum = (TextView) findViewById(R.id.readONum);
            readMeterValue = (EditText) findViewById(R.id.readMeterValue);
            readMeterAmount = (EditText) findViewById(R.id.readMeterAmount);
            txtClock = (TextView) findViewById(R.id.txtClock);
            txtClock.setPaintFlags(txtClock.getPaintFlags() | Paint.FAKE_BOLD_TEXT_FLAG);

            ///////검침코드
//            readStatus = (Spinner) findViewById(R.id.readCode);
            txtReadCode = (TextView) findViewById(R.id.readCode);
            btnReadCode = (Button) findViewById(R.id.btnReadCode);
            readCodeValues = new ArrayList<>();
            readCodeNames = new ArrayList<>();
            DbInjCode.getInstance(this).getAll(readCodeValues, readCodeNames);
//            readStatus.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, readCodeNames));

            /////AS코드
            txtASCode = (TextView) findViewById(R.id.txtASCode);
            btnASCode = (Button) findViewById(R.id.btnASCode);
//            ASStatus = (Spinner) findViewById(R.id.ASCode);
            ASCodeValues = Config.asCode;
            ASCodeNames = Config.asCodeName;
//            ASStatus.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, ASCodeNames));

            btnSave = (ImageView) findViewById(R.id.btnReadSave);

            findViewById(R.id.btnDetail).setOnClickListener(this);
            topMemo = (LinearLayout) findViewById(R.id.topMemo);
            topMemo.setOnClickListener(this);
            topChenap = (LinearLayout) findViewById(R.id.topChenap);
            topChenap.setOnClickListener(this);
            findViewById(R.id.topCamera).setOnClickListener(this); //20161207

            btnPrev = (ImageView) findViewById(R.id.btnPrev);
            btnNext = (ImageView) findViewById(R.id.btnNext);
            btnList = (Button) findViewById(R.id.btnList);
            btnSearch = (Button) findViewById(R.id.btnSearch);
            logListTable = (ListView) findViewById(R.id.logListTable);
            mPhotoImageView = (ImageView) findViewById(R.id.imageView);


            Intent intent = getIntent();
            meterKey = intent.getStringExtra("meterKey");
            position = intent.getIntExtra("position", -1); // 리스트에서 몇 번째 항목이었는지
            if (position == -1) {
                for (int i = 0; i < HanilListActivity.alSuList.size(); i++) {
                    if (HanilListActivity.alSuList.get(i).getSUY_NO().equals(meterKey)) {
                        position = i;
                        break;
                    }
                }
            }

            SuyonggaInfoBring();  //수용가정보 데이터 표시
            txtReadCode.setOnClickListener(this);
            btnReadCode.setOnClickListener(this); //검침코드
            btnASCode.setOnClickListener(this); //AS코드

            findViewById(R.id.btnUpdate).setOnClickListener(this);
            findViewById(R.id.btnStatus).setOnClickListener(this);
            findViewById(R.id.btnLogout).setOnClickListener(this);
            btnPrev.setOnClickListener(this);
            btnNext.setOnClickListener(this);
            btnList.setOnClickListener(this);
            btnSearch.setOnClickListener(this);

            btnSave.setOnClickListener(this);


            readClientNum.setOnClickListener(this);
            readAddress.setOnClickListener(this);
            NewAddress.setOnClickListener(this);
            readAverage.setOnClickListener(this);
            readClientName.setOnClickListener(this);
            readTel.setOnClickListener(this);
            txtPrevMemo.setOnClickListener(this);  //20170103  이전메모추가
            readGJob.setOnClickListener(this);
            readJob.setOnClickListener(this);
            readSize.setOnClickListener(this);
            readMeterNum.setOnClickListener(this);
            readFamilyNum.setOnClickListener(this);
            readPos.setOnClickListener(this);
            readMeterLoc.setOnClickListener(this);  //20161207
            readONum.setOnClickListener(this);
            readMeterValue.setOnClickListener(this);
            ((TextView) findViewById(R.id.readChaMetDate)).setOnClickListener(this);
            readMeterAmount.setOnClickListener(this);

//            readStatus.setOnItemSelectedListener(item); //검침코드
//            ASStatus.setOnItemSelectedListener(ASitem); //AS코드

            mPhotoImageView.setOnClickListener(this);

            initOCR();




            findViewById(R.id.arrow).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (findViewById(R.id.arrow).getVisibility() == View.VISIBLE) {
                        findViewById(R.id.arrow).setVisibility(View.GONE);
                        findViewById(R.id.ll_container).setVisibility(View.VISIBLE);
                    } else {
                        findViewById(R.id.arrow).setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_container).setVisibility(View.GONE);
                    }
                }
            });

            findViewById(R.id.arrow2).setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (findViewById(R.id.arrow2).getVisibility() == View.VISIBLE) {
                        findViewById(R.id.arrow).setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_container).setVisibility(View.GONE);
                    } else {
                        findViewById(R.id.arrow).setVisibility(View.GONE);
                        findViewById(R.id.ll_container).setVisibility(View.VISIBLE);
                    }
                }
            });

            increasPool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
            increasPool.play(increasPool.load(this, R.raw.increase, 1), 1, 1, 0, 0, 1);
            increasPool = new SoundPool(1,
                    AudioManager.STREAM_MUSIC,
                    0);

            decreasePool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
            decreasePool.play(decreasePool.load(this, R.raw.decrease, 1), 1, 1, 0, 0, 1);
            decreasePool = new SoundPool(1,     //최대 음악파일의 개수
                    AudioManager.STREAM_MUSIC, //스트림 타입
                    0);     //음질 - 기본값:0

            increasesound = increasPool.load(this, R.raw.increase, 1);
            decreasesound = decreasePool.load(this, R.raw.decrease, 1);

            logListTable.post(new Runnable() {
                @Override
                public void run() {
                    scrollView = ((ScrollView) findViewById(R.id.scrollView1));
                    scrollView.fullScroll(View.FOCUS_UP);
                }
            });

            final SoftKeyboardDectectorView softKeyboardDecector = new SoftKeyboardDectectorView(this);
            addContentView(softKeyboardDecector, new FrameLayout.LayoutParams(-1, -1));

            softKeyboardDecector.setOnShownKeyboard(new SoftKeyboardDectectorView.OnShownKeyboardListener() {
                @Override
                public void onShowSoftKeyboard() {
                    //키보드 등장할 때
                    logListTable.setSelection(0);
                    logListTable.requestFocus();

                    logListTable.post(new Runnable() {
                        @Override
                        public void run() {
                            findViewById(R.id.fl_submenu1).setVisibility(View.GONE);
                            findViewById(R.id.fl_submenu2).setVisibility(View.GONE);
                            readMeterValue.requestFocus();
                        }
                    });
                }
            });

            softKeyboardDecector.setOnHiddenKeyboard(new SoftKeyboardDectectorView.OnHiddenKeyboardListener() {
                @Override
                public void onHiddenSoftKeyboard() {
                    findViewById(R.id.fl_submenu1).setVisibility(View.VISIBLE);
                    findViewById(R.id.fl_submenu2).setVisibility(View.VISIBLE);
                    // 키보드 사라질 때
                }
            });

            mGestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    float motion = e1.getX() - e2.getX();
                    if (Math.abs(velocityX) > Math.abs(velocityY)) {
                        if (motion > SWIPE_MIN_DISTANCE && Math.abs(velocityX) > SWIPE_THRESHOLD_VELOCITY) {
                            showNext();
                        } else if (-motion > SWIPE_MIN_DISTANCE && Math.abs(velocityX) > SWIPE_THRESHOLD_VELOCITY) {
                            showPrev();
                        }
                    }
                    return false;
                }
            });



            Handler mHandler = new Handler();
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    isActivityCreate = true;
                }
            }, 1000);

            //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////

            /**
             * 액티비티 종료하기 전 아래의 구문 추가해야함.
             *  socket_close();
             if(bThreadYN == true) EFOSWIFIStop();

             onActivityResult() 함수에 코드 추가

             case R.id.imageView : 수정 , 숫자인식 삭제

             case R.id.btnCameraCancel 수정

             case R.id.listClientNum  삭제 음성인식 삭제

             mPhotoImageView.setOnClickListener(this); 구문삭제
             */


            /**
             * 와이 파이 관련 변수
             */

            WIFISSID = getString(R.string.WIFISSID);
            WIFIPASS = getString(R.string.WIFIPASS);

            WFImage = (ImageView) findViewById(R.id.WFImage);
            WFImage.setBackground(getResources().getDrawable(R.drawable.wifioff));

            Tbuf_devchk = getString(R.string.packet_devchk).getBytes();


            /**
             * 와이파이 연결 시도
             */


            mWifiManager = (WifiManager) getSystemService(Context.WIFI_SERVICE);
            mEFosWIFI = new EFosWiFiService(this);
            mEFosWIFI.setOnChangeNetworkStatusListener(WiFiChangedListener);
            registerReceiver(mEFosWIFI, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));

//            if (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_DISABLED) {
//                mWifiManager.setWifiEnabled(true);
//                WifiAutoConnect();
//            } else if ((mWifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLED) || (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLING)) {
//                wifiInfo = mWifiManager.getConnectionInfo();
//
//                inSSID = wifiInfo.getSSID();

            // ✅ Q+에서는 EFosWiFiService(ConnectivityAction) 사용하지 않음 (충돌 방지)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                mEFosWIFI = new EFosWiFiService(this);
                mEFosWIFI.setOnChangeNetworkStatusListener(WiFiChangedListener);
                registerReceiver(mEFosWIFI, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
                receiverRegistered = true;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // ✅ Android 10+에서는 앱이 Wi-Fi ON을 강제로 못 켜는 기기가 많음
                if (!mWifiManager.isWifiEnabled()) {
                    // 사용자에게 Wi-Fi 켜라고 유도 (패널 열기)
                    startActivity(new Intent(android.provider.Settings.Panel.ACTION_WIFI));
                    // 패널에서 켠 뒤 다시 돌아오면 WifiAutoConnect가 재호출되도록 onResume에서 한번 더 호출해도 됨
                }
                WifiAutoConnect(); // ✅ Q+는 SSID 비교/브로드캐스트 없이 바로 요청
            }else {
                // ✅ Android 9 이하: 기존 로직 유지
                if (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_DISABLED) {
                    mWifiManager.setWifiEnabled(true);
                    WifiAutoConnect();
                } else if ((mWifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLED)
                        || (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLING)) {

                    wifiInfo = mWifiManager.getConnectionInfo();
                    inSSID = wifiInfo.getSSID();

                    if (!(inSSID.equals("\"".concat(WIFISSID).concat("\"")))) {
                        WifiAutoConnect();
                    }
                }
            }
        }
        catch(Exception ex)
        {
            JHelper.Toast(this,"OnCreate에러.");
        }
        //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////
    }
    //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////


    private static final int REQ_PERM = 1001;

    private void setupPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            List<String> need = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                need.add(Manifest.permission.CAMERA);
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                need.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                need.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (!need.isEmpty()) {
                requestPermissions(need.toArray(new String[0]), REQ_PERM);
            }
        }
    }


    private void SuyonggaInfoBring(){
        //region 수번변경
        bChageSuNo = false;
        btnChangeSuNo.setText("수번");
        btnChangeSuNo.setBackgroundResource(R.color.colorPrimary);
        //endregion

        isGumCodeClick=false;
        suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);

        readClientNum .setText(suinfo.getFormatSUY_NO()); // 2-5-3-3 수번표시포맷
        //readClientNum.setText(suinfo.getSUY_NO());

        //20170308 정수면 보라색으로 표시
        //if (suinfo.getSJOJUNGCD().equals("04")) readClientNum.setBackgroundColor(Color.rgb(196, 119, 182));
        //else readClientNum.setBackgroundColor(Color.rgb(220, 225, 231));
        readAddress.setText(suinfo.getSUY_ADDR1().trim() == null ? "" :suinfo.getSUY_ADDR1());
        //NewAddress.setText(suinfo.getSUY_ADDR2() == null ? "" : suinfo.getSUY_ADDR2());
        readClientName.setText(suinfo.getSUY_NAME1() == null ? "" : suinfo.getSUY_NAME1());
        readTel.setText(suinfo.getTELHP()); //전화번호 핸드폰번호
        //txtJawonGubun.setText("");
        readGJob      .setText(suinfo.getSUPJONG() == null ? "" : Config.getUpJong(suinfo.getSUPJONG() , true));
        readJob       .setText(suinfo.getHUPJONG() == null ? "" : Config.getUpJong(suinfo.getHUPJONG() , false));
        readSize      .setText(suinfo.getMET_GUCD() == null ? "" : Config.getGUCD(suinfo.getMET_GUCD()));
        readMeterNum.setText(suinfo.getMET_NUMBER() == null ? "" : suinfo.getMET_NUMBER());
        readFamilyNum.setText(suinfo.getGAGUSU() == null ? "" : suinfo.getGAGUSU());
        readMeterLoc.setText(suinfo.getMeterLocYN().equals("Y")?suinfo.getMeterLoc():suinfo.getPrevMeterLoc());//readMeterLoc.setText(suinfo.getMeterLoc()==null?suinfo.getPrevMeterLoc():suinfo.getMeterLoc());
        readONum.setText(suinfo.getGUMSUNRO() == null ? "" : suinfo.getGUMSUNRO());
        readAverage.setText(suinfo.getAvg3Use());
        ((TextView) findViewById(R.id.readChaMetDate)).setText(Helper.date(suinfo.getChaMetDate()));


        logList = DbSuHistory.getInstance(activity).getSUY3Month(meterKey);

        //20161108 검침화면의 누적리스트에서 첫번째 행의 검침년월일이 당월검침년월과 동일하면 행삭제
        if (logList.size() > 0 && logList.get(0).getGUMYYMM().equals(Helper.getCurrentMonth(this).replace(".", "").substring(0, 6))) {
            logList.remove(0);
        }

        if (suinfo.getGUMYN() != null && suinfo.getGUMYN().equals("Y")) {
            logList.add(0, new SuHistoryDAO(suinfo.getSUY_NO(), Helper.getCurrentMonth(this), suinfo.getRealDay(), suinfo.getGUMCODE(), suinfo.getJICHIM(), suinfo.getUSED()));
        } else { //20161108 당월 고지년월과 정기검침년월일 리스트 첫행에 추가
            logList.add(0, new SuHistoryDAO(suinfo.getSUY_NO(), Helper.getCurrentMonth(this), "", "", "", "")); //20161109
        }

        lastMeter =0; //lastMeter에 전월지침 세팅
        if (logList.size() > 1) {
            if (logList.get(1).getNOWGUMCHIM() != null && !logList.get(1).getNOWGUMCHIM().isEmpty()) {
                lastMeter = Integer.valueOf(logList.get(1).getNOWGUMCHIM());
            }
        }

        //누적리스트-합차 세팅
        if (!logList.get(0).getNOWUSED().equals("")) { //당월검침했을 경우 당월합차 계산
            logList.get(0).setTOTAMOUNT(String.valueOf(Integer.valueOf(logList.get(0).getNOWUSED()) - Integer.valueOf(logList.get(1).getNOWUSED())));
        }else{
            logList.get(0).setTOTAMOUNT("");
        }
        if (logList.size() > 2) {
            for (int i = 1; i < logList.size()-1 ; i++){
                logList.get(i).setTOTAMOUNT(String.valueOf(Integer.valueOf(logList.get(i).getNOWUSED()) - Integer.valueOf(logList.get(i+1).getNOWUSED())));
            }
        }

        logAdapter = new LogAdapter(this, logList);
        logListTable.setAdapter(logAdapter);

        //지침, 사용량, 검침코드 입력칸 세팅
        if (suinfo.getGUMYN() != null && suinfo.getGUMYN().equals("Y")) {
            for (int i = 0; i < readCodeValues.size(); i++) {
                if (suinfo.getGUMCODE().equals(readCodeValues.get(i))) {
                    txtReadCode.setText(readCodeNames.get(i));
//                    readStatus.setSelection(i, false);
                    break;
                }
            }
            readMeterValue.setText(suinfo.getJICHIM() == null ? "" : suinfo.getJICHIM());
            readMeterAmount.setText(suinfo.getUSED() == null ? "" : suinfo.getUSED());
        } else {
            readMeterValue.setText("");
            readMeterAmount.setText("");
            txtReadCode.setText(readCodeNames.get(0)); //기본으로 정상코드표시
//            readStatus.setSelection(0, false);
        }
        JichimUsedSetting(txtReadCode.getText().toString());


        //저장된 AS코드 선택
        if (suinfo.getOMRCODE().trim() != "") {
            for (int i = 0; i < ASCodeValues.length; i++) {
                if (suinfo.getOMRCODE().equals(ASCodeValues[i])) {
                    txtASCode.setText(ASCodeNames[i]);
                    //ASStatus.setSelection(i, false);
                    break;
                }else txtASCode.setText(ASCodeNames[0]); //ASStatus.setSelection(0, false);
            }
        } else {
            txtASCode.setText(ASCodeNames[0]);//ASStatus.setSelection(0, false);
        }

        //메모
        if (suinfo.getMEMOYN() != null && suinfo.getMEMOYN().equals("Y")) {
            readPos.setText(suinfo.getTHISMEMO() == null ? "" : suinfo.getTHISMEMO());
            ((ImageView) findViewById(R.id.iv_topMemo)).setImageResource(R.drawable.icon_memo_on);
            ((LinearLayout) findViewById(R.id.topMemo)).setBackgroundResource(R.drawable.memo_red_border);
        } else {
            readPos.setText(suinfo.getPrevMemo()); //당월메모없으면 전월메모 보여주기
            ((ImageView) findViewById(R.id.iv_topMemo)).setImageResource(R.drawable.icon_memo_off);
            ((LinearLayout) findViewById(R.id.topMemo)).setBackgroundResource(R.drawable.border);
        }

        //체납
        List<SuChenapDAO> arrearList1 = DbSuChenap.getInstance(activity).getSUYList(meterKey);
        if (arrearList1.size() > 0) { // 체납이 있을경우
            ((ImageView) findViewById(R.id.iv_Chenap)).setImageResource(R.drawable.icon_chenap_on);
            ((LinearLayout) findViewById(R.id.topChenap)).setBackgroundResource(R.drawable.memo_red_border);
        }else{
            ((ImageView) findViewById(R.id.iv_Chenap)).setImageResource(R.drawable.icon_chenap_off);
            ((LinearLayout) findViewById(R.id.topChenap)).setBackgroundResource(R.drawable.border);
        }

        //카메라
        if (suinfo.getCamImgYN() != null && suinfo.getCamImgYN().equals("Y")) {
            ((ImageView) findViewById(R.id.iv_topCamera)).setImageResource(R.drawable.icon_camera);
            ((LinearLayout) findViewById(R.id.topCamera)).setBackgroundResource(R.drawable.memo_red_border);
        }else{
            ((ImageView) findViewById(R.id.iv_topCamera)).setImageResource(R.drawable.icon_camera);
            ((LinearLayout) findViewById(R.id.topCamera)).setBackgroundResource(R.drawable.border);
        }

        //지침사진
        File ImageFile = new File(Config.getPicturePath() + "/" + suinfo.getSUY_NO() + ".jpg");

        if (ImageFile.exists()) {
            photo = BitmapFactory.decodeFile(ImageFile.getAbsolutePath());
            if (photo != null) { mPhotoImageView.setImageBitmap(photo); }
        }else{
            photo = null;
            mPhotoImageView.setImageBitmap(null);
        }

        //20161208 //지침사진 롱클릭시 사진 삭제
        mPhotoImageView.setOnLongClickListener(this);


        setAuto();  //지침 입력시 사용량 자동계산
        updateMeterPhotoEditButton(); // ✅ 맨 끝에 추가
    }
    /**
     *  상세 페이지로 이동.
     * @param suNo 수용가번호
     */
    private void goDetail(String suNo) {

        int Chk = 0;
        int i = 0;
        Intent intent = new Intent(activity, HanilReadActivity.class);
        Log.e(TAG, "goDetail position = " + String.valueOf(position) );

        //for (i = 0; i < HanilListActivity.suinfoAdapter.getCount(); i++)
//            if (HanilListActivity.suinfoAdapter.getItem(i).getSUY_NO().equals(suNo))

        String strSuNo = suNo;

//        if(strSuNo.length() == 16 || strSuNo.length() == 19)
//            suNo = strSuNo.substring(3,5)+strSuNo.substring(6,17);

        for (i = 0; i < HanilListActivity.alSuList.size(); i++){
            if (HanilListActivity.alSuList.get(i).getSUY_NO().equals(suNo)){
                Chk = 100;
                intent.putExtra("meterKey", suNo);
                intent.putExtra("position", i);

                Log.e(TAG, "goDetail 2 position = " + String.valueOf(position) + "i = " + String.valueOf(i));

                break;
            }
        }

        //검침기수번이 13자리인데 일치하는 수용가가 없는 경우에만 한번 더 검침기수번 (0,2)+(3,10)과 수번 앞 12자리를 비교
        if (strSuNo.length() == 13 && Chk != 100) {

            for (i = 0; i < HanilListActivity.alSuList.size(); i++) {
                suNo = strSuNo.substring(0,2)+strSuNo.substring(3);
                if (HanilListActivity.alSuList.get(i).getSUY_NO().substring(0,12).equals(suNo)) {
                    Chk = 100;
                    intent.putExtra("meterKey", HanilListActivity.alSuList.get(i).getSUY_NO());
                    intent.putExtra("position", i);

                    Log.e(TAG, "goDetail 2 position = " + String.valueOf(position) + "i = " + String.valueOf(i));

                    //김포의 경우 12자리로 비교하는 경우도 있어서 12자리로 저장된 사진이 있을경우 파일명 변경필요
                    File ImageFile = new File(Config.getPicturePath() + "/" + HanilListActivity.alSuList.get(i).getSUY_NO() + ".jpg");
                    File ImageFile1 = new File(Config.getPicturePath() + "/" + strSuNo + ".jpg");
                    if(ImageFile1.exists()) { JHelper.renameFile(ImageFile1.getPath(),ImageFile.getPath()); }
                    DbSuinfo.getInstance(getApplicationContext()).updateImage(HanilListActivity.alSuList.get(i).getSUY_NO(),"Y");

                    break;
                }
            }
        }

        if (Chk != 100) {
            EFOSWIFIStart();
            try_Connect();

            customDialog("수용가번호 확인", "수용가 번호가 일치하지 않습니다.");
        }
        else
        {
            isNavigatingToAnotherHanilReadActivity = true;
            HanilReadActivity.this.finish();
            startActivity(intent);
            // restart(suNo,i);
        }
    }

    PasswordDialog pdlg;
    @Override
    public boolean onLongClick(View v){
        switch (v.getId()) {
            case R.id.imageView:
                final File ImageFile = new File(Config.getPicturePath() + "/" + suinfo.getSUY_NO() + ".jpg");
                if (ImageFile.exists()) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                    builder.setTitle("영상삭제").setMessage("현재저장된 검침영상을 삭제 하시겠습니까?").setCancelable(true)
                            .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    ImageFile.delete();

                                    DbSuinfo.getInstance(activity).updateImage(meterKey, "N");
                                    suinfo.setImageYN("N");

                                    photo = null;
                                    mPhotoImageView.setImageBitmap(null);
                                    mPhotoImageView.refreshDrawableState();
                                }
                            })
                            .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            });

                    AlertDialog dialog = builder.create();
                    dialog.show();
                }

                break;
            //region 수번변경
            case R.id.btnChangeSuNo:

                if(bChageSuNo == false)
                {
                    PasswordDialog dlg1 = new PasswordDialog(this, "수번 변경 비밀번호 입력");

                    dlg1.show();
                    dlg1.setCancelable(false);
                    dlg1.setOnDismissListener(new OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            if (((PasswordDialog) dialog).getValue()) {
                                bChageSuNo = true;
                                findViewById(R.id.btnChangeSuNo).setBackgroundResource(R.color.colorAccent);
                                btnChangeSuNo.setText("변경");
                            }
                        }
                    });
                }
                else
                {
                    bChageSuNo = false;
                    findViewById(R.id.btnChangeSuNo).setBackgroundResource(R.color.colorPrimary);
                    btnChangeSuNo.setText("수번");
                }

                break;
            //endregion
            case R.id.btnLogout:
//                socket_close();
//                if (bThreadYN == true) EFOSWIFIStop();
//
//                ActivityCompat.finishAffinity(activity);
//                System.runFinalizersOnExit(true);//.runFinalization();
//                System.exit(0);
//
////                this.finish();
////                HanilListActivity.activity.finish();
////                MenuActivity.activity.finish();
                break;
        }
        return false;
    }

    private void EFOSWIFIStart()
    {
        EFosWifiThread = new Thread(new Runnable() {
            @Override
            public void run() {
                bThreadYN = true;
                while(bThreadYN){
                    switch (thread_step) {
                        case 0:
                            try{

                            }
                            catch(Exception e){
                                //            e.printStackTrace();
                            }
                            break;

                        case 1:
                            socket_open();
                            break; // try socket open
                        case 2:
                            socket_process();
                            break; // socket process
                    }
                    try {
                        Thread.sleep(1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
        });
        EFosWifiThread.start();
    }

    private void EFOSWIFIStop(){
        bThreadYN = false;
        EFosWifiThread.interrupt();
    }


    private void WIFIACTIVITYSTART()
    {
        if (isWifiActivityLaunching) {
            Log.w(TAG, "WIFIACTIVITYSTART ignored (이미 실행중!!)");
            return;
        }
        isWifiActivityLaunching = true;

        if (mTimer != null) {
            mTimer.removeMessages(WIFI_ACTIVITY_START);
            mTimer.removeMessages(WIFI_DEV_CHECK + 1);
            mTimer.removeMessages(WIFI_DEV_CHECK);
        }

        try {
            socket_close();
        } catch (Exception e) {
            Log.e(TAG_CLASS, "WIFIACTIVITYSTART-socket_close 종료 정리 중 오류", e);
        }
        try {
            if (bThreadYN) EFOSWIFIStop();
        } catch (Exception e) {
            Log.e(TAG_CLASS, "WIFIACTIVITYSTART-EFOSWIFIStop 종료 정리 중 오류", e);
        }

        // 바로 WiFiActivity 모달 실행
        Intent intent = new Intent(getApplicationContext(),WiFiActivity.class);

        //region 수번변경
        if(bChageSuNo)
        {
            intent.putExtra("bChangeSuNo", true);
            intent.putExtra("SuNo", suinfo.getSUY_NO());
        }
        else intent.putExtra("bChangeSuNo",false);
        //endregion

//        socket_close();
//        if(bThreadYN == true) EFOSWIFIStop();

        startActivityForResult(intent, WIFI_ACTIVITY_START );
    }

    private Handler mTimer = new Handler()
    {
        @Override
        public void handleMessage(Message msg)
        {
            rcv_cnt = 0;
            switch (msg.what)
            {
                case WIFI_DEV_CHECK:
                    WiFi_Process = WIFI_DEV_CHECK;
                    break;
                case WIFI_DEV_CHECK+1:
                    WiFi_Process = WIFI_DEV_CHECK + 1;
                    break;
                case WIFI_ACTIVITY_START:
                    WIFIACTIVITYSTART();
                    break;
            }
        }
    };


    private boolean bConnected = true;
    private int WiFi_Process = WIFI_DEV_CHECK;


    private void socket_open()
    {
        try {
            serverAddr = InetAddress.getByName(ipaddr);

            socket_close();
            // ✅ 권장: 명시 바인딩(기존 PORT 유지)
            socket = new DatagramSocket(null);
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(PORT));

            // ✅ 핵심: requestNetwork로 받은 Wi-Fi(Network)에 소켓을 묶는다
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && currentNetwork != null) {
                currentNetwork.bindSocket(socket);
            }            bConnected = true;

            _mutex.lock();
            Wifi_Main = WIFI_DEVICE_CHECK_PROCESS;
            WiFi_Process = WIFI_DEV_CHECK;
            thread_step = 2;
            _mutex.unlock();

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void socket_close() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                Log.d("HanilWiFi", "🧹 DatagramSocket 정상 close()");
            }
            socket = null;
            bConnected = false;
            try { Thread.sleep(400); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            Log.e("HanilWiFi", "⚠️ socket_close() 중 오류", e);
        }
    }

    private void socket_process()
    {
        if ((socket != null)&&bConnected)//(socket.isConnected()))
        {
            switch(Wifi_Main)
            {
                case WIFI_DEVICE_CHECK_PROCESS: DEVICE_CHECK_PROCESS(); break;
            }
        }
    }

    EFosWiFiService.OnNetworkChangeListener WiFiChangedListener = new EFosWiFiService.OnNetworkChangeListener() {

        @Override
        public void OnChanged(int status) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return;
            switch (status)
            {
                case EFosWiFiService.NTW_CONNECTED:

                    wifiInfo = mWifiManager.getConnectionInfo();
                    inSSID = wifiInfo.getSSID();

                    if(!(inSSID.equals("\"".concat(WIFISSID).concat("\""))))
                    {
                        WifiAutoConnect();
                    }
                    else
                    {
                        WFImage.setBackground(getResources().getDrawable(R.drawable.wifion));

                        EFOSWIFIStart();
                        try_Connect();
                    }
                    break;

                case EFosWiFiService.NTW_CONNECTING:
                    break;

                case EFosWiFiService.NTW_DISCONNECTED:
                    WFImage.setBackground(getResources().getDrawable(R.drawable.wifioff));
                    if(bThreadYN == true) EFOSWIFIStop();

                    socket_close();
                    break;

                case EFosWiFiService.NTW_DISCONNECTING:
                    break;

                case EFosWiFiService.NTW_SUSPENDED:
                    break;

                case EFosWiFiService.NTW_UNKNOWN:
                    Log.i("","[EFosWIFISERVICE]NTW_UNKNOWN");
                    break;
            }
        }
    };

    private void try_Connect()
    {
        thread_step = 1;

    }

    private ConnectivityManager mConnectivityManager;
    private ConnectivityManager.NetworkCallback mNetworkCallback;
    public void WifiAutoConnect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            if (mConnectivityManager == null) {
                mConnectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            }

            // WiFiActivity에서 사요알 수 있도록 공유
            sharedConnectivityManager = mConnectivityManager;

            // 이미 연결된 네트워크가 있으면 재사용
            if (currentNetwork != null) {
                Log.d("HanilReadActivity", "기존 네트워크 연결 재사용");
                runOnUiThread(() -> {
                    WFImage.setBackground(getResources().getDrawable(R.drawable.wifion));
                    EFOSWIFIStart();
                    try_Connect();
                });
                return;
            }

            // ✅ 이전 요청 정리
            if (mNetworkCallback != null) {
                try { mConnectivityManager.unregisterNetworkCallback(mNetworkCallback); } catch (Exception ignored) {}
                mNetworkCallback = null;
            }
            currentNetwork = null;

            WifiNetworkSpecifier specifier = new WifiNetworkSpecifier.Builder()
                    .setSsid(WIFISSID)
                    .setWpa2Passphrase(WIFIPASS)
                    .build();

            NetworkRequest request = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .setNetworkSpecifier(specifier)
                    .build();

            mConnectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

            mNetworkCallback = new ConnectivityManager.NetworkCallback() {

                @Override
                public void onAvailable(Network network) {
                    super.onAvailable(network);
                    Log.d("HanilWiFi", "✅ onAvailable() — Wi-Fi 연결 성공");

                    currentNetwork = network; // ✅ 소켓 바인딩에 사용

                    runOnUiThread(() -> {
                        WFImage.setBackground(getResources().getDrawable(R.drawable.wifion));
                        EFOSWIFIStart();
                        try_Connect();
                    });
                }

                @Override
                public void onUnavailable() {
                    Log.e("HanilWiFi", "❌ onUnavailable() — Wi-Fi 연결 실패(매칭/권한/사용자거부/인터넷capability 등)");
                    runOnUiThread(() -> {
                        WFImage.setBackground(getResources().getDrawable(R.drawable.wifioff));
                        customDialog("WIFI연결", "E-FosWiFi 연결에 실패했습니다.\nWi-Fi가 켜져있는지/권한 허용 여부를 확인하세요.");
                    });
                }

                @Override
                public void onLost(Network network) {
                    super.onLost(network);
                    Log.w("HanilWiFi", "❌ onLost() — Wi-Fi 끊김 감지, 포트 종료 준비");

                    runOnUiThread(() -> {
                        WFImage.setBackground(getResources().getDrawable(R.drawable.wifioff));
                        WFImage.invalidate();
                        Log.d("HanilWiFi", "🟠 UI off 표시 요청됨 (Thread: " + Thread.currentThread().getName() + ")");
                    });

                    new Thread(() -> {
                        try {
                            if (bThreadYN) EFOSWIFIStop();
                            socket_close();

                            if (mNetworkCallback != null) {
                                try {mConnectivityManager.unregisterNetworkCallback(mNetworkCallback);
                                    mNetworkCallback = null;
                                } catch (Exception ignored) {}
                            }
                            currentNetwork = null;

                            Log.d("HanilWiFi", "✅ onLost() - 네트워크 완전 해제 완료");
                        } catch (Exception e) {
                            Log.e("HanilWiFi", "⚠️ onLost() 처리 중 오류", e);
                        }
                    }).start();
                }
            };
            // ✅ 타임아웃 권장(예: 15초)
            mConnectivityManager.requestNetwork(request, mNetworkCallback, 15_000);
            Log.d("HanilWiFi", "📡 requestNetwork 호출 완료");

            return;
        } else {
            WifiConfiguration wfc = new WifiConfiguration();
            wfc.SSID = "\"" + WIFISSID + "\"";
            wfc.preSharedKey = "\"" + WIFIPASS + "\"";
            wfc.status = WifiConfiguration.Status.DISABLED;
            wfc.priority = 40;
            wfc.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
            wfc.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
            wfc.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            wfc.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
            wfc.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
            wfc.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            wfc.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            mWifiManager.disconnect();

            int netId = mWifiManager.addNetwork(wfc);
            int networkId = mWifiManager.addNetwork(wfc);
            if (networkId != -1) {
                mWifiManager.enableNetwork(networkId, true);
                mWifiManager.reconnect();
            }
        }
    }


    //true : 사용자가 홈버튼을 눌렀을 때 또는 앱을 나갔을 때
    //false : 나가지 않고 다른 activity로 이동한 경우
    public static boolean isApplicationSentToBackground(final Context context){
        ActivityManager am = (ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
        if(!tasks.isEmpty()){
            ComponentName topActivity = tasks.get(0).topActivity;
            if(!topActivity.getPackageName().equals(context.getPackageName())){
                return true;
            }
        }
        return false;
    }


    private void DEVICE_CHECK_PROCESS() {
        try {
            switch (WiFi_Process)
            {
                case WIFI_DEV_CHECK: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_devchk, Tbuf_devchk.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(WIFI_DEV_CHECK + 1, 200);

                }
                break;

                case WIFI_DEV_CHECK + 1: {
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);

                    try {
                        socket.setSoTimeout(500);
                        socket.receive(recv_packet);
                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());
                        _mutex.lock();
                        rcv_cnt += recv_packet.getLength();

                        if (rcv_cnt > 0) {
                            WiFi_Process = WIFI_DELAY;

                            // WifiActivity가 뜨는 중 또는 떠있는 상태라면 다시 요청하지 않음
                            if (!isWifiActivityLaunching) {
                                mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_START, 10);
                            } else {
                                Log.d(TAG, "WIFI_ACTIVITY_START 무시");
                            }
                        }

                        _mutex.unlock();
                    } catch (IOException e) {

                        WiFi_Process = WIFI_DELAY;
                        mTimer.sendEmptyMessageDelayed(WIFI_DEV_CHECK, 200);

                    }
                }
                break;
                case WIFI_DELAY:

                    break;
            }
        }

        catch(IOException e){
            // e.printStackTrace();
        }
    }
    //////////////////////////////////////////// WiFi 추가 //////////////////////////////////////////////////////////////////

    /**
     * 1: 인정코드
     * 0: 휴전코드.
     * @param state
     */
    private void  isAutoCalc(int state)
    {
        int preJicim = 0;
        int preUse = 0;


        if(logList.size() >0) {
            //20161109 전월지침, 전월사용량
            try {
                preJicim = Integer.valueOf(logList.get(1).getNOWGUMCHIM());
            } catch (Exception e) {
            }
            try {
                preUse = Integer.valueOf(logList.get(1).getNOWUSED());
            } catch (Exception e) {
            }
        }

        final int finalPreJicim = preJicim;
        final int finalPreUse = preUse;

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        if(state ==1 ) {

            builder.setTitle("선택").setMessage("자동계산 하시겠습니까?").setCancelable(true)
                    .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            readMeterValue.setText(String.valueOf(finalPreUse + finalPreJicim));
                            readMeterAmount.setText(String.valueOf(finalPreUse));
                            readMeterAmount.setEnabled(false);
                        }
                    })
                    .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            readMeterValue.setEnabled(false);
                            readMeterValue.setText("0");
                            readMeterAmount.setText("0");

                        }
                    });
        }else if(state == 0){ //휴전코드.
            builder.setTitle("선택").setMessage("자동계산 하시겠습니까?").setCancelable(true)
                    .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            readMeterValue.setText(String.valueOf(finalPreJicim));
                            readMeterAmount.setText("0");
                        }
                    })
                    .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            readMeterValue.setText("0");
                            readMeterAmount.setText("0");
                            isState = false;
                        }
                    });
        }
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public boolean isState = true;

    private void  setAuto(){ //지침입력시 사용량 자동계산
        int sum = 0;


        //20161109 전월지침
        if(logList.size() > 1)
        if (!TextUtils.isEmpty(logList.get(1).getNOWGUMCHIM())) {
            sum = Integer.valueOf(logList.get(1).getNOWGUMCHIM());
        }


        final int finalSum = sum;
        readMeterValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {   }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {   }
            @Override
            public void afterTextChanged(Editable s)
            {
                if(isState)
                {
                    String text = readMeterValue.getText().toString();
//                    final String readCode = readCodeValues.get(readStatus.getSelectedItemPosition());
                    //JHelper.Toast(activity, readCode);


                                            if (text != null && !text.trim().isEmpty()) {
                                                int number = 0;
                                                try {
                                                    number = Integer.valueOf(text);
                                                } catch (Exception e) {
                                                }
                                                readMeterAmount.setText(String.valueOf(number - finalSum));
                                            } else {
                                                readMeterAmount.setText("");
                                                //readMeterAmount.setText(String.valueOf(0));
                                            }
//                    if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("교체"))
//                    { //음성 교체일 경우 사용량 자동계산 안하기
//                        if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("인정"))
//                        {
//                            if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("불회전"))
//                            {
//                                if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("회전"))
//                                {
//                                    if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("교체"))
//                                    {
//                                        if(!readCodeNames.get(readStatus.getSelectedItemPosition()).equals("고지제외")) {
//                                            String text = readMeterValue.getText().toString();
//                                            if (text != null && !text.trim().isEmpty()) {
//                                                int number = 0;
//                                                try {
//                                                    number = Integer.valueOf(text);
//                                                } catch (Exception e) {
//                                                }
//                                                readMeterAmount.setText(String.valueOf(number - finalSum));
//                                            } else {
//                                                readMeterAmount.setText(String.valueOf(0));
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
                }
            }
        });
    }

    //20161208 //AS코드 선택시 저장 //00 정상 선택시에는 저장취소
    OnItemSelectedListener ASitem = new OnItemSelectedListener()
    {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
        {
            if(!isActivityCreate) return;

            if(ASCodeValues[position].equals("00"))
            {
                long result = DbSuinfo.getInstance(activity).updateAS(meterKey,"");

                if(result==1)
                {
                    JHelper.Toast(HanilReadActivity.this, "AS 저장 취소 ");
                }
                else
                {
                    JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                }
            }
            else
            {
                long result = DbSuinfo.getInstance(activity).updateAS(meterKey,ASCodeValues[position]);

                if(result==1)
                {
                    JHelper.Toast(HanilReadActivity.this, "AS 저장 완료 ");
                }
                else
                {
                    JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                }
            }
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {   }
    };

    /**
     * readMeterValue : 지침값
     * readMeterAmount : 사용량
     */
    OnItemSelectedListener item =  new OnItemSelectedListener()
    {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            if (!isActivityCreate) return;
            int isPreMonth = -1;
            int sum = 0;

            //20161109 전월사용량
            if (logList.size() > 1) {
                if (!TextUtils.isEmpty(logList.get(1).getNOWUSED())) {
                    isPreMonth = 1;
                    sum = Integer.valueOf(logList.get(1).getNOWUSED());
                }
            }

            readMeterValue.setEnabled(true);
            readMeterAmount.setEnabled(true);

            //20161109
            if (isPreMonth == -1) {
                customDialog("전월정보 없음", "전월정보값이 없어 자동 계산을 할 수 없습니다.");
            } else {
                //00 정상 : 지침만 입력
                if (readCodeNames.get(position).equals("정상검침") || readCodeNames.get(position).equals("정상")) {
                    readMeterAmount.setEnabled(false);
                    readMeterValue.setEnabled(true);
                    isState = true;
                }       //07 미검침 08 자가검침 09 공업용수 : 검침안함
//                else if (readCodeNames.get(position).equals("미검침") || readCodeNames.get(position).equals("자가검침") || readCodeNames.get(position).equals("공업용수")) {
//                    readMeterAmount.setEnabled(false);
//                    readMeterValue.setEnabled(false);
//                    isState = true;
//                    customDialog("검침안함", "지침저장을 하지 않습니다.");
//                }       //01 회전 02 교체 03 인정 04 부동 05 누수 06 중지 : 지침, 사용량 둘 다 입력
//                else if(readCodeNames.get(position).equals("인정"))
//                {
////                    if(suinfo.getGUMYN().equals("Y")){ //검침완료인 경우 저장된 값으로 표시
////                        readMeterAmount.setText(suinfo.getUSED());
////                        readMeterValue.setText(suinfo.getJICHIM());
////                    }else { //인정, 불회전인 경우 사용량 : 3개월평균, 지침 : 전월지침+3개월평균으로 표시
////                        readMeterAmount.setText(suinfo.getAvg3Use());
////                        String abc = String.valueOf(Integer.parseInt(suinfo.getPrevJichim()) + Integer.parseInt(suinfo.getAvg3Use()));
////                        readMeterValue.setText(abc);
////                    }
//                }
                else
                {
                    readMeterAmount.setEnabled(true);
                    readMeterValue.setEnabled(true);
                    isState = false;
                }
            }

        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {

        }
    };

//---------------------- 블루투스 추가_20151217 ----------------------//

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("meterKey", meterKey);
        outState.putInt("position", position);
    }

    @Override
    public void onBackPressed()
    {

        super.onBackPressed();
    }
    @Override
    public synchronized void onResume()
    {
        super.onResume();

        updateMeterPhotoEditButton(); // ✅ 추가


        //브로드캐스트 등록 //시간출력
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        registerReceiver(mbr, filter, null, null);
        updateClock();
    }

    @Override
    public void onStart()
    {
        super.onStart();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            pool = new SoundPool.Builder().setAudioAttributes(audioAttributes).setMaxStreams(8).build();
        }
        else {
            pool = new SoundPool(8, AudioManager.STREAM_MUSIC, 0);

            //pool = new SoundPool(1, AudioManager.STREAM_NOTIFICATION, 0);
        }

    }
    @Override
    public void onStop(){
        super.onStop();

        pool.release();
        pool = null;
    }


    @Override
    protected void onDestroy() {
        boolean temp = isApplicationSentToBackground(this);
        super.onDestroy();

        try {
            if (bThreadYN) EFOSWIFIStop();
            socket_close();

            if (receiverRegistered) {
                unregisterReceiver(mEFosWIFI);
                receiverRegistered = false;
            }

            if (!isNavigatingToAnotherHanilReadActivity) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && mConnectivityManager != null && mNetworkCallback != null) {
                    try { mConnectivityManager.unregisterNetworkCallback(mNetworkCallback); } catch (Exception ignored) {}
                    mNetworkCallback = null;
                }
                currentNetwork = null;
                sharedConnectivityManager = null;
                Log.d("HanilReadActivity", "onDestroy - 네트워크 콜백 해제 완료");

            } else {
                Log.d("HanilReadActivity", "onDestroy - 다른 HanilReadActivity로 이동 중, 네트워크 유지");
            }

            Log.d("HanilWiFi", "✅ Receiver unregistered - 네트워크 세션 유지");

        } catch (Exception e) {
            Log.e("HanilWiFi", "⚠️ onDestroy 중 예외 발생", e);
        }
    }
//----------------------------------------------------------------------//

    public boolean dispatchTouchEvent(MotionEvent ev) {
        if(mGestureDetector.onTouchEvent(ev)){
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        if(!isActivityCreate) return;
        switch (parent.getId())
        {
            case R.id.readCode :

                break;

            default:
                break;
        }
    }
    @Override
    public void onNothingSelected(AdapterView<?> parent) {}


    public void customDialog(String title, String content){
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(title).setMessage(content).setCancelable(true)
                .setPositiveButton("확인",null);
        AlertDialog dialog = builder.create();
        dialog.show();

        TextView messageText = (TextView)dialog.findViewById(android.R.id.message);
        messageText.setTextSize(22);
        dialog.show();
    }


    //20170123 메뉴 (지침사진삭제)
    OnMenuItemClickListener listener = new OnMenuItemClickListener() {
        @Override
        public boolean onMenuItemClick(MenuItem item) {
            switch (item.getItemId())
            {
                case R.id.item1: //수조정
                    AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                    builder.setTitle("수조정 확인").setMessage("전월검침정보를 수정 하시겠습니까?").setCancelable(true)
                            .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {


                                    Intent intent = new Intent(getApplicationContext(), ModifyActivity.class);
                                    intent.putExtra("meterKey", meterKey);

                                    startActivity(intent);
                                }
                            })
                            .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            });

                    AlertDialog dialog = builder.create();
                    dialog.show();
                    break;
                case R.id.item2: //지침사진삭제
                    final File ImageFile = new File(Config.getPicturePath() + "/" + suinfo.getSUY_NO() + ".jpg");
                    if (ImageFile.exists()) {

                        AlertDialog.Builder builder1 = new AlertDialog.Builder(activity);
                        builder1.setTitle("영상삭제").setMessage("현재저장된 검침영상을 삭제 하시겠습니까?").setCancelable(true)
                                .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        ImageFile.delete();

                                        DbSuinfo.getInstance(activity).updateImage(meterKey,"N");
                                        suinfo.setImageYN("N");

                                        photo = null;
                                        mPhotoImageView.setImageBitmap(null);
                                        mPhotoImageView.refreshDrawableState();
                                    }
                                })
                                .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                    }
                                });

                        AlertDialog dialog1 = builder1.create();
                        dialog1.show();
                    }
                    break;
                case R.id.item3: //서명
                    Intent intent = new Intent(activity.getApplicationContext(), SignActivity.class);
                    intent.putExtra("meterKey",meterKey);
                    startActivity(intent);
                    break;

            }
            return true;
        }
    };



    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void onClick(View v) {
        Intent intent;

        int xOffset = 0;
        int yOffset = 0;
        Toast toast;

        switch (v.getId()) {
            case R.id.menu:  //201170123 메뉴추가
                PopupMenu popup = new PopupMenu(this, v);
                getMenuInflater().inflate(R.menu.read, popup.getMenu());
                popup.setOnMenuItemClickListener(listener);
                popup.show();
                break;
            case R.id.readClientNum:
                customDialog("수용가 번호", ((TextView) v).getText().toString());
                break;

            case R.id.readAddress:
                customDialog("주소", ((TextView) v).getText().toString().trim());
                break;

            case R.id.NewAddress:
                customDialog("주소", ((TextView) v).getText().toString().trim());
                break;

            case R.id.readAverage:
                customDialog("3개월 평균", ((TextView) v).getText().toString());
                break;

            case R.id.readClientName:
                customDialog("수용가 이름", ((TextView) v).getText().toString());
                break;

            case R.id.readGJob:
                customDialog("상수업종", ((TextView) v).getText().toString());
                break;

            case R.id.readJob:
                customDialog("하수업종", ((TextView) v).getText().toString());
                break;

            case R.id.readSize:
                customDialog("구경", ((TextView) v).getText().toString());
                break;

            case R.id.readMeterNum:
                customDialog("계량기 번호", ((TextView) v).getText().toString());
                break;
            case R.id.readChaMetDate:
                customDialog("계량기 교체일자", ((TextView) v).getText().toString());
                break;
            case R.id.readFamilyNum:
                customDialog("가구수", ((TextView) v).getText().toString());
                break;
            case R.id.readONum:
                //customDialog("검침순로", ((TextView) v).getText().toString());
                updateDialog = new UpdateDialog(this, "검침순로 변경", (suinfo.getGUMSUNRO() == null ?"" : suinfo.getGUMSUNRO()), InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_NORMAL);
                updateDialog.show();
                updateDialog.setOnDismissListener(new OnDismissListener()
                {
                    @Override
                    public void onDismiss(DialogInterface dialog)
                    {
                        String value = updateDialog.getValue();
                        if (value != null)
                        {
                            // DB에 저장하기
                            long result = DbSuinfo.getInstance(activity).updateGumsunro(meterKey, value);

                            if (result == 1) {
                                JHelper.Toast(HanilReadActivity.this, "저장 성공 ");
                                readONum.setText(value); // 20161207 //변경된 값으로 표시
                            } else {
                                JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                            }
//                            readMeterAmount.clearFocus();
//                            readMeterValue.clearFocus();
//
//                            scrollView.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    scrollView.smoothScrollTo(0, 0);
//                                }
//                            });
                            //scrollView.smoothScrollTo(0, readPos.getTop());
                        }
                    }
                });
                break;
            case R.id.txtPrevMemo:
                customDialog("이전메모", ((TextView) v).getText().toString());
                break;
            case R.id.readTel :
            customDialog("전화 번호/핸드폰번호",((TextView) v).getText().toString());
             break;
            //20161207 전화번호 수정
//            case R.id.readTel:
//
//                Object strTel = suinfo.getSUY_TELNO();
//
//                updateDialog = new UpdateDialog(this, "전화번호 변경(한글입력금지)", strTel == null ? "" : strTel.toString(), 30); //김종원짱
//                updateDialog.show();
//                updateDialog.setOnDismissListener(new OnDismissListener() {
//                    @Override
//                    public void onDismiss(DialogInterface dialog) {
//                        String value = updateDialog.getValue();
//                        if (value != null) {
//                            // DB에 저장하기
//                            long result = DbSuinfo.getInstance(activity).updateTel(meterKey, value);
//
//                            if (result == 1) {
//                                JHelper.Toast(HanilReadActivity.this, "저장 성공 ");
//                                readTel.setText(value); // 20161207 //변경된 값으로 표시
//                                suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);
//                            } else {
//                                JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
//                            }
//                            JHelper.downKeyboard(activity, readMeterValue);
//                            readMeterAmount.clearFocus();
//                            readMeterValue.clearFocus();
//
//                            scrollView.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    scrollView.smoothScrollTo(0, 0);
//                                }
//                            });
//
//                        }
//                    }
//                });
//                break;
            case R.id.readPos:


                //Object oldMemo = memo.getCONTENT();
                //20161108 //당월메모가 없을경우 전월메모 보여주기
                String oldMemo = suinfo.getTHISMEMO().equals("")?suinfo.getPrevMemo():suinfo.getTHISMEMO();
                //if(suinfo.getTHISMEMO().trim().length() > 0) oldMemo = suinfo.getTHISMEMO();

                dlg = new InjSayuDialog(this, suinfo.getSUY_NO(), "메모 변경", oldMemo, Config.MemoState, "+=", 200);//UpdateDialog(this, "메모 변경", (oldMemo == null ?"" : oldMemo.toString()));
                dlg.show();
                dlg.setOnDismissListener(new OnDismissListener()
                {
                    @Override
                    public void onDismiss(DialogInterface dialog)
                    {
                        String value = dlg.getValue();
                        if (value != null)
                        {
                            // DB에 저장하기
                            long result = DbSuinfo.getInstance(activity).updateMEMO(meterKey, dlg.getEditText());

                            if (result == 1) {
                                JHelper.Toast(HanilReadActivity.this, "저장 성공 ");
                                readPos.setText(dlg.getEditText()); // 20161207 //변경된 값으로 표시
                                suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);

                                if (suinfo.getMEMOYN() != null && suinfo.getMEMOYN().equals("Y")) {
                                    ((ImageView) findViewById(R.id.iv_topMemo)).setImageResource(R.drawable.icon_memo_on);
                                    ((LinearLayout) findViewById(R.id.topMemo)).setBackgroundResource(R.drawable.memo_red_border);
                                } else {
                                    ((ImageView) findViewById(R.id.iv_topMemo)).setImageResource(R.drawable.icon_memo_off);
                                    ((LinearLayout) findViewById(R.id.topMemo)).setBackgroundResource(R.drawable.border);
                                }

                            } else {
                                JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                            }
                            // JHelper.downKeyboard(activity, readMeterValue);
                            //readMeterAmount.clearFocus();
                            //readMeterValue.clearFocus();

//                            scrollView.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    scrollView.smoothScrollTo(0, 0);
//                                }
//                            });
                            //scrollView.smoothScrollTo(0, readPos.getTop());
                        }
                    }
                });
                break;

//            //20161207 계량기 위치 수정
//           /* case R.id.readMeterLoc:
//
//                Object strMeterLoc = suinfo.getMeterLoc();
//
//                updateDialog = new UpdateDialog(this, "계량기위치 변경", strMeterLoc == null ? suinfo.getPrevMeterLoc() : strMeterLoc.toString(), 100);
//                updateDialog.show();
//                updateDialog.setOnDismissListener(new OnDismissListener() {
//                    @Override
//                    public void onDismiss(DialogInterface dialog) {
//                        String value = updateDialog.getValue();
//                        if (value != null) {
//                            // DB에 저장하기
//                            long result = DbSuinfo.getInstance(activity).updateMeterLoc(meterKey, value);
//
//                            if (result == 1) {
//                                JHelper.Toast(HanilReadActivity.this, "저장 성공 ");
//                                readMeterLoc.setText(value); // 20161207 //변경된 값으로 표시
//                                suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);
//
//                                //JHelper.downKeyboard(activity,readMeterValue);
//
//                            } else {
//                                JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
//                            }
//                            JHelper.downKeyboard(activity, readMeterValue);
//                            readMeterAmount.clearFocus();
//                            readMeterValue.clearFocus();
//
//                            scrollView.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    scrollView.smoothScrollTo(0, 0);
//                                }
//                            });
//                            //scrollView.smoothScrollTo(0, readMeterLoc.getTop());
//                        }
//                    }
//                });
//                break;*/

            case R.id.btnDelete:

                if (DbSuinfo.getInstance(activity).gumynCheck(suinfo.getSUY_NO()).equals("Y")) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                    builder.setTitle("지침삭제").setMessage("현재저장된 지침을 삭제 하시겠습니까?").setCancelable(true)
                            .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.N)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                    long resut = DbSuinfo.getInstance(activity).Suinfodelete(suinfo.getSUY_NO());
                                    if (resut == 1) {
                                        readMeterValue.setText(null);
                                        readMeterAmount.setText(null);
                                        //readStatus.setSelection(0); 검침코드
                                        txtReadCode.setText(readCodeNames.get(0));
                                        logList.remove(0);
                                        logList.add(0, new SuHistoryDAO(suinfo.getSUY_NO(),
                                                "", "", "", "", "")); //20161211

                                        logAdapter.notifyDataSetChanged();

                                        // ✅ 삭제 후 자동백업 실행 (추가됨)
                                        AutoBackup.handleSave(activity);

                                    }

                                }
                            })
                            .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            });

                    AlertDialog dialog = builder.create();
                    dialog.show();

                    break;
                }
                break;

            case R.id.btnDetail:
                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                intent = new Intent(getApplicationContext(), HanilDetailActivity.class);
                intent.putExtra("meterKey", meterKey);
                startActivityForResult(intent, 0x03);
                break;

            case R.id.topChenap:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();
                intent = new Intent(getApplicationContext(), HanilDetailActivity.class);
                intent.putExtra("meterKey", meterKey);
                intent.putExtra("tab", 2);
                startActivityForResult(intent, 0x03);
                break;

            case R.id.topMemo:
                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();
                intent = new Intent(getApplicationContext(), HanilDetailActivity.class);
                intent.putExtra("meterKey", meterKey);
                intent.putExtra("tab", 3);
                startActivityForResult(intent, 0x03);
                break;
            case R.id.topCamera:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                intent = new Intent(getApplicationContext(), HanilDetailActivity.class);
                intent.putExtra("meterKey", meterKey);
                intent.putExtra("tab", 4);
                startActivityForResult(intent, 0x03);
                break;

            case R.id.btnASCode:
                AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
                builder2.setTitle("AS증상선택");
                final ArrayAdapter<String> apt1 = new ArrayAdapter<String>(this, android.R.layout.simple_selectable_list_item, ASCodeNames);
                builder2.setAdapter(apt1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String title, str;
                        if(which == 0) { title = "AS접수취소"; str = "AS접수를 취소하시겠습니까?"; }
                        else { title = "AS접수"; str = "AS증상을 저장 하시겠습니까?"; }
                        final int as_index = which;

                        AlertDialog.Builder bld = new AlertDialog.Builder(activity);
                        bld.setTitle(title).setMessage(str).setCancelable(false).setPositiveButton("예", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                long result =0;
                                if(as_index == 0){
                                    result = DbSuinfo.getInstance(activity).updateAS(meterKey,"");

                                    if(result==1) JHelper.Toast(HanilReadActivity.this, "AS 저장 취소 ");
                                    else JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                                }else{
                                    result = DbSuinfo.getInstance(activity).updateAS(meterKey,ASCodeValues[as_index]);

                                    if(result==1) JHelper.Toast(HanilReadActivity.this, "AS 저장 완료 ");
                                    else JHelper.Toast(HanilReadActivity.this, "저장 실패 ");
                                }

                                if(result==1) {
                                    String strName = apt1.getItem(as_index);
                                    txtASCode.setText(strName);
                                }
                            }
                        }).setNegativeButton("아니오", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });

                        AlertDialog dlg = bld.create();
                        dlg.show();
                    }
                });

                builder2.show();
                break;
            case R.id.btnReadCode :
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("검침코드선택");
                final ArrayAdapter<String> apt = new ArrayAdapter<String>(this, android.R.layout.simple_selectable_list_item, readCodeNames);
                builder.setAdapter(apt, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String strName = apt.getItem(which);
                        txtReadCode.setText(strName);
                        JichimUsedSetting(strName);
                    }
                });

                builder.show();
                isGumCodeClick=true;
                break;
            case R.id.readCode:
                if(txtReadCode.getText().toString().equals("인정사용량")){
                    dlg = new InjSayuDialog(this, meterKey, "인정사유입력", suinfo.getInjSayu(), Config.InjSayuState, "+=", 100);
                    dlg.show();
                    dlg.setOnDismissListener(new OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            String value = dlg.getValue();
                            //if (value != null)
                            {

                                DbSuinfo.getInstance(activity).InjSayuUpdate(meterKey, dlg.getEditText(), "Y");

                                //SuyonggaInfoBring();
                                suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);
                                suinfo.setInjSayu(dlg.getEditText());
                            }
                        }
                    });
                }
                break;
            case R.id.btnReadSave:

                if(readMeterAmount.getText().toString().isEmpty() || readMeterValue.getText().toString().isEmpty()){
                    JHelper.dialog(activity, "입력 오류", "지침, 사용량을 입력해 주세요.");
                    return;
                }

                int meter = 0;
                int amount = 0;
//                final String readCode = readCodeValues.get(readStatus.getSelectedItemPosition());

                //검침코드
                String readCode="";
                for (int i = 0; i < readCodeNames.size(); i++) {
                    if (txtReadCode.getText().toString().equals(readCodeNames.get(i))) {
                        readCode = readCodeValues.get(i);
                        break;
                    }
                }

                if(readCode.equals("02") && suinfo.getInjSayu().equals("")) {
                    JHelper.dialog(activity, "인정사유입력", "인정사유를 입력해 주세요.");
                    return;
                }

                try {
                    meter = Integer.parseInt(readMeterValue.getText().toString());
                    amount = Integer.parseInt(readMeterAmount.getText().toString());
                }
                catch (Exception e)   {    }

                if (amount < 0)
                {
//                    if (readCode.equals("02") || readCode.equals("04"))
//                    {
//                        //20170113 02교체 04부동일 때 음수사용량이더라도 저장되도록
//                        JHelper.dialog(activity, "사용량 오류", "사용량이 음수입니다.");
//                    }
//                    else
                    {
                        JHelper.dialog(activity, "사용량 오류", "사용량이 음수임으로 입력할 수 없습니다.");
                        readMeterValue.setText("");
                        readMeterAmount.setText("");
                        return;
                    }
                }

                //20161109 미검침, 자가검침, 공업용수의 경우 저장안되도록
                ////if (readCode.equals("07") || readCode.equals("08") || readCode.equals("09")) return;

//                if(readCode  == null || readCode.equals("00") && (meter == 0 || meter < lastMeter)) {
                if (readCode == null || (readCode.equals("00") || readCode.equals("  ")) && (meter < lastMeter)) {
                    Toast.makeText(this, "지침값이 잘못되었습니다.", Toast.LENGTH_LONG).show();
                    return;
                }

                final int _meter = meter;
                final int _amount = amount;
                final String _readCode = readCode;

                save(meter, amount, readCode);
                break;

            case R.id.btnMeterPhotoEdit:
                requestSave(true);    // 수정: meterphoto 있을 때만, 카메라 스킵하고 바로 저장
                break;

            case R.id.btnPrev:
                showPrev();
                break;

            case R.id.btnNext:
                showNext();
                break;

            //20161208 지침사진 클릭시 영상확대
            case R.id.imageView:
                if (photo == null)
                {
                    photo = mPhotoImageView.getDrawingCache();
                }
                if (photo != null) {
                    Intent intent1 = new Intent(activity, ImagePreViewActivity.class);
                    intent1.putExtra("uri", Config.getPicturePath() + "/" + suinfo.getSUY_NO() + ".jpg");
                    startActivity(intent1);
                }

                break;

            case R.id.btnList:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                this.finish();
                break;

            case R.id.btnSearch:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                //TODO 검색
                SearchDialog dialog = new SearchDialog(this);
                dialog.show();
                dialog.setOnDismissListener(new OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        // 검색
                        if (((SearchDialog) dialog).search) {
                            dialog.dismiss();

                            SearchDAO searchDAO = ((SearchDialog) dialog).searchDAO;
                            Intent returnIntent = new Intent();
                            returnIntent.putExtra("searchDAO", searchDAO);
                            setResult(0x09, returnIntent);
                            Config.searchDAO = searchDAO;

                            HanilReadActivity.this.finish();
                        }
                    }
                });
                break;

            case R.id.btnUpdate:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                startActivity(new Intent(getApplicationContext(), SortActivity.class));
                break;

            case R.id.btnStatus:
                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                startActivityForResult(new Intent(getApplicationContext(), StatusActivity.class), 0x03);
                break;

            case R.id.btnLogout:
                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();

                this.finish();
                HanilListActivity.activity.finish();
                MenuActivity.activity.finish();
                break;

            case R.id.btnHome:
                AlertDialog.Builder builder1 = new AlertDialog.Builder(activity);
                builder1.setTitle("화면이동").setMessage("홈으로 이동하시겠습니까?").setCancelable(true)
                        .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                socket_close();
                                if (bThreadYN == true) EFOSWIFIStop();
                                //HanilListActivity.activity.finish();

                                Keybodown();
                                Intent intent1 = new Intent(getApplicationContext(), MenuActivity.class);
                                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                                startActivity(intent1);
                            }
                        })
                        .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });

                AlertDialog dialog1 = builder1.create();
                dialog1.show();
                break;

            case R.id.btnBack:

                socket_close();
                if (bThreadYN == true) EFOSWIFIStop();
                Keybodown();
                this.finish();
                break;


        }
    }


    @RequiresApi(api = Build.VERSION_CODES.N)
    private void requestSave(boolean isEdit) {

        // 수정 버튼이면 meterphoto 존재 최종 확인(안전장치)
        if (isEdit) {
            Config.ensureAllWASAPFolders(this); // ✅ (안전) 폴더/베이스 세팅 보장
            File f = new File(Config.getMeterPhotoDir(), suinfo.getSUY_NO().trim() + ".jpg");            if (!f.exists() || f.length() <= 0) {
                Toast.makeText(this, "지침사진이 있는 건만 수정할 수 있습니다.", Toast.LENGTH_SHORT).show();
                updateMeterPhotoEditButton();
                return;
            }
        }

        // 기존 저장 버튼과 동일한 입력 검증
        if (readMeterAmount.getText().toString().isEmpty() || readMeterValue.getText().toString().isEmpty()) {
            JHelper.dialog(activity, "입력 오류", "지침, 사용량을 입력해 주세요.");
            return;
        }

        int meter = 0;
        int amount = 0;

        // 검침코드 매핑 (기존과 동일)
        String readCode = "";
        for (int i = 0; i < readCodeNames.size(); i++) {
            if (txtReadCode.getText().toString().equals(readCodeNames.get(i))) {
                readCode = readCodeValues.get(i);
                break;
            }
        }

        if (readCode.equals("02") && suinfo.getInjSayu().equals("")) {
            JHelper.dialog(activity, "인정사유입력", "인정사유를 입력해 주세요.");
            return;
        }

        try {
            meter = Integer.parseInt(readMeterValue.getText().toString());
            amount = Integer.parseInt(readMeterAmount.getText().toString());
        } catch (Exception e) {}

        if (amount < 0) {
            JHelper.dialog(activity, "사용량 오류", "사용량이 음수임으로 입력할 수 없습니다.");
            return;
        }

        if (readCode == null || ((readCode.equals("00") || readCode.equals("  ")) && (meter < lastMeter))) {
            Toast.makeText(this, "지침값이 잘못되었습니다.", Toast.LENGTH_LONG).show();
            return;
        }

        // ✅ 여기서만 분기
        // 저장(isEdit=false): 사진 필수 → passSaveAfterPhoto를 false로 유지(기존 동작)
        // 수정(isEdit=true): 사진 이미 있음 → 카메라 스킵 위해 true로 만들어서 save() 바로 태움
        if (isEdit) passSaveAfterPhoto = true;

        save(meter, amount, readCode);
    }


    private void JichimUsedSetting(String GumCodeName){
        int isPreMonth = -1;
        int sum = 0;

        //20161109 전월사용량
        if (logList.size() > 1) {
            if (!TextUtils.isEmpty(logList.get(1).getNOWUSED())) {
                isPreMonth = 1;
                sum = Integer.valueOf(logList.get(1).getNOWUSED());
            }
        }

        readMeterValue.setEnabled(true);
        readMeterAmount.setEnabled(true);

        //20161109
        if (isPreMonth == -1) {
            customDialog("전월정보 없음", "전월정보값이 없어 자동 계산을 할 수 없습니다.");
        } else {
            //00 정상 : 지침만 입력
            if (GumCodeName.equals("정상검침") || GumCodeName.equals("정상")) {
                readMeterAmount.setEnabled(false);
                readMeterValue.setEnabled(true);
                isState = true;
            }
            else if(GumCodeName.equals("인정사용량"))
            {
//                 //인정, 불회전인 경우 사용량 : 3개월평균, 지침 : 전월지침+3개월평균으로 표시
//                    readMeterAmount.setText(suinfo.getAvg3Use());
//                    String abc = String.valueOf(Integer.parseInt(suinfo.getPrevJichim()) + Integer.parseInt(suinfo.getAvg3Use()));
//                    readMeterValue.setText(abc);
                readMeterAmount.setEnabled(true);
                readMeterValue.setEnabled(true);
                isState = false;

                if(isGumCodeClick) {
                    // InjSayuDialog(Context context, String PDASUNO, String title, String str, String[] sangyonggu, String c)
                    dlg = new InjSayuDialog(this, suinfo.getSUY_NO(), "인정사유입력", suinfo.getInjSayu(), Config.InjSayuState, "+=", 100);
                    dlg.show();
                    dlg.setOnDismissListener(new OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            String value = dlg.getValue();
                            //if (value != null)
                            {

                                DbSuinfo.getInstance(activity).InjSayuUpdate(suinfo.getSUY_NO(), dlg.getEditText(), "Y");

                                //SuyonggaInfoBring();
                                suinfo = DbSuinfo.getInstance(activity).getOne(meterKey);
                                suinfo.setInjSayu(dlg.getEditText());
                            }
                        }
                    });
                }
            }
            else
            {
                readMeterAmount.setEnabled(true);
                readMeterValue.setEnabled(true);
                isState = false;
            }
        }
    }

    private void Keybodown()
    {
        View view = this.getCurrentFocus();
        if(view != null)
        {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(),0);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void save(int meter, int amount, String readCode)
    {
        // ✅ 저장 버튼 누르면 무조건 카메라 먼저 (계량기 증빙사진)
        if (!passSaveAfterPhoto) {

            // 저장 파라미터 임시 저장
            pendingMeter = meter;
            pendingAmount = amount;
            pendingReadCode = readCode;

            // 카메라 실행 (결과를 받아야 "사진 찍었을 때만 저장" 가능)
            Intent intent = new Intent(getApplicationContext(), CameraActivity.class);
            intent.putExtra("meterKey", suinfo.getSUY_NO());

            Config.ensureAllWASAPFolders(this); // ✅ (안전) 폴더/베이스 세팅 보장

            pendingPhotoFile = new File(
                    Config.getMeterPhotoDir(),
                    suinfo.getSUY_NO().trim() + ".jpg"
            );

            // 일부 카메라 앱은 기존 파일이 있으면 저장이 꼬일 수 있어 삭제 후 재생성
            try {
                File parent = pendingPhotoFile.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();

                if (!pendingPhotoFile.exists()) {
                    pendingPhotoFile.createNewFile();
                }
            } catch (Exception e) {
                Toast.makeText(this, "사진 파일 생성 실패", Toast.LENGTH_SHORT).show();
                return;
            }

            intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, Uri.fromFile(pendingPhotoFile));
            startActivityForResult(intent, REQ_CAMERA_SAVE);

            // 사진 찍기 전에는 저장 로직 실행 금지
            return;
        }

        // ✅ 2) 사진 찍고 돌아온 경우에만 여기부터 실제 저장 진행
        passSaveAfterPhoto = false;


        int preAmount= 0, preJichim=0 ;
        String JeongGamYN = "N";

        if (logList.size() > 1)
        {
            preAmount = Integer.valueOf(logList.get(1).getNOWUSED());
            preJichim = Integer.valueOf(logList.get(1).getNOWGUMCHIM());
        }

        if(preAmount > 10 && Math.abs(amount-preAmount) >5)
        {
            if (amount >= 0)
            {
                //이상증감 체크
                if (amount > preAmount)
                {
                    int increase = (amount - preAmount) * 100 / preAmount;
                    if (increase > 100)
                    { // 증가
                        ////if(amount >20)
                        {
                            showSound(true);
                            customDialog("이상 증가", ("전월 대비 사용량" + increase + "% 증가"));
                            JeongGamYN = "Y";
                        }
                    }
                }
                else if (amount < preAmount)
                {
                    int decrease = (preAmount - amount) * 100 / preAmount;
                    if (decrease > 100)
                    { // 감소
                        /////if(amount>20)
                        {
                            showSound(true);
                            customDialog("이상 감소", ("전월 대비 사용량" + decrease + "% 감소"));
                            JeongGamYN = "Y";
                        }
                    }
                }
            }
        }

        Log.d("moon", meter+" "+amount+ " "+readCode+ "/" );


        //20161108 증감여부 추가
        long saveResult = DbSuinfo.getInstance(this).update(this,suinfo.getSUY_NO(),meter,amount,readCode, JeongGamYN);

        Log.d("moon", ""+saveResult );

        if(saveResult==1)
        {
            DBBackup();  //20170119 지침저장시 마다 SDCard에 DB백업

            // ✅ 자동백업 호출
            AutoBackup.handleSave(activity);

            Toast.makeText(this,"저장 성공",Toast.LENGTH_SHORT).show();

            if(logList.size()>0 &&logList.get(0).getGUMYYMM()!=null)
              {
                  logList.set(0,new SuHistoryDAO(suinfo.getSUY_NO(),
                          Helper.getCurrentMonth(this),Helper.getSystemCurrentday().replace("-",""),
                          readCode,String.valueOf(meter),String.valueOf(amount)));

              }
            else
              {
                  //20161108
                  logList.add(0,new SuHistoryDAO(suinfo.getSUY_NO(),
                          Helper.getCurrentMonth(this),Helper.getSystemCurrentday().replace("-",""),
                          readCode,String.valueOf(meter),String.valueOf(amount)));
              }
            logAdapter.notifyDataSetChanged();

            //음성 요청에 의해 저장 후 내용 삭제
            readMeterAmount.setText("");
            readMeterValue.setText("");

            if(!logList.get(0).getNOWUSED().equals("") && logList.size()>2)
            {
                logList.get(0).setTOTAMOUNT(String.valueOf(Integer.valueOf( logList.get(0).getNOWUSED()) - Integer.valueOf(logList.get(1).getNOWUSED()))) ;
            }
        }
        else
        {
            JHelper.Toast(this,"저장에 실패 하였습니다.");
        }

        JHelper.downKeyboard(activity, readMeterValue);
        JHelper.downKeyboard(activity, readMeterAmount);
    }


    //20170119
    private  void DBBackup()
    {

        String SDBackuppath = "//storage//sdcard1//Android//data//" + JHelper.getPackageName(activity)+"//backup//";
        String ext = Environment.getExternalStorageState();
        if(ext.equals(Environment.MEDIA_MOUNTED))
        {
            SDBackuppath = "//storage//sdcard1//Android//data//" + JHelper.getPackageName(activity)+"//backup//";
        }
        else
        {
            JHelper.Toast(this,"SDcard Not Mounted");
            return;
        }

        File data = Environment.getDataDirectory();

        String currentDBPath = "//data//" + JHelper.getPackageName(activity) + "//databases//" + DbHelper._DB_NAME;
        File currentDB = new File(data, currentDBPath);

        File backUpDB = new File(SDBackuppath);
        if (!backUpDB.exists())
        {
            backUpDB.mkdirs();
        }

        File backupDB = new File(backUpDB, String.valueOf("WASAP.sqlite"));
        try
        {
            backupDB.createNewFile();
        }
        catch (IOException e)
        {
            //JHelper.Toast(this,"백업오류1 ");
            e.printStackTrace();
        }
        try
        {
            JHelper.fileCopy(currentDB, backupDB);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    private static class SetMeterValueDialog extends AlertDialog
    {
        public int value;
        public SetMeterValueDialog(Context context, OnClickListener listener, int value)
        {
            super(context);
            this.value = value;
            setTitle("숫자인식을 적용하시겠습니까?");
            setMessage("인식 값 : " + value);
            setButton(DialogInterface.BUTTON_POSITIVE, "예", listener);
            setButton(DialogInterface.BUTTON_NEGATIVE, "아니오", listener);
        }
    }


    @Override
    public void onClick(DialogInterface dialog, int which)
    {
        if(dialog instanceof SetMeterValueDialog)
        {
            switch (which)
            {
                case DialogInterface.BUTTON_POSITIVE:
                    int value = ((SetMeterValueDialog) dialog).value;
                    readMeterValue.setText("" + value);
                    break;
            }
        }
    }


    /**
     *
     * @param _flag true = increase, false = decrease
     */
    private void showSound(boolean _flag)
    {
        if(_flag)
        {
            increasPool.play(increasesound, // 준비한 soundID
                    1,         // 왼쪽 볼륨 float 0.0(작은소리)~1.0(큰소리)
                    1,         // 오른쪽볼륨 float
                    0,         // 우선순위 int
                    0,     // 반복회수 int -1:무한반복, 0:반복안함
                    1f);
        }
        else
        {
            decreasePool.play(decreasesound, // 준비한 soundID
                    1,         // 왼쪽 볼륨 float 0.0(작은소리)~1.0(큰소리)
                    1,         // 오른쪽볼륨 float
                    0,         // 우선순위 int
                    0,     // 반복회수 int -1:무한반복, 0:반복안함
                    1f);
        }
    }


    private void initOCR()
    {
        String ocrPath = Environment.getExternalStorageDirectory().getPath() + "/OCR/";
        ocrPaths = new String[] { ocrPath, ocrPath + "tessdata/" };

        for (String path : ocrPaths)
        {
            File dir = new File(path);
            if (!dir.exists())
            {
                if (!dir.mkdirs())
                {
                    Log.v("ReadActivity", "ERROR: Creation of directory " + path + " on sdcard failed");
                    return;
                }
                else
                {
                    Log.v("ReadActivity", "Created directory " + path + " on sdcard");
                }
            }
        }

        if (!(new File(ocrPaths[1] + "eng.traineddata")).exists())
        {
            try
            {
                AssetManager assetManager = getAssets();
                InputStream in = assetManager.open("tessdata/eng.traineddata");
                //GZIPInputStream gin = new GZIPInputStream(in);
                OutputStream out = new FileOutputStream(ocrPaths[1] + "eng.traineddata");

                // Transfer bytes from in to out
                byte[] buf = new byte[1024];
                int len;
                //while ((lenf = gin.read(buff)) > 0) {
                while ((len = in.read(buf)) > 0)
                {
                    out.write(buf, 0, len);
                }
                in.close();
                //gin.close();
                out.close();

                Log.v("ReadActivity", "Copied eng traineddata");
            }
            catch (IOException e)
            {
                Log.e("ReadActivity", "Was unable to copy eng traineddata " + e.toString());
            }
        }
    }




    private void showPrev()
    {
        int xOffset=0;
        int yOffset=0;

        for(int i = 0 ; i < HanilListActivity.alSuList.size();i++)
        {
            if(HanilListActivity.alSuList.get(i).getSUY_NO().equals(meterKey))
            {
                position= i;
                break;
            }
        }

        if(position > 0)
        {
            position--;

            meterKey = HanilListActivity.alSuList.get(position).getSUY_NO();


            SuyonggaInfoBring();

            overridePendingTransition(R.anim.start_enter_prev, R.anim.start_exit);
        }
        else
        {
            Toast toast = Toast.makeText(this, "리스트의 처음입니다.", Toast.LENGTH_SHORT);
            toast.setGravity(Gravity.CENTER, xOffset, yOffset);
            toast.show();
        }
    }

    private void showNext()
    {
        int xOffset=0;
        int yOffset=0;

        try {
            for (int i = 0; i < HanilListActivity.alSuList.size(); i++) {
                if (HanilListActivity.alSuList.get(i).getSUY_NO().equals(meterKey)) {
                    position = i;
                    break;
                }
            }

            if (position + 1 < HanilListActivity.alSuList.size()) {
                position++;

                meterKey = HanilListActivity.alSuList.get(position).getSUY_NO();

                SuyonggaInfoBring();

                overridePendingTransition(R.anim.start_enter_next, R.anim.start_exit); // 화면 이동 시 애니메이션효과
            } else {
                Toast toast = Toast.makeText(this, "리스트의 마지막입니다.", Toast.LENGTH_SHORT);
                toast.setGravity(Gravity.CENTER, xOffset, yOffset);
                toast.show();
            }
        }
        catch(Exception ex)
        {
            JHelper.Toast(this,ex.toString());
        }
    }

    private Button btnList;
    private UpdateDialog updateDialog;
    private int lastMeter=0;
    private String meterKey;
    private TextView readONum;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        // ✅ [추가] 지침사진 촬영 결과 먼저 처리 (다 처리했으면 return)
        if (requestCode == REQ_CAMERA_SAVE) {

            if (resultCode == RESULT_OK
                    && pendingPhotoFile != null
                    && pendingPhotoFile.exists()
                    && pendingPhotoFile.length() > 0) {

                // 사진 저장됨 → 이제 원래 save 실행 허용
                passSaveAfterPhoto = true;
                save(pendingMeter, pendingAmount, pendingReadCode);
                updateMeterPhotoEditButton(); // ✅ 여기 추가

            } else {
                // 사진 안찍음/취소/저장 실패 → 저장 막기
                Toast.makeText(this, "지침사진을 찍어야 저장됩니다.", Toast.LENGTH_SHORT).show();
            }
            return;
        }


        if(resultCode == RESULT_OK)
        {
            switch(requestCode)
            {

                ////////////////////////////////////////Wifi 추가 /////////////////////////////////////////////////
                case WIFI_ACTIVITY_START:
                    isWifiActivityLaunching = false;

                    String WiFiSuNum = data.getExtras().getString(WiFiActivity.PLAYER_SU_NUM);

                    goDetail(WiFiSuNum);

                    break;
                ////////////////////////////////////////Wifi 추가 /////////////////////////////////////////////////


                case TEXT_FROM_VOICE :
                    // 음성인식
                    voiceResults = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    int i = 0;
                    String value;
                    try {
                        while((value = voiceResults.get(i)) != null) {
                            try {
                                Integer.parseInt(value);
                                i++;
                            } catch(Exception e) { // parseInt 실패하면 숫자값 아님
                                voiceResults.remove(i);
                            }
                        }
                    } catch (Exception e) {
                        // 배열 범위 벗어남
                    }
                    selectDialog = new SelectDialog(this, voiceResults, (OnItemClickListener) this);
                    selectDialog.setTitle("선택하세요.");
                    selectDialog.show();
                    break;

                case MODIFY_HISTORY:



                    break;
            }
        }
        ////////////////////////////////////////Wifi 추가 /////////////////////////////////////////////////
        else  if(resultCode == RESULT_CANCELED)
        {
            switch (requestCode)
            {

                case WIFI_ACTIVITY_START:

                    isWifiActivityLaunching = false;

                    int WIFIERROR = data.getExtras().getInt(WiFiActivity.WIFI_ERROR_CODE);

                    switch (WIFIERROR)
                    {
                        case WIFI_DEV_CHECK:
                            customDialog("검침영상플레이어","검침기와 통신이 원활하지 않습니다. 재연결을 해주십시요.");
                            break;

                        case PLAYER_SUINFO_REQUEST:
                            customDialog("검침영상플레이어","수용가 정보 수신이 원활하지 않습니다. 재연결을 시도해주십시요..");
                            break;

                        case PLAYER_IMAGE_REQUEST:
                            customDialog("검침영상플레이어","검침영상 수신이 수신이 원활하지 않습니다. 재연결을 시도해주십시요..");

                            break;
                        case OMR_SUINFO_REQUEST:

                            customDialog("옥외자동검침기","수용가 정보 수신이 수신이 원활하지 않습니다. 재연결을 시도해주십시요..");
                            break;

                        case OMR_IMAGE_REQUEST:

                            customDialog("옥외자동검침기","검침영상 수신이 수신이 원활하지 않습니다. 재연결을 시도해주십시요..");

                            break;
                        case WIFI_ERROR:
                            customDialog("WIFI연결","WIFI 모듈 연결이 해제 되었습니다.. 재연결을 시도해주십시요..");
                            break;
                        case USER_CANCEL:

                            customDialog("사용자 취소","사용자에 의해 통신이 취소 되었습니다.");

                            break;
                    }

                    break;
                case 0x03: SuyonggaInfoBring(); break;

            }
            EFOSWIFIStart();
            try_Connect();
        }
        else  if(resultCode == 0x09) {
            socket_close();
            if(bThreadYN == true) EFOSWIFIStop();

            SearchDAO searchDAO =  (SearchDAO) data.getSerializableExtra("searchDAO");//((SearchDialog) dialog).searchDAO;
            Intent returnIntent = new Intent();
            returnIntent.putExtra("searchDAO", searchDAO);
            setResult(0x09, returnIntent);


            HanilReadActivity.this.finish();
        }
        else  if(resultCode == 0x07)
        {
            HanilReadActivity.this.finish();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        switch (parent.getId()) {
            case R.id.selectList :
                selectDialog.dismiss();
                readMeterValue.setText(voiceResults.get(position));
                break;
        }
    }

    private String[] ocrPaths;
    private ArrayList<String> voiceResults;
    private SelectDialog selectDialog;

    @Override
    public void onConfigurationChanged(Configuration newConfig)
    {
        super.onConfigurationChanged(newConfig);

        // Checks whether a hardware keyboard is available
       if (newConfig.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO)
        {
            Toast.makeText(this, "keyboard visible", Toast.LENGTH_SHORT).show();
        }
        else if (newConfig.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_YES)
        {
            Toast.makeText(this, "keyboard hidden", Toast.LENGTH_SHORT).show();
        }
    }

    public SoundPool pool;

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event)
    {
        switch (keyCode)
        { //숫자키패드 클릭시 숫자음출력
            case KeyEvent.KEYCODE_1:
                Config.showSound(this, 1, pool);
                return true;
            case KeyEvent.KEYCODE_2:
                Config.showSound(this,2, pool);
                return true;
            case KeyEvent.KEYCODE_3:
                Config.showSound(this,3, pool);
                return true;
            case KeyEvent.KEYCODE_4:
                Config.showSound(this,4, pool);
                return true;
            case KeyEvent.KEYCODE_5:
                Config.showSound(this,5, pool);
                return true;
            case KeyEvent.KEYCODE_6:
                Config.showSound(this,6, pool);
                return true;
            case KeyEvent.KEYCODE_7:
                Config.showSound(this,7, pool);
                return true;
            case KeyEvent.KEYCODE_8:
                Config.showSound(this,8, pool);
                return true;
            case KeyEvent.KEYCODE_9:
                Config.showSound(this,9, pool);
                return true;
            case KeyEvent.KEYCODE_0:
                Config.showSound(this,0, pool);
                return true;

            default :
                return super.onKeyUp(keyCode, event);


        }

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event)
    {
        switch (keyCode)
        {
            case KeyEvent.KEYCODE_BACK :
//                socket_close();
//                if(bThreadYN == true) EFOSWIFIStop();
//                HanilReadActivity.this.finish();
                this.finish();
            default :
                return super.onKeyDown(keyCode, event);
        }
    }

    //시간출력
    private BroadcastReceiver mbr = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateClock();
        }
    };

    //시간출력
    private void updateClock()    {
        Date now = new Date();
        SimpleDateFormat t = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        txtClock.setText(t.format(now).substring(0,10));
    }


    private void updateMeterPhotoEditButton() {
        if (btnMeterPhotoEdit == null) return;

        // meterKey가 더 안전함 (suinfo가 아직 null일 수 있어서)
        String suNo = (suinfo != null ? suinfo.getSUY_NO() : meterKey);
        if (suNo == null) {
            btnMeterPhotoEdit.setEnabled(false);
            btnMeterPhotoEdit.setAlpha(0.4f);
            return;
        }

        suNo = suNo.trim();

        Config.ensureAllWASAPFolders(this); // ✅ (안전) 폴더/베이스 세팅 보장

        File f = new File(Config.getMeterPhotoDir(), suNo + ".jpg");
        boolean hasPhoto = f.exists() && f.length() > 0;

        btnMeterPhotoEdit.setEnabled(hasPhoto);
        btnMeterPhotoEdit.setAlpha(hasPhoto ? 1.0f : 0.4f);

        // 디버그 로그 (경로가 맞는지 바로 확인 가능)
        Log.e("METERPHOTO", "check=" + f.getAbsolutePath() + " exist=" + f.exists() + " len=" + f.length());
    }


}
