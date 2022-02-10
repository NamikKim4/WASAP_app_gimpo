package kr.wasap.efos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;
import android.util.Log;

import java.io.File;

import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.company.JLog;


public class DbExHelper extends SQLiteOpenHelper {

    public static DbExHelper dbExHelper;


    public static DbExHelper getInstance(Context context) {
        if(dbExHelper == null){
            dbExHelper = new DbExHelper(context);
        }
        return dbExHelper;
    }


    public static SQLiteDatabase db, mainDB;
    private Context mContext;

    public DbExHelper(Context context) {
        super(context, "dump_"+DbHelper._DB_NAME, null, 1);
        if (db == null||!db.isOpen())
            db = getWritableDatabase();



        mContext = context;
    }
    public SQLiteDatabase getDb(){
        return db;
    }

    public String getGubun(){
        Cursor cursor = db.rawQuery("SELECT  GUBUN FROM User", null);
        if(cursor != null && cursor.moveToFirst()){
            return cursor.getString(0);
        }else{
            return "";
        }
    }

    @Override
    public void finalize() throws Throwable {
        close();
        super.finalize();

    }

    @Override
    public synchronized void close() {
        if (db != null && db.isOpen()) {
            db.close();
            db = null;
        }
        super.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }


    /**
     * 외부로 온  DB가 업데이트를 해야하는 상황인겨우 (없는 칼럼은 insert);
     */
    //20170213
    //갱신(구분 01)DB에 현재DB의 당월검침정보, 메모 등 당월입력한 데이터를 업데이트 하기
    //갱신DB의 구분을 00으로 변경하여 사용하기.
    //main : 갱신(01)DB(새로운DB)
    //oldDB : 사용중이던 DB
    public void update(String oldDB) {
        //TODO 업데이트시 user 테이블은 어떻게 ?
        //mainDB = DbHelper.getInstance(mContext).getDb();
        db.execSQL("ATTACH DATABASE ? AS oldDB", new String[] {oldDB});
        //db.beginTransaction();
        //updateInjCode();
        //updateSuChenap();
        //updateSuHistory();
        //updateSuMemo();
        updateSuinfo();
        db.execSQL("update main.User set GUBUN = '00'");
        //db.endTransaction();

        try {

            File cDB = new File(oldDB);

            File data = new File(Environment.getDataDirectory(), "//data//" + JHelper.getPackageName(mContext)
                    + "//databases//");

            File mDB = new File(data, "dump_" + DbHelper._DB_NAME);

            JHelper.fileCopy(mDB, cDB);
        }catch (Exception e){

        }
    }

