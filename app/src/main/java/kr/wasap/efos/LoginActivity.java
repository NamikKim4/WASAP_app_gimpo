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
import androidx.core.content.ContextCompat;
import androidx.core.os.EnvironmentCompat;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

import kr.wasap.efos.company.AutoBackup;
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
        setContentView(R.layout.activity_login); // ★ 이거 없으면 findViewById 다 null

        Config.ensureAppExternalBase(this);
        Config.ensureAllWASAPFolders(this);

        context = this;

// ✅ 앱 실행 시 autobackup 폴더 미리 생성
        AutoBackup.initFolder(this);

        inputID = (EditText) findViewById(R.id.inputID);
        inputPW = (EditText) findViewById(R.id.inputPW);

        btnLogin = (Button) findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (inputID.getText().toString().isEmpty()) {
                    JHelper.Toast(context, "아이디를 확인하세요.");
                    return;
                }
                else if (inputPW.getText().toString().isEmpty()) {
                    JHelper.Toast(context, "비밀번호를를 확인하세요.");
                    return;
                }

                boolean result;
                try {
                    result = DbUser.getInstance(context).isLogin(
                            inputID.getText().toString(),
                            inputPW.getText().toString()
                    );
                }
                catch (Exception e) {
                    e.printStackTrace();
                    JHelper.Toast(context, "자료정보가 존재 하지 않습니다. 자료를복사해주세요.\n경로 : " +
                            Config.getInputDir().getAbsolutePath());
                    return;
                }
                if (DbUser.getInstance(context).getCount() == 0) {
                    JHelper.Toast(context, "사용자 정보가 입력되지 않았습니다. 문의하시기 바랍니다.");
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
        goDBCheck();
        NameSet();
    }

    private void NameSet() {
        boolean isTable = DbHelper.getInstance(context).isTable();
        if (isTable) {
            String _name = DbUser.getInstance(context).getName();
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
    private void setupPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_DENIED) {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH}, 0);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) == PackageManager.PERMISSION_DENIED) {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_ADMIN}, 0);
            }
            // 앱 전용 외부폴더(getExternalFilesDir) 사용은 권한이 필요없지만,
            // 레거시/호환을 위해 READ만 유지 (WRITE는 불필요)
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED) {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 0);
            }
        }
    }
    /**
     * DB 업데이트 확인.
     */
    private void goDBCheck() {
        boolean isTable = DbHelper.getInstance(context).isTable();

        if (!hasInputSqlite()) {
            DbHelper.getInstance(context).close();
            return;
        }

        final AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("자료 복사");
        if (!isTable) {
            alert.setMessage("새로운 자료가 있습니다.");
        } else {
            alert.setMessage("새로운 자료가 있습니다. 기존 자료를 백업하시려면 '예'를 눌러주세요.");
        }

        final boolean finalIsTable = isTable;
        alert.setPositiveButton("예", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {

                if (finalIsTable) {
                    // 기존 DB 백업
                    try {
                        File data = Environment.getDataDirectory();
                        String currentDBPath = "//data//" + JHelper.getPackageName(context)
                                + "//databases//" + DbHelper._DB_NAME;
                        File currentDB = new File(data, currentDBPath);

                        // ✅ 백업 폴더도 Config 기준
                        File backUpDBDir = Config.getBackupsDir();
                        if (!backUpDBDir.exists()) backUpDBDir.mkdirs();
                        File backupDB = new File(backUpDBDir, "WASAP-" + Helper.getSystemCurrentday() + ".sqlite");
                        if (!backupDB.exists()) backupDB.createNewFile();
                        JHelper.fileCopy(currentDB, backupDB);
                        JHelper.Toast(context, "백업 완료: " + backupDB.getAbsolutePath());
                    } catch (Exception e) {
                        e.printStackTrace();
                        JHelper.dialog(context, "백업 오류", e.getMessage());
                        // 백업 실패해도 신규 설치는 계속 진행
                    }
                }

                // 신규 자료 설치(직접 복사)
                if (!installDatabaseFromInput()) return;

                // 입력 파일 소비(삭제/이동)
                consumeInputFiles();

                // UI 갱신
                NameSet();
                JHelper.Toast(context, "자료가 반영되었습니다.");
            }
        });

        alert.setNegativeButton("아니오", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                // '아니오'여도 신규 자료는 설치(기존 동작 호환)
                if (!installDatabaseFromInput()) return;

                consumeInputFiles();
                NameSet();
                JHelper.Toast(context, "자료가 반영되었습니다.");
            }
        });

        alert.show();
        DbHelper.getInstance(context).close();
    }




    private void showError(){
        JHelper.dialog(context,"SD Card Error","SD 카드 마운트가 올바르지 않습니다.");
    }


    /** 입력 폴더 (/.../WASAP/input) */
    private File getInputDirLocal() {
        // Config가 보장한 트리를 그대로 신뢰
        File dir = Config.getInputDir();
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    /** 입력 폴더에 WASAP.sqlite가 있는지 */
    private boolean hasInputSqlite() {
        File dir = getInputDirLocal();
        File target = new File(dir, "WASAP.sqlite"); // 정확한 파일명
        return target.exists() && target.isFile();
    }

    /** 입력 폴더의 .sqlite 파일들 나열(진단용) */
    private File[] listInputSqlites() {
        File dir = getInputDirLocal();
        File[] cands = dir.listFiles((d, n) -> n != null && n.toLowerCase().endsWith(".sqlite"));
        return (cands == null) ? new File[0] : cands;
    }

    /** 입력 폴더에 있는 WASAP.sqlite를 앱 DB 경로로 직접 복사 설치 */
    private boolean installDatabaseFromInput() {
        File inputDir = getInputDirLocal();
        File src = new File(inputDir, "WASAP.sqlite");
        if (!src.exists()) {
            StringBuilder sb = new StringBuilder("입력 파일이 없습니다.\n폴더: ")
                    .append(inputDir.getAbsolutePath()).append("\n");
            for (File f : listInputSqlites()) {
                sb.append(" - ").append(f.getName()).append("\n");
            }
            JHelper.dialog(context, "입력 파일 없음", sb.toString());
            return false;
        }

        // 앱 DB 목적지 (예: /data/data/kr.wasap.efos/databases/wasap.sqlite)
        File dst = getDatabasePath(DbHelper._DB_NAME);
        File dstDir = dst.getParentFile();
        if (dstDir != null && !dstDir.exists()) dstDir.mkdirs();

        // DB 닫기
        try { DbHelper.getInstance(context).close(); } catch (Exception ignored) {}

        // 복사
        try {
            copyFile(src, dst);
        } catch (Exception e) {
            e.printStackTrace();
            JHelper.dialog(context, "복사 실패", "src: " + src.getAbsolutePath() +
                    "\n-> dst: " + dst.getAbsolutePath() + "\n" + e.getMessage());
            return false;
        }

        // 설치 후 간단 검증
        try {
            boolean ok = DbHelper.getInstance(context).isTable();
            if (!ok) {
                JHelper.dialog(context, "DB 검증 실패", "테이블을 확인할 수 없습니다. 파일이 손상되었을 수 있습니다.");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            JHelper.dialog(context, "DB 오픈 실패", e.getMessage());
            return false;
        }

        return true;
    }

    /** 파일 카피 유틸 (FileChannel) */
    private static void copyFile(File src, File dst) throws IOException {
        FileInputStream inStream = null;
        FileOutputStream outStream = null;
        FileChannel inChannel = null;
        FileChannel outChannel = null;
        try {
            inStream = new FileInputStream(src);
            outStream = new FileOutputStream(dst);
            inChannel = inStream.getChannel();
            outChannel = outStream.getChannel();
            long size = inChannel.size();
            long pos = 0;
            while (pos < size) {
                long transferred = inChannel.transferTo(pos, size - pos, outChannel);
                if (transferred <= 0) break;
                pos += transferred;
            }
        } finally {
            if (inChannel != null) try { inChannel.close(); } catch (Exception ignored) {}
            if (outChannel != null) try { outChannel.close(); } catch (Exception ignored) {}
            if (inStream != null) try { inStream.close(); } catch (Exception ignored) {}
            if (outStream != null) try { outStream.close(); } catch (Exception ignored) {}
        }
    }

    /** import 성공 후 입력 파일을 소비(삭제/이동) -> 반복 팝업 방지 */
    private void consumeInputFiles() {
        File dir = getInputDirLocal();
        File src = new File(dir, "WASAP.sqlite");
        boolean deleted = false;
        if (src.exists()) {
            try { deleted = src.delete(); } catch (Exception ignored) {}
        }
        if (!deleted && src.exists()) {
            try {
                File quarantine = Config.getConsumedDir();
                if (!quarantine.exists()) quarantine.mkdirs();
                //noinspection ResultOfMethodCallIgnored
                src.renameTo(new File(quarantine, src.getName() + ".done"));
            } catch (Exception ignored) {
            }
        }
    }



    private void createDir() //✅PM84는 Config.java에서 폴더생성함
    {
        File rootFile =  new File(Config.path);
        if(!rootFile.exists()){
            rootFile.mkdirs();
        }

        String [] fname = {"/input", "/output", "/picture","/camera", "/sign", "/backups", "/temp" ,"/meterphoto"};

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
