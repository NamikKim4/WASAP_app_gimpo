package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import kr.wasap.efos.company.JLog;
import kr.wasap.efos.dao.SuMemoDAO;

/**
 * Created by jeon on 2016-07-17.
 */
public class DbSuMemo extends  DbHelper
{
    public static final String table = "SuMemo";

    public static DbSuMemo dbSuMemo;

    public DbSuMemo(Context context) {
        super(context);
    }

    public static DbSuMemo getInstance(Context context)
    {
        if(dbSuMemo == null)
        {
            dbSuMemo = new DbSuMemo(context);
        }
        return dbSuMemo;
    }

    public SuMemoDAO getOne(String SUY_NO, String GUMYYMM)
    {
        try
        {
            Cursor cursor = db.rawQuery("SELECT  SuNo, GUMYYMM, MEMO FROM SuMemo where SuNo = '"+SUY_NO+"' and GUMYYMM = '" + GUMYYMM + "'", null);
            if(cursor != null && cursor.moveToFirst())
            {
                return new SuMemoDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2));
            }
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return new SuMemoDAO();
    }

    //20170104 메모리스트
    public List<SuMemoDAO> getSUYAll(String SUY)
    {
        try
        {
            Cursor cursor = db.rawQuery("SELECT SuNo, GUMYYMM, MEMO FROM SuMemo where SuNo = '"+SUY+"' ORDER BY GUMYYMM DESC" , null);
            if(cursor != null && cursor.moveToFirst())
            {
                ArrayList<SuMemoDAO> array = new ArrayList<SuMemoDAO>();
                do
                {
                    array.add( new SuMemoDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2)));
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
        return new ArrayList<SuMemoDAO>();
    }

    //20170105 없으면 insert 있으면 update
    public long InsertUpdateMemo(String SUY_NO, String GUMYYMM, String CONTENT)
    {
        try
        {
            CONTENT=CONTENT.replace("'","''");
            if(CONTENT.length() > 0)
            {
                String sql1 = "insert or ignore into SuMemo (SuNo,  GUMYYMM, MEMO) values ('" + SUY_NO + "',  '" + GUMYYMM + "', '" + CONTENT + "')";
                Log.d("memo", "memo sql1: " + sql1);
                db.execSQL(sql1);

                String sql = "update " + table + " set  MEMO = '" + CONTENT + "' where SuNo = '" + SUY_NO + "' and GUMYYMM = '" + GUMYYMM + "'";
                Log.d("memo", "memo sql: " + sql);
                db.execSQL(sql);
            }
            else
            { //메모내용없으면 삭제
                String sql = "delete from " + table +  " where SuNo = '" + SUY_NO + "' and GUMYYMM = '" + GUMYYMM + "'";
                Log.d("memo", "memo sql: " + sql);
                db.execSQL(sql);
            }
            return 1;
        }
        catch (Exception e)
        {
            return 0;
        }
    }

}
