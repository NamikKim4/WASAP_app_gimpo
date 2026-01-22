package kr.wasap.efos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.os.Looper;
import java.net.InetSocketAddress;
import kr.wasap.efos.hanil.HanilReadActivity;

import androidx.core.content.ContextCompat;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.concurrent.locks.ReentrantLock;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.EFosWiFiService;
import kr.wasap.efos.db.DbSuinfo;

/**
 * Created by Administrator on 2016-12-06.
 */

/**
 * WIFI 수정사항 2017-03-17
 *
 *  와이파이 모듈 1.2 버전과 사용.
 *
 * 1. WIFI_DEV_CHECK() 함수
 *   for(int i = 0; i < 8; i++) Encode_Key[i] = buf_rcv[i+7];
 *   아래와 같이 수정
 *   for(int i = 0; i < 8; i++) Encode_Key[i] = buf_rcv[i+6];
 *
 * 2. yuv2jpg -> V6PostProc 함수 이름 변경
 *
 *  3. OMR_PROCESS() 에서
 *    case OMR_IMAGE_DISPLAY :
 *    구문에 버전에 따른 postproc 추가
 *  4. V5PostProc(), SFPostProc(), SCPostProc() 추가
 *  5. 이미지 함수 호출하기전 수정사항
 *  byte[] buf_yuv = Arrays.copyOfRange(buf_rcv, 4, result * 4 + 4);
 *  상기 구문을 아래와 같이 수정
 *  byte[] buf_yuv = Arrays.copyOfRange(buf_rcv, 4, result * 4 + 8);
 *
 *  6. OMR_PROCESS() 에서
 *  OMR_SUINFO_RECIEVE
 *  의 mutex.lock() 위치 변경
 */

/**
 * WIFI 수정사항 2017-04-25
 *  1. string.xml 에 아래 String 등록  (역분석시 와이파이 비밀번호 숨기기 위함)
 *     <string name= "WIFISSID">E-FosWiFi</string>
 *     <string name= "WIFIPASS">wicap389**</string>
 *     등록 후 할당
 *   -> 등록후 "E-FosWiFi" 를 WIFISSID로 변경
 *    -> 변경전 (inSSID.equals("\"".concat("E-FosWiFi").concat("\""))
 *    -> 변경후 (inSSID.equals("\"".concat(WIFISSID).concat("\""))
 *   -> "wicap389**" 은 WIFIPASS 로 변경
 *   2. Encode_key 배열 byte 에서 int 로 변경
 *    WIFI_DEV_CHECK() 함수에서
 *    ->  Encode_Key[i] = buf_rcv[i+6]; 아래와 같이 변경
 *    ->  Encode_Key[i] =(short)((buf_rcv[i+6] & 0xFF)%255);
 *   3. btn_play 버튼 추가
 *   4. isImagePlay 변수 추가
 *   5. 프로그래스 바 변경
 *    startProgressBarThread()
 *    stopProgressBarThread()
 *    backgroundThread
 *    추가
 *    OMR_Process(), Player_Process() 함수에서
 *    pgbar, pgbarYN,pgbarstatus 관련 변수 삭제
 *
 *   6. DEV_CHECK_PROCESS()
 *      OMR_PROCESS()
 *      PLAYER_PROCESS()  함수 전체를 복사
 *
 */

public class WiFiActivity extends Activity implements View.OnClickListener {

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

    public String SuNum = null;
    public String sVersion = null;
    public String swVersion = null;
    /**
     * 검침기 관련 변수
     */

    private int ImageCount = 0;

    private byte[] PLAYER_SU_INFO = new byte[64];
    private int[] Encode_Key = new int[8];
    private int nAttachDevice = 0;
    private boolean bImageSave = true;
    private boolean isImagePlay = false;

    /**
     * Timer 관련 변수
     *
     * @param savedInstanceState
     */
    private int timer_draw_timeout = 0;

    /**
     * Thread 관련
     * @param savedInstanceState
     */
    private int thread_step = 0;
    private final ReentrantLock _mutex = new ReentrantLock();
    private static final int WIFI_DEV_CHECK = 100;
    private static final int PLAYER_SUINFO_REQUEST = 102;
    private static final int PLAYER_SUINFO_RECIEVE = 104;
    private static final int PLAYER_IMAGE_REQUEST = 106;
    private static final int PLAYER_IMAGE_RECIEVE = 108;
    private static final int PLAYER_IMAGE_DISPLAY = 110;
    private static final int PLAYER_BUSY_CHECK = 112;
    private static final int WIFI_BUSY_CHECK = 200;

    private static final int WIFI_DELAY = 300;
    private static final int WIFI_ERROR =500;
    private static final int USER_CANCEL = 600;

    //구형통신
    private static final int OMR_SUINFO_REQUEST = 200;
    private static final int OMR_SUINFO_RECIEVE = 202;
    private static final int OMR_IMAGE_RECIEVE = 204;
    private static final int OMR_IMAGE_REQUEST = 206;
    private static final int OMR_BAUD_CHANGE = 208;
    private static final int OMR_IMAGE_DISPLAY = 210;


    private static final int EFOSPLAYER = 1000;
    private static final int ENCRYPT_OMR = 1001;
    private static final int NORMAL_OMR = 1002; //구형통신

    private static final int WIFI_DEVICE_CHECK_PROCESS = 2000;
    private static final int WIFI_PLAYER_PROCESS = 2001;
    private static final int WIFI_OMR_PROCESS = 2002;
    private static final int WIFI_ACTIVITY_CLOSE  = 3000;
    private static final int WIFI_ACTIVITY_ERROR = 3001;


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

    boolean bPassDraw = false;
    boolean bDrawErr = false;

    int Wifi_Main = WIFI_DEVICE_CHECK_PROCESS ;

    private int Prev_WiFi_Process = WIFI_DEV_CHECK;

    private byte[] Tbuf_error;
    private byte[] Rbuf_imgstop;
    private byte[] Rbuf_success;
    private byte[] Rbuf_busy;
    private byte[] Rbuf_plyomr;
    private byte[] Rbuf_encrpt;
    private byte[] Tbuf_baudex;
    private byte[] Tbuf_busyck;
    private byte[] Tbuf_devchk;
    private byte[] Tbuf_suireq;
    private byte[] Tbuf_suired;
    private byte[] Tbuf_imgreq;
    private byte[] Tbuf_imgrcv;
    private byte[] Tbuf_wclose;
    private byte[] Rbuf_normal; //구형통신

    public static short EFOS_Box[] = {
            0xca, 0x82, 0xc9, 0x7d, 0xfa, 0x59, 0x47, 0xf0, 0xad, 0xd4, 0xa2, 0xaf, 0x9c, 0xa4, 0x72, 0xc0,
            0x04, 0xc7, 0x23, 0xc3, 0x18, 0x96, 0x05, 0x9a, 0x07, 0x12, 0x80, 0xe2, 0xeb, 0x27, 0xb2, 0x75
    };

    //구형통신
    public static short S_Box1[] ={
            // 0     1     2     3     4     5     6     7     8     9    10    11    12    13   14     15
            0x63, 0x7c, 0x77, 0x7b, 0xf2, 0x6b, 0x6f, 0xc5, 0x30, 0x01, 0x67, 0x2b, 0xfe, 0xd7, 0xab, 0x76,		//16
            0xca, 0x82, 0xc9, 0x7d, 0xfa, 0x59, 0x47, 0xf0, 0xad, 0xd4, 0xa2, 0xaf, 0x9c, 0xa4, 0x72, 0xc0,		//32
            0xb7, 0xfd, 0x93, 0x26, 0x36, 0x3f, 0xf7, 0xcc, 0x34, 0xa5, 0xe5, 0xf1, 0x71, 0xd8, 0x31, 0x15,		//48
            0x04, 0xc7, 0x23, 0xc3, 0x18, 0x96, 0x05, 0x9a, 0x07, 0x12, 0x80, 0xe2, 0xeb, 0x27, 0xb2, 0x75,		//64
            0x09, 0x83, 0x2c, 0x1a, 0x1b, 0x6e, 0x5a, 0xa0, 0x52, 0x3b, 0xd6, 0xb3, 0x29, 0xe3, 0x2f, 0x84,		//80
            0x53, 0xd1, 0x00, 0xed, 0x20, 0xfc, 0xb1, 0x5b, 0x6a, 0xcb, 0xbe, 0x39, 0x4a, 0x4c, 0x58, 0xcf,		//96
            0xd0, 0xef, 0xaa, 0xfb, 0x43, 0x4d, 0x33, 0x85, 0x45, 0xf9, 0x02, 0x7f, 0x50, 0x3c, 0x9f, 0xa8,		//112
            0x51, 0xa3, 0x40, 0x8f, 0x92, 0x9d, 0x38, 0xf5, 0xbc, 0xb6, 0xda, 0x21, 0x10, 0xff, 0xf3, 0xd2,		//128
            0xcd, 0x0c, 0x13, 0xec, 0x5f, 0x97, 0x44, 0x17, 0xc4, 0xa7, 0x7e, 0x3d, 0x64, 0x5d, 0x19, 0x73,		//144
            0x60, 0x81, 0x4f, 0xdc, 0x22, 0x2a, 0x90, 0x88, 0x46, 0xee, 0xb8, 0x14, 0xde, 0x5e, 0x0b, 0xdb,		//160
            0xe0, 0x32, 0x3a, 0x0a, 0x49, 0x06, 0x24, 0x5c, 0xc2, 0xd3, 0xac, 0x62, 0x91, 0x95, 0xe4, 0x79,		//176
            0xe7, 0xc8, 0x37, 0x6d, 0x8d, 0xd5, 0x4e, 0xa9, 0x6c, 0x56, 0xf4, 0xea, 0x65, 0x7a, 0xae, 0x08,		//192
            0xba, 0x78, 0x25, 0x2e, 0x1c, 0xa6, 0xb4, 0xc6, 0xe8, 0xdd, 0x74, 0x1f, 0x4b, 0xbd, 0x8b, 0x8a,		//208
            0x70, 0x3e, 0xb5, 0x66, 0x48, 0x03, 0xf6, 0x0e, 0x61, 0x35, 0x57, 0xb9, 0x86, 0xc1, 0x1d, 0x9e,		//224
            0xe1, 0xf8, 0x98, 0x11, 0x69, 0xd9, 0x8e, 0x94, 0x9b, 0x1e, 0x87, 0xe9, 0xce, 0x55, 0x28, 0xdf,		//240
            0x8c, 0xa1, 0x89, 0x0d, 0xbf, 0xe6, 0x42, 0x68, 0x41, 0x99, 0x2d, 0x0f, 0xb0, 0x54, 0xbb, 0x16}  ;	//256

    /**
     * UI 초기화
     */
    private ImageView GumImage;
    private TextView txtSuNum;
    private TextView txtStatus;
    private ImageView WFImage;
    private Button btnClose;
    private ProgressBar pgbar;
    private int pgbarStatus = 0;
    private boolean pgbarYN = false;


    private Button btn_play;

    Intent intent = new Intent();

    public static String PLAYER_SU_NUM = "SuNum";

    public static String WIFI_ERROR_CODE = "ERROR";

