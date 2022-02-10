package kr.wasap.efos.company;

import android.content.Context;
import android.content.SharedPreferences;


/***************************
 *
 isFirst	처음유무

 */

public class UserConfigData {
    private static final String PREF_NAME = "UserConfigData";
    private static final int PREF_MODE = Context.MODE_PRIVATE;
    private static Context context;
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    private static UserConfigData theInstance;

    public static synchronized UserConfigData getInstance(Context context) {
        if(theInstance == null) {
            UserConfigData.context = context;
            theInstance = new UserConfigData();
        }
        return theInstance;
    }

    public UserConfigData() {
        prefs = context.getSharedPreferences(PREF_NAME, PREF_MODE);
        editor = prefs.edit();
    }
    public void logout() {
        prefs = context.getSharedPreferences(PREF_NAME, PREF_MODE);
        editor.clear();
        editor.commit();
    }

    public boolean isFirst() {
        return prefs.getBoolean("IS_FIRT", true);
    }

    public void setFirst(boolean userId) {
        editor.putBoolean("IS_FIRT", userId);
        editor.commit();
    }


}