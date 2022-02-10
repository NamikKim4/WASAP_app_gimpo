package kr.wasap.efos.hanil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SuHistoryDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuHistory;
import kr.wasap.efos.db.DbSuinfo;


/**
 * Created by Administrator on 2016-10-25.
 */
public class ModifyActivity extends Activity implements OnClickListener
{
    private String meterKey;
    private SuinfoDAO meter;
    private String prevMonth;
    private String prev2Month;

    //20170103 //당월검침정보
    private String GumYN;
    private int CurrJichim;
    private int CurrUsed;
    private String CurrGumCode;
    private String CurrJeongamYN;

    private List<SuHistoryDAO> logList;

    private EditText prev2_Jichim;
    private EditText prev2_UseQty;
    private EditText prev_Jichim;
    private EditText prev_UseQty;

    private TextView modifyClientNum;

    private ImageView btnSave;

    boolean ModifyResult ;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modify);

        Intent intent = getIntent();
        meterKey = intent.getStringExtra("meterKey");

        meter = DbSuinfo.getInstance(this).getOne(meterKey);

        CurrJichim = Integer.parseInt(meter.getJICHIM()); //Integer.parseInt(intent.getStringExtra("Jichim"));
        CurrUsed = Integer.parseInt(meter.getUSED()); //Integer.parseInt(intent.getStringExtra("Used"));
        CurrGumCode = meter.getGUMCODE(); //intent.getStringExtra("GumCode");
        CurrJeongamYN = meter.getJeonGamYN()==null?"":""; //intent.getStringExtra("JeongamYN"); //김종원짱

        GumYN = meter.getGUMYN(); //intent.getStringExtra("GumYN");

        if(meter == null){
            return;
        }

        setResult(Activity.RESULT_CANCELED);
        ModifyResult = false;

        modifyClientNum    = (TextView)findViewById(R.id.modifyClientNum);
        TextView modifyClientName   = (TextView)findViewById(R.id.modifyClientName);
        TextView modifyTel          = (TextView)findViewById(R.id.modifyTel);
        TextView modifyAddress      = (TextView)findViewById(R.id.modifyAddress);
        /*TextView modifyNewAddress   = (TextView)findViewById(R.id.modifyNewAddress);*/

        btnSave                     = (ImageView)findViewById(R.id.btnSave);

        prev2_Jichim                = (EditText)findViewById(R.id.prev2_Jichim);
        prev2_UseQty                = (EditText)findViewById(R.id.prev2_UseQty);
        prev_Jichim                 = (EditText)findViewById(R.id.prev_Jichim);
        prev_UseQty                 = (EditText)findViewById(R.id.prev_UseQty);

        modifyClientNum.setText(meter.getSUY_NO());
        modifyClientName.setText(meter.getSUY_NAME1() == null ? "" :meter.getSUY_NAME1());
        modifyTel       .setText(meter.getSUY_TELNO() == null ? "" :meter.getSUY_TELNO());
        modifyAddress   .setText(meter.getSUY_ADDR1() == null ? "" :meter.getSUY_ADDR1());
   /*     modifyNewAddress.setText(meter.getSUY_ADDR2() == null ? "" :meter.getSUY_ADDR1());*/

       /* prevMonth = Helper.getCurrentMonth(this);//Helper.getPreMonth(this);*/

        prevMonth = Helper.getPreMonth(this);
        prev2Month = Helper.getPreMonth(this);//Helper.getPre2Month(this);

        logList = DbSuHistory.getInstance(this).getSUYAll(meterKey);

        for(int i = 0; i < logList.size() ; i++)
        {
            if(prevMonth.equals(logList.get(i).getGUMYYMM()))
            {
                prev_Jichim.setText(logList.get(i).getNOWGUMCHIM().toString());
                prev_UseQty.setText(logList.get(i).getNOWUSED().toString());
            }
            else if(prev2Month.equals(logList.get(i).getGUMYYMM()))
            {
                prev2_Jichim.setText(logList.get(i).getNOWGUMCHIM().toString());
                prev2_UseQty.setText(logList.get(i).getNOWUSED().toString());
            }
        }
        findViewById(R.id.btnBack).setOnClickListener(this);
        findViewById(R.id.prev_UseQty).setOnClickListener(this);
        findViewById(R.id.prev_Jichim).setOnClickListener(this);
        findViewById(R.id.btnSave).setOnClickListener(this);
    }

    @Override
    public void onBackPressed(){
        Intent intent;
        intent = new Intent(getApplicationContext(), HanilReadActivity.class);
        intent.putExtra("meterKey", meterKey);
        startActivity(intent);
        this.finish();
    }