    //region 수번변경
    private byte[] OMR_SU_INFO = new byte[130];
    private byte[] TX_OMR_SU_INFO = new byte[140];
    private static final int PLAYER_SUINFO_WRITE = 111;
    private static final int OMR_SUINFO_WRITE = 212;
    private static final int OMR_BUSY_CHECK = 214;
    private byte[] Tbuf_plywrt;
    private byte[] Tbuf_suiwrt;
    private boolean bChangeSuNo;
    private String sSuNo;
    byte[] Version1 = "WICAP".getBytes();
    byte[] Version2 = "FWICA".getBytes();
    byte[] Version3 = "v1.10".getBytes();
    byte[] Version4 = "Fv1.1".getBytes();
    byte[] thisVersion= new byte[5];
    //endregion
    private volatile Network currentNetwork;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.dialog_efos_wifi);

        /**
         * 액티비티 종료하기 전 아래의 구문 추가해야함.
         *  socket_close();
         if(bThreadYN == true) EFOSWIFIStop();
         */
        /**
         * 와이 파이 관련 변수
         */

        Tbuf_devchk = getString(R.string.packet_devchk).getBytes();
        Tbuf_error = getString(R.string.packet_WIFIERROR).getBytes();
        Tbuf_suireq  = getString(R.string.packet_suireq).getBytes();
        Tbuf_suired = getString(R.string.packet_suired).getBytes();
        Tbuf_imgreq = getString(R.string.packet_imgreq).getBytes();
        Tbuf_imgrcv = getString(R.string.packet_imgrcv).getBytes();
        Tbuf_busyck = getString(R.string.packet_busychk).getBytes();
        Rbuf_imgstop = getString(R.string.packet_imgstop).getBytes();
        Rbuf_success = getString(R.string.packet_success).getBytes();
        Rbuf_busy = getString(R.string.packet_busy).getBytes();
        Rbuf_plyomr = getString(R.string.packet_plyomr).getBytes();
        Rbuf_encrpt = getString(R.string.packet_encrypt).getBytes();
        Tbuf_baudex = getString(R.string.packet_baudx).getBytes();
        Tbuf_wclose = getString(R.string.packet_wclose).getBytes();
        Rbuf_normal = "NORMAL".getBytes();  //구형통신
        Tbuf_plywrt = getString(R.string.packet_plywrt).getBytes(); //수번변경
        Tbuf_suiwrt = getString(R.string.packet_SUIWRT).getBytes(); //수번변경

        WIFISSID = getString(R.string.WIFISSID);
        WIFIPASS = getString(R.string.WIFIPASS);

        pgbar = (ProgressBar)findViewById(R.id.pgbar);
        GumImage = (ImageView)findViewById(R.id.GumImage);
        txtSuNum = (TextView)findViewById(R.id.txtSuNum);
        WFImage = (ImageView)findViewById(R.id.WFImage);
        txtStatus = (TextView)findViewById(R.id.txtStatus);
        btnClose = (Button)findViewById(R.id.btnClose);
        btnClose.setOnClickListener(this);
        btn_play = (Button)findViewById(R.id.btn_play);
        btn_play.setOnClickListener(this);


        pgbar.setProgress(0);


        txtSuNum.setText("");
        btn_play.setVisibility(View.INVISIBLE);

        setResult(Activity.RESULT_CANCELED);
        /**
         * 와이파이 연결 시도
         */

        mWifiManager = (WifiManager) getSystemService(Context.WIFI_SERVICE);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        if (mEFosWIFI != null) {
            try { unregisterReceiver(mEFosWIFI); } catch (Exception ignored) {}
        }
        mEFosWIFI = new EFosWiFiService(this);
        mEFosWIFI.setOnChangeNetworkStatusListener(WiFiChangedListener);
        registerReceiver(mEFosWIFI, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));

        if (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_DISABLED) {
            mWifiManager.setWifiEnabled(true);
        }
        // ✅ 기존(Android 9 이하) 로직 유지
        wifiInfo = mWifiManager.getConnectionInfo();
        inSSID = wifiInfo.getSSID();
        if (!(inSSID.equals("\"".concat(WIFISSID).concat("\"")))) {
            WifiAutoConnect();
        }


     } else {
            // Android 10+: HanilReadActivity에서 이미 연결된 네트워크를 재사용
            // WifiAutoConnect()를 호출하지 않음 - 새로 requestNetwork()를 호출하면 WiFiActivity 종료 시 WiFi가 끊어짐
            currentNetwork = HanilReadActivity.currentNetwork;
            mConnectivityManager = HanilReadActivity.sharedConnectivityManager;

            if (currentNetwork != null) {
                Log.d("WiFiActivity", "✅ HanilReadActivity에서 기존 네트워크 재사용");
                WFImage.setImageDrawable(ContextCompat.getDrawable(WiFiActivity.this, R.drawable.wifion));
                EFOSWIFIStart();
                try_Connect();
            } else {
                Log.e("WiFiActivity", "❌ HanilReadActivity의 네트워크가 없음. 연결 재시도 필요.");
                setWIFIStatus("WiFi 연결이 필요합니다.");
                // 네트워크가 없으면 에러 처리
                intent.putExtra(WIFI_ERROR_CODE, WIFI_ERROR);
                setResult(Activity.RESULT_CANCELED, intent);
                finish();
                return;
            }
        }



        //region 수번변경
        bChangeSuNo = false;
        Intent i = getIntent();
        bChangeSuNo = i.getBooleanExtra("bChangeSuNo", false);
        if(bChangeSuNo)  sSuNo = i.getStringExtra("SuNo");
        //endregion
        setWIFIStatus("통신 대기중");
    }

    private boolean WIFI_DEV_CHECK()
    {
        boolean bVal = false;

        byte[] chkBuf = new byte[6];

        System.arraycopy(buf_rcv, 0, chkBuf, 0, 6);

        if(Arrays.equals(Rbuf_plyomr, chkBuf))
        {
            nAttachDevice = EFOSPLAYER;
            bVal = true;

        }
        else if(Arrays.equals(Rbuf_encrpt, chkBuf))
        {
            nAttachDevice = ENCRYPT_OMR;
            //     for(int i = 0; i < 8; i++) Encode_Key[i] = buf_rcv[i+7];

            for(int i = 0; i < 8; i++)
            {
                Encode_Key[i] =(short)((buf_rcv[i+6] & 0xFF)%255);
                //Encode_Key[i] = buf_rcv[i+6];
            }

            bVal = true;
        }
        //구형통신
        else if(Arrays.equals(Rbuf_normal,chkBuf))
        {
            nAttachDevice = NORMAL_OMR;
            bVal = true;
        }

        return bVal;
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
        // GumImage.setImageBitmap(null);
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

                    WiFi_Process =WIFI_DEV_CHECK+1;
                    break;
                //구형통신
                case OMR_SUINFO_REQUEST:
                    WiFi_Process = OMR_SUINFO_REQUEST;
                    break;
                case OMR_SUINFO_RECIEVE:
                    WiFi_Process = OMR_SUINFO_RECIEVE;
                    break;
                case OMR_SUINFO_RECIEVE+1:
                    WiFi_Process =OMR_SUINFO_RECIEVE + 1;
                    break;
                //region 수번변경
                case OMR_SUINFO_WRITE:
                    WiFi_Process = OMR_SUINFO_WRITE;
                    break;
                case OMR_BUSY_CHECK:
                    WiFi_Process = OMR_BUSY_CHECK;
                    //                 Log.d("TEST","Timer - OMR_BUSY_CHECK");
                    break;
                case OMR_BUSY_CHECK + 1:
                    WiFi_Process = OMR_BUSY_CHECK+1;
                    //                 Log.d("TEST","Timer - OMR_BUSY_CHECK+1");
                    break;
                //endregion
                case OMR_BAUD_CHANGE:
                    WiFi_Process = OMR_BAUD_CHANGE;
                    break;
                case OMR_BAUD_CHANGE + 1:
                    WiFi_Process = OMR_BAUD_CHANGE+1;
                    break;
                case OMR_IMAGE_DISPLAY:
                    WiFi_Process = OMR_IMAGE_DISPLAY;
                    break;
                case OMR_IMAGE_RECIEVE:
                    WiFi_Process = OMR_IMAGE_RECIEVE;
                    break;
                case OMR_IMAGE_REQUEST:
                    WiFi_Process = OMR_IMAGE_REQUEST;
                    break;
                //

                case PLAYER_SUINFO_RECIEVE:
                    WiFi_Process = PLAYER_SUINFO_RECIEVE;

                    break;

                case PLAYER_SUINFO_RECIEVE+1:
                    WiFi_Process = PLAYER_SUINFO_RECIEVE+1;

                    break;
                //region 수번변경
                case PLAYER_SUINFO_WRITE:
                    WiFi_Process = PLAYER_SUINFO_WRITE;
                    break;
                //endregion
                case PLAYER_BUSY_CHECK:
                    WiFi_Process = PLAYER_BUSY_CHECK;

                    break;

                case PLAYER_BUSY_CHECK+1:
                    WiFi_Process = PLAYER_BUSY_CHECK+1;

                    break;

                case PLAYER_IMAGE_REQUEST:
                    WiFi_Process = PLAYER_IMAGE_REQUEST;

                    break;

                case WIFI_ACTIVITY_CLOSE:

                    Log.i("WiFiActivity", "WIFI_ACTIVITY_CLOSE : 모달 종료 루틴 진입");

                    // 네트워크 종료는 백그라운드에서
                    new Thread (() -> {
                        try {
                            if(bThreadYN == true) EFOSWIFIStop();
                            socket_close();
                        } catch (Exception e) {
                            Log.e("WiFiActivity", "모달 종료 중 예외", e);
                        } finally {
                            // 메인 UI 스레드에서 Activity 종료
                            runOnUiThread(() -> {
                                intent.putExtra(PLAYER_SU_NUM, SuNum);
                                setResult(Activity.RESULT_OK, intent);
                                Log.i("WiFiActivity", "와이파이 Activity 종료 및 결과 전달 완료");

                                Handler handler = mTimer;
                                if (handler != null) handler.removeCallbacksAndMessages(null);
                                finish();
                            });
                        }
                    }).start();
                    break;

                case WIFI_ACTIVITY_ERROR:

                    stopProgressBarThread();
                    if(bThreadYN == true) EFOSWIFIStop();
                    socket_close();

                    if(Prev_WiFi_Process == WIFI_DEV_CHECK || Prev_WiFi_Process == WIFI_DEV_CHECK+1 )
                    {
                        intent.putExtra(WIFI_ERROR_CODE, WIFI_DEV_CHECK);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    else if(Prev_WiFi_Process == PLAYER_SUINFO_RECIEVE+1 || Prev_WiFi_Process ==PLAYER_SUINFO_RECIEVE || Prev_WiFi_Process==PLAYER_SUINFO_REQUEST)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, PLAYER_SUINFO_REQUEST);
                        setResult(Activity.RESULT_CANCELED, intent);

                    }
                    else if(Prev_WiFi_Process == PLAYER_IMAGE_REQUEST || Prev_WiFi_Process== PLAYER_IMAGE_RECIEVE || Prev_WiFi_Process==PLAYER_IMAGE_DISPLAY)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, PLAYER_IMAGE_REQUEST);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    else if(Prev_WiFi_Process == OMR_SUINFO_RECIEVE || Prev_WiFi_Process == OMR_SUINFO_REQUEST || Prev_WiFi_Process == OMR_SUINFO_RECIEVE+1)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, OMR_SUINFO_REQUEST);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    //구형통신
                    else if(Prev_WiFi_Process == OMR_BAUD_CHANGE || Prev_WiFi_Process == OMR_BAUD_CHANGE+ 1 || Prev_WiFi_Process == OMR_IMAGE_RECIEVE || Prev_WiFi_Process == OMR_IMAGE_REQUEST )
                    {
                        intent.putExtra(WIFI_ERROR_CODE, OMR_IMAGE_REQUEST);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    else if(Prev_WiFi_Process == USER_CANCEL)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, USER_CANCEL);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    //region 수번변경
                    else if(Prev_WiFi_Process == OMR_SUINFO_WRITE || Prev_WiFi_Process == OMR_BUSY_CHECK || Prev_WiFi_Process == OMR_BUSY_CHECK+1)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, OMR_SUINFO_WRITE);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    else if(Prev_WiFi_Process == PLAYER_SUINFO_WRITE || Prev_WiFi_Process == PLAYER_BUSY_CHECK || Prev_WiFi_Process == PLAYER_BUSY_CHECK+1)
                    {
                        intent.putExtra(WIFI_ERROR_CODE, PLAYER_SUINFO_WRITE);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }
                    //endregion
                    else
                    {
                        intent.putExtra(WIFI_ERROR_CODE, WIFI_ERROR);
                        setResult(Activity.RESULT_CANCELED, intent);
                    }

                    finish();
                    break;
            }
        }
    };

    /**
     * 프로그래스 바  변경_20170427
     */
    private volatile Thread theProgressBarThread;
    public int CurrentPosition = 0;

    public synchronized void startProgressBarThread(){
        if(theProgressBarThread == null){
            theProgressBarThread = new Thread(null, backgroundThread, "startProgressBarThread");
            CurrentPosition = 0;
            theProgressBarThread.start();
        }
    }
    public synchronized void stopProgressBarThread(){
        if(theProgressBarThread != null){
            Thread tmpThread = theProgressBarThread;
            theProgressBarThread = null;
            tmpThread.interrupt();
        }
    }

    private Runnable backgroundThread = new Runnable() {
        @Override
        public void run() {
            if(Thread.currentThread() == theProgressBarThread){
                CurrentPosition = 0;
                final int total = 100;
                while(CurrentPosition < total){
                    try{
                        progressBarHandle.sendMessage(progressBarHandle.obtainMessage());
                        Thread.sleep(30);
                    }
                    catch(final InterruptedException e)
                    {
                        return;
                    }catch (final Exception e)
                    {
                        return;
                    }
                }
            }
        }
        Handler progressBarHandle = new Handler(){
            @Override
            public void handleMessage(Message msg){
                CurrentPosition++;

                pgbar.setProgress(CurrentPosition);

                if(CurrentPosition == 100){ CurrentPosition = 0;
                    //stopProgressBarThread();
                }
            }

        };
    };


    private boolean bConnected = true;
    private int WiFi_Process = WIFI_DEV_CHECK;


    private void socket_open()
    {
        try {
            serverAddr = InetAddress.getByName(ipaddr);

            socket_close();

            // ✅ 권장: 명시 바인딩(기존 PORT 고정 유지)
            socket = new DatagramSocket(null);
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(PORT));

            // ✅ 핵심: OS가 잡아준 Wi-Fi(Network)로 소켓을 묶기
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && currentNetwork != null) {
                currentNetwork.bindSocket(socket);
            }

            bConnected = true;
            _mutex.lock();
            Wifi_Main = WIFI_DEVICE_CHECK_PROCESS;
            WiFi_Process = WIFI_DEV_CHECK;
            thread_step = 2;
            _mutex.unlock();

        } catch (IOException e) {
            e.printStackTrace();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void socket_close() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                Log.d("WiFiActivity", "🧹 DatagramSocket 정상 close()");
            }
            socket = null;
            bConnected = false;

            try { Thread.sleep(400); } catch (InterruptedException ignored) {}

        } catch (Exception e) {
            Log.e("WiFiActivity", "⚠️ socket_close() 중 오류", e);
        }
    }

    private void socket_process()
    {
        if ((socket != null)&&bConnected)//(socket.isConnected()))
        {
            switch(Wifi_Main)
            {
                case WIFI_DEVICE_CHECK_PROCESS: DEVICE_CHECK_PROCESS(); break;
                case WIFI_PLAYER_PROCESS: PLAYER_PROCESS(); break;
                case WIFI_OMR_PROCESS: OMR_PROCESS(); break;    //구형통신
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

                    intent.putExtra(WIFI_ERROR_CODE, WIFI_ERROR);
                    setResult(Activity.RESULT_CANCELED, intent);

                    finish();
                    break;

                case EFosWiFiService.NTW_DISCONNECTING:
                    break;

                case EFosWiFiService.NTW_SUSPENDED:
                    break;

                case EFosWiFiService.NTW_UNKNOWN:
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
    private void WifiAutoConnect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            // (1) 기존 콜백 정리
            if (mConnectivityManager == null) {
                mConnectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            }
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
                    Log.d("WiFiActivity", "✅ onAvailable 호출됨");
                    currentNetwork = network; // ✅ (3) 소켓 바인딩에 사용

                    runOnUiThread(() -> {
                        WFImage.setImageDrawable(ContextCompat.getDrawable(WiFiActivity.this, R.drawable.wifion));
                        EFOSWIFIStart();
                        try_Connect();
                    });
                }

                @Override
                public void onUnavailable() {
                    Log.e("WiFiActivity", "❌ onUnavailable: request failed");
                    runOnUiThread(() -> {
                        WFImage.setImageDrawable(ContextCompat.getDrawable(WiFiActivity.this, R.drawable.wifioff));
                        setWIFIStatus("와이파이 연결 실패");
                        // 필요하면 finish(); 처리
                    });
                }

                @Override
                public void onLost(Network network) {
                    Log.w("WiFiActivity", "❌ onLost: disconnected");

                    runOnUiThread(() -> {
                        WFImage.setImageDrawable(ContextCompat.getDrawable(WiFiActivity.this, R.drawable.wifioff));
                        if (bThreadYN) EFOSWIFIStop();
                        socket_close();

                        // ✅ 프로세스 바인딩을 쓴 경우에만 해제(아래 4) 참고)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && mConnectivityManager != null) {
                            try { mConnectivityManager.bindProcessToNetwork(null); } catch (Exception ignored) {}
                        }

                        if (mNetworkCallback != null && mConnectivityManager != null) {
                            try { mConnectivityManager.unregisterNetworkCallback(mNetworkCallback); } catch (Exception ignored) {}
                            mNetworkCallback = null;
                        }
                        currentNetwork = null;

                        finish();
                    });
                }
            };

            // ✅ 연결 "요청"은 requestNetwork가 정석
            mConnectivityManager.requestNetwork(request, mNetworkCallback, 15_000);
            Log.d("WiFiActivity", "📡 requestNetwork 호출 완료");

            return;
        } else {

            WifiConfiguration wfc = new WifiConfiguration();
            wfc.SSID = "\"".concat(WIFISSID).concat("\"");
            wfc.status = WifiConfiguration.Status.DISABLED;
            wfc.priority = 40;
            wfc.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
            wfc.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
            wfc.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            wfc.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
            wfc.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
            wfc.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            wfc.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            wfc.preSharedKey = "\"".concat(WIFIPASS).concat("\"");

            mWifiManager.disconnect();

            int networkId = mWifiManager.addNetwork(wfc);

            if (networkId != -1) {
                mWifiManager.enableNetwork(networkId, true);
                mWifiManager.reconnect();
            }
        }
    }

    //구형통신
    private void _SetProgress(final int prog)
    {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {
                pgbar.setProgress(prog);
            }
        });
    }

    private void OMRSuInfoProcess()
    {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {

                String OMR_INFO = "";
                String rcvSuInfo = null;
                String rcvSuInfo2 = null;
                //region 수번변경
                byte[] OMR_TEMP = new byte[130];

                for(int i = 0 ; i < 4; i++) {
                    OMR_SU_INFO[i] = (byte)(buf_rcv[i] &0xff);
                    OMR_TEMP[i] = (byte)(buf_rcv[i] &0xff);
                }
                //endregion

                if(nAttachDevice == ENCRYPT_OMR) {
                    for (int i = 4; i < 130; i++) {
                        //region 수번변경
                        OMR_TEMP[i] = (byte) (((buf_rcv[i] & 0xff) ^ S_Box1[Encode_Key[(i-4) % 8]]) & 0x7f);
                        OMR_SU_INFO[i] = (byte) (((buf_rcv[i] & 0xff) ^ S_Box1[Encode_Key[(i-4) % 8]]));
                        //endregion
                        buf_rcv[i] = (byte) (((buf_rcv[i] & 0xff) ^ S_Box1[Encode_Key[(i-4) % 8]]) & 0x7f ) ;
                    }
                }
                else
                {
                    for (int i = 4; i < 130; i++) {
                        //region 수번변경
                        OMR_TEMP[i] = (byte)((buf_rcv[i] & 0xff)  & 0x7f) ;
                        OMR_SU_INFO[i] = (byte)((buf_rcv[i] & 0xff)) ;
                        //endregion
                        buf_rcv[i] = (byte)((buf_rcv[i] & 0xff)  & 0x7f) ;
                    }
                }

                OMR_INFO = new String(buf_rcv, 0, 130);


                rcvSuInfo = OMR_INFO.substring(0,4);

                if(rcvSuInfo.compareTo("Read") == 0)
                {

                    /**
                     * 검침기 2010버전중 수용가 정보가 130바이트가 아닌 128바이트가 저정되어 있는
                     * 경우가 발생하여 수용가 정보 자리수에 따른 구문추가
                     */

                    if(OMR_INFO.length() == 128)
                    {
                        rcvSuInfo = OMR_INFO.substring(126,128);
                        rcvSuInfo2 = OMR_INFO.substring(125,127);
                    }
                    else
                    {
                        rcvSuInfo = OMR_INFO.substring(127,129);
                        rcvSuInfo2 = OMR_INFO.substring(126,128);
                    }

                    if(rcvSuInfo.compareTo("OK") == 0 || rcvSuInfo2.compareTo("OK") == 0)
                    {
                        sVersion = OMR_INFO.substring(8,10);

                        String baudVersion = "BAUDEX" + sVersion;

                        Tbuf_baudex = baudVersion.getBytes();

                        int ii;
                        rcvSuInfo = OMR_INFO.substring(16,46);

                        ii = rcvSuInfo.indexOf("#");

                        if(ii == -1) SuNum = rcvSuInfo.substring(0,30);
                        else SuNum = rcvSuInfo.substring(0,ii);

                        //////검침기 수번이 16자리 또는 19자리인경우 (3,2)+(6,11)해서 비교
                        String strNum = SuNum;
                        if(strNum.length() == 16 || strNum.length()==19) SuNum = strNum.substring(3,5)+strNum.substring(6,17);

                        txtSuNum.setText(SuNum);
                    }
                }
            }
        });
    }

    private  void PlayerSuInfoProcess()
    {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {
                /**
                 * byte배열을 string으로 변환할경우, 수용가 번호가 자릿수가 빠져버려서 bytes 배열에서 먼저 버전체크하여
                 * 해독후 String 변환
                 */
                byte[] Version1 = "WICAP".getBytes();
                byte[] Version2 = "FWICA".getBytes();

                byte[] Version3 = "v1.10".getBytes();
                byte[] Version4 = "Fv1.1".getBytes();

                byte[] thisVersion= new byte[5];

                boolean isChange = false;
                int count = 0 ;

                String PLAYER_INFO = "";
                for(int i=0; i < 64; i++)
                {
                    PLAYER_SU_INFO[i] =(byte)(buf_rcv[i] & 0xff);
                }

                System.arraycopy(PLAYER_SU_INFO,57,thisVersion,0, 5);

                if(Arrays.equals(thisVersion,Version1) || Arrays.equals(thisVersion,Version2))
                {
                    ;;
                }
                else if(Arrays.equals(thisVersion,Version3) || Arrays.equals(thisVersion,Version4))
                {
                    int i = 0, j =0;
                    for( i = 12; i< 43; i++)
                    {
                        if((PLAYER_SU_INFO[i] & 0xff) == 35) break;
                    }

                    for(j = 12 ; j < i; j++)
                    {
                        if(!((PLAYER_SU_INFO[j] >= (byte)48 && PLAYER_SU_INFO[j] <= (byte)90) || PLAYER_SU_INFO[j] == (byte)45))
                        {
                            count++;
                        }
                    }

                    if(count > 2)
                    {
                        for(j = 12; j < i; j++)
                        {
                            PLAYER_SU_INFO[j] = (byte)((PLAYER_SU_INFO[j] & 0xff) ^ EFOS_Box[j-12]);
                        }
                    }
                }

                PLAYER_INFO = new String(PLAYER_SU_INFO);

                String str;
                sVersion = PLAYER_INFO.substring(0,12);
                str = PLAYER_INFO.substring(12, 43);

                int ii = str.indexOf("#");

                if(ii == -1) SuNum = str.substring(0,30);
                else SuNum = str.substring(0,ii);

                swVersion = PLAYER_INFO.substring(58,63);

                //if(SuNum.length() == 15) SuNum = SuNum +"101";

                //////검침기 수번이 16자리 또는 19자리인경우 (3,2)+(6,11)해서 비교
                String strNum = SuNum;
                if(strNum.length() == 16 || strNum.length()==19) SuNum = strNum.substring(3,5)+strNum.substring(6,17);

                txtSuNum.setText(SuNum);
            }
        });
    }


    private  void SuInfoProcess()
    {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {
                /**
                 * byte배열을 string으로 변환할경우, 수용가 번호가 자릿수가 빠져버려서 bytes 배열에서 먼저 버전체크하여
                 * 해독후 String 변환
                 */
                byte[] Version1 = "WICAP".getBytes();
                byte[] Version2 = "FWICA".getBytes();

                byte[] Version3 = "v1.10".getBytes();
                byte[] Version4 = "Fv1.1".getBytes();

                byte[] thisVersion= new byte[5];

                String PLAYER_INFO = "";
                for(int i=0; i < 64; i++)
                {
                    PLAYER_SU_INFO[i] =(byte)(buf_rcv[i] & 0xff);
                }

                System.arraycopy(PLAYER_SU_INFO,57,thisVersion,0, 5);

                if(Arrays.equals(thisVersion,Version1) || Arrays.equals(thisVersion,Version2))
                {
                    ;;
                }
                else if(Arrays.equals(thisVersion,Version3) || Arrays.equals(thisVersion,Version4))
                {
                    int i = 0;
                    for( i = 12; i< 43; i++)
                    {
                        if((PLAYER_SU_INFO[i] & 0xff) == 35) break;
                    }

                    for(int j = 12; j < i; j++)
                    {
                        PLAYER_SU_INFO[j] = (byte)((PLAYER_SU_INFO[j] & 0xff) ^ EFOS_Box[j-12]);
                    }
                }

                PLAYER_INFO = new String(PLAYER_SU_INFO);

                String str;
                sVersion = PLAYER_INFO.substring(0,12);
                str = PLAYER_INFO.substring(12, 43);

                int ii = str.indexOf("#");

                if(ii == -1) SuNum = str.substring(0,30);
                else SuNum = str.substring(0,ii);

                swVersion = PLAYER_INFO.substring(58,63);

                //if(SuNum.length() == 15) SuNum = SuNum +"101";

                //////검침기 수번이 16자리 또는 19자리인경우 (3,2)+(6,11)해서 비교
                String strNum = SuNum;
                if(strNum.length() == 16 || strNum.length()==19) SuNum = strNum.substring(3,5)+strNum.substring(6,17);

                txtSuNum.setText(SuNum);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        try {
            if(bThreadYN) EFOSWIFIStop();
            socket_close();

            // 이미 등록된 리시버만 해제
            try {
                unregisterReceiver(mEFosWIFI);
                Log.d("WiFiActivity", "onDestroy - Receiver 해제");
            } catch (IllegalArgumentException e) {
                Log.w("WiFiActivity", "Receiver 이미 해제됨");
            }

            // 네트워크 콜백 해제
            if(mEFosWIFI != null) {
                mEFosWIFI.setOnChangeNetworkStatusListener(null);
                mEFosWIFI = null;
            }
        } catch (Exception e) {
            Log.e("WiFiActivity", "⚠️ onDestroy 중 예외 발생", e);
        }
    }



    @Override
    public void onBackPressed()
    {
//
//        super.onBackPressed();
    }



    private void DEVICE_CHECK_PROCESS() {
        try {
            switch (WiFi_Process)
            {
                case WIFI_DEV_CHECK: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_devchk, Tbuf_devchk.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    Prev_WiFi_Process = WIFI_DEV_CHECK;
                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(WIFI_DEV_CHECK + 1, 100);
                }
                break;

                case WIFI_DEV_CHECK + 1: {
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);

                    try {
                        socket.setSoTimeout(100);
                        socket.receive(recv_packet);
                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());
                        _mutex.lock();

                        rcv_cnt += recv_packet.getLength();

                        if (rcv_cnt > 0) {
                            if (WIFI_DEV_CHECK()) {
                                setWIFIStatus("수용가정보 수신중입니다.");
                                switch (nAttachDevice) {
                                    case EFOSPLAYER:
                                        Wifi_Main = WIFI_PLAYER_PROCESS;
                                        Prev_WiFi_Process = WIFI_DEV_CHECK +1;
                                        WiFi_Process = PLAYER_SUINFO_REQUEST;

                                        runOnUiThread(new Runnable()
                                        {
                                            @Override
                                            public void run() {

                                                btn_play.setVisibility(View.VISIBLE);
                                            }
                                        });
                                        socket.setSoTimeout(0);
                                        break;

                                    case ENCRYPT_OMR :
                                        Wifi_Main = WIFI_OMR_PROCESS;
                                        Prev_WiFi_Process = WIFI_DEV_CHECK +1;
                                        WiFi_Process = OMR_SUINFO_REQUEST;
                                        socket.setSoTimeout(0);

                                        break;

                                    case NORMAL_OMR:
                                        Wifi_Main = WIFI_OMR_PROCESS;
                                        Prev_WiFi_Process = WIFI_DEV_CHECK +1;
                                        WiFi_Process = OMR_SUINFO_REQUEST;
                                        socket.setSoTimeout(0);

                                        break;
                                }
                            }
                        }

                        _mutex.unlock();
                    } catch (IOException e) {

                        WiFi_Process = WIFI_DELAY;
                        mTimer.sendEmptyMessageDelayed(WIFI_DEV_CHECK, 100);
                    }
                }
                break;

                case WIFI_ACTIVITY_CLOSE: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    WiFi_Process = WIFI_DELAY;

                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_CLOSE, 0);
                }
                break;

                case WIFI_ACTIVITY_ERROR: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
                }
                break;

                case USER_CANCEL: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    Prev_WiFi_Process = USER_CANCEL;
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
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
    private void OMR_PROCESS()
    {
        try
        {
            switch(WiFi_Process)
            {
                case OMR_SUINFO_REQUEST: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_suireq, Tbuf_suireq.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();

                    Prev_WiFi_Process = OMR_SUINFO_REQUEST;
                    WiFi_Process = WIFI_DELAY;
                    pgbarYN = true;
                    mTimer.sendEmptyMessageDelayed(OMR_SUINFO_RECIEVE,500);
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR,3000);
                    _mutex.unlock();

                }

                break;

                case OMR_SUINFO_RECIEVE: {

                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_suired, Tbuf_suired.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();
                    Prev_WiFi_Process = OMR_SUINFO_RECIEVE;
                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(OMR_SUINFO_RECIEVE + 1, 100);
                    startProgressBarThread();

                    _mutex.unlock();

                }

                break;

                case OMR_SUINFO_RECIEVE+1: {

                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);

                    try
                    {
                        socket.setSoTimeout(100);
                        socket.receive(recv_packet);
                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());
                        _mutex.lock();
                        rcv_cnt += recv_packet.getLength();
                        Prev_WiFi_Process = OMR_SUINFO_RECIEVE + 1;

                        if (rcv_cnt >= 129) {

                            _SetProgress(100);
                            socket.setSoTimeout(0);
                            mTimer.removeMessages(WIFI_ACTIVITY_ERROR);
                            stopProgressBarThread();
                            OMRSuInfoProcess();

                            //region 수번변경
                            if(bChangeSuNo == true)
                            {
                                bChangeSuNo = false;
                                Prev_WiFi_Process = OMR_SUINFO_RECIEVE + 1;
                                WiFi_Process = WIFI_DELAY;
                                mTimer.sendEmptyMessageDelayed(OMR_SUINFO_WRITE, 100);

                            }
                            else {

                                Prev_WiFi_Process = OMR_SUINFO_RECIEVE + 1;
                                WiFi_Process = WIFI_DELAY;
                                mTimer.sendEmptyMessageDelayed(OMR_BAUD_CHANGE, 100);
                            }
                            //endregion

                            rcv_cnt = 0;
                            ImageCount = 0;
                        }

                        _mutex.unlock();
                    }
                    catch (SocketTimeoutException e) {

                        //WiFi_Process = WIFI_DELAY;
                    }

                }
                break;

                case OMR_BAUD_CHANGE: {

                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_baudex, Tbuf_baudex.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();
                    setWIFIStatus("검침 영상 수신중입니다.");
                    startProgressBarThread();
                    Prev_WiFi_Process = OMR_BAUD_CHANGE;
                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(OMR_BAUD_CHANGE+1,100);
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR,9000);

                    _mutex.unlock();


                }
                break;

                case  OMR_BAUD_CHANGE+ 1: {
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);

                    try {
                        socket.setSoTimeout(1000);
                        socket.receive(recv_packet);

                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());
                        _mutex.lock();

                        rcv_cnt += recv_packet.getLength();
                        Prev_WiFi_Process = OMR_BAUD_CHANGE + 1;

                        if (rcv_cnt >= 15) {
                            byte[] buf_last = new byte[14];

                            System.arraycopy(buf_rcv, rcv_cnt - 15, buf_last, 0, 14);
                            if (Arrays.equals(Rbuf_imgstop, buf_last)) {
                                WiFi_Process = WIFI_DELAY;
                                Prev_WiFi_Process = OMR_BAUD_CHANGE + 1;
                                socket.setSoTimeout(0);
                                mTimer.sendEmptyMessageDelayed(OMR_IMAGE_REQUEST, 100);
                                rcv_cnt = 0;
                                ImageCount = 0;
                            }
                        }
                        _mutex.unlock();
                    } catch (SocketTimeoutException e) {

                    }
                }

                break;
                case OMR_IMAGE_REQUEST:
                {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_imgreq, Tbuf_imgreq.length, serverAddr, PORT);
                    socket.send(send_pkt);


                    _mutex.lock();

                    Prev_WiFi_Process = OMR_IMAGE_REQUEST;
                    WiFi_Process = OMR_IMAGE_RECIEVE;

                    //  mTimer.sendEmptyMessageDelayed(OMR_IMAGE_RECIEVE,100);
                    _mutex.unlock();
                }
                break;

                case  OMR_IMAGE_RECIEVE: {
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);

                    socket.receive(recv_packet);

                    System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());

                    _mutex.lock();
                    rcv_cnt += recv_packet.getLength();
                    Prev_WiFi_Process = OMR_IMAGE_RECIEVE;


                    if (rcv_cnt >= 15) {
                        byte[] buf_last = new byte[14];
                        System.arraycopy(buf_rcv, rcv_cnt - 15, buf_last, 0, 14);
                        if(Arrays.equals(Rbuf_imgstop, buf_last)){
                            stopProgressBarThread();
                            _SetProgress(100);
                            mTimer.removeMessages(WIFI_ACTIVITY_ERROR);
                            WiFi_Process = OMR_IMAGE_DISPLAY;

                        }
                    }
                    _mutex.unlock();

                }
                break;
                case OMR_IMAGE_DISPLAY:
                {
                 /*   runOnUiThread(new Runnable()
                    {

                        @Override
                        public void run()
                        {*/

                            try {
                                int result = 0;

                                result |= (buf_rcv[3] & (int)0xFF)<<24;
                                result |= (buf_rcv[2] & (int)0xFF)<<16;
                                result |= (buf_rcv[1] & (int)0xFF)<<8;
                                result |= (buf_rcv[0] & (int)0xFF);

                                _mutex.lock();
                                bDrawErr = true;

                                if((rcv_cnt == 47) && (result == 32))
                                {
                                    bDrawErr = false;
                                    bPassDraw = true;
                                }
                                _mutex.unlock();

                                if(rcv_cnt > 1024)
                                {
                                    //byte[] buf_yuv = Arrays.copyOfRange(buf_rcv, 4, result * 4 + 4);
                                    //final Bitmap image = yuv2jpg(buf_yuv);

                                    byte[] buf_yuv = Arrays.copyOfRange(buf_rcv, 4, result * 4 + 8);
                                    final Bitmap image ;

                                    if(sVersion.compareTo("V6") == 0)image = V6PostProc(buf_yuv);
                                    else if(sVersion.compareTo("V5") == 0) image = V5PostProc(buf_yuv);
                                    else if(sVersion.compareTo("SF") == 0) image = SFPostProc(buf_yuv);
                                    else if(sVersion.compareTo("SC") == 0) image = SCPostProc(buf_yuv);
                                    else image = null;

                                    if(image != null)
                                    {
                                        GumImage.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                GumImage.setImageBitmap(image);

                                                OutputStream out = null;
                                                try {
                                                    out = new FileOutputStream(Config.getPicturePath() + "/" + SuNum + ".jpg" );
                                                    image.compress(Bitmap.CompressFormat.JPEG,100,out);

                                                    DbSuinfo.getInstance(getApplicationContext()).updateImage(SuNum,"Y");

                                                }
                                                catch (Exception e)
                                                {
                                                    e.printStackTrace();
                                                }
                                            }
                                        });
                                        _mutex.lock();
                                        bDrawErr = false;
                                        WiFi_Process = WIFI_DELAY;
                                        _mutex.unlock();
                                    }
                                    else
                                    {

                                    }


                                }
                                _mutex.lock();
                                bPassDraw = true;
                                _mutex.unlock();

                            } catch (Exception e) {
                                // TODO Auto-generated catch block
                                e.printStackTrace();

                                _mutex.lock();

                                WiFi_Process = WIFI_ACTIVITY_ERROR;
                                _mutex.unlock();
                            }
                        }

