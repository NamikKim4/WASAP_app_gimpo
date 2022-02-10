package kr.wasap.efos.company;

import android.content.Context;

import java.io.File;
import java.io.FilenameFilter;
import java.text.SimpleDateFormat;
import java.util.Date;

import kr.wasap.efos.db.DbUser;

/**
 * Created by jeon on 2016-07-15.
 */
public class Helper {
    public static String date(String time) {
        if(time==null || time.isEmpty()) return "";
        if (time.length() >= 8) {
            return time.substring(0,4) +"."+ time.substring(4,6) + "." + time.substring(6,8);

        }else{
            return time;
        }
    }
    public static String getSystemCurrentday(){
        Date from = new Date();

        SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd");

        return  transFormat.format(from);
    }
    public static String date2(String time) {
        if(time==null || time.isEmpty()) return "";
        if (time.length() >= 6) {
            return time.substring(0,4) +"."+ time.substring(4,6) ;

        }else{
            return time;
        }
    }
    public static String getCurrentMonth(Context context){
        String date = DbUser.getInstance(context).getDate(); //User테이블의 nabgidate 정보 가져옴 //경주의 경우 nabgidate = 검침년월임.

        //return  DbUser.getInstance(context).getDate();
            /*
             * return date.substring(0,6);
             */

        if(date!=null && date.length()>=6)
        {
            int month = Integer.parseInt(date.substring(4,6))+1;
            if(month == 13)
            {
                month = 1;
                return String.valueOf(Integer.parseInt(date.substring(0,4))+1)+ "0" + String.valueOf(month);
            }
            else
            {
                if(month<=9)
                {
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + "0"+ String.valueOf(month);
                }
                else
                {
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + String.valueOf(month);
                }
            }

        }

//        if(date!=null && date.length()>=6){
//
//            int month = Integer.parseInt(date.substring(4,6))-1;
//            if(month == 0){
//                month = 12;
//                return String.valueOf(Integer.parseInt(date.substring(0,4))-1)+ String.valueOf(month);
//            }else{
//                if(month<=9){
//                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + "0"+ String.valueOf(month);
//                }else {
//                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + String.valueOf(month);
//                }
//            }
//
//        }
        return  "";

    }
    public static String getPreMonth(Context context){
        String date = DbUser.getInstance(context).getDate();

        if(date!=null && date.length()>=6){
            /**
             * -1 에서 -2로변경
             */
            //int month = Integer.parseInt(date.substring(4,6))-2;
            //20161108
            int month = Integer.parseInt(date.substring(4,6))-1;
            if(month == 0){
                month = 12;
                return String.valueOf(Integer.parseInt(date.substring(0,4))-1)+ String.valueOf(month);
            }else if(month == -1){
                month = 11;
                return String.valueOf(Integer.parseInt(date.substring(0,4))-1)+ String.valueOf(month);
            }else{
                if(month<=9){
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + "0"+ String.valueOf(month);
                }else {
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + String.valueOf(month);
                }
            }
        }else{
            return "";
        }

    }

    public static String getPre2Month(Context context)
    {
        String date = DbUser.getInstance(context).getDate();

        if(date != null && date.length() >=6){
            /**
             * -3
             */
            //int month = Integer.parseInt(date.substring(4,6))-3;
            //20161108
            int month = Integer.parseInt(date.substring(4,6))-2;
            if(month == 0){
                month = 12;
                return String.valueOf(Integer.parseInt(date.substring(0,4))-1)+ String.valueOf(month);
            }else if(month == -1){
                month = 11;
                return String.valueOf(Integer.parseInt(date.substring(0,4))-1)+ String.valueOf(month);
            }else{
                if(month<=9){
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + "0"+ String.valueOf(month);
                }else {
                    return String.valueOf(Integer.parseInt(date.substring(0, 4))) + String.valueOf(month);
                }
            }
        }else{
            return "";
        }
    }


    public static String getCurrentMonthDay(Context context){
        return  DbUser.getInstance(context).getDate();
    }

    public static String getSystemCurrentday2(){
        Date from = new Date();

        SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        return  transFormat.format(from);
    }

    public static String getSystemCurrentday3(){
        Date from = new Date();

        SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd HHmmss");

        return  transFormat.format(from);
    }

    public static String[] getTitleList(final String meterKey)
    {
        try
        {
            FilenameFilter fileFilter = new FilenameFilter()
            {
                public boolean accept(File dir, String name)
                {
                    return name.contains(meterKey);
                } //end accept
            };
            File file = new File(Config.getCameraPath());
            File[] files = file.listFiles(fileFilter);
            String[] titleList = new String[files.length];
            for (int i = 0; i < files.length; i++)
            {
                titleList[files.length-i-1] = files[i].getPath();
            }//end for
            return titleList;
        } catch (Exception e)
        {
            return null;
        }
    }
}
