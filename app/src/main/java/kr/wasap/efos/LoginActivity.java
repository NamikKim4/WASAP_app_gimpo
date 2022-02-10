package kr.wasap.efos;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.content.ContextCompat;
import android.support.v4.os.EnvironmentCompat;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.company.UserConfigData;
import kr.wasap.efos.db.DbHelper;
import kr.wasap.efos.db.DbUser;

/**
 * Created by jeon on 2016-07-15.
 */
public class LoginActivity extends Activity
{
    private Context context;

    private EditText inputID, inputPW;
    private Button btnLogin;


    @TargetApi(Build.VERSION_CODES.KITKAT)
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        context = this;

        inputID = (EditText) findViewById(R.id.inputID);
        inputPW = (EditText) findViewById(R.id.inputPW);

        btnLogin = (Button) findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO DB로 로그인.
                if(inputID.getText().toString().isEmpty())
                {
                    JHelper.Toast(context,"아이디를 확인하세요.");
                }
                else if(inputPW.getText().toString().isEmpty()){
                    JHelper.Toast(context,"비밀번호를를 확인하세요.");
                }

                boolean result = false;
                try
                {
                    result = DbUser.getInstance(context).isLogin(inputID.getText().toString(),inputPW.getText().toString());
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                    JHelper.Toast(context,"자료정보가 존재 하지 않습니다. 자료를복사해주세요.\n경로 : "+Config.BACKUP_DB_INPUT_PATH());
                    return;
                }
                if(DbUser.getInstance(context).getCount()==0)
                {
                    JHelper.Toast(context,"사용자 정보가 입력되지 않았습니다. 문의하시기 바랍니다.");
                }
                else if(result)
                {
                    goLogin();
                }
                else
                {
                    JHelper.Toast(context,"아이디 혹은 비밀번호가 일치하지 않습니다.");
                }
            }
        });

        if(UserConfigData.getInstance(context).isFirst())
        {
            addShortcut(context);
        }
        setupPermission();

        createDir();

        goDBCheck();

        NameSet();
    }

    private void NameSet()
    {
        File data = Environment.getDataDirectory();
        String currentDBPath = "//data//" + JHelper.getPackageName(context)
                + "//databases//" + DbHelper._DB_NAME;

        File currentDB = new File(data, currentDBPath);

        boolean isTable = DbHelper.getInstance(context).isTable();
        if(isTable)
        {
            String _name;
            _name = DbUser.getInstance(context).getName();

            inputID.setText(_name);
            inputPW.requestFocus();
        }

    }

    private void addShortcut(Context context) {
        UserConfigData.getInstance(context).setFirst(false);
        Intent shortcutIntent = new Intent(Intent.ACTION_MAIN);
        shortcutIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        shortcutIntent.setClassName(context, getClass().getName());
        shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

        Intent intent = new Intent();
        intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
        intent.putExtra(Intent.EXTRA_SHORTCUT_NAME,
                getResources().getString(R.string.app_name));
        intent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                Intent.ShortcutIconResource.fromContext(context,
                        R.drawable.ico));
        intent.putExtra("duplicate", false);
        intent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");

        sendBroadcast(intent);
    }

    private void goLogin()
    {
        DbHelper.getInstance(context).ColumnAdd();

        finish();
        startActivity(new Intent(context,MenuActivity.class));
    }
    private void setupPermission()
    {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.BLUETOOTH_ADMIN) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_ADMIN},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},0);
            }
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_WIFI_STATE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.ACCESS_WIFI_STATE},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.CHANGE_WIFI_STATE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.CHANGE_WIFI_STATE},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.CHANGE_NETWORK_STATE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.CHANGE_NETWORK_STATE},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_NETWORK_STATE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.ACCESS_NETWORK_STATE},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.INTERNET) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.INTERNET},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.INSTALL_SHORTCUT) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.INSTALL_SHORTCUT},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.DELETE_PACKAGES) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.DELETE_PACKAGES},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.CAMERA},0);
            }
            if(ContextCompat.checkSelfPermission(this,Manifest.permission.VIBRATE) == PackageManager.PERMISSION_DENIED)
            {
                requestPermissions(new String[]{Manifest.permission.VIBRATE},0);
            }
        }
    }
    /**
     * DB 업데이트 확인.
     */
    private void goDBCheck()
    {
        File dir = new File(Config.BACKUP_DB_INPUT_PATH());
        boolean isTable = DbHelper.getInstance(context).isTable();
        if(dir.exists()){
            final AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setTitle("자료 복사");
            if(!isTable){
                alert.setMessage("새로운 자료가 있습니다.");
            }else {
                alert.setMessage("새로운 자료가 있습니다. 기존 자료를 백업하시려면 '예'를 눌러주세요.");
            }
            final boolean finalIsTable = isTable;
            alert.setPositiveButton("예", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if(finalIsTable) {

                        File data = Environment.getDataDirectory();

                        String currentDBPath = "//data//" + JHelper.getPackageName(context)
                                + "//databases//" + DbHelper._DB_NAME;

                        File currentDB = new File(data, currentDBPath);

                        File backUpDB = new File(Config.path2, "/backups");
                        if (!backUpDB.exists()) {
                            backUpDB.mkdirs();
                        }
                        File backupDB = new File(backUpDB, String.valueOf("WASAP-" + Helper.getSystemCurrentday3() + ".sqlite"));
                        try {
                            backupDB.createNewFile();
                        } catch (IOException e) {
                            e.printStackTrace();
                            showError();
                            return;
                        }
                        try {
                            JHelper.fileCopy(currentDB, backupDB);

                          //  NameSet();
//                            finish();
//                            startActivity(new Intent(context,LoginActivity.class));
                        } catch (IOException e) {
                            e.printStackTrace();
                            showError();
                            return;
                        }
                        //JHelper.Toast(context, Config.BACKUP_DB_OUTPUT_PATH() + " 경로에 저장되었습니다.");
                        JHelper.Toast(context, backupDB + " 경로에 저장되었습니다.");
                    }

                   if(!DbHelper.importDB(context)){
                       showError();
                   }
                    finish();
                    startActivity(new Intent(context, LoginActivity.class));
                }
            });
            alert.setNegativeButton("아니오", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if(!DbHelper.importDB(context)){
                        showError();
                    }
                    finish();
                    startActivity(new Intent(context, LoginActivity.class));

                }
            });
            alert.show();
        }

        DbHelper.getInstance(context).close();//20161108

    }

    private void showError(){
        JHelper.dialog(context,"SD Card Error","SD 카드 마운트가 올바르지 않습니다.");
    }


    private void createDir()
    {
        File rootFile =  new File(Config.path);
        if(!rootFile.exists()){
            rootFile.mkdirs();
        }

        String [] fname = {"/input", "/output", "/picture","/camera", "/sign", "/backups", "/temp" };

        for(int i=0; i<fname.length; i++){
            rootFile =  new File(Config.path, fname[i]);
            if(!rootFile.exists()){
                rootFile.mkdirs();
            }
        }

        Log.d("moon", "VERSION : " + Build.VERSION.SDK_INT);
        String sdPath = getExternalStorageDirectories().toString();
        if(Build.VERSION.SDK_INT == Build.VERSION_CODES.M) //PM80 : 23 //PM45 : 25
        {
            sdPath  = "//storage//sdcard1//Android//data";
        }

        //sdcard에 패키지명 폴더 생성
        //rootFile =  new File(Environment.getExternalStorageDirectory().getAbsolutePath() +"/"+ JHelper.getPackageName(this));
        rootFile =  new File(sdPath +"/"+ JHelper.getPackageName(this));
        if(!rootFile.exists()){
            rootFile.mkdirs();
        }

        //rootFile =  new File(Environment.getExternalStorageDirectory().getAbsolutePath() +"/"+  JHelper.getPackageName(this), "/backup");
        rootFile =  new File(sdPath +"/"+  JHelper.getPackageName(this), "/backup");
        try {
            if (!rootFile.exists()) {
                rootFile.mkdirs();
                Log.d("moon", "rootFile : " + rootFile);
            }
        }catch (Exception e)
        {
            e.getMessage();
        }
    }


    /* returns external storage paths (directory of external memory card) as array of Strings */
    public String[] getExternalStorageDirectories() {
        List<String> results = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
//Method 1 for KitKat & above
            File[] externalDirs = getExternalFilesDirs(null);
            for (File file : externalDirs) {
                if(file != null) {
                    String path = file.getPath().split("/Android")[0];
                    boolean addPath = false;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        addPath = Environment.isExternalStorageRemovable(file);
                    } else {
                        addPath = Environment.MEDIA_MOUNTED.equals(EnvironmentCompat.getStorageState(file));
                    }
                    if (addPath) {
                        results.add(path);
                    }
                }
            }
        }
        if(results.isEmpty()) { //Method 2 for all versions
// better variation of: http://stackoverflow.com/a/40123073/5002496
            String output = "";
            try {
                final Process process = new ProcessBuilder().command("mount | grep /dev/block/vold") .redirectErrorStream(true).start();
                process.waitFor();
                final InputStream is = process.getInputStream();
                final byte[] buffer = new byte[1024];
                while (is.read(buffer) != -1) {
                    output = output + new String(buffer);
                }
                is.close();
            } catch (final Exception e) {
                e.printStackTrace();
            }
            if(!output.trim().isEmpty()) {
                String devicePoints[] = output.split("\n");
                for(String voldPoint: devicePoints) {
                    results.add(voldPoint.split(" ")[2]);
                }
            }
        }
//Below few lines is to remove paths which may not be external memory card, like OTG (feel free to comment them out)
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (int i = 0; i < results.size(); i++) {
                if (!results.get(i).toLowerCase().matches(".*[0-9a-f]{4}[-][0-9a-f]{4}")) {
                    //Log.d(LOG_TAG, results.get(i) + " might not be extSDcard");
                    results.remove(i--);
                }
            }
        } else {
            for (int i = 0; i < results.size(); i++) {
                if (!results.get(i).toLowerCase().contains("ext") && !results.get(i).toLowerCase().contains("sdcard")) {
                    //Log.d(LOG_TAG, results.get(i)+" might not be extSDcard");
                    results.remove(i--);
                }
            }
        }
        String[] storageDirectories = new String[results.size()];
        for(int i=0; i<results.size(); ++i) storageDirectories[i] = results.get(i);

        Log.d("moon", "storageDirectories : " + storageDirectories);
        return storageDirectories;
    }

}