/*
                    });*/

                    timer_draw_timeout = 10;
                    while(bPassDraw == false) {
                        if(timer_draw_timeout == 0) {
                            break;
                        }
                    }
                    _mutex.lock();
                    {
                        WiFi_Process = WIFI_ACTIVITY_CLOSE;
                    }
                    _mutex.unlock();
                //}
                break;
//region 수번변경
                case OMR_SUINFO_WRITE: {

                    SuInfoReWrite();

                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_suiwrt, Tbuf_suiwrt.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    DatagramPacket send_pkt2 = new DatagramPacket(TX_OMR_SU_INFO, 126, serverAddr, PORT);
                    socket.send(send_pkt2);

                    setWIFIStatus("수용가 정보 저장중입니다.");
                    _mutex.lock();

                    WiFi_Process = WIFI_DELAY;
                    Prev_WiFi_Process = OMR_SUINFO_WRITE;

                    mTimer.sendEmptyMessageDelayed(OMR_BUSY_CHECK, 3000);
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR,6000);

                    startProgressBarThread();

                    _mutex.unlock();
                }
                break;

                case OMR_BUSY_CHECK:
                {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_busyck, Tbuf_busyck.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();

                    WiFi_Process = WIFI_DELAY;

                    Prev_WiFi_Process = OMR_SUINFO_WRITE;
                    mTimer.sendEmptyMessageDelayed(OMR_BUSY_CHECK+1, 100);

                    _mutex.unlock();

                }

                break;

                case OMR_BUSY_CHECK+1:

                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);
                    try {
                        socket.setSoTimeout(1000);
                        socket.receive(recv_packet);

                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());

                        _mutex.lock();
                        rcv_cnt += recv_packet.getLength();
