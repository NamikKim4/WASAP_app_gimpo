package kr.wasap.efos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import kr.wasap.efos.company.JLog;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.dao.SuinfoListDAO;

/**
 * Created by userr on 16.12.13.
 */
public class DbSuinfo extends  DbHelper{
    public static DbSuinfo dbSuinfo ;
    public static DbSuinfo getInstance(Context context)
    {
        if(dbSuinfo == null)
        {
            dbSuinfo = new DbSuinfo(context);
        }
        return dbSuinfo;
    }




    public static final String table = "SuInfo";

    /**
     * 분구 코드 가져오기(중복제거)
     * @return
     */
    public ArrayList<String> getBunGuItem(){
        try{
            Cursor cursor = db.rawQuery("SELECT Bungu FROM Suinfo group by Bungu", null);
            if(cursor != null && cursor.moveToFirst()){
                ArrayList<String> item = new ArrayList<String>();
                do{
                    item.add(cursor.getString(0));
                }while (cursor.moveToNext());
                if(cursor!=null){cursor.close();}
                return item;
            }
            if(cursor!=null){cursor.close();}
        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new ArrayList<String>();
    }

    /**
     *  //완료개수 / 전체개수
     *  //20161207 전체수(완료수-미검수)
     * @return
     */
    public String getCount()
    {
        return getTotalCount() + "(" + getEndCount()+"-"+getMiGumCount() +")";
    }

    //20161207 조회조건에 해당하는 전체수(완료수-미검수)
    public String getCount(String whereqry){
        return getTotalCount(whereqry) + "(" + getEndCount(whereqry)+"-"+getMiGumCount(whereqry) +")";
    }

    public long getTotalCount()
    {
        try{
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo ", null);
            if(cursor != null && cursor.moveToFirst()){
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    //20161207 조회조건에 해당하는 전체 수용가 수
    public long getTotalCount(String whereqry)
    {
        try
        {
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo " + whereqry, null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}

        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    public long getEndCount()
    {
        try
        {
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo WHERE GumYN = 'Y'", null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    // 20161207 조회조건에 해당하는 검침완료 수
    public long getEndCount(String whereqry)
    {
        try
        {
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo " + whereqry + " and GumYN = 'Y' ", null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    //20161207 전체 수용가 중에 미검침 수
    public long getMiGumCount()
    {
        try
        {
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo WHERE GUMYN = 'N'", null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    // 20161207 조회조건에 해당하는 미검침 수
    public long getMiGumCount(String whereqry)
    {
        try
        {
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Suinfo " + whereqry + " and GumYN = 'N' ", null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return total;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0;
    }

    public String gumynCheck(String SUY)
    {
        String _YN ="N";
        try
        {
            Cursor cursor = db.rawQuery("Select GumYN from suinfo where SuNo = '"+SUY+"'",null);
            if(cursor != null && cursor.moveToFirst())
            {
                _YN = cursor.getString(0);
                if(cursor != null){cursor.close();}
                return _YN;
            }
            if(cursor != null) {cursor.close();}

        }
        catch (Exception e)
        {
        JLog.e(getClass().getSimpleName(),e.toString());
        }
      return _YN;
    }

    public SuinfoDAO getOne(String SUY_NO)
    {
                try
                {
                   /* Cursor cursor = db.rawQuery("SELECT *  FROM   Suinfo where SuNo = '"+SUY_NO+"'", null);*/
                    Cursor cursor = db.rawQuery("SELECT * FROM SuInfo where SuNo = '"+SUY_NO+"'", null);

                    if(cursor != null && cursor.moveToFirst()){
                        SuinfoDAO suinfoDAO =  new SuinfoDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),cursor.getString(4),cursor.getString(5),cursor.getString(6),cursor.getString(7),cursor.getString(8),cursor.getString(9),
                                cursor.getString(10),cursor.getString(11),cursor.getString(12),cursor.getString(13),cursor.getString(14),cursor.getString(15),cursor.getString(16),cursor.getString(17),cursor.getString(18),cursor.getString(19),
                                cursor.getString(20),cursor.getString(21),cursor.getString(22),cursor.getString(23),cursor.getString(24),cursor.getString(25),cursor.getString(26),cursor.getString(27),cursor.getString(28),cursor.getString(29),
                                cursor.getString(30),cursor.getString(31),cursor.getString(32),cursor.getString(33),cursor.getString(34),cursor.getString(35),cursor.getString(36),cursor.getString(37),cursor.getString(38),cursor.getString(39),
                                cursor.getString(40),cursor.getString(41),cursor.getString(42),cursor.getString(43),cursor.getString(44),cursor.getString(45),cursor.getString(46),cursor.getString(47),cursor.getString(48),cursor.getString(49),
                                cursor.getString(50),cursor.getString(51),cursor.getString(52),cursor.getString(53),cursor.getString(54),cursor.getString(55),cursor.getString(56),cursor.getString(57),cursor.getString(58),cursor.getString(59),
                                cursor.getString(60),cursor.getString(61),cursor.getString(62),cursor.getString(63),cursor.getString(64),cursor.getString(65),cursor.getString(66));


                        if(cursor!=null){cursor.close();}
                return suinfoDAO;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new SuinfoDAO();
    }



    //수용가정렬순서 있는 수용가리스트
    public ArrayList<SuinfoListDAO> getSuinfoList(String sql, String sortqry)
    {
        try
        {
            //20170103 검침코드 추가
            Cursor cursor = db.rawQuery("SELECT SuNo, SuName, SuAddr, SuTel, GumYN, GumDay, " +
                    " MemoYN,  Bungu, Memo, Sunro, GumCode, JojCode, " +
                    " OmrCode, ImageYN, RealDay, JaDon FROM Suinfo " +   sql + sortqry, null);

            if(cursor != null && cursor.moveToFirst())
            {
                ArrayList<SuinfoListDAO> array = new ArrayList<SuinfoListDAO>();
                do
                {
                    array.add( new SuinfoListDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),cursor.getString(4),cursor.getString(5)
                            ,cursor.getString(6),cursor.getString(7),cursor.getString(8),cursor.getString(9),cursor.getString(10),cursor.getString(11),cursor.getString(12)
                            ,cursor.getString(13),cursor.getString(14), cursor.getString(15)));
                }
                while (cursor.moveToNext());

                if(cursor!=null){ cursor.close(); }
                return array;
            }
            if(cursor!=null){cursor.close();}

        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new ArrayList<SuinfoListDAO>();
    }

    /**
     * true : 검침순로를 가지고 있는 리스트
     * false : 미지정 리스트
     * @return
     */
    public ArrayList<SuinfoListDAO> getSuinfoListGumSunro(boolean state)
    {
        try{
            //20170103 검침코드 추가
            Cursor cursor = db.rawQuery("SELECT SuNo, SuName, SuAddr, SuTel, GumYN, GumDay, " +
                    " MemoYN,  Bungu, Memo, Sunro, GumCode, JojCode, " +
                    " OmrCode, ImageYN, RealDay, JaDon FROM Suinfo"+(state?" WHERE TRIM(Sunro) NOT NULL ORDER BY Sunro ASC":""), null);
            if(cursor != null && cursor.moveToFirst()) {
                ArrayList<SuinfoListDAO> array = new ArrayList<SuinfoListDAO>();
                do
                {
                    array.add(new SuinfoListDAO(cursor.getString(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4),
                            cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9), cursor.getString(10),
                            cursor.getString(11), cursor.getString(12),cursor.getString(13),cursor.getString(14), cursor.getString(15)));
                }
                while (cursor.moveToNext());
                if (cursor != null)
                {
                    cursor.close();
                }
                return array;
            }
                if(cursor!=null){cursor.close();}

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new ArrayList<SuinfoListDAO>();
    }

    
    public DbSuinfo(Context context){  super(context);	}

    /**
     *
     * @param SUY_NO : 수용가번호
     * @param JICHIM : 당월지침
     * @param USED : 당월 사용량
     * @param GUMCODE : 당월 검침코드
     * @return
     */
    public long update(Context context, String SUY_NO, int JICHIM, int USED, String GUMCODE, String jeongamYN)
    {
        try{

            ContentValues values = new ContentValues();
            values.put("GumCode", GUMCODE);
            values.put("Jichim", JICHIM);
            values.put("UseQty", USED);
            values.put("GumYN", "Y");
            values.put("RealDay", getCurrentDate());// Helper.getCurrentMonthDay(context));
            values.put("RealTime", getCurrentDateTime().replace("-","").substring(8));
            values.put("JeonGamYN", jeongamYN);
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }

    /**
     * 검침취소
     */
    public long Suinfodelete(String SUY_NO)
    {
        try
        {
            ContentValues values = new ContentValues();
            values.put("GumCode", "");
            values.put("JiChim", "0");
            values.put("UseQty", "0");
            values.put("GumYN", "N");
            values.put("RealDay","");
            values.put("RealTime","");
            values.put("JeonGamYN", "N");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

    public long CameraY(String SUY_NO)
    {
        try{

            ContentValues values = new ContentValues();
            values.put("CamImgYN", "Y");
            //values.put("CameraTime",getCurrentDateTime().replace("-",""));
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }
    public long CameraN(String SUY_NO) // 24.07.15 추가
    {
        try{

            ContentValues values = new ContentValues();
            values.put("CamImgYN", "N");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }
    public String getCurrentDate()
    {
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd", Locale.KOREA);
        String strdate = df.format(new Date());

        return  strdate;
    }
    public String getCurrentDateTime()
    {
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd-HH-mm-ss", Locale.KOREA);
        String strdate = df.format(new Date());

        return  strdate;
    }



    public long updateMEMO(String SUY_NO, String THISMEMO){
        try{

            THISMEMO=THISMEMO.replace("'","''");

            ContentValues values = new ContentValues();
            values.put("Memo", THISMEMO);
            values.put("MemoYN", THISMEMO.length() > 0 ? "Y" : "N");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }

    //20161207 계량기위치 update
    public long updateMeterLoc(String SUY_NO, String THISMETERLOC)
    {
        try{

            THISMETERLOC=THISMETERLOC.replace("'","''");

            ContentValues values = new ContentValues();
            values.put("MeterWhere", THISMETERLOC);
            values.put("MeterYN", THISMETERLOC.length() > 0 ? "Y" : "N");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }

    //20161207 전화번호 update
    public long updateTel(String SUY_NO, String THISTEL){
        try{

            THISTEL=THISTEL.replace("'","''");

            ContentValues values = new ContentValues();
            values.put("Tel", THISTEL);
            values.put("TelYN", "Y");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }catch (Exception e){
            return 0;
        }
    }

    //20161208 AS코드 update
    public long updateAS(String SUY_NO, String OMRCODE)
    {
        try
        {
            ContentValues values = new ContentValues();
            values.put("OmrCode", OMRCODE);
            values.put("OmrCodeYN", (OMRCODE==""||OMRCODE=="00")?"N":"Y");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

    public long InjSayuUpdate(String SUY_NO, String txt, String YN)
    {
        try
        {
            ContentValues values = new ContentValues();
            values.put("CodeMemo", txt);
            values.put("CodeYN", YN);
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }


    public long updateImage(String SUY_NO, String ImageYN)
    {
        try{
            ContentValues values = new ContentValues();
            values.put("ImageYN", ImageYN);
            values.put("ImageSaveDate", ImageYN=="Y"? getCurrentDate(): "");
            values.put("ImageSaveTime", ImageYN=="Y"? getCurrentDateTime().replace("-","").substring(8): "");
            db.update(table, values, "SuNo=?", new String[]{SUY_NO});
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }



    /**
     * 검침순로 업데이트.
     * @param data  검침순로 리스트.
     * @return
     */
    public long updateGumsunro(ArrayList<SuinfoListDAO> data){
        try{
            String sql = "update " + table + " set  Sunro = NULL";
            db.execSQL(sql);
            db.beginTransaction();
            for(int i = 0 ;i <data.size();i++)
            {
                ContentValues values = new ContentValues();
                values.put("Sunro", String.valueOf(i+1));
                db.update(table, values, "SuNo=?", new String[]{data.get(i).getSUY_NO()});
            }
            db.setTransactionSuccessful();
            db.endTransaction();

            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

    public long updateGumsunro(String SUY_NO, String str){
        try{
                ContentValues values = new ContentValues();
                values.put("Sunro", str);
                db.update(table, values, "SuNo=?", new String[]{SUY_NO});

            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

}
