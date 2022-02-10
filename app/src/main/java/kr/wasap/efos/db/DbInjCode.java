package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;

import java.util.List;

import kr.wasap.efos.company.JLog;

/**
 * Created by jeon on 2016-07-17.
 */
public class DbInjCode extends  DbHelper{
    public static final String table = "InjCode";
    public static final String [] columns = {
             "Code", "Codename"};

    public static DbInjCode dbSuinfo ;

    public DbInjCode(Context context) {
        super(context);
    }

    public static DbInjCode getInstance(Context context) {
        if(dbSuinfo == null){
            dbSuinfo = new DbInjCode(context);
        }
        return dbSuinfo;
    }
    public void getAll(List<String> readCodeValues, List<String> readCodeNames){
        try{
            Cursor cursor = db.rawQuery("SELECT Gubun, Code, CodeName FROM InjCode order by code asc", null);
            if(cursor != null && cursor.moveToFirst())
            {
                do
                {
                    readCodeValues.add(cursor.getString(1));
                    readCodeNames.add(cursor.getString(2));
                }
                while (cursor.moveToNext());
            }
            if(cursor!=null){cursor.close();}
        }
        catch (Exception e)
        {
            JLog.e(getClass().getSimpleName(),e.toString());
        }
    }

}
