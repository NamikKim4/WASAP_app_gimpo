package kr.wasap.efos.dao;

import java.io.Serializable;

/**
 * Created by jeon on 2016-07-18.
 */
public class SearchDAO implements Serializable
{
    private int state ;
    private int jawon ;     //20170201
    private int nBungu;
    private String bungu ;  //20170201
    private String SUY_NO;
    private String SUY_NAME1;
    private String SUY_ADDR;
    private String SUY_TELNO;
    private String CHENAPCNT;
    private String MEMO, METERNUM;

    public boolean isEmpty()
    {
        if(SUY_NO == null ||SUY_NO.isEmpty() && (SUY_NAME1 == null ||SUY_NAME1.isEmpty()) )
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    public SearchDAO(int state, int nBungu, String bungu, String SUY_NO, String SUY_NAME1)
    {
        this.state = state;
        this.bungu = bungu;
        this.nBungu = nBungu;
        this.SUY_NO = SUY_NO;
        this.SUY_NAME1 = SUY_NAME1;

    }
    public SearchDAO(int state, int nBungu, String bungu, String SUY_NO, String SUY_NAME1, String SUY_ADDR, String METERNUM)
    {
        this.state = state;
        this.bungu = bungu;
        this.nBungu = nBungu;
        this.SUY_NO = SUY_NO;
        this.SUY_NAME1 = SUY_NAME1;
        this.SUY_ADDR =  SUY_ADDR;
        this.METERNUM = METERNUM;

    }


    ////20170201
    public SearchDAO(int state, int jawon, int nBungu, String bungu, String SUY_NO, String SUY_NAME1, String SUY_ADDR, String SUY_TELNO, String CHENAPCNT, String MEMO)
    {
        this.state = state;
        this.jawon = jawon;
        this.bungu = bungu;
        this.nBungu = nBungu;
        this.SUY_NO = SUY_NO;
        this.SUY_NAME1 = SUY_NAME1;
        this.SUY_ADDR = SUY_ADDR;
        this.SUY_TELNO = SUY_TELNO;
        this.CHENAPCNT = CHENAPCNT;
        this.MEMO = MEMO;
    }

    public SearchDAO(int state, String SUY_NO, String SUY_NAME1, String SUY_ADDR, String SUY_TELNO, String CHENAPCNT, String MEMO)
    {
        this.state = state;
        this.SUY_NO = SUY_NO;
        this.SUY_NAME1 = SUY_NAME1;
        this.SUY_ADDR = SUY_ADDR;
        this.SUY_TELNO = SUY_TELNO;
        this.CHENAPCNT = CHENAPCNT;
        this.MEMO = MEMO;

    }

    public String getMETERNUM() {
        return METERNUM;
    }

    public int getState() {
        return state;
    }

    public int getJawon() {
        return jawon;
    }

    public int getnBungu() {
        return nBungu;
    }

    public String getBungu() { return  bungu;}

    public String getSUY_NO() {
        return SUY_NO;
    }

    public void setSUY_NO(String SUY_NO) {
        this.SUY_NO = SUY_NO;
    }

    public String getSUY_NAME1() {
        return SUY_NAME1;
    }

    public String getSUY_ADDR() {
        return SUY_ADDR;
    }

    public String getSUY_TELNO() {
        return SUY_TELNO;
    }

    public String getCHENAPCNT() {
        return CHENAPCNT;
    }

    public String getMEMO() {
        return MEMO;
    }
}
