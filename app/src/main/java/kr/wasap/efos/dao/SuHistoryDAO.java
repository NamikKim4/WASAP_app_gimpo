package kr.wasap.efos.dao;

/**
 * Created by jeon on 2016-07-17.
 */
public class SuHistoryDAO {
    private String rowId;
    private String SUY_NO;
    private String SERNO;
    private String GUMYYMM;
    private String NOWGUMDATE;
    private String NOWGUMCODE;
    private String NOWGUMCHIM;
    private String NOWUSED;
    private String TOTAMOUNT; //20161102 추가
    private String SUNABDATE; //20170113 추가

    // 20161102 수납금액 추가
    public SuHistoryDAO(String SUY_NO,  String AppintDay, String CheckDay, String GumCode, String JiChim, String UseQty, String TOTAMOUNT)
    {
        this.SUY_NO = SUY_NO;
        this.GUMYYMM = AppintDay;
        this.NOWGUMDATE = CheckDay;
        this.NOWGUMCODE = GumCode;
        this.NOWGUMCHIM = JiChim;
        this.NOWUSED = UseQty;
        this.TOTAMOUNT = TOTAMOUNT;
    }
    public SuHistoryDAO(String SUY_NO,  String AppintDay, String CheckDay, String GumCode, String JiChim, String UseQty)
    {
        this.SUY_NO = SUY_NO;
        this.GUMYYMM = AppintDay;
        this.NOWGUMDATE = CheckDay;
        this.NOWGUMCODE = GumCode;
        this.NOWGUMCHIM = JiChim;
        this.NOWUSED = UseQty;
    }


    public String getSUY_NO() {
        return SUY_NO;
    }

    public void setSUY_NO(String SUY_NO) {
        this.SUY_NO = SUY_NO;
    }


    public String getGUMYYMM() {
        return GUMYYMM;
    }

    public String getNOWGUMDATE() {
        return NOWGUMDATE;
    }

    public String getNOWGUMCODE() {
        return NOWGUMCODE;
    }

    public String getNOWGUMCHIM() {
        return NOWGUMCHIM;
    }

    public String getNOWUSED() {
        return NOWUSED;
    }

    public void setTOTAMOUNT(String TOTAMOUNT) {
        this.TOTAMOUNT = TOTAMOUNT;
    }

    //20161102 추가
    public String getTOTAMOUNT() {
        return TOTAMOUNT;
    }


    @Override
    public String toString() {
        return "SuHistoryDAO{" +
                "rowId='" + rowId + '\'' +
                ", SUY_NO='" + SUY_NO + '\'' +
                ", SERNO='" + SERNO + '\'' +
                ", GUMYYMM='" + GUMYYMM + '\'' +
                ", NOWGUMDATE='" + NOWGUMDATE + '\'' +
                ", NOWGUMCODE='" + NOWGUMCODE + '\'' +
                ", NOWGUMCHIM='" + NOWGUMCHIM + '\'' +
                ", NOWUSED='" + NOWUSED + '\'' +
                ", TOTAMOUNT='" + TOTAMOUNT + '\'' +    //20161102 추가
                ", SUNABDATE='" + SUNABDATE + '\'' +    //20170113 추가
                '}';
    }
}