//                        System.out.println("rcv_cnt  : " + rcv_cnt);
                        String byteToString = new String(buf_rcv, 0, buf_rcv.length);
                        System.out.println(byteToString);

                        Prev_WiFi_Process = OMR_SUINFO_WRITE;

                        if (rcv_cnt == 8) {
                            byte[] buf_det_err = new byte[7];
                            System.arraycopy(buf_rcv, rcv_cnt - 8, buf_det_err, 0, 7);

                            if (Arrays.equals(Rbuf_success, buf_det_err)) {
                                socket.setSoTimeout(0);
                                rcv_cnt = 0;
                                WiFi_Process = OMR_BUSY_CHECK+1;
                            }
                        }
                        else if (rcv_cnt >= 15)
                        {
                            byte[] buf_last = new byte[14];

                            System.arraycopy(buf_rcv, rcv_cnt - 15, buf_last, 0, 14);
                            if (Arrays.equals(Rbuf_imgstop, buf_last)) {
                                mTimer.removeMessages(WIFI_ACTIVITY_ERROR);
                                setWIFIStatus("수용가 정보 재수신중입니다.");
                                stopProgressBarThread();
                                WiFi_Process = OMR_SUINFO_REQUEST;
                            }
                        }
                        else
                        {
                            rcv_cnt =0;
                        }
                        _mutex.unlock();
                    }
                    catch(SocketTimeoutException e)
                    {

                    }
                    break;
                //endregion
                case WIFI_ACTIVITY_CLOSE: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    WiFi_Process = WIFI_DELAY;

                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_CLOSE, 0);
                }
                break;

                case WIFI_ACTIVITY_ERROR: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
                }
                break;

                case USER_CANCEL: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    Prev_WiFi_Process = USER_CANCEL;
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
                }
                break;

                case WIFI_DELAY:

                    break;
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    private void PLAYER_PROCESS()
    {
        try
        {
            switch(WiFi_Process)
            {
                case PLAYER_SUINFO_REQUEST: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_suireq, Tbuf_suireq.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();

                    Prev_WiFi_Process = PLAYER_SUINFO_REQUEST;
                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(PLAYER_SUINFO_RECIEVE,200);
                    _mutex.unlock();

                }

                break;

                case PLAYER_SUINFO_RECIEVE: {

                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_suired, Tbuf_suired.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();

                    Prev_WiFi_Process = PLAYER_SUINFO_RECIEVE;
                    WiFi_Process = WIFI_DELAY;
                    mTimer.sendEmptyMessageDelayed(PLAYER_SUINFO_RECIEVE + 1, 200);

                    _mutex.unlock();

                }

                break;

                case PLAYER_SUINFO_RECIEVE+1:{
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);
                    try {
                        socket.setSoTimeout(3000);
                        socket.receive(recv_packet);

                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());

                        _mutex.lock();
                        rcv_cnt += recv_packet.getLength();
                        Prev_WiFi_Process = PLAYER_SUINFO_RECIEVE+1;

//                        System.out.println("rcv_cnt  : " + rcv_cnt);
//                        String byteToString = new String(buf_rcv, 0, buf_rcv.length);
//                        System.out.println(byteToString);
                        if (rcv_cnt == 64 || rcv_cnt ==128) {

                            socket.setSoTimeout(0);
                            PlayerSuInfoProcess();
                            //SuInfoProcess();
                            //region 수번변경
                            if(bChangeSuNo == true)
                            {
                                bChangeSuNo = false;

                                Prev_WiFi_Process = PLAYER_SUINFO_RECIEVE +1;
                                WiFi_Process = WIFI_DELAY;
                                mTimer.sendEmptyMessageDelayed(PLAYER_SUINFO_WRITE, 100);

                            }
                            else
                            {
                                Prev_WiFi_Process = PLAYER_SUINFO_RECIEVE +1;
                                WiFi_Process = WIFI_DELAY;
                                mTimer.sendEmptyMessageDelayed(PLAYER_IMAGE_REQUEST, 100);
                            }
                            //endregion
                            rcv_cnt = 0;
                            ImageCount = 0;
                        }
                        _mutex.unlock();

                    }
                    catch(SocketTimeoutException e)
                    {
                        /**
                         * 에러처리구문추가해야함.
                         */

                        WiFi_Process = WIFI_ACTIVITY_ERROR;

                        System.out.println("Time Out");

                    }
                }
                break;

                case PLAYER_IMAGE_REQUEST: // IMGRCV
                {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_imgrcv, Tbuf_imgrcv.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    setWIFIStatus("검침영상 수신중입니다.");

                    _mutex.lock();

                    rcv_cnt = 0;

                    Prev_WiFi_Process = PLAYER_IMAGE_REQUEST;
                    WiFi_Process = PLAYER_IMAGE_RECIEVE;
                    _mutex.unlock();
                }
                break;

                case PLAYER_IMAGE_RECIEVE:
                {
                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, InetAddress.getByName(ipaddr), PORT);

                    socket.receive(recv_packet);

                    System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());

                    _mutex.lock();
                    Prev_WiFi_Process = PLAYER_IMAGE_RECIEVE;

                    rcv_cnt += recv_packet.getLength();
                    if (rcv_cnt == 8) {
                        byte[] buf_det_err = new byte[7];
                        System.arraycopy(buf_rcv, rcv_cnt-8 , buf_det_err, 0, 7);

                        if (Arrays.equals(Rbuf_busy, buf_det_err)) {
                            rcv_cnt = 0;
                            WiFi_Process = WIFI_ACTIVITY_ERROR;
                            runOnUiThread(new Runnable()
                            {
                                @Override
                                public void run(){
                                    try {
                                        //GumImage.setImageBitmap(Disconnect_image);
                                    } catch (Exception e) {
                                        // TODO Auto-generated catch block
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    }
                    else if (rcv_cnt >= 15)
                    {
                        byte[] buf_last = new byte[14];

                        System.arraycopy(buf_rcv, rcv_cnt - 15, buf_last, 0, 14);
                        if (Arrays.equals(Rbuf_imgstop, buf_last)) {
                            WiFi_Process = PLAYER_IMAGE_DISPLAY;
                        }
                    }
                    _mutex.unlock();
                }
                break;

                case PLAYER_IMAGE_DISPLAY:
                {
                 /*   runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {*/
                            try {
                                int result = 0;

                                result |= (buf_rcv[3] & (int)0xFF)<<24;
                                result |= (buf_rcv[2] & (int)0xFF)<<16;
                                result |= (buf_rcv[1] & (int)0xFF)<<8;
                                result |= (buf_rcv[0] & (int)0xFF);

                                //           System.out.println("rcv count : " + rcv_cnt + " result : " + (result * 4));

                                _mutex.lock();
                                bDrawErr = true;

                                if((rcv_cnt == 47) && (result == 32))
                                {
                                    bDrawErr = false;
                                    bPassDraw = true;
                                }
                                _mutex.unlock();

                                if(rcv_cnt > 1024)
                                {
                                    final Bitmap image = BitmapFactory.decodeByteArray(buf_rcv, 4, (result * 4));//rcv_cnt - 18);

                                    if(image != null)
                                    {
                                        GumImage.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                GumImage.setImageBitmap(image);

                                                ImageCount++;
                                                if(ImageCount == 2)
                                                {

                                                    OutputStream out = null;
                                                    try {
                                                        out = new FileOutputStream(Config.getPicturePath() + "/" + SuNum + ".jpg" );
                                                        image.compress(Bitmap.CompressFormat.JPEG,100,out);

                                                        DbSuinfo.getInstance(getApplicationContext()).updateImage(SuNum,"Y");

                                                    }
                                                    catch (Exception e)
                                                    {
                                                        e.printStackTrace();
                                                    }
                                                }

                                            }
                                        });
                                        _mutex.lock();
                                        bDrawErr = false;
                                        _mutex.unlock();
                                    }
                                    else{
                                        //                       Log.e("[WIFIACTIVITY]", "image decode error");
                                    }
                                }
                                _mutex.lock();
                                bPassDraw = true;
                                _mutex.unlock();

                            } catch (Exception e) {
                                // TODO Auto-generated catch block
                                e.printStackTrace();

                                _mutex.lock();
                                Prev_WiFi_Process = PLAYER_IMAGE_DISPLAY;
                                WiFi_Process = PLAYER_IMAGE_REQUEST;

//                                WiFi_Process = WIFI_DEV_CHECK;
//                                Wifi_Main = WIFI_DEVICE_CHECK_PROCESS;
                                _mutex.unlock();
                            }
//                        }


                  /*  });*/

                    timer_draw_timeout = 10;
                    while(bPassDraw == false) {
                        if(timer_draw_timeout == 0) {
                            //            System.out.println("socket : " + socket + " thread_step : " + thread_step + " WiFi_Process : " + WiFi_Process);
                            break;
                        }
                    }
                    _mutex.lock();
                    {

                        if(bDrawErr == true)
                        {
                            WiFi_Process = PLAYER_IMAGE_REQUEST;
                            rcv_cnt = 0;
                        }
                        else
                        {
                            if(ImageCount >= 2 && !isImagePlay)
                            {
                                Log.i("WiFiActivity", "ImageCount 2개 이상 되었을 때 WIFI_ACTIVITY 정상종료");
                                WiFi_Process = WIFI_ACTIVITY_CLOSE;
                            }
                            else {
                                WiFi_Process = PLAYER_IMAGE_REQUEST;
                            }
                        }

                        if(bPassDraw == false)
                        {
                            WiFi_Process = WIFI_DEV_CHECK;
                            Wifi_Main = WIFI_DEVICE_CHECK_PROCESS;
                            rcv_cnt = 0;
                        }
                        bDrawErr = false;
                        bPassDraw = false;
                    }
                    _mutex.unlock();
                }
                break;
                //region 수번변경
                case PLAYER_SUINFO_WRITE: {

                    SuInfoReWrite();

                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_plywrt, Tbuf_plywrt.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    DatagramPacket send_pkt2 = new DatagramPacket(PLAYER_SU_INFO, PLAYER_SU_INFO.length, serverAddr, PORT);
                    socket.send(send_pkt2);

                    // setWIFIStatus("수용가 정보 저장중입니다.");
                    _mutex.lock();
                    WiFi_Process = WIFI_DELAY;

                    mTimer.sendEmptyMessageDelayed(PLAYER_BUSY_CHECK, 500);
                    _mutex.unlock();

                }
                break;

                case PLAYER_BUSY_CHECK:
                {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_busyck, Tbuf_busyck.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    _mutex.lock();
                    WiFi_Process = WIFI_DELAY;

                    Prev_WiFi_Process = PLAYER_SUINFO_WRITE;
                    mTimer.sendEmptyMessageDelayed(PLAYER_BUSY_CHECK+1, 200);

                    _mutex.unlock();

                }

                break;

                case PLAYER_BUSY_CHECK+1:

                    DatagramPacket recv_packet = new DatagramPacket(buf_rcv_temp, buf_rcv_temp.length, serverAddr, PORT);
                    try {
                        socket.setSoTimeout(1000);
                        socket.receive(recv_packet);

                        System.arraycopy(recv_packet.getData(), 0, buf_rcv, rcv_cnt, recv_packet.getLength());

                        _mutex.lock();
                        rcv_cnt += recv_packet.getLength();

                        Prev_WiFi_Process = PLAYER_BUSY_CHECK;

                        if (rcv_cnt == 8) {
                            byte[] buf_det_err = new byte[7];
                            System.arraycopy(buf_rcv, rcv_cnt - 8, buf_det_err, 0, 7);

                            if (Arrays.equals(Rbuf_success, buf_det_err)) {
                                socket.setSoTimeout(0);
                                rcv_cnt = 0;
                                WiFi_Process = PLAYER_BUSY_CHECK+1;
                            }
                        }
                        else if (rcv_cnt >= 15)
                        {
                            byte[] buf_last = new byte[14];

                            System.arraycopy(buf_rcv, rcv_cnt - 15, buf_last, 0, 14);
                            if (Arrays.equals(Rbuf_imgstop, buf_last)) {
                                setWIFIStatus("수용가 정보 재수신중입니다.");
                                WiFi_Process = PLAYER_SUINFO_REQUEST;
                            }
                        }
                        _mutex.unlock();
                    }
                    catch(SocketTimeoutException e)
                    {
                        //WiFi_Process = PLAYER_BUSY_CHECK;
                    }

                    break;
                //endregion

                case WIFI_ACTIVITY_CLOSE: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);


                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_CLOSE, 0);
                }
                break;

                case WIFI_ACTIVITY_ERROR: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
                }
                break;

                case USER_CANCEL: {
                    DatagramPacket send_pkt = new DatagramPacket(Tbuf_wclose, Tbuf_wclose.length, serverAddr, PORT);
                    socket.send(send_pkt);

                    Prev_WiFi_Process = USER_CANCEL;
                    mTimer.sendEmptyMessageDelayed(WIFI_ACTIVITY_ERROR, 0);
                }
                break;


                case WIFI_DELAY:
                    break;
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    public void setWIFIStatus(final String status)
    {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {
                txtStatus.setText(status);
            }
        });
    }

    //region 수번변경
    private void SuInfoReWrite()
    {
        setWIFIStatus("수용가 정보 저장중입니다");

        byte[] bsSuNo;
        int i;

        bsSuNo = sSuNo.getBytes();

        if (nAttachDevice == NORMAL_OMR || nAttachDevice == ENCRYPT_OMR) {


            for(i = 4 ; i < 130; i++)
            {
                TX_OMR_SU_INFO[i-4] = OMR_SU_INFO[i];
            }

            for (i = 0; i < bsSuNo.length; i++) TX_OMR_SU_INFO[12 + i] = bsSuNo[i];

            TX_OMR_SU_INFO[12 + i] = '#';

            for (i = bsSuNo.length + 13; i < 43; i++) TX_OMR_SU_INFO[i] = '*';

            if (nAttachDevice == ENCRYPT_OMR) {
                for (i = 0; i < 126; i++) {
                    TX_OMR_SU_INFO[i] = (byte) ((TX_OMR_SU_INFO[i] & 0xff) ^ S_Box1[Encode_Key[i % 8]]);
                    if (TX_OMR_SU_INFO[i] == 0x00) TX_OMR_SU_INFO[i] = 0x01;
                }
            }
        }
        else if(nAttachDevice == EFOSPLAYER)
        {
            if (Arrays.equals(thisVersion, Version3) || Arrays.equals(thisVersion, Version4)) {
                for (i = 0; i < bsSuNo.length; i++) {
                    PLAYER_SU_INFO[12 + i] = (byte) (EFOS_Box[i] ^ (bsSuNo[i] & 0xff));
                }
            } else {
                for (i = 0; i < bsSuNo.length; i++) {
                    PLAYER_SU_INFO[12 + i] = bsSuNo[i];
                }
            }

            PLAYER_SU_INFO[12 + i] = '#';
            for (i = bsSuNo.length + 13; i < 43; i++) PLAYER_SU_INFO[i] = '*';
        }
    }
    //endregion

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnClose:

                Wifi_Main = WIFI_PLAYER_PROCESS;
                WiFi_Process = USER_CANCEL;
                break;
            case R.id.btn_play:

                if(nAttachDevice == EFOSPLAYER   )
                {
                    if(isImagePlay == false) {
                        ImageCount = 1000;
                        isImagePlay = true;
                        btn_play.setText("정 지\r\n  &  \r\n저 장");
                    }
                    else
                    {
                        ImageCount =5;
                        isImagePlay = false;
                        btn_play.setText("연 속\r\n재 생");
                    }
                }



                break;
        }
    }

    private Bitmap V6PostProc(byte [] Rdata)
    {
        int r1, r2 = 0;
        int g1, g2 = 0;
        int b1, b2 = 0;
        int x, y;
        int Yn, CBn, CRn, Yn1;
        int [][] r = new int[120][280];
        int [][] g = new int[120][280];
        int [][] b = new int[120][280];

        int [][] r0 = new int[120][280];
        int [][] g0 = new int[120][280];
        int [][] b0 = new int[120][280];

        double sum;
        float[][] mask1 = new float[3][3];
        float[][] mask2 = new float[3][3];
        sum = 0;

        mask1[0][0] = 1;
        mask1[0][1] = 1;
        mask1[0][2] = 1;
        mask1[1][0] = 1;
        mask1[1][1] = 6;
        mask1[1][2] = 1;
        mask1[2][0] = 1;
        mask1[2][1] = 1;
        mask1[2][2] = 1;

        mask2[0][0] = 0;
        mask2[0][1] = -1;
        mask2[0][2] = 0;
        mask2[1][0] = -1;
        mask2[1][1] = 5;
        mask2[1][2] = -1;
        mask2[2][0] = 0;
        mask2[2][1] = -1;
        mask2[2][2] = 0;

        byte bCBn = 0;
        byte bCRn = 0;
        byte bYn = 0;
        byte bYn1 = 0;

        for( y =0 ; y < 30; y++ )
        {
            for(x = 0; x < 130; x++)
            {
                bCBn  = Rdata[(y*390)+(3*x)];
                bYn	  = Rdata[(y*390)+(3*x)+1];
                bCRn  = Rdata[(y*390)+(3*x)+2];

                if(bCBn < 0) CBn = (int)bCBn + 256;
                else CBn = bCBn;

                if(bYn < 0) Yn = (int)bYn + 256;
                else Yn = bYn;

                if(bCRn < 0) CRn = (int)bCRn + 256;
                else CRn = bCRn;

                r1  = (int)(Yn + (1.402*(CRn-128)));
                g1 =  (int)(Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                b1 =  (int)(Yn + (1.773*(CBn-128)));

                if(r1<0) r1=0;
                if(g1<0) g1=0;
                if(b1<0) b1=0;

                if(r1>255) r1=255;
                if(g1>255) g1=255;
                if(b1>255) b1=255;

                r[y][2*x] = r1;
                g[y][2*x] = g1;
                b[y][2*x] = b1;

                if(x<129)
                {
                    bCBn = Rdata[(y*390)+(3*x)+3];
                    bYn  = Rdata[(y*390)+(3*x)+4];
                    bCRn = Rdata[(y*390)+(3*x)+5];

                    if(bCBn < 0) CBn = (int)bCBn + 256;
                    else CBn = bCBn;

                    if(bYn < 0)   Yn = (int)bYn + 256;
                    else Yn = bYn;

                    if(bCRn < 0) CRn = (int)bCRn + 256;
                    else CRn = bCRn;

                    r2  = (int)(Yn + (1.402*(CRn-128)));
                    g2 =  (int)(Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                    b2 =  (int)(Yn + (1.773*(CBn-128)));

                    if(r2 <0) r2=0;
                    if(g2<0) g2=0;
                    if(b2<0) b2=0;

                    if(r2>255) r2=255;
                    if(g2>255) g2=255;
                    if(b2>255) b2=255;
                }
                if(x==129)
                {
                    r[y][(2*x)+1] = r1;
                    g[y][(2*x)+1] = g1;
                    b[y][(2*x)+1] = b1;
                }
                else
                {
                    r[y][(2*x)+1]  = (r1 + r2)/2;
                    g[y][(2*x)+1]  = (g1 + g2)/2;
                    b[y][(2*x)+1]  = (b1 + b2)/2;
                }
            }
        }
        for( y=0 ; y<50; y++ )
        {
            for( x=0 ; x<130; x++ )
            {
                bCBn  = Rdata[11700 + (y*520)+(4*x)];
                bYn	  = Rdata[11700 + (y*520)+(4*x)+1];
                bCRn  = Rdata[11700 + (y*520)+(4*x)+2];
                bYn1  = Rdata[11700 + (y*520)+(4*x)+3];

                if(bCBn < 0) CBn = (int)bCBn + 256;
                else CBn = bCBn;

                if(bYn < 0)  Yn = (int)bYn + 256;
                else Yn = bYn;

                if(bCRn < 0) CRn = (int)bCRn + 256;
                else CRn = bCRn;

                if(bYn1 < 0) Yn1 = (int)bYn1 + 256;
                else Yn1 = bYn1;

                r1 = (int)(Yn + (1.402*(CRn-128)));
                g1 = (int)(Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                b1 = (int)(Yn + (1.773*(CBn-128)));

                if(r1<0) r1=0;
                if(g1<0) g1=0;
                if(b1<0) b1=0;

                if(r1>255) r1=255;
                if(g1>255) g1=255;
                if(b1>255) b1=255;

                r[y+30][2*x] = r1;
                g[y+30][2*x] = g1;
                b[y+30][2*x] = b1;

                r2 = (int)(Yn1 + (1.402*(CRn-128)));
                g2 = (int)(Yn1 - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                b2 = (int)(Yn1 + (1.773*(CBn-128)));

                if(r2<0) r2=0;
                if(g2<0) g2=0;
                if(b2<0) b2=0;

                if(r2>255) r2=255;
                if(g2>255) g2=255;
                if(b2>255) b2=255;

                r[y+30][(2*x)+1] = r2;
                g[y+30][(2*x)+1] = g2;
                b[y+30][(2*x)+1] = b2;
            }
        }

        for( y=0 ; y<30; y++ )
        {
            for( x=0 ; x<130; x++ )
            {
                bCBn  = Rdata[37700+(y*390)+(3*x)];
                bYn	  = Rdata[37700+(y*390)+(3*x)+1];
                bCRn  = Rdata[37700+(y*390)+(3*x)+2];

                if(bCBn < 0) CBn = (int)bCBn + 256;
                else CBn = bCBn;

                if(bYn < 0)   Yn = (int)bYn + 256;
                else Yn = bYn;

                if(bCRn < 0)  CRn = (int)bCRn + 256;
                else CRn = bCRn;

                r1 = (int)(Yn + (1.402*(CRn-128)));
                g1 = (int)(Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                b1 = (int)(Yn + (1.773*(CBn-128)));

                if(r1<0) r1=0;
                if(g1<0) g1=0;
                if(b1<0) b1=0;

                if(r1>255) r1=255;
                if(g1>255) g1=255;
                if(b1>255) b1=255;

                r[y+80][2*x] = r1;
                g[y+80][2*x] = g1;
                b[y+80][2*x] = b1;

                if(x<129)
                {
                    bCBn  = Rdata[37700+(y*390)+(3*x)+3];
                    bYn   = Rdata[37700+(y*390)+(3*x)+4];
                    bCRn  = Rdata[37700+(y*390)+(3*x)+5];

                    if(bCBn < 0) CBn = (int)bCBn + 256;
                    else CBn = bCBn;

                    if(bYn < 0)  Yn  = (int)bYn + 256;
                    else Yn = bYn;

                    if(bCRn < 0) CRn = (int)bCRn + 256;
                    else CRn = bCRn;

                    r2 =(int)(Yn + (1.402*(CRn-128)));
                    g2 =(int)(Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
                    b2 =(int)(Yn + (1.773*(CBn-128)));

                    if(r2<0) r2=0;
                    if(g2<0) g2=0;
                    if(b2<0) b2=0;

                    if(r2>255) r2=255;
                    if(g2>255) g2=255;
                    if(b2>255) b2=255;
                }

                if(x==129)
                {
                    r[y+80][(2*x)+1] = r1;
                    g[y+80][(2*x)+1] = g1;
                    b[y+80][(2*x)+1] = b1;
                }
                else
                {
                    r[y+80][(2*x)+1] = ((r1 + r2)/2);
                    g[y+80][(2*x)+1] = ((g1 + g2)/2);
                    b[y+80][(2*x)+1] = ((b1 + b2)/2);
                }
            }
        }
//
        int[] histogram = new int[256];
        int[] LUT  = new int[256];
        int lowthresh, highthresh;
        float scale_factor;
        int i;

        lowthresh=0;        highthresh=0;
        //r
        for(i=0;i<256;i++)  histogram[i]=0;

        for(i=0;i<110;i++){
            for(int j=0;j<260;j++){
                histogram[r[i][j]]++;
            }
        }
        for(i=0; i<256; i++){
            if(histogram[i] > 0 ){
                lowthresh=i;
                break;
            }
        }
        for(i=255;i>=0;i--){
            if(histogram[i] > 0){
                highthresh = i;
                break;
            }
        }

        for(i=0;i<lowthresh;i++) LUT[i]=0;

        for(i=255;i>highthresh;i--)  LUT[i]=255;

        scale_factor=(float)(255.0/(highthresh-lowthresh));

        for(i=lowthresh;i<=highthresh;i++)
            LUT[i]=(int)((i-lowthresh)*scale_factor);

        for(i=0;i<110;i++)
        {
            for(int j=0;j<260;j++)
            {
                r0[i][j]=LUT[r[i][j]] & 0x000000ff ;
            }
        }

        //g
        lowthresh=0;        highthresh=0;

        for(i=0;i<256;i++)   histogram[i]=0;

        for(i=0;i<110;i++)
        {
            for(int j=0;j<260;j++)
            {
                histogram[g[i][j]]++;
            }
        }

        for(i=0; i<256; i++)
        {
            if(histogram[i] > 0)
            {
                lowthresh=i;
                break;
            }
        }

        for(i=255;i>=0;i--)
        {
            if(histogram[i] > 0)
            {
                highthresh = i;
                break;
            }
        }

        for(i=0;i<lowthresh;i++)
            LUT[i]=0;

        for(i=255;i>highthresh;i--)
            LUT[i]=255;

        scale_factor=(float)(255.0/(highthresh-lowthresh));

        for(i=lowthresh;i<=highthresh;i++)
            LUT[i]=(int)((i-lowthresh)*scale_factor) ;

        for(i=0;i<110;i++)
        {
            for(int j=0;j<260;j++)
            {
                g0[i][j]=LUT[g[i][j]]& 0x000000ff;
            }
        }

        //b
        lowthresh=0;        highthresh=0;

        for(i=0;i<256;i++)
            histogram[i]=0;

        for(i=0;i<110;i++)
        {
            for(int j=0;j<260;j++)
            {
                histogram[b[i][j]]++;
            }
        }

        for(i=0; i<256; i++)
        {
            if(histogram[i] > 0)
            {
                lowthresh=i;
                break;
            }
        }

        for(i=255;i>=0;i--)
        {
            if(histogram[i] >  0)
            {
                highthresh = i;
                break;
            }
        }

        for(i=0;i<lowthresh;i++)
            LUT[i]=0;

        for(i=255;i>highthresh;i--)
            LUT[i]=255;

        scale_factor=(float)(255.0/(highthresh-lowthresh));

        for(i=lowthresh;i<=highthresh;i++)
            LUT[i]=(int)((i-lowthresh)*scale_factor);

        for(i=0;i<110;i++)
        {
            for(int j=0;j<260;j++)
            {
                b0[i][j]=LUT[b[i][j]]& 0x000000ff;
            }
        }

        //샤프닝
        for( y=0 ; y<110; y++ )
        {
            for( x=0 ; x<260; x++ )
            {
                for(int k=0; k<3; k++)
                {
                    for(int l=0; l<3; l++)
                    {
                        sum += r0[y+k][x+l] * mask2[k][l];
                    }
                }

                if(sum<0.0) r0[y][x] = 0;
                else if(sum>255.0) r0[y][x] = 255;
                else r0[y][x] = (int)sum ;
                sum =0;
            }
        }

        for( y=0 ; y<110; y++ )
        {
            for( x=0 ; x<260; x++ )
            {
                for(int k=0; k<3; k++)
                {
                    for(int l=0; l<3; l++)
                    {
                        sum += g0[y+k][x+l] * mask2[k][l];
                    }
                }

                if(sum<0.0) g0[y][x] = 0;
                else if(sum>255.0) g0[y][x] = 255;
                else g0[y][x] =(int)sum ;
                sum =0;

            }
        }

        for( y=0 ; y<110; y++ )
        {
            for( x=0 ; x<260; x++ )
            {
                for(int k=0; k<3; k++)
                {
                    for(int l=0; l<3; l++)
                    {
                        sum += b0[y+k][x+l] * mask2[k][l];
                    }
                }

                if(sum<0.0) b0[y][x] = 0;
                else if(sum>255.0) b0[y][x] = 255;
                else b0[y][x] =(int)sum ;
                sum =0;
            }
        }

        Bitmap bmp ;

        int[] pixels = new int[260*110];
        int rx = 0;        int gx =0;        int bx =0;

        bmp = Bitmap.createBitmap(260, 110,Bitmap.Config.RGB_565 );

        for(int cy = 0; cy < 110; cy++)
        {
            for(int ci =0 ; ci < 260; ci ++)
            {
                rx = r0[cy][ci];
                gx = g0[cy][ci];
                bx = b0[cy][ci];

                pixels[(cy*260) +ci] = Color.rgb(rx, gx, bx);
            }
        }
        bmp.setPixels(pixels, 0, 260, 0, 0, 260, 110);

        return bmp;

//        short r1, r2 = 0;
//        short g1, g2 = 0;
//        short b1, b2 = 0;
//        int x, y;
//        short Yn, CBn, CRn, Yn1;
//        short [][] r = new short[120][280];
//        short [][] g = new short[120][280];
//        short [][] b = new short[120][280];
//
//        short [][] r0 = new short[120][280];
//        short [][] g0 = new short[120][280];
//        short [][] b0 = new short[120][280];
//
//        double sum;
//        float[][] mask1 = new float[3][3];
//        float[][] mask2 = new float[3][3];
//        sum = 0;
//
//        mask1[0][0] = 1;
//        mask1[0][1] = 1;
//        mask1[0][2] = 1;
//        mask1[1][0] = 1;
//        mask1[1][1] = 6;
//        mask1[1][2] = 1;
//        mask1[2][0] = 1;
//        mask1[2][1] = 1;
//        mask1[2][2] = 1;
//
//        mask2[0][0] = 0;
//        mask2[0][1] = -1;
//        mask2[0][2] = 0;
//        mask2[1][0] = -1;
//        mask2[1][1] = 5;
//        mask2[1][2] = -1;
//        mask2[2][0] = 0;
//        mask2[2][1] = -1;
//        mask2[2][2] = 0;
//
//        for( y =0 ; y < 30; y++ )
//        {
//            for(x = 0; x < 130; x++)
//            {
//                Yn   = 0x00;
//                CBn = 0x00;
//                CRn = 0x00;
//
//                CBn = (short)(Rdata[(y*390)+(3*x)] & 0xff);
//                Yn	  = (short)(Rdata[(y*390)+(3*x)+1] & 0xff);
//                CRn = (short)(Rdata[(y*390)+(3*x)+2] & 0xff);
//
//                r1 =0x00;
//                g1=0x00;
//                b1=0x00;
//
//                r1  = (short) (Yn + (1.402*(CRn-128)));
//                g1 = (short) (Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                b1 = (short) (Yn + (1.773*(CBn-128)));
//
//                if(r1 <0) r1=0;
//                if(g1<0) g1=0;
//                if(b1<0) b1=0;
//
//                if( r1>255) r1=(short) 255;
//                if(g1>255) g1=(short) 255;
//                if(b1>255) b1=(short) 255;
//
//                r[y][2*x] = r1;
//                g[y][2*x] = g1;
//                b[y][2*x] = b1;
//
//                if(x<129)
//                {
//                    Yn   = 0x00;
//                    CBn = 0x00;
//                    CRn = 0x00;
//
//                    CBn	= (short)(Rdata[(y*390)+(3*x)+3] & 0xff);
//                    Yn   	= (short)(Rdata[(y*390)+(3*x)+4] & 0xff);
//                    CRn  = (short)(Rdata[(y*390)+(3*x)+5] & 0xff);
//
//                    r2 =0x00;
//                    g2=0x00;
//                    b2=0x00;
//
//                    r2  = (short) (Yn + (1.402*(CRn-128)));
//                    g2 = (short) (Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                    b2 = (short) (Yn + (1.773*(CBn-128)));
//
//                    if(r2 <0) r2=0;
//                    if(g2<0) g2=0;
//                    if(b2<0) b2=0;
//
//                    if(r2 >255) r2=(short) 255;
//                    if(g2>255) g2=(short) 255;
//                    if(b2>255) b2=(short) 255;
//                }
//
//                if(x==129)
//                {
//                    r [y][(2*x)+1] = r1;
//                    g[y][(2*x)+1] = g1;
//                    b[y][(2*x)+1] = b1;
//                }
//                else
//                {
//                    r [y][(2*x)+1] = (short) ((r1 + r2)/2);
//                    g[y][(2*x)+1] = (short) ((g1 + g2)/2);
//                    b[y][(2*x)+1] = (short) ((b1 + b2)/2);
//                }
//            }
//        }
//        for( y=0 ; y<50; y++ )
//        {
//            for( x=0 ; x<130; x++ )
//            {
//                Yn = 0x00;
//                CBn = 0x00;
//                CRn = 0x00;
//
//                CBn	= (short)(Rdata[11700 + (y*520)+(4*x)] & 0xff);
//                Yn	    = (short)(Rdata[11700 + (y*520)+(4*x)+1] & 0xff);
//                CRn   = (short)(Rdata[11700 + (y*520)+(4*x)+2] & 0xff);
//                Yn1    = (short)(Rdata[11700 + (y*520)+(4*x)+3] & 0xff);
//
//                r1=0x00;
//                g1=0x00;
//                b1=0x00;
//
//                r1 = (short) (Yn + (1.402*(CRn-128)));
//                g1 = (short) (Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                b1 = (short) (Yn + (1.773*(CBn-128)));
//
//                if(r1<0) r1=0;
//                if(g1<0) g1=0;
//                if(b1<0) b1=0;
//
//                if(r1>255) r1=(short) 255;
//                if(g1>255) g1=(short) 255;
//                if(b1>255) b1=(short) 255;
//
//                r[y+30][2*x] = r1;
//                g[y+30][2*x] = g1;
//                b[y+30][2*x] = b1;
//
//                r2=0x00;
//                g2=0x00;
//                b2=0x00;
//
//                r2 =(short) (Yn1 + (1.402*(CRn-128)));
//                g2 = (short) (Yn1 - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                b2 = (short) (Yn1 + (1.773*(CBn-128)));
//
//                if(r2<0) r2=0;
//                if(g2<0) g2=0;
//                if(b2<0) b2=0;
//
//                if(r2>255) r2=(short) 255;
//                if(g2>255) g2=(short) 255;
//                if(b2>255) b2=(short) 255;
//
//                r[y+30][(2*x)+1] = r2;
//                g[y+30][(2*x)+1] = g2;
//                b[y+30][(2*x)+1] = b2;
//
//            }
//        }
//
//        for( y=0 ; y<30; y++ )
//        {
//            for( x=0 ; x<130; x++ )
//            {
//                Yn = 0x00;
//                CBn = 0x00;
//                CRn = 0x00;
//
//                CBn	=(short)( Rdata[37700+(y*390)+(3*x)] & 0xff);
//                Yn	=(short)(Rdata[37700+(y*390)+(3*x)+1] & 0xff);
//                CRn = (short)(Rdata[37700+(y*390)+(3*x)+2] & 0xff);
//
//                r1=0x00;
//                g1=0x00;
//                b1=0x00;
//
//                r1 =(short) (Yn + (1.402*(CRn-128)));
//                g1 = (short) (Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                b1 = (short) (Yn + (1.773*(CBn-128)));
//
//                if(r1<0) r1=0;
//                if(g1<0) g1=0;
//                if(b1<0) b1=0;
//
//                if(r1>255) r1=(short) 255;
//                if(g1>255) g1=(short) 255;
//                if(b1>255) b1=(short) 255;
//
//                r[y+80][2*x] = r1;
//                g[y+80][2*x] = g1;
//                b[y+80][2*x] = b1;
//
//                if(x<129)
//                {
//                    Yn = 0x00;
//                    CBn = 0x00;
//                    CRn = 0x00;
//
//                    CBn	=(short) (Rdata[37700+(y*390)+(3*x)+3] & 0xff);
//                    Yn   	= (short)(Rdata[37700+(y*390)+(3*x)+4] & 0xff);
//                    CRn  = (short)(Rdata[37700+(y*390)+(3*x)+5] & 0xff);
//
//                    r2=0x00;
//                    g2=0x00;
//                    b2=0x00;
//
//                    r2 =(short) (Yn + (1.402*(CRn-128)));
//                    g2 = (short) (Yn - ((0.344*(CBn-128))-(0.715*(CRn-128))));
//                    b2 = (short) (Yn + (1.773*(CBn-128)));
//
//                    if(r2<0) r2=0;
//                    if(g2<0) g2=0;
//                    if(b2<0) b2=0;
//
//                    if(r2>255) r2=(short) 255;
//                    if(g2>255) g2=(short) 255;
//                    if(b2>255) b2=(short) 255;
//                }
//
//                if(x==129)
//                {
//                    r[y+80][(2*x)+1] = r1;
//                    g[y+80][(2*x)+1] = g1;
//                    b[y+80][(2*x)+1] = b1;
//                }
//                else
//                {
//                    r[y+80][(2*x)+1] = (short) ((r1 + r2)/2);
//                    g[y+80][(2*x)+1] = (short) ((g1 + g2)/2);
//                    b[y+80][(2*x)+1] = (short) ((b1 + b2)/2);
//                }
//            }
//        }
//
//        int[] histogram = new int[256];
//        int[] LUT  = new int[256];
//        int lowthresh, highthresh;
//        float scale_factor;
//        int i;
//
//        lowthresh=0;
//        highthresh=0;
//        //r
//        for(i=0;i<256;i++)  histogram[i]=0;
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                histogram[(int)r[i][j]]++;
//            }
//        }
//        for(i=0; i<256; i++)
//        {
//            if(histogram[i] > 0 )
//            {
//                lowthresh=i;
//                break;
//            }
//        }
//        for(i=255;i>=0;i--)
//        {
//            if(histogram[i] > 0)
//            {
//                highthresh = i;
//                break;
//            }
//        }
//
//        for(i=0;i<lowthresh;i++) LUT[i]=0;
//        for(i=255;i>highthresh;i--)  LUT[i]=255;
//
//        scale_factor=(float)(255.0/(highthresh-lowthresh));
//
//        for(i=lowthresh;i<=highthresh;i++)
//            LUT[i]=((int)((i-lowthresh)*scale_factor) & 0xff);
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                r0[i][j]=(short)(LUT[(r[i][j])] & 0xff);
//            }
//        }
//
//
//        //g
//        lowthresh=0;
//        highthresh=0;
//
//        for(i=0;i<256;i++)   histogram[i]=0;
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                histogram[(int)g[i][j]]++;
//            }
//        }
//
//        for(i=0; i<256; i++)
//        {
//            if(histogram[i] > 0)
//            {
//                lowthresh=i;
//                break;
//            }
//        }
//
//        for(i=255;i>=0;i--)
//        {
//            if(histogram[i] >0)
//            {
//                highthresh = i;
//                break;
//            }
//        }
//
//        for(i=0;i<lowthresh;i++)
//            LUT[i]=0;
//
//        for(i=255;i>highthresh;i--)
//            LUT[i]=255;
//
//        scale_factor=(float)(255.0/(highthresh-lowthresh));
//
//        for(i=lowthresh;i<=highthresh;i++)
//            LUT[i]=(int)((i-lowthresh)*scale_factor) & 0xff;
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                g0[i][j]=(short)LUT[g[i][j] & 0xff];
//            }
//        }
//
//        //b
//        lowthresh=0;
//        highthresh=0;
//
//        for(i=0;i<256;i++)
//            histogram[i]=0;
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                histogram[(int)b[i][j]]++;
//            }
//        }
//
//        for(i=0; i<256; i++)
//        {
//            if(histogram[i] > 0)
//            {
//                lowthresh=i;
//                break;
//            }
//        }
//
//        for(i=255;i>=0;i--)
//        {
//            if(histogram[i] > 0)
//            {
//                highthresh = i;
//                break;
//            }
//        }
//
//        for(i=0;i<lowthresh;i++)
//            LUT[i]=0;
//
//        for(i=255;i>highthresh;i--)
//            LUT[i]=255;
//
//        scale_factor=(float)(255.0/(highthresh-lowthresh));
//
//        for(i=lowthresh;i<=highthresh;i++)
//            LUT[i]=((int)((i-lowthresh)*scale_factor) & 0xff);
//
//        for(i=0;i<110;i++)
//        {
//            for(int j=0;j<260;j++)
//            {
//                b0[i][j]=(short)LUT[((int)b[i][j] & 0xff)];
//            }
//        }
//
//        //샤프닝
//        for( y=0 ; y<110; y++ )
//        {
//            for( x=0 ; x<260; x++ )
//            {
//                for(int k=0; k<3; k++)
//                {
//                    for(int l=0; l<3; l++)
//                    {
//                        sum += (r0[y+k][x+l] * mask2[k][l] );
//                    }
//                }
//
//                if(sum<0.0) r0[y][x] = (short)0;
//                else if(sum>255.0) r0[y][x] = (short)255;
//                else r0[y][x] = (short)((int)sum & 0xff);
//                sum =0;
//            }
//        }
//
//        for( y=0 ; y<110; y++ )
//        {
//            for( x=0 ; x<260; x++ )
//            {
//                for(int k=0; k<3; k++)
//                {
//                    for(int l=0; l<3; l++)
//                    {
//                        sum += (g0[y+k][x+l] * mask2[k][l] );
//                    }
//                }
//
//                if(sum<0.0) g0[y][x] = (short)0;
//                else if(sum>255.0) g0[y][x] = (short)255;
//                else g0[y][x] =(short)((int)sum & 0xff);
//                sum =0;
//
//            }
//        }
//
//        for( y=0 ; y<110; y++ )
//        {
//            for( x=0 ; x<260; x++ )
//            {
//                for(int k=0; k<3; k++)
//                {
//                    for(int l=0; l<3; l++)
//                    {
//                        sum += (b0[y+k][x+l] * mask2[k][l] );
//                    }
//                }
//
//                if(sum<0.0) b0[y][x] = (short)0;
//                else if(sum>255.0) b0[y][x] = (short)255;
//                else b0[y][x] =(short)((int)sum & 0xff);
//                sum =0;
//            }
//        }
//
//        Bitmap bmp ;
//
//        int[] pixels = new int[260*110];
//        int rx, gx, bx = 0;
//
//        bmp = Bitmap.createBitmap(260, 110,Bitmap.Config.RGB_565 );
//
//        for(int cy = 0; cy < 110; cy++)
//        {
//            for(int ci =0 ; ci < 260; ci ++)
//            {
//                rx = (int)(0xFF & r0[cy][ci]);
//                gx = (int)(0xFF & g0[cy][ci]);
//                bx = (int)(0xFF & b0[cy][ci]);
//
//                pixels[(cy*260) + ci] = Color.rgb(rx, gx, bx);
//            }
//        }
//        bmp.setPixels(pixels, 0, 260, 0, 0, 260, 110);
//
//        return bmp;
    }

    private Bitmap V5PostProc(byte [] Rdata)
    {
        short r1, r2 = 0;
        short g1, g2 = 0;
        short b1, b2 = 0;
        int x, y;
        short Yn, CBn, CRn, Yn1;

        short [][] r = new short[120][280];
        short [][] g = new short[120][280];
        short [][] b = new short[120][280];

        for( y =0 ; y < 110; y++ )
        {
            for(x = 0; x < 130; x++)
            {
                CBn = (short)(Rdata[(y*390)+(3*x)] & 0xff);
                Yn	  = (short)(Rdata[(y*390)+(3*x)+1] & 0xff);
                CRn = (short)(Rdata[(y*390)+(3*x)+2] & 0xff);

                r1  = (short) (Yn + (1.371*(CRn-128)));
                g1 = (short) (Yn - ((0.698*(CBn-128))-(0.336*(CRn-128))));
                b1 = (short) (Yn + (1.732*(CBn-128)));

                if(r1 <0) r1=0;
                if(g1<0) g1=0;
                if(b1<0) b1=0;

                if( r1>255) r1=(short) 255;
                if(g1>255) g1=(short) 255;
                if(b1>255) b1=(short) 255;

                r [y][2*x] = r1;
                g[y][2*x] = g1;
                b[y][2*x] = b1;

                if(x<129)
                {
                    CBn	= (short)(Rdata[(y*390)+(3*x)+3] & 0xff);
                    Yn   	= (short)(Rdata[(y*390)+(3*x)+4] & 0xff);
                    CRn  = (short)(Rdata[(y*390)+(3*x)+5] & 0xff);

                    r2  = (short) (Yn + (1.371*(CRn-128)));
                    g2 = (short) (Yn - ((0.698*(CBn-128))-(0.336*(CRn-128))));
                    b2 = (short) (Yn + (1.732*(CBn-128)));

                    if(r2 <0) r2=0;
                    if(g2<0) g2=0;
                    if(b2<0) b2=0;

                    if(r2 >255) r2=(short) 255;
                    if(g2>255) g2=(short) 255;
                    if(b2>255) b2=(short) 255;
                }

                if(x==129)
                {
                    r [y][(2*x)+1] = r1;
                    g[y][(2*x)+1] = g1;
                    b[y][(2*x)+1] = b1;
                }
                else
                {
                    r [y][(2*x)+1] = (short) ((r1 + r2)/2);
                    g[y][(2*x)+1] = (short) ((g1 + g2)/2);
                    b[y][(2*x)+1] = (short) ((b1 + b2)/2);
                }
            }
        }
        Bitmap bmp ;

        int[] pixels = new int[260*110];
        int rx, gx, bx = 0;

        bmp = Bitmap.createBitmap(260, 110,Bitmap.Config.RGB_565 );

        for(int cy = 0; cy < 110; cy++)
        {
            for(int ci =0 ; ci < 260; ci ++)
            {
                rx = (0xFF & r[cy][ci]);
                gx = (0xFF & g[cy][ci]);
                bx = (0xFF & b[cy][ci]);

                pixels[(cy*260) + ci] = Color.rgb(rx, gx, bx);
            }
        }

        bmp.setPixels(pixels, 0, 260, 0, 0, 260, 110);

        return bmp;
    }

    private Bitmap SFPostProc(byte [] Rdata)
    {
        short r1, r2 = 0;
        short g1, g2 = 0;
        short b1, b2 = 0;
        int x, y;
        short Yn, CBn, CRn, Yn1;

        short [][] r = new short[120][280];
        short [][] g = new short[120][280];
        short [][] b = new short[120][280];

        for( y =0 ; y < 120; y++ )
        {
            for(x = 0; x < 120; x++)
            {
                CBn = (short)(Rdata[(y*360)+(3*x)] & 0xff);
                Yn	  = (short)(Rdata[(y*360)+(3*x)+1] & 0xff);
                CRn = (short)(Rdata[(y*360)+(3*x)+2] & 0xff);

                r1  = (short) (Yn + (1.371*(CRn-128)));
                g1 = (short) (Yn - ((0.698*(CBn-128))-(0.336*(CRn-128))));
                b1 = (short) (Yn + (1.732*(CBn-128)));

                if(r1 <0) r1=0;
                if(g1<0) g1=0;
                if(b1<0) b1=0;

                if( r1>255) r1=(short) 255;
                if(g1>255) g1=(short) 255;
                if(b1>255) b1=(short) 255;

                r [y][2*x] = r1;
                g[y][2*x] = g1;
                b[y][2*x] = b1;

                if(x<139)
                {
                    CBn	= (short)(Rdata[(y*360)+(3*x)+3] & 0xff);
                    Yn   	= (short)(Rdata[(y*360)+(3*x)+4] & 0xff);
                    CRn  = (short)(Rdata[(y*360)+(3*x)+5] & 0xff);

                    r2  = (short) (Yn + (1.371*(CRn-128)));
                    g2 = (short) (Yn - ((0.698*(CBn-128))-(0.336*(CRn-128))));
                    b2 = (short) (Yn + (1.732*(CBn-128)));

                    if(r2 <0) r2=0;
                    if(g2<0) g2=0;
                    if(b2<0) b2=0;

                    if(r2 >255) r2=(short) 255;
                    if(g2>255) g2=(short) 255;
                    if(b2>255) b2=(short) 255;
                }

                if(x==119)
                {
                    r [y][(2*x)+1] = r1;
                    g[y][(2*x)+1] = g1;
                    b[y][(2*x)+1] = b1;
                }
                else
                {
                    r [y][(2*x)+1] = (short) ((r1 + r2)/2);
                    g[y][(2*x)+1] = (short) ((g1 + g2)/2);
                    b[y][(2*x)+1] = (short) ((b1 + b2)/2);
                }
            }
        }
        Bitmap bmp ;

        int[] pixels = new int[240*120];
        int rx, gx, bx = 0;

        bmp = Bitmap.createBitmap(240, 120,Bitmap.Config.RGB_565 );

        for(int cy = 0; cy < 120; cy++)
        {
            for(int ci =0 ; ci < 240; ci ++)
            {
                rx = (0xFF & r[cy][ci]);
                gx = (0xFF & g[cy][ci]);
                bx = (0xFF & b[cy][ci]);

                pixels[(cy*240) + ci] = Color.rgb(rx, gx, bx);
            }
        }

        bmp.setPixels(pixels, 0, 240, 0, 0, 240, 120);

        return bmp;
    }

    private Bitmap SCPostProc(byte [] Rdata)
    {
        short r1 = 0;
        short g1 = 0;
        short b1 = 0;
        int x, y;
        short temp1, temp2;
        short pixel1, pixel2;

        short [][] r = new short[160][280];
        short [][] g = new short[160][280];
        short [][] b = new short[160][280];

        for( y =0 ; y < 160; y++ )
        {
            for(x = 0; x < 120; x++)
            {
                temp1 = (short)(Rdata[(y*240) + (2*x)]);
                temp2 = (short)(Rdata[(y*240) + (2*x) +1]);

                r1 = (short)(temp1 & 0xF8);

                pixel1 = (short)(temp1 & 0x07);

                g1 = (short)(pixel1 << 5);

                pixel1 = (short)(temp2 & 0xE0);
                pixel2 = (short)(pixel1 >> 3);
                g1 |= pixel2;

                pixel1 =(short)(temp2 & 0x1F);

                b1 = (short)(pixel1 << 3);

                r[y][2*x] = r1;
                g[y][2*x] = g1;
                b[y][2*x] = b1;

                temp1 = (short)(Rdata[(y*240) + (2*x) +2]);
                temp2 = (short)(Rdata[(y*240) + (2*x) +3]);

                r1 = (short)(temp1 & 0xF8);

                pixel1 = (short)(temp1 & 0x07);

                g1 = (short)(pixel1 << 5);

                pixel1 = (short)(temp2 & 0xE0);
                pixel2 = (short)(pixel1 >> 3);
                g1 |= pixel2;

                pixel1 =(short)(temp2 & 0x1F);

                b1 = (short)(pixel1 << 3);

                r [y][2*x + 1] = r1;
                g[y][2*x + 1] = g1;
                b[y][2*x + 1] = b1;
            }
        }
        Bitmap bmp ;

        int[] pixels = new int[240*160];
        int rx, gx, bx = 0;

        bmp = Bitmap.createBitmap(240, 160,Bitmap.Config.RGB_565 );

        for(int cy = 0; cy < 160; cy++)
        {
            for(int ci =0 ; ci < 240; ci ++)
            {
                rx = (0xFF & r[cy][ci]);
                gx = (0xFF & g[cy][ci]);
                bx = (0xFF & b[cy][ci]);

                pixels[(cy*240) + ci] = Color.rgb(rx, gx, bx);
            }
        }

        bmp.setPixels(pixels, 0, 240, 0, 0, 240, 160);

        return bmp;
    }


}

