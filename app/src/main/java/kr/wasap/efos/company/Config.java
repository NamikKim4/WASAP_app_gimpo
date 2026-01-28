package kr.wasap.efos.company;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.SoundPool;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;

import kr.wasap.efos.R;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.db.DbHelper;

/**
 * Created by jeon on 2016-07-15.
 */
public class Config {
    public static final boolean isRelease = false ;

    public static int style = 15;
    public static final int   [] styles     = {21,19,17,15,13,11};
    public static final String[] styleTexts = {"크게"     , "보통"        , "작게"       , "가장 작게"     };

    public static final String[] alState = {"전체"     , "완료"        , "미검"    ,"메모"   ,  "영상", "AS", "체납", "증감","카메라"  }; //20190207
    public static final String[] MeterLocState = {"", "정문 좌측", "정문 우측", "정문 중간 우측", "정문 중간 좌측", "정문 후미 좌측", "정문 후미 중간", "정문 후미 우측"  }; //계량기상용구
    public static final String[] MemoState = {"", "업종 변경", "구경 변경", "기물번호 변경", "사용량과다 누수의심 고지", "부재시 사용량과다 누수의심 메모 부착", "부재로인한 미검침메모 부착", "동파안내", "체납단수안내문 부착"  }; //메모상용구
    public static final String[] InjSayuState = {"","계기 고장 3개월 평균","부재(접근불가)","계기위 물건적재, 주차 등","기타", "주차 또는 물건적재", "검침시스템 오류", "부재" }; //인정사유상용구

    public static final String[] UPCODE = {"",         "01",   "02",   "03",     "08"}; //업종코드
    public static final String[] UPCODE_NAME = {"", "가정용","일반용","욕탕용", "혼합용"}; //업종

    public static final String[] HUPCODE = {"",          "21",   "22",     "23",     "28"}; //업종코드
    public static final String[] HUPCODE_NAME = {"", "가정용", "일반용", "욕탕용", "혼합용"}; //업종

    public static final String[] sizeCodeKeyList = {  "01",  "02",  "03",  "04",   "05",  "06",  "07",  "08",    "09",  "10",  "11"}; //구경코드
    public static final String[] sizeCodeNameList = {"13mm", "20mm","25mm","40mm","50mm","75mm","100mm","150mm","200mm","250mm","32mm"}; //mm

    public static final String[] asCode = {"00", "01" ,"02","03","04","05","06","07","08","09"   };
    public static final String[] asCodeName = {"정상", "번호오입력" ,"통신정지","통신안됨","영상불량","계량기교체","임의탈착","검침기파손","단자함파손","케이블단선"   };

    public static final String path = Environment.getExternalStorageDirectory()+"/WASAP/";
   // public static final String path = "/storage/sdcard1/Android/data/kr.wasap.mir.chuncheon/";
    public static final String path2 = Environment.getExternalStorageDirectory()+"/WASAP";
    // public static final String path = "/sdcard/WASAP/input/";

    public static SearchDAO searchDAO;
    private static File sBaseDir = null; // /sdcard/Android/data/<pkg>/files

    /** 앱 전용 외부 디렉터리 루트 확보 (A10+) */
    public static void ensureAppExternalBase(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            File base = ctx.getExternalFilesDir(null);
            if (base != null && !base.exists()) {
                //noinspection ResultOfMethodCallIgnored
                base.mkdirs();
            }
            sBaseDir = base;
        }
    }

    /** WASAP 최상위 폴더 객체 */
    public static File getBaseDir() {
        if (sBaseDir != null) {
            return new File(sBaseDir, "WASAP");
        }
        // Q 미만 또는 ensureAppExternalBase 미호출 시 레거시 경로 사용
        return new File(path);
    }

    /** 외부에서 경로 문자열이 필요할 때(호환 편의용) */
    public static String getBasePath() {
        return getBaseDir().getPath();
    }

    /** 하위 디렉터리 File 접근자(게터) */
    public static File getInputDir()   { return new File(getBaseDir(), "input"); }
    public static File getOutputDir()  { return new File(getBaseDir(), "output"); }
    public static File getPictureDir() { return new File(getBaseDir(), "picture"); }
    public static File getCameraDir()  { return new File(getBaseDir(), "camera"); }
    public static File getSignDir()    { return new File(getBaseDir(), "sign"); }
    public static File getBackupsDir() { return new File(getBaseDir(), "backups"); }
    public static File getConsumedDir(){ return new File(getBaseDir(), "consumed"); }
    public static File getAutoBackupDir() { return new File(getBaseDir(), "autobackup"); }
    public static File getMeterPhotoDir() { return new File(getBaseDir(), "meterphoto"); }     // ✅ 20260122 지침사진 폴더 추가

    /** 로그인 진입 시 한 번 호출해서 7개 하위 폴더를 모두 생성 */
//    public static void ensureAllWASAPFolders(Context ctx) {
//        // A10+일 경우 앱 전용 루트 먼저 만들어 둠
//        ensureAppExternalBase(ctx);
//
//        // 최상위
//        File base = getBaseDir();
//        if (!base.exists()) base.mkdirs();
//
//        // 하위 7개
//        File[] children = new File[] {
//                getInputDir(), getOutputDir(), getPictureDir(), getCameraDir(),
//                getSignDir(), getBackupsDir(), getConsumedDir(), getAutoBackupDir(), getMeterPhotoDir()
//        };
//        for (File f : children) {
//            if (!f.exists()) {
//                //noinspection ResultOfMethodCallIgnored
//                f.mkdirs();
//            }
//        }
//    }


