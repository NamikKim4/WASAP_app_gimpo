package kr.wasap.efos.dao;

/**
 * Created by jeon on 2016-07-17.
 */
public class InjCodeDAO {
    private int rowid;
    private String Code; //코드
    private String CodeName; //코드내용

    public InjCodeDAO(int rowid, String code, String codeName)
    {
        this.rowid = rowid;
        Code = code;
        CodeName = codeName;
    }

    public int getRowid() {
        return rowid;
    }

    public void setRowid(int rowid) {
        this.rowid = rowid;
    }

    public String getCode() {
        return Code;
    }

    public void setCode(String code) {
        Code = code;
    }

    public String getCodeName() {
        return CodeName;
    }

    public void setCodeName(String codeName) {
        CodeName = codeName;
    }
}
