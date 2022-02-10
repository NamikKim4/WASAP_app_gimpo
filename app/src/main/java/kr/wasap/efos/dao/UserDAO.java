package kr.wasap.efos.dao;

/**
 * Created by jeon on 2016-07-17.
 */
public class UserDAO {

    private String CODE; //코드내용
    private String PASSWORD; //비밀번호
    private String NAME; //이름
    private String GUBUN; // 00: DB 강제복사, 01:DB 업데이트, 02: DB내보내기.
    private String NABGIDATE;

    public UserDAO(String CODE, String PASSWORD, String NAME, String GUBUN, String NABGIDATE) {
        this.CODE = CODE;
        this.PASSWORD = PASSWORD;
        this.NAME = NAME;
        this.GUBUN = GUBUN;
        this.NABGIDATE = NABGIDATE;
    }

    public String getCODE() {
        return CODE;
    }

    public void setCODE(String CODE) {
        this.CODE = CODE;
    }

    public String getPASSWORD() {
        return PASSWORD;
    }

    public void setPASSWORD(String PASSWORD) {
        this.PASSWORD = PASSWORD;
    }

    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }

    public String getGUBUN() {
        return GUBUN;
    }

    public void setGUBUN(String GUBUN) {
        this.GUBUN = GUBUN;
    }

    public String getNABGIDATE() {return NABGIDATE;}

    public void setNABGIDATE(String NABGIDATE) { this.NABGIDATE = NABGIDATE;}
}