// ✅ 폴더 생성 디버깅 추가(2026-01-28)
// 로그인 시작 시 /Android/data/<pkg>/files/WASAP 아래 하위폴더가 생성되지 않는 현상 확인.
// mkdirs() 성공/실패 및 parent 상태를 로그로 출력해 실패 원인을 빠르게 특정하기 위함.
    public static void ensureAllWASAPFolders(Context ctx) {
        ensureAppExternalBase(ctx);

        File base = getBaseDir();
        if (!base.exists()) {
            boolean ok = base.mkdirs();
            Log.e("WASAP_DIR", "mkdir base ok=" + ok + " path=" + base.getAbsolutePath());
        } else {
            Log.e("WASAP_DIR", "base exists path=" + base.getAbsolutePath()
                    + " isDir=" + base.isDirectory() + " canWrite=" + base.canWrite());
        }

        File[] children = new File[] {
                getInputDir(), getOutputDir(), getPictureDir(), getCameraDir(),
                getSignDir(), getBackupsDir(), getConsumedDir(), getAutoBackupDir(), getMeterPhotoDir()
        };

        for (File f : children) {
            if (f.exists()) {
                Log.e("WASAP_DIR", "exists " + f.getName() + " isDir=" + f.isDirectory());
                continue;
            }

            boolean ok = f.mkdirs();
            Log.e("WASAP_DIR", "mkdir " + f.getName() + " ok=" + ok + " path=" + f.getAbsolutePath());

            // ✅ 실패하면 “왜 실패했는지” 제일 흔한 원인 찍기
            if (!ok) {
                File parent = f.getParentFile();
                Log.e("WASAP_DIR", "FAIL " + f.getName()
                        + " parentExists=" + (parent != null && parent.exists())
                        + " parentIsDir=" + (parent != null && parent.isDirectory())
                        + " parentCanWrite=" + (parent != null && parent.canWrite()));
            }
        }
    }

    @SuppressLint("SdCardPath")
    public static String BACKUP_DB_INPUT_PATH() {
        return new File(getInputDir(), DbHelper._DB_NAME).getPath();
    }
    public static String BACKUP_DB_OUTPUT_PATH() {
        return new File(getOutputDir(), DbHelper._DB_NAME).getPath();
    }
    public static String getPicturePath() { return getPictureDir().getPath(); }
    public static String getCameraPath()  { return getCameraDir().getPath(); }
    public static String getSignPath()    { return getSignDir().getPath(); }


    //✅20251105 autoBackup 폴더 추가
    public static String getAutoBackupPath() {
        File rootFile = new File(path, "/autobackup");
        if (!rootFile.exists()) {
            rootFile.mkdirs();
        }
        return rootFile.getPath();
    }
//    // ✅ 20260122 지침사진 폴더 추가
//    public static String getMeterPhotoPath() {
//        File rootFile = new File(path, "/meterphoto"); // 폴더명은 원하는대로
//        if (!rootFile.exists()) {
//            rootFile.mkdirs();
//        }
//        return rootFile.getPath();
//    }
    public static Bitmap urlToBitmap(String uri){
        FileInputStream  fis = null;
        try {
            fis = new FileInputStream(uri);
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            return  BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Exception e) {
        } finally {
            if(fis!=null) {
                try {
                    fis.close();
                } catch (Exception e) {
                }
            }
        }
        return null;
    }

//20161108 //상수 하수 따로
    public static String getUpJong(String UPJONG, Boolean sang){
        if(sang) {
            for (int i = 0; i < UPCODE_NAME.length; i++)
            {
                if (UPJONG.equals(UPCODE[i])) { return UPCODE_NAME[i]; }
            }
        } else {
            for (int i = 0; i < HUPCODE_NAME.length; i++)
            {
                if (UPJONG.equals(HUPCODE[i])) { return HUPCODE_NAME[i]; }
            }
        }
        return "";
    }

    public static String getGUCD(String MET_GUCD){
        for(int i = 0 ;i < sizeCodeNameList.length;i++){
            if(MET_GUCD.equals(sizeCodeKeyList[i])){
                return sizeCodeNameList[i];
            }
        }
        return "";
    }

    //public static SoundPool pool;
    public static int numSound;
    public static int[] numSoundId= new int[] {
            R.raw.zero, R.raw.one, R.raw.two, R.raw.three, R.raw.four, R.raw.five, R.raw.six, R.raw.seven, R.raw.eight, R.raw.nine};

    //숫자음 출력
    public static void showSound(Context context, int num, SoundPool pool ){

        //pool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        numSound = pool.load(context, numSoundId[num], 1);

//        pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener(){
//            @Override
//            public void onLoadComplete(SoundPool pool, int sampleId, int status){
//                pool.play(numSound, 1,1,1,0,1);
//            }
//        });


        pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                soundPool.play(numSound, 1f, 1f, 0, 0, 1f);
            }
        });
        // pool.play(numSound, 1,1,1,0,1);
    }

}
