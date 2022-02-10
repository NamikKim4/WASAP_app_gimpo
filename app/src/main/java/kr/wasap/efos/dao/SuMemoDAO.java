package kr.wasap.efos.dao;

/**
 * Created by jeon on 2016-07-18.
 */
public class SuMemoDAO {
    private String rowid;
    private String SUY_NO;
    private String SERNO;
    private String GUMYYMM;
    private String CONTENT;

    public SuMemoDAO(){

    }
    public SuMemoDAO( String SUY_NO,  String GUMYYMM, String CONTENT)
    {
        this.SUY_NO = SUY_NO;
        this.GUMYYMM = GUMYYMM;
        this.CONTENT = CONTENT;
    }

    public String getRowid() {
        return rowid;
    }

    public void setRowid(String rowid) {
        this.rowid = rowid;
    }

    public String getSUY_NO() {
        return SUY_NO;
    }

    public void setSUY_NO(String SUY_NO) {
        this.SUY_NO = SUY_NO;
    }

    public String getSERNO() {
        return SERNO;
    }

    public void setSERNO(String SERNO) {
        this.SERNO = SERNO;
    }

    public String getGUMYYMM() {
        return GUMYYMM;
    }

    public void setGUMYYMM(String GUMYYMM) {
        this.GUMYYMM = GUMYYMM;
    }

    public String getCONTENT() {
        return CONTENT;
    }

    public void setCONTENT(String CONTENT) {
        this.CONTENT = CONTENT;
    }
}