    public void updateInjCode(){
        Cursor cursor = db.rawQuery("SELECT * FROM "+DbInjCode.table, null);
        ContentValues cv = new ContentValues();
        if(cursor != null && cursor.moveToFirst()){
            do{
            for(int i = 0 ;i<cursor.getColumnCount();i++){
                cv.put(cursor.getColumnName(i),cursor.getString(i));
            }
                mainDB.insertWithOnConflict(DbInjCode.table,null,cv,SQLiteDatabase.CONFLICT_REPLACE);
            }while (cursor.moveToNext());

        }
        if(cursor!=null){cursor.close();}
    }
    public void updateSuChenap(){

        Cursor cursor = db.rawQuery("SELECT * FROM "+DbSuChenap.table, null);
        ContentValues cv = new ContentValues();
        if(cursor != null && cursor.moveToFirst()){
            do{
            for(int i = 0 ;i<cursor.getColumnCount();i++){
                cv.put(cursor.getColumnName(i),cursor.getString(i));
            }

                mainDB.insertWithOnConflict(DbSuChenap.table,null,cv,SQLiteDatabase.CONFLICT_REPLACE);
                //db2.setTransactionSuccessful();
            }while (cursor.moveToNext());

        }

        if(cursor!=null){cursor.close();}
    }
    public void updateSuHistory(){

        Cursor cursor = db.rawQuery("SELECT * FROM "+DbSuHistory.table, null);
        ContentValues cv = new ContentValues();
        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    for (int i = 0; i < cursor.getColumnCount(); i++) {
                        cv.put(cursor.getColumnName(i), cursor.getString(i));
                    }

                    mainDB.insertWithOnConflict(DbSuHistory.table, null, cv, SQLiteDatabase.CONFLICT_REPLACE);

                    // db2.setTransactionSuccessful();

                } while (cursor.moveToNext());
            }
        }catch (SQLException e){
            Log.d("DbExHelper", "updateSuHistory : "+ e.toString());
        }finally {

        }

        if(cursor!=null){cursor.close();}
    }
    public void updateSuMemo(){
        Cursor cursor = db.rawQuery("SELECT * FROM "+DbSuMemo.table, null);
        ContentValues cv = new ContentValues();
        if(cursor != null && cursor.moveToFirst()){
            do{
            for(int i = 0 ;i<cursor.getColumnCount();i++){
                cv.put(cursor.getColumnName(i),cursor.getString(i));
            }
            DbHelper.getInstance(mContext).getDb().insertWithOnConflict(DbSuMemo.table,null,cv,SQLiteDatabase.CONFLICT_REPLACE);
        }while (cursor.moveToNext());
        }
        if(cursor!=null){cursor.close();}
    }

    public void updateSuinfo(){
        db.execSQL("update SuInfo set GUMDATE = (select GUMDATE from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "JICHIM = (select JICHIM from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "USED = (select USED from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "GUMCODE = (select GUMCODE from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "OMRCODE = (select OMRCODE from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "THISMEMO = (select THISMEMO from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "MEMOYN = (select MEMOYN from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "GUMYN = (select GUMYN from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "GumSunro = (select GumSunro from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "MeterLoc = (select MeterLoc from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "JeonGamYN = (select JeonGamYN from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "ImageYN = (select ImageYN from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO), "
                + "MeterLocYN = (select MeterLocYN from oldDB.SuInfo where oldDB.SuInfo.SUY_NO = main.SuInfo.SUY_NO) ");


        try{
            long total = 0;
            //앱에서는 전화번호를 변경하였고, 요금DB에서는 전화번호가 변경이 안 된 경우
            //oldDB의 SUY_TELNO로 업데이트 한다.
            Cursor cursor = db.rawQuery("SELECT o.SUY_NO, o.SUY_TELNO FROM main.SuInfo m, "
                                    + "(select * from oldDB.SuInfo where TelYN = 'Y') o "
                                    + "where o.SUY_NO = m.SUY_NO "
                                    + "and o.SUY_TELNO != m.SUY_TELNO "
                                    + "and o.PrevSuTel = m.SUY_TELNO ", null);
            if(cursor != null && cursor.moveToFirst()){
                do{

                    db.execSQL("update main.SuInfo set TELYN = 'Y', SUY_TELNO = '" + cursor.getString(1)
                    + "' where SUY_NO = '" + cursor.getString(0)+"'");

                }while (cursor.moveToNext());
            }
            if(cursor!=null){cursor.close();}

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }
//        Cursor cursor = db.rawQuery("SELECT * FROM "+DbSuinfo.table, null);
//        ContentValues cv = new ContentValues();
//        if(cursor != null && cursor.moveToFirst()){
//            do{
//                for(int i = 0 ;i<cursor.getColumnCount();i++){
//                    if(cursor.getColumnName(i).equals("GUMDATE")|| //업데이트 제외항목.
//                            cursor.getColumnName(i).equals("JICHIM")||
//                            cursor.getColumnName(i).equals("USED")||
//                            cursor.getColumnName(i).equals("GUMCODE")||
//                            cursor.getColumnName(i).equals("OMRCODE")||
//                            cursor.getColumnName(i).equals("THISMEMO")||
//                            cursor.getColumnName(i).equals("MEMOYN")||
//                            cursor.getColumnName(i).equals("GUMYN")
//                            || cursor.getColumnName(i).equals("MeterLoc")      //20161102 추가
//                            || cursor.getColumnName(i).equals("JeonGamYN")     //20161102 추가
//                            || cursor.getColumnName(i).equals("ImageYN")       //20161102 추가
//                            || cursor.getColumnName(i).equals("TelYN")         //20161102 추가
//                            || cursor.getColumnName(i).equals("MeterLocYN")) continue;  //20161102 추가
//                    cv.put(cursor.getColumnName(i),cursor.getString(i));
//                }
//
//                mainDB.insertWithOnConflict(DbSuinfo.table,null,cv,SQLiteDatabase.CONFLICT_REPLACE);
//               // db2.setTransactionSuccessful();
//            }while (cursor.moveToNext());
//        }
//
//        if(cursor!=null){cursor.close();}
    }
}
