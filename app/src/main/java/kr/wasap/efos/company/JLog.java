package kr.wasap.efos.company;

import android.content.Context;
import android.util.Log;

import java.io.IOException;


public class JLog {
	
	public static void i(String tag, String message) {
		if (!Config.isRelease) {
			if (message != null) {
				Log.i(tag, message);
			}
		}
	}
	
	public static void d(String tag, String message) {
		if (!Config.isRelease) {
			if (message != null) {
				Log.d(tag, message);
			}
		}
	}
	
	public static void e(String tag, String message) {

		if (message != null) {
			Log.e(tag, message);
		}
	}
	
	public static void w(String tag, String message) {
		if (!Config.isRelease) {
			if (message != null) {
				Log.w(tag, message);
			}
		}
	}
    public static void t(String tag, String message) {
		if (!Config.isRelease) {
			if (message != null) {
				Log.e(tag, message);
			}
		}
    }
    public static void db(String tag, String message) {
		if (!Config.isRelease) {
			if (message != null) {
				Log.i(tag + "DB", message);
			}
		}
    }

    public static void saveLogcatToFile(Context context) throws IOException {
//        String fileName = "logcat_" + TimeUtil.getSimpleDateFormat(System.currentTimeMillis()) + ".txt";
//        File outputFile = new File(Config.getExternalFilesDir(context),fileName);
//        Process process = Runtime.getRuntime().exec("logcat -f " + outputFile.getAbsolutePath());
    }
}