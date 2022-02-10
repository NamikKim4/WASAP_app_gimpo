package kr.wasap.efos.dao;

import java.io.Serializable;

/**
 * Created by jeon on 2016-07-15.
 */
public class SuinfoDAO implements Serializable {

    private String Seq;
    private String SuNo;
    private String MeterNo;
    private String SuName;
    private String SuTel;
    private String SuHp;
    private String SuAddr;
    private String SUpjong;
    private String HUpjong;
    private String MeterCali;
    private String PreMeterWhere;
    private String Sedaesu;
    private String ChenapCnt;
    private String ChenapTot;
    private String Avg3Use;
    private String ChaMetDate;
    private String SulMetJichim;
    private String ChulMetJichim;
    private String PreMemo;
    private String WonMet;
    private String MetGubun;
    private String ChaMetCode;
    private String ChaMetMemo;
    private String JaDon;
    private String Bungu;
    private String RealDay;
    private String Jichim;
    private String UseQty;
    private String GumCode;
    private String ErrCode;
    private String OmrCode;
    private String Memo;
    private String MemoYN;
    private String CodeMemo;
    private String CodeYN;
    private String MeterWhere;
    private String MeterYN;
    private String Tel;
    private String TelYN;
    private String Hp;
    private String HpYN;
    private String JeonGamYN;
    private String ImageYN;
    private String GumYN;
    private String OMRYN;
    private String JunMeterCheck;
    private String MeterCheck;
    private String BirthDay;
    private String Account;
    private String MetTyp;
    private String GojiYYMM;
    private String OmrCodeYN;
    private String CamImgYN;
    private String ImageSaveDate;
    private String ImageSaveTime;
    private String RealTime;
    private String Sunro;
    private String SUpjong1;    //20170215
    private String HUpjong1;
    private String PrevGumDay;
    private String PrevJichim;
    private String PrevAmt;
    private String PrevGumCode;
    private String Chulsu;
    private String SuAddr2, Charsu, SuJunNo, GaAbYN, MulBudamYN, JojCode, User, GumDay, MulBudam;


    public SuinfoDAO(){

    }

    public SuinfoDAO(String seq, String suNo, String meterNo, String suName, String suTel, String suHp, String suAddr, String SUpjong, String HUpjong, String meterCali, String preMeterWhere, String sedaesu, String chenapCnt, String chenapTot, String avg3Use, String chaMetDate, String sulMetJichim, String chulMetJichim, String preMemo, String wonMet, String metGubun, String chaMetCode, String chaMetMemo, String jaDon, String bungu, String realDay, String jichim, String useQty, String gumCode, String errCode, String omrCode, String memo, String memoYN, String codeMemo, String codeYN, String meterWhere, String meterYN, String tel, String telYN, String hp, String hpYN, String jeonGamYN, String imageYN, String gumYN, String OMRYN, String junMeterCheck, String meterCheck, String birthDay, String account, String metTyp, String gojiYYMM, String omrCodeYN, String camImgYN, String imageSaveDate, String imageSaveTime, String realTime, String Sunro,
                     String SUpjong1, String HUpjong1, String PrevGumDay, String PrevJichim,  String PrevAmt, String PrevGumCode, String Chulsu, String JojCode, String GumDay, String MulBudam) {
        Seq = seq;
        SuNo = suNo;
        MeterNo = meterNo;
        SuName = suName;
        SuTel = suTel;
        SuHp = suHp;
        SuAddr = suAddr;
        this.SUpjong = SUpjong;
        this.HUpjong = HUpjong;
        MeterCali = meterCali;
        PreMeterWhere = preMeterWhere;
        Sedaesu = sedaesu;
        ChenapCnt = chenapCnt;
        ChenapTot = chenapTot;
        Avg3Use = avg3Use;
        ChaMetDate = chaMetDate;
        SulMetJichim = sulMetJichim;
        ChulMetJichim = chulMetJichim;
        PreMemo = preMemo;
        WonMet = wonMet;
        MetGubun = metGubun;
        ChaMetCode = chaMetCode;
        ChaMetMemo = chaMetMemo;
        JaDon = jaDon;
        Bungu = bungu;
        RealDay = realDay;
        Jichim = jichim;
        UseQty = useQty;
        GumCode = gumCode;
        ErrCode = errCode;
        OmrCode = omrCode;
        Memo = memo;
        MemoYN = memoYN;
        CodeMemo = codeMemo;
        CodeYN = codeYN;
        MeterWhere = meterWhere;
        MeterYN = meterYN;
        Tel = tel;
        TelYN = telYN;
        Hp = hp;
        HpYN = hpYN;
        JeonGamYN = jeonGamYN;
        ImageYN = imageYN;
        GumYN = gumYN;
        this.OMRYN = OMRYN;
        JunMeterCheck = junMeterCheck;
        MeterCheck = meterCheck;
        BirthDay = birthDay;
        Account = account;
        MetTyp = metTyp;
        GojiYYMM = gojiYYMM;
        OmrCodeYN = omrCodeYN;
        CamImgYN = camImgYN;
        ImageSaveDate = imageSaveDate;
        ImageSaveTime = imageSaveTime;
        RealTime = realTime;
        this.Sunro = Sunro;
        this.SUpjong1 = SUpjong1;       //20170215
        this.HUpjong1 = HUpjong1;
        this.PrevGumDay = PrevGumDay;
        this.PrevJichim = PrevJichim;
        this.PrevAmt = PrevAmt;
        this.PrevGumCode = PrevGumCode;
        this.Chulsu = Chulsu;
        this.GumDay =  GumDay;
        this.MulBudam = MulBudam;
        this.JojCode = JojCode;
    }

