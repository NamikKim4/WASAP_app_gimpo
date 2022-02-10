package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;

/**
 * Created by jeon on 2016-07-17.
 */
public class DbUser extends  DbHelper{
    private static final String table = "User";
    private static final String [] columns = {
            "CODE", "PASSWORD", "NAME", "GUBUN","NABGIDATE"};
    private String CODE; //코드
    private String PASSWORD; //비밀번호
    private String NAME; //이름
    private String GUBUN; // 00: DB 강제복사, 01:DB 업데이트, 02: DB내보내기.

    public static DbUser dbUser;

    public DbUser(Context context) {
        super(context);
    }

    public static DbUser getInstance(Context context) {
        if(dbUser == null){
            dbUser = new DbUser(context);
        }
        return dbUser;
    }

    /**
     * 로그인 성공여부 ( true: 성공, false: 실패)
     * @param id
     * @param pw
     * @return
     */
    public boolean isLogin(String id, String pw)  throws Exception{
        Cursor cursor = db.rawQuery("SELECT  * FROM User where NAME = '"+id+"' and PASSWORD = '" + pw + "'", null);
        if(cursor != null && cursor.moveToFirst()){
            return true;
        }else{
            return false;
        }
    }

    public boolean isPassword(String pw)  throws Exception{
        Cursor cursor = db.rawQuery("SELECT  * FROM User where PASSWORD = '" + pw + "'", null);
        if(cursor != null && cursor.moveToFirst()){
            return true;
        }else{
            return false;
        }
    }

    public String  getDate(){
        Cursor cursor = db.rawQuery("SELECT   NABGIDATE  FROM User", null);
        if(cursor != null && cursor.moveToFirst()){
            return cursor.getString(0);
        }else{
            return "";
        }

    }
    public int getCount(){
        Cursor cursor = db.rawQuery("SELECT  * FROM User", null);
        if(cursor != null && cursor.moveToFirst()){
            return cursor.getCount();
        }else{
            return 0;
        }
    }
    public String getName(){
        Cursor cursor = db.rawQuery("SELECT   NAME  FROM User", null);
        if(cursor != null && cursor.moveToFirst()){
            return cursor.getString(0);
        }else{
            return "";
        }
    }
    /**
     * 내보내기 상태로 변경.
     */
    public void exportGUBUN(){
        try{
            String sql = "update " + table + " set  GUBUN = '02'";
            db.execSQL(sql);
        }catch (Exception e){
        }
    }



}
