package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

import kr.wasap.efos.company.JLog;
import kr.wasap.efos.dao.SuChenapDAO;

/**
 * Created by jeon on 2016-07-17.
 */
public class DbSuChenap  extends  DbHelper{
    public static final String table = "SuChenap";

    public static DbSuChenap suChenap;


    public DbSuChenap(Context context) {
        super(context);
    }

    public static DbSuChenap getInstance(Context context)
    {
        if(suChenap == null)
        {
            suChenap = new DbSuChenap(context);
        }
        return suChenap;
    }


    public long getCount(){
        try{
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM SuChenap GROUP BY SuNo " , null);
            if(cursor != null && cursor.moveToFirst()){
                long  count = cursor.getLong(0);
                if(cursor!=null){cursor.close();}
                return count;
            }
            if(cursor!=null){cursor.close();}
        }catch (Exception e){///
            JLog.e(getClass().getSimpleName(),e.toString());
        }
        return 0l;
    }
    public List<SuChenapDAO> getSUYList(String SUY)
    {
        try
        {
            Cursor cursor = db.rawQuery("SELECT * FROM SuChenap where SuNo = '"+SUY+"' ORDER BY AppointDay DESC" , null);

            if(cursor != null && cursor.moveToFirst())
            {
                ArrayList<SuChenapDAO> array = new ArrayList<SuChenapDAO>();
                do
                {
                    array.add( new SuChenapDAO(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),cursor.getString(4))); //20161102 총체납금액 추가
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

        return new ArrayList<SuChenapDAO>();

    }

}