    public String getChaMetDate(){ return ChaMetDate==null?"":ChaMetDate;}

    public String getInjSayu() {
        return CodeMemo==null?"":CodeMemo;
    }
    public void setInjSayu(String str) {
        CodeMemo = str;
    }
    public String getInjSayuYN() {
        return CodeYN==null?"N":CodeYN;
    }

    public String getJojeongCode() {
        return JojCode;
    }

    public String getPrevJichim() {
        return PrevJichim;
    }

    public String getPrevAmt() {
        return PrevAmt;
    }

    public String getCamImgYN() {
        return CamImgYN;
    }

    public String getAvg3Use() {return Avg3Use==null? "0":Avg3Use;}

    public String getSJOJUNGCD() {return JojCode;}

    public String getGUMSUNRO() {
        return Sunro;
    }

    public String getNABGIDATE() {
        return GojiYYMM;
    }

    public String getSUY_NO() {
        return SuNo;
    }

    public String getFormatSUY_NO()
    {
        return SuNo.substring(0,2)+"-"+SuNo.substring(2,7)+"-"+SuNo.substring(7,10)+"-"+SuNo.substring(10,13);
    }



    public String getSUY_NAME1() {
        return SuName;
    }

    public String getSUY_ADDR1() {
        return SuAddr;
    }
    public String getSUHP() {
        return SuHp==null?"":SuHp;
    }
    public String getSUY_TELNO() {
        return Tel==null?"":Tel;
    }
    public String getTELHP() {return getPrevSuTel() + ((getPrevSuTel().equals("")||getSUHP().equals(""))?"":" / ") + getSUHP();}
    public String getTELYN() {
        return TelYN;
    }

    public String getSUPJONG() {
        SUpjong = SUpjong==null?"":SUpjong;
        if(SUpjong.equals("02") && SUpjong1.equals("01")) SUpjong="08"; //김포의 경우에 해당
        return  SUpjong;
    }
    public String getSUPJONG1() {
        return  SUpjong1==null?"":SUpjong1;
    }

    public String getGAGUSU() {
        return Sedaesu;
    }

    public String getHUPJONG() {
        HUpjong = HUpjong==null?"":HUpjong;
        if(HUpjong.equals("22") && HUpjong1.equals("21")) HUpjong="28"; //김포의 경우에 해당
        return  HUpjong;
    }
    public String getHUPJONG1() {    return  HUpjong1==null?"":HUpjong1;   }
    public String getMET_NUMBER() {
        return MeterNo;
    }

    public String getMET_GUCD() {  return MeterCali;    }

    public String getRealDay() {
        return RealDay;
    }

    public String getJICHIM() {
        return Jichim;
    }

    public String getUSED() {
        return UseQty;
    }

    public String getGUMCODE() {
        return GumCode;
    }

    public String getOMRCODE() {
        return OmrCode;
    }

    public String getTHISMEMO() {
        return Memo==null?"": Memo;
    }

    public String getPrevMemo() { return PreMemo==null?"": PreMemo;    }

    public String getMEMOYN() {
        return MemoYN;
    }

    public String getGUMYN() {
        return GumYN;
    }





    public String getMeterLoc() {        return MeterWhere;    }
    public String getMeterLocYN() {        return MeterYN;    }
    public String getJeonGamYN() {        return JeonGamYN;    }

    public void setImageYN(String ImageYN) {
        this.ImageYN = ImageYN;
    }

    public String getPrevMeterLoc() {        return PreMeterWhere;    }

    public String getPrevSuTel() {        return SuTel;     }

}
