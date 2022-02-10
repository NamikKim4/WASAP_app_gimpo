package kr.wasap.efos.company;

import android.app.AlertDialog;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;

/**
 * Created by jeon on 2016-07-15.
 */
public class JHelper {

    public static String getPackageName(Context context) {
        return   context.getPackageName();
    }

    /**
     * 파일복사.
     * @param inFileName 복사할 대상
     * @param outFileName 복사된 파일
     */
    public static void fileCopy(File inFileName, File outFileName) throws IOException {
        FileInputStream inputStream = new FileInputStream(inFileName);
        FileOutputStream outputStream = new FileOutputStream(outFileName);

        FileChannel fcin = inputStream.getChannel();
        FileChannel fcout = outputStream.getChannel();

        long size = fcin.size();
        fcin.transferTo(0, size, fcout);

        fcout.close();
        fcin.close();
        outputStream.close();
        inputStream.close();
//        InputStream in = new FileInputStream(inFileName);
//        OutputStream out = new FileOutputStream(outFileName);
//
//        // Copy the bits from instream to outstream
//        byte[] buf = new byte[1024];
//        int len;
//        while ((len = in.read(buf)) > 0) {
//            out.write(buf, 0, len);
//        }
//        in.close();
//        out.close();
    }
    public static void Toast(Context context , String string){
        if(context==null || string==null) return;
        Toast.makeText(context,string,Toast.LENGTH_SHORT).show();
    }
    public static void dialog(Context context, String title, String content){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        builder.setTitle(title).setMessage(content).setCancelable(true)
                .setPositiveButton("확인",null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    public static void downKeyboard(Context context, EditText editText) {

        InputMethodManager mInputMethodManager = (InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE);

        mInputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);

    }

    public static void renameFile(String prePath, String proPath) {
        File filePre = new File(prePath);

        File fileNow = new File(proPath);
        filePre.renameTo(fileNow);
    }

}
