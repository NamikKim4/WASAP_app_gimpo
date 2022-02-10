package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import kr.wasap.efos.company.JLog;
import kr.wasap.efos.dao.SuHistoryDAO;

/**
 * Created by jeon on 2016-07-17.
 */
public class DbSuHistory extends  DbHelper{
    public static final String table = "SuHistory";

    public static DbSuHistory SuHistory;

    public DbSuHistory(Context context) {
        super(context);
    }

    public static DbSuHistory getInstance(Context context)
    {
        if(SuHistory == null)
        {
            SuHistory = new DbSuHistory(context);
        }
        return SuHistory;
    }

    public List<SuHistoryDAO> getSUYAll(String SUY)
    {
        try
        {
            //20170103 수납금액 추가
            Cursor cursor = db.rawQuery("SELECT SuNo,  AppointDay,  CheckDay,  GumCode,  JiChim, UseQty" +
                                        "  FROM SuHistory where SuNo = '"+SUY+"' ORDER BY AppointDay DESC" , null);
            if(cursor != null && cursor.moveToFirst()){
                ArrayList<SuHistoryDAO> array = new ArrayList<SuHistoryDAO>();
                do
                {
                    array.add( new SuHistoryDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),
                            cursor.getString(4),cursor.getString(5)));
                }
                while (cursor.moveToNext());
                if(cursor!=null){cursor.close();}
                return array;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {///
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new ArrayList<SuHistoryDAO>();
    }

    public List<SuHistoryDAO> getSUY3Month(String SUY)
    {
        try{
            int i=0;
            //20170103 수납금액 추가
            Cursor cursor = db.rawQuery("SELECT SuNo,  AppointDay,  CheckDay,  GumCode,  Jichim, UseQty " +
                    "  FROM SuHistory where SuNo = '"+SUY+"' ORDER BY AppointDay DESC" , null);

            if(cursor != null && cursor.moveToFirst())
            {
                ArrayList<SuHistoryDAO> array = new ArrayList<SuHistoryDAO>();
                do
                {
                    array.add( new SuHistoryDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),
                            cursor.getString(4),cursor.getString(5)));
                i++;
                }
                while (cursor.moveToNext() && i<3);
                if(cursor!=null){cursor.close();}
                return array;
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {///
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new ArrayList<SuHistoryDAO>();
    }


    public long updatePrev(String SUY_NO, String GUMYYMM, String prevJichim, String prevUseQty)
    {
        try{
            String sql = "update Suhistory set JiChim = '"+prevJichim+" ', UseQty  ='"+prevUseQty+" ' where AppointDay = '"+GUMYYMM+"' and SuNo = '"+SUY_NO+"' ";

            db.execSQL(sql);
            return 1;
        }
        catch (Exception e){
            return 0;
        }


    }

    public long Suhistorydelete(String SUY, String GUMYYMM){
        try
        {
            String sql = "DELETE FROM SuHistory where SuNo = "+SUY + " and  AppointDay = " + GUMYYMM ;
            db.execSQL(sql);
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

}
