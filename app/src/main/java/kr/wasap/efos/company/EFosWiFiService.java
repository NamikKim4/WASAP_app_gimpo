package kr.wasap.efos.company;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;

/**
 * Created by Administrator on 2016-11-21.
 */
public class EFosWiFiService extends BroadcastReceiver {
    Context thisContext;

    public final static int NTW_CONNECTED = 0x05;
    public final static int NTW_CONNECTING = 0x06;
    public final static int NTW_DISCONNECTED = 0x07;
    public final static int NTW_DISCONNECTING = 0x08;
    public final static int NTW_SUSPENDED = 0x09;
    public final static int NTW_UNKNOWN = 0x0a;

    public interface OnNetworkChangeListener
    {
        void OnChanged(int status);
    }

    private WifiManager m_EFosWifiManager = null;
    private ConnectivityManager m_EFosConnManager = null;
    private OnNetworkChangeListener m_EFosNetworkChangeListener = null;

    public EFosWiFiService(Context context)
    {
        this.thisContext = context;
        m_EFosWifiManager = (WifiManager)context.getSystemService(Context.WIFI_SERVICE);
        m_EFosConnManager = (ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public void setOnChangeNetworkStatusListener(OnNetworkChangeListener listener)
    {
        m_EFosNetworkChangeListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if(m_EFosNetworkChangeListener == null){
            return;
        }
        String action = intent.getAction();

        if(action.equals(ConnectivityManager.CONNECTIVITY_ACTION))
        {
            NetworkInfo nInfo = m_EFosConnManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);

            if( (nInfo != null) && (nInfo.isAvailable() == true))
            {
                if(nInfo.getState() == NetworkInfo.State.CONNECTED){
                    m_EFosNetworkChangeListener.OnChanged(NTW_CONNECTED);
                }
                else if(nInfo.getState() == NetworkInfo.State.CONNECTING){
                    m_EFosNetworkChangeListener.OnChanged(NTW_CONNECTING);
                }
                else if(nInfo.getState() == NetworkInfo.State.DISCONNECTED){
                    m_EFosNetworkChangeListener.OnChanged(NTW_DISCONNECTED);
                }
                else if(nInfo.getState() == NetworkInfo.State.DISCONNECTING){
                    m_EFosNetworkChangeListener.OnChanged(NTW_DISCONNECTING);
                }
                else if(nInfo.getState() == NetworkInfo.State.SUSPENDED){
                    m_EFosNetworkChangeListener.OnChanged(NTW_SUSPENDED);
                }
                else if(nInfo.getState() == NetworkInfo.State.UNKNOWN){
                    m_EFosNetworkChangeListener.OnChanged(NTW_UNKNOWN);
                }
            }
        }


    }




}
