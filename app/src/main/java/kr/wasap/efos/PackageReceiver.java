package kr.wasap.efos;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class PackageReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO Auto-generated method stub
        String packageName = intent.getData().getSchemeSpecificPart();
        String action = intent.getAction();

        if(action.equals(Intent.ACTION_PACKAGE_ADDED))
        {
            Log.e("test song", "Package ADDED : " + packageName);
        }
        else if(action.equals(Intent.ACTION_PACKAGE_REMOVED))
        {
            Log.e("test song", "Package REMOVED : " + packageName);
        }
    }

}