//    @Override
//    public boolean onKeyDown(int keyCode, KeyEvent e)
//    {
//        if(keyCode == KeyEvent.KEYCODE_BACK)
//        {
//
//            return true;
//        }
//        return false;
//    }

    public void customDialog(String title, String content){
        AlertDialog.Builder builder = new AlertDialog.Builder(ModifyActivity.this);

        builder.setTitle(title).setMessage(content).setCancelable(true)
                .setPositiveButton("확인",null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onClick(View v){
        switch (v.getId()){
            case R.id.btnBack:
       /*         if(ModifyResult)
                {
                    Intent intent = new Intent();
                    intent.putExtra("meterKey", meterKey);
                    setResult(Activity.RESULT_OK, intent );
                }
                this.finish();
                */
                Intent intent;
                intent = new Intent(getApplicationContext(), HanilReadActivity.class);
                intent.putExtra("meterKey", meterKey);
                startActivity(intent);
                this.finish();
                break;
            case R.id.prev_Jichim:
                prev_Jichim.setText("");
                break;
            case R.id.prev_UseQty:
                prev_UseQty.setText("");
                break;
            case R.id.btnSave:
                if(prev_Jichim.length() > 0 && prev_UseQty.length() > 0)
                {
                    long result;
                    result = DbSuHistory.getInstance(this).updatePrev(modifyClientNum.getText().toString(), prevMonth, prev_Jichim.getText().toString(), prev_UseQty.getText().toString());

                    if (result == 1)
                    {
                        ModifyResult = true;
                        JHelper.Toast(ModifyActivity.this, "전월 정보 변경");
                        if(GumYN.equals("Y")) Save();
                    }
                    else
                    {
                        ModifyResult = false;
                        JHelper.Toast(ModifyActivity.this, "전월 정보 변경 실패");
                    }
                }
                else
                {
                    ModifyResult = false;
                    customDialog("전월정보변경", "전월정보가 입력되지 않았습니다.");
                }
                break;
        }
    }

    private void Save()
    {
        int preAmount = Integer.parseInt(prev_UseQty.getText().toString());
        int amount = CurrJichim - Integer.parseInt(prev_Jichim.getText().toString());
        String JeongGamYN = "N";

        //이상증감 체크
        if(preAmount!=0&& amount!=0) {
            if(amount > preAmount)
            {
                int increase = ((amount-preAmount)/preAmount)*100;
                if(increase > 100) { // 증가
                    JeongGamYN = "Y";
                }
            }
            else if(amount < preAmount)
            {
                int decrease = ((preAmount-amount)*100/preAmount);
                if(decrease > 100) { // 감소
                    JeongGamYN = "Y";
                }
            }
        }

        //20161108 증감여부 추가
        long saveResult = DbSuinfo.getInstance(this).update(this,modifyClientNum.getText().toString(),CurrJichim,amount,CurrGumCode, JeongGamYN);
        if(saveResult==1) {
            if(amount < 0) JHelper.Toast(this,"당월사용량 음수! 당월지침 확인");
            else JHelper.Toast(this,"당월사용량 변경");

        }else{
            JHelper.Toast(this,"저장에 실패 하였습니다.");
        }
    }
}
