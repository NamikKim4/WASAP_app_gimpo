package kr.wasap.efos.dao;

import java.io.Serializable;

/**
 * Created by jeon on 2016-07-15.
 */
public class SuinfoListDAO implements Serializable {
    private String SUY_NO;    //수용가 번호
    private String SUY_NAME1; //성명
    private String SUY_ADDR2; //신주소

    private String JaDonYN ;//자동납부여부    //20190208
    private String SUY_TELNO; //전화번호
    private String GUMYN;     //검침유무
    private String GUMDATE;   //검침날짜 (where : GUMYN == 'Y');
    private String MEMOYN;    // 메모여부
    private String BUNGU;   //분구 코드
    private String THISMEMO; //메모.
    private String GUMSUNRO; // 검침순로
    private String GUMCODE; //검침코드  //20170103
    private String SJOJUNGCD;   //상수조정코드
    private String OmrCode, ImageYN;
    private String RealDay;


    public String getJaDonYN() {    //20190208
        return JaDonYN;
    }

    public SuinfoListDAO(String SuNo, String SuName, String SuAddr, String SuTel, String GumYN, String GumDate, String MemoYN, String Bungu,
                         String Memo, String GumSunro, String GumCode, String Jojeong, String OmrCode, String ImageYN, String RealDay, String JaDonYN) //20190208
    {
        this.SUY_NO    = SuNo;
        this.SUY_NAME1 = SuName;
        this.SUY_ADDR2 = SuAddr;
        this.SUY_TELNO = SuTel;
        this.GUMYN     = GumYN;
        this.GUMDATE   = GumDate;
        this.MEMOYN    = MemoYN;
        this.BUNGU     = Bungu;
        this.THISMEMO  = Memo;
        this.GUMSUNRO  = GumSunro;
        this.GUMCODE   = GumCode;
        this.SJOJUNGCD = Jojeong;
        this.OmrCode   = OmrCode;
        this.ImageYN   = ImageYN;
        this.RealDay   = RealDay;
        this.JaDonYN   = JaDonYN;
    }

    public String getSUY_NO() {   return SUY_NO;   }

    public String getFormatSUY_NO()
    {
        return SUY_NO.substring(0,2)+"-"+SUY_NO.substring(2,7)+"-"+SUY_NO.substring(7,10)+"-"+SUY_NO.substring(10,13);
    }

    public void setSUY_NO(String SUY_NO) {
        this.SUY_NO = SUY_NO;
    }

    public String getSUY_NAME1() {
        return SUY_NAME1;
    }

    public String getSUY_ADDR2() {
        return SUY_ADDR2;
    }

    public String getRealDay() {
        return RealDay;
    }

    public void setRealDay(String realDay) {
        RealDay = realDay;
    }

    public String getSUY_TELNO() {
        return SUY_TELNO;
    }

    public String getGUMYN() {
        return GUMYN;
    }

    public String getGUMDATE()
    {
        return GUMDATE;
    }

}
