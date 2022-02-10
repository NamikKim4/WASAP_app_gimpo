package kr.wasap.efos.dao;

/**
 * Created by jeon on 2016-07-17.
 */
public class SuChenapDAO {
    private String SUY_NO;
    private String SERNO;
    private String GOJIYYMM;
    private String BonSePay;
    private String GaSanPay;

    public String getChenapPay() {
        return ChenapPay;
    }

    public void setChenapPay(String chenapPay) {
        ChenapPay = chenapPay;
    }

    private String ChenapPay;
    private String TOTAMOUNT; //20161102 추가

    //20161102 체납총금액 추가
    public SuChenapDAO(String SUY_NO,  String GOJIYYMM, String BonSePay, String GaSanPay, String ChenapPay )
    {
        this.SUY_NO = SUY_NO;
        this.GOJIYYMM = GOJIYYMM;
        this.BonSePay = BonSePay;
        this.GaSanPay = GaSanPay;
        this.ChenapPay = ChenapPay;
    }

    public String getSUY_NO() {
        return SUY_NO;
    }

    public void setSUY_NO(String SUY_NO) {
        this.SUY_NO = SUY_NO;
    }

    public String getGOJIYYMM() {
        return GOJIYYMM;
    }

    public void setGOJIYYMM(String GOJIYYMM) {
        this.GOJIYYMM = GOJIYYMM;
    }

    public String getSANABGUM() {
        return BonSePay;
    }

    public void setSANABGUM(String SANABGUM) {
        this.BonSePay = SANABGUM;
    }

    public String getHANABGUM() {
        return GaSanPay;
    }

    public void setHANABGUM(String HANABGUM) {
        this.GaSanPay = HANABGUM;
    }

    public String getJANABGUM() {
        return ChenapPay;
    }

    public void setJANABGUM(String JANABGUM) {
        this.ChenapPay = JANABGUM;
    }

    //20161102 추가
    public String getTOTAMOUNT() {
        return TOTAMOUNT;
    }
    //20161102 추가
    public void setTOTAMOUNT(String TOTAMOUNT) {
        this.TOTAMOUNT = TOTAMOUNT;
    }
}
