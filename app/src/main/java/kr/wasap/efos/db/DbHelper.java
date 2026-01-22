package kr.wasap.efos.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;

import java.io.File;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.company.JLog;


public class DbHelper extends SQLiteOpenHelper
{
    public static final String _DB_NAME = "WASAP.sqlite";

    public static DbHelper dbHelper;

    public static DbHelper getInstance(Context context)
    {
        if (dbHelper == null)
        {
            dbHelper = new DbHelper(context);
        }
        return dbHelper;
    }


    @Override
    public void onCreate(SQLiteDatabase db) {

    }



    public static SQLiteDatabase db;
    private Context mContext;

    public DbHelper(Context context)
    {
        super(context, _DB_NAME, null, 1);
        if (db == null||!db.isOpen())
            db = getWritableDatabase();

        mContext = context;
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int lastVersion, int NewVersion)
    {

    }

    @Override
    public void finalize() throws Throwable
    {
        close();
        super.finalize();
    }

    @Override
    public synchronized void close()
    {
        if (db != null && db.isOpen())
        {
            db.close();
            db = null;
            DbHelper.dbHelper = null;
            DbInjCode.dbSuinfo = null;
            DbSuChenap.suChenap = null;
            DbSuHistory.SuHistory = null;
            DbSuinfo.dbSuinfo = null;
            DbSuMemo.dbSuMemo = null;
            DbUser.dbUser = null;
        }
        super.close();
    }

    public boolean isTable() {
        Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);

        boolean isTable = false;
        if (c.moveToFirst())
        {
            for (; ; )
            {
                if (c.getString(0) != null && c.getString(0).equals(DbSuinfo.table))
                {
                    isTable = true;
                }
                if(!c.moveToNext())
                    break;
            }

        }
        if(c!=null){c.close();}
        return isTable;

    }

    public void ColumnAdd()
    {
        try
        {
            long total = 0;
//            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM sqlite_master where name = 'SuInfo' and sql like '%ImageYN2  nchar(1)%'", null);
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM sqlite_master where name = 'SuInfo' and sql like '%ImageYN2%'", null);

            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
            }
            if(cursor!=null){cursor.close();}

            if(total == 0)
            {
                db.execSQL("Alter table SuInfo add ImageYN2 nchar(1)  not null default 'N' ");
            }

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }

       /* try{
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM sqlite_master where name = 'SuHistory' and sql like '%SUNABDATE  nchar(8)%'", null);
            if(cursor != null && cursor.moveToFirst()){
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
            }
            if(cursor!=null){cursor.close();}

          if(total == 0)
          {
              db.execSQL("Alter table SuHistory add SUNABDATE  nchar(8)");
          }

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }*/

        try{
            long total = 0;
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM sqlite_master where name = 'SuMemo' ", null);
            if(cursor != null && cursor.moveToFirst())
            {
                total =  cursor.getLong(0);
                if(cursor!=null){cursor.close();}
            }

            if(cursor!=null){cursor.close();}

            if(total == 0)
            {
                db.execSQL("CREATE TABLE SuMemo(SUY_NO    nchar(18) not null ,"     // 00.수용가번호(18)  (C)
                        + " GUMYYMM   nchar(6) not null,"                           // 02.검침년월(6)     (C)
                        + " CONTENT   nvarchar(40) null,"                           // 03.메모내용(80)    (C)
                        + " CONSTRAINT  PK_SuMemo PRIMARY KEY (SUY_NO, GUMYYMM))");
            }

        }catch (Exception e){
            JLog.e(getClass().getSimpleName(),e.toString());
        }
    }

    public static boolean importDB(Context context)
    {
        try
        {
            try
            {
                DbHelper.getInstance(context);
                DbExHelper.getInstance(context);
            }
            catch(Exception e) {return false;}


            File data = new File(Environment.getDataDirectory(), "//data//" + JHelper.getPackageName(context)
                       + "//databases//");


            String backupDBPath = Config.BACKUP_DB_INPUT_PATH();
            File backupDB = new File(data, "dump_"+DbHelper._DB_NAME);
            File currentDB = new File(backupDBPath);

            JHelper.fileCopy(currentDB, backupDB);

            String gubun = DbExHelper.getInstance(context).getGubun();
            JHelper.fileCopy(new File(data, DbHelper._DB_NAME), new File(new File(Config.path2, "/backups"), String.valueOf("WASAP-" + Helper.getSystemCurrentday3() + ".sqlite")));
            if("00".equals(gubun))
            {
                backupDB = new File(data, DbHelper._DB_NAME);
                currentDB = new File(backupDBPath);
                JHelper.fileCopy(currentDB, backupDB);
            }
            else if("01".equals(gubun))
            {
                JHelper.fileCopy(new File(data, DbHelper._DB_NAME), new File(new File(Config.path2, "/backups"), String.valueOf("WASAP-" + Helper.getSystemCurrentday3() + ".sqlite")));
                DbExHelper.getInstance(context).update(new File(data, DbHelper._DB_NAME).getPath());

            }
            else if("02".equals(gubun))
            {
                JHelper.Toast(context,"내보내기로 작성된 구분 코드 입니다. CODE : " + gubun);
            }
            else
            {
                JHelper.Toast(context,"알 수 없는 구분 코드 입니다. " + gubun);
            }


            if(currentDB.exists())
            {
                currentDB.delete();
            }

            //** permision 권한 상태 체크.
            File backUpDB = new File(Config.path2, "/backups");
            if (!backUpDB.exists())
            {
                backUpDB.mkdirs();
            }
            File backupDB2 = new File(backUpDB, String.valueOf("WASAP-" + Helper.getSystemCurrentday() + ".sqlite"));
            backupDB2.createNewFile();
            backupDB2.exists();
            //end of
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
        return true;
    }
    public SQLiteDatabase getDb(){
        return db;
    }

    public static void exportDB(Context context)
    {
        try
        {
            File data = Environment.getDataDirectory();

            String currentDBPath = "//data//" + JHelper.getPackageName(context)
                    + "//databases//" + _DB_NAME;
            DbUser.getInstance(context).exportGUBUN();
            String backupDBPath = Config.BACKUP_DB_OUTPUT_PATH();
            File currentDB = new File(data, currentDBPath);
            File backupDB = new File(backupDBPath);
            JHelper.fileCopy(currentDB, backupDB);
            JHelper.Toast(context,"SQLite파일 자료내보내기 완료"); //✅자료내보내기 안내문구
        }
        catch (Exception e) {  }
    }

}
