package kr.wasap.efos.hanil;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import kr.wasap.efos.R;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuinfo;

import static kr.wasap.efos.R.id.feeAmount;

/*
 * 상세정보 - 요금계산
 */
@SuppressLint("UseSparseArrays")
public class HanilDetailFeeActivity extends Activity implements OnClickListener
{
    private String meterKey;
    private boolean longclickYN;
    private TextView fee1;
    private TextView fee2;
    private TextView fee3;
    private TextView fee4;
    private TextView fee5;
    private CheckBox chkGyumUp;
    private SuinfoDAO meter;

    private EditText inputAmount;
    private EditText inputFamilyNum;
    private Spinner selectJob,selectJob2;
    private Spinner selectSize;


    String supjong="";
    String hupjong="";
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hanil_detail_fee);

        Intent intent = getIntent();
        meterKey = intent.getStringExtra("meterKey");
        longclickYN = intent.getBooleanExtra("longclick", false);
        meter = DbSuinfo.getInstance(this).getOne(meterKey);

        if(meter == null){ return; }

        inputAmount = (EditText) findViewById(feeAmount);
        inputFamilyNum = (EditText) findViewById(R.id.feeFamilyNum);
        selectJob = (Spinner)  findViewById(R.id.feeJob);
        selectJob2 = (Spinner)  findViewById(R.id.feeJob2);
        selectSize = (Spinner)  findViewById(R.id.feeSize);
        chkGyumUp = (CheckBox) findViewById(R.id.chkGyumUp);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, Config.UPCODE_NAME);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selectJob.setAdapter(adapter);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, Config.HUPCODE_NAME);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selectJob2.setAdapter(adapter);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, Config.sizeCodeNameList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selectSize.setAdapter(adapter);

        fee1 = (TextView) findViewById(R.id.fee1);
        fee2 = (TextView) findViewById(R.id.fee2);
        fee3 = (TextView) findViewById(R.id.fee3);
        fee4 = (TextView) findViewById(R.id.fee4);
        fee5 = (TextView) findViewById(R.id.fee5);

        //당월사용량표시
        inputAmount.setText(meter.getUSED());
        inputAmount.setPadding(10, 10, 30, 10);
        //가구수표시
        inputFamilyNum.setText(meter.getGAGUSU().toString());
        inputFamilyNum.setPadding(10, 10, 30, 10);

        //상수업종선택
        supjong = meter.getSUPJONG();
        if(supjong != null) {
            for(int i=0; i<Config.UPCODE.length; i++) {
                String key = Config.UPCODE[i];
                if(supjong.equals(key)) {
                    selectJob.setSelection(i);
                    break;
                }
            }
        }

        //하수업종선택
        hupjong = meter.getHUPJONG();
        if(hupjong != null) {
            for(int i=0; i<Config.HUPCODE.length; i++) {
                String key = Config.HUPCODE[i];
                if(hupjong.equals(key)) {
                    selectJob2.setSelection(i);
                    break;
                }
            }
        }

//
//        if(supjong.substring(0,1).equals("0"))
//        {
//            switch (supjong)
//            {
//                case "01":
//                    selectJob.setSelection(1);
//                    break;
//
//                case "02":
//                    selectJob.setSelection(2);
//                    break;
//
//                case "03":
//                    selectJob.setSelection(3);
//                    break;
//
//                case "04":
//                    selectJob.setSelection(4);
//                    break;
//
//                case "05":
//                    selectJob.setSelection(5);
//                    break;
//
//                case "06":
//                    selectJob.setSelection(6);
//                    break;
//
//                case "07":
//                    selectJob.setSelection(7);
//                    break;
//            }
//        }
//
//        if(!hupjong.equals(""))
//        {
//            if (hupjong.substring(0, 1).equals("2")) {
//                switch (hupjong) {
//                    case "21":
//                        selectJob2.setSelection(1);
//                        break;
//
//                    case "22":
//                        selectJob2.setSelection(2);
//                        break;
//
//                    case "23":
//                        selectJob2.setSelection(3);
//                        break;
//
//                    case "24":
//                        selectJob2.setSelection(4);
//                        break;
//
//                    case "25":
//                        selectJob2.setSelection(5);
//                        break;
//
//                    case "26":
//                        selectJob2.setSelection(6);
//                        break;
//                }
//            }
//        }

        //구경선택
        String sizeCode =  meter.getMET_GUCD();
        for(int i=0; i<Config.sizeCodeNameList.length; i++)
        {
            String key = Config.sizeCodeKeyList[i];
            if(sizeCode.equals(key))
            {
                selectSize.setSelection(i);
                break;
            }
        }

//        //겸업종체크
//       if(meter.getSUPJONG1().equals("01")) chkGyumUp.setChecked(true);
//        else chkGyumUp.setChecked(false);


        //ratecal();
		calc();


        findViewById(R.id.btnCalc).setOnClickListener(this);
    }

    public boolean onKeyDown(int keyCode, KeyEvent event)
    {
        if ((keyCode == KeyEvent.KEYCODE_BACK))
        {
            if(longclickYN)
            { //목록에서 롱클릭으로 상세화면 들어온거면 백키 클릭시 검침액티비티로 이동
                Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
                intent.putExtra("meterKey", meterKey);
                startActivity(intent);
            }

            this.finish();

            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.btnCalc :
				calc();
                //ratecal();
                break;
        }
    }

    //2000? 2010? 3000?
    private void calc()
    {
        String sangsu = selectJob.getSelectedItem().toString();
        String hasu = selectJob2.getSelectedItem().toString();
        int sadaesu = Integer.parseInt(meter.getGAGUSU().toString());    //세대수
        int used = Integer.parseInt(inputAmount.getText().toString());   //당월사용량
        int values[]={0},money[]={0}, SangYo=0, HaYo=0, total=0;

        int MulYo = used * 170 ;                                           //물이용부담금
        int RadiusCal = gugung(selectSize.getSelectedItem().toString()); //구경료

        Log.d("moon", sangsu +" /" +  hasu);

        if (!inputAmount.getText().toString().isEmpty())                //상수/하수료
        {
            //김포의 경우 상수 가정용 - 가구분할 있음. 그외업종 - 가구분할 없음. 겸업종 있음(겸업종인 경우 가구분할 있음).
            switch (sangsu)
            {
                case "가정용" :
                    values = new int[] {0, 20, 30};
                    SangYo = Yocal(values, MoneyList(sangsu, "상"), used, sadaesu, true);
                    break;
                case "일반용" : case "혼합용" :
                    values = new int[] {0, 50, 100, 300, 1000};
                    if(sangsu.equals("혼합용"))//if(meter.getSUPJONG1().equals("01") || sangsu.equals("혼합용"))//if(chkGyumUp.isChecked())
                        SangYo = Yocal1(values, MoneyList(sangsu, "상"), MoneyList("가정용", "상")[0], used, sadaesu, true);
                    else SangYo = Yocal(values, MoneyList(sangsu, "상"), used, 1, true);
                    break;
                case "욕탕용":case "대중탕용" :
                    values = new int[] {0, 1000, 1500, 2000};
                    SangYo = Yocal(values, MoneyList(sangsu, "상"), used, 1, true);
                    break;
                default : SangYo = 0; break;
            }

            //김포의 경우 하수 가정용 - 가구분할 있음. 그외업종 - 가구분할 없음. 겸업종 있음.
            switch (hasu)
            {
                case "가정용" :
                    values = new int[] {0, 20, 30};
                    HaYo = Yocal(values, MoneyList(hasu, "하"), used, sadaesu, false);
                    break;
                case "일반용" : case "혼합용" :
                    values = new int[] {0, 50, 100, 300, 1000};
                    if(hasu.equals("혼합용"))//if(meter.getHUPJONG1().equals("21") || hasu.equals("혼합용"))//if(chkGyumUp.isChecked())
                        HaYo = Yocal(values, MoneyList(hasu, "하"), used, 1, false);//HaYo = Yocal1(values, MoneyList(hasu, "하"), MoneyList("가정용", "하")[0], used, 1, false);
                    else HaYo = Yocal(values, MoneyList(hasu, "하"), used, 1, false);
                    break;
                case "욕탕용":case "대중탕용" :
                    values = new int[] {0, 1000, 1500, 2000};
                    HaYo = Yocal(values, MoneyList(hasu, "하"), used, 1, false);
                    break;
                case "산업용" :
                    HaYo = MoneyList(hasu, "하")[0] * used;
                    break;
                default : HaYo = 0; break;
            }

        }

        total = SangYo + HaYo + MulYo+RadiusCal; //총요금

        fee1.setText(String.format("%,d원", SangYo));    //상수요금
        fee2.setText(String.format("%,d원", HaYo));      //하수요금
        fee3.setText(String.format("%,d원", MulYo)); // 물이용부담금 0원
        fee4.setText(String.format("%,d원", RadiusCal)); //구경요금
        fee5.setText(String.format("%,d원", total)); //총요금


//        //20161108
//        if (sangsu.equals("가정용"))
//        { //상수 가정용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 20, 30};
//                int money[] = new int[] {670, 820, 1000};
//
//                fee1.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu )) + "원");
//            }
//        }
//        else if (sangsu.equals("대중탕용"))
//        { //상수 대중탕용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 500, 1000};
//                int money[] = new int[] {1160, 1420, 1680};
//
//                fee1.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu )) + "원");
//            }
//        }
//        else if (sangsu.equals("겸업종"))
//        { //상수 일반용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//
//                int values[] = new int[] {0, 100, 300,1000};
//                int money[] = new int[] {1240, 1470, 1770,2130};
//
//                fee1.setText("" + String.format("%,d", Yocal1(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu,670 )) + "원");
//            }
//        }
//        else if (sangsu.equals("일반용"))
//        { //상수 일반용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//
//                int values[] = new int[] {0, 100, 300,1000};
//                int money[] = new int[] {1240, 1470, 1770,2130};
//
//				/*fee1.setText("" + String.format("%,d", calc2(values, money, 550, Integer.parseInt(inputAmount.getText().toString()), true)) + "원");*/
//                fee1.setText("" + String.format("%,d", Yocal(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu )) + "원");
//            }
//        }
//
//        else if (sangsu.equals("전용/공업용")) { //상수 산업용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 20};
//                int money[] = new int[] {590, 940};
//
//				/*fee1.setText("" + String.format("%,d", 300 * Integer.parseInt(inputAmount.getText().toString())) + "원");*/
//                fee1.setText("" + String.format("%,d", Yocal(2, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu )) + "원");
//            }
//        }
//        //=======================================================================================================================================================================//
//        //=======================================================================================================================================================================//
//        //=======================================================================================================================================================================//
//
//        if (hasu.equals("가정용-분류식")) { //하수 가정용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 20, 30};
//                int money[] = new int[] {290, 430, 600};
//
//                fee2.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//            }
//        }
//        else if (hasu.equals("가정용-합류식"))
//        {
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[]{0, 20, 30};
//                int money[] = new int[]{240, 360, 500};
//
//                fee2.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//            }
//        }
//
//        else if (hasu.equals("일반용-분류식") || hasu.equals("겸업종-분류식"))
//        {
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[]{0, 100, 300, 1000};
//                int money[] = new int[]{580, 700, 840, 1000};
//
//                if(hasu.equals("겸업종-분류식"))
//                {
//                    fee2.setText("" + String.format("%,d", Yocal1(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu,290)) + "원");
//                }
//                else
//                {
//                    fee2.setText("" + String.format("%,d", Yocal(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//                }
//
//            }
//        }
//
//        else if (hasu.equals("일반용-합류식") || hasu.equals("겸업종-합류식"))
//        {
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[]{0, 100, 300, 1000};
//                int money[] = new int[]{480, 580, 700, 830};
//
//                if(hasu.equals("겸업종-합류식"))
//                {
//                    fee2.setText("" + String.format("%,d", Yocal1(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu,240)) + "원");
//                }
//                else
//                {
//                    fee2.setText("" + String.format("%,d", Yocal(4, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//                }
//            }
//        }
//
//
//        else if (hasu.equals("대중탕용-분류식")) { //하수 욕탕용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 500, 1000};
//                int money[] = new int[] {800, 980, 1060};
//
//                fee2.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//            }
//        }
//
//        else if (hasu.equals("대중탕용-합류식")) { //하수 욕탕용
//            if (!inputAmount.getText().toString().isEmpty())
//            {
//                int values[] = new int[] {0, 500, 1000};
//                int money[] = new int[] {660, 810, 880};
//
//                fee2.setText("" + String.format("%,d", Yocal(3, money,values, Integer.parseInt(inputAmount.getText().toString()),Sedaesu)) + "원");
//            }
//        }
//
//        else if (hasu.equals("전용/공업용-분류식"))
//        {
//            fee2.setText("" + String.format("%,d", Integer.parseInt(inputAmount.getText().toString())*850) + "원");
//        }
//
//        else if (hasu.equals("전용/공업용-합류식"))
//        {
//            fee2.setText("" + String.format("%,d", Integer.parseInt(inputAmount.getText().toString())*710) + "원");
//        }
//
//
//        duble MulFee =0.0;
//        if (!inputAmount.getText().toString().isEmpty()) MulFee = 0 * Double.parseDouble(inputAmount.getText().toString());
//		/*fee3.setText(String.format("%,d", WonFormat((int) MulFee)) + "원"); // 물이용부담금 0원*/
//        fee3.setText(String.format("%,d", WonFormat1(inputAmount.getText().toString())) + "원"); // 물이용부담금 0원
//		/*fee3.setText("0원"); // 물이용부담금 0원*/
//        fee4.setText("" + String.format("%,d", WonFormat(gugung((String) selectSize.getSelectedItem()))) + "원");
//        if (fee1.getText().toString().isEmpty()) fee1.setText("0원"); //상수요금
//        if (fee2.getText().toString().isEmpty()) fee2.setText("0원"); //하수요금
//        if (fee3.getText().toString().isEmpty()) fee3.setText("0원"); //물이용부담금
//        if (fee4.getText().toString().isEmpty()) fee4.setText("0원"); //구경요금
//        //if (fee6.getText().toString().isEmpty()) fee2.setText("0원"); //하수요금
//        int total = Integer.valueOf(fee1.getText().toString().replace(",", "").replace("원", "")) +
//                Integer.valueOf(fee2.getText().toString().replace(",", "").replace("원", "")) +
//                Integer.valueOf(fee3.getText().toString().replace(",", "").replace("원", "")) +
//                Integer.valueOf(fee4.getText().toString().replace(",", "").replace("원", ""));
//
//		/*		Integer.valueOf(fee6.getText().toString().replace(",", "").replace("원", "")) ;*/
//        fee5.setText("" + String.format("%,d", total) + "원");

        ScrollView scrollView = (ScrollView) findViewById(R.id.scrollView1);
        scrollView.fullScroll(View.FOCUS_DOWN);
    }

    //업종 단계별 요율율
   private int[] MoneyList(String Upjong, String SangHa)
    {
//        String YYMM = meter.getNABGIDATE().substring(0,6);
        int nYYMM = Integer.parseInt(meter.getNABGIDATE().substring(0,6));
//        if (nYYMM >= 201612 && nYYMM < 201712) YYMM = "201701";
//        else if (nYYMM >= 201712) YYMM = "201801";

        if(SangHa == "상"){ //상수
            switch(Upjong) {
                case "가정용":
                    if (nYYMM >= 201304) return new int[]{570, 790, 1090};
                    else return new int[]{570, 790, 1090};
                case "일반용":case "혼합용":
                    if (nYYMM >= 201304) return new int[]{830, 1220, 1340, 1590, 1910};
                    else return new int[]{830, 1220, 1340, 1590, 1910};
                case "욕탕용": case "대중탕용":
                    if (nYYMM >= 201304) return new int[]{960, 1070, 1260, 1490};
                    else return new int[]{960, 1070, 1260, 1490};
                default:
                    return new int[]{0};
            }
        }else{ //하수
            switch(Upjong) {
                case "가정용":
                    if (nYYMM >= 201702) return new int[]{450, 620, 890};
                    else return new int[]{450, 620, 890};
                case "일반용":case "혼합용":
                    if (nYYMM >= 201702) return new int[]{700, 1100, 1180, 1440, 1710};
                    else return new int[]{700, 1100, 1180, 1440, 1710};
                case "욕탕용": case "대중탕용":
                    if (nYYMM >= 201702) return new int[]{820, 940, 1120, 1310};
                    else return new int[]{820, 940, 1120, 1310};
                case "산업용":
                    if (nYYMM >= 201702) return new int[]{852};
                    else return new int[]{852};
                default:
                    return new int[]{0};
            }
        }
    }

    //구경별 요율
    private int gugung(String gugung)
    {
        if(gugung == null || gugung.isEmpty()) return 0;
        if(gugung.equals("13mm"))       { return 1340;   }
        else if(gugung.equals("20mm"))  { return 3490;   }
        else if(gugung.equals("25mm"))  { return 5620;   }
        else if(gugung.equals("32mm"))  { return 9230;   }
        else if(gugung.equals("40mm"))  { return 12970;  }
        else if(gugung.equals("50mm"))  { return 20330;  }
        else if(gugung.equals("75mm"))  { return 41590;	 }
        else if(gugung.equals("100mm")) { return 68980;  }
        else if(gugung.equals("150mm")) { return 142230; }
        else if(gugung.equals("200mm")) { return 203170; }
        else if(gugung.equals("250mm")) { return 309750; }

        return 0;
    }

    //가정용 요금
    //가구분할 없을경우 세대수 1로 할것.
    private  int Yocal(int values[], int money[], int amount, int sadaesu, boolean sa){
        int total = 0 ;
        //int sadaesu = Integer.parseInt(meter.getGAGUSU().toString());
        int cal1 = 0;
        int cal2 = 0;

        int i = 0;

        if(sadaesu == 0) sadaesu =1;

        for( i = 1; i < money.length; i++)
        {
            if(amount > values[i] * sadaesu)
            {
                cal1 += ((values[i] * sadaesu) - (values[i-1] * sadaesu)) * money[i-1];
            }
            else break;
        }
        cal2 = (amount - (values[i-1] * sadaesu)) * money[i-1];

        total = cal1 + cal2;

        return  WonFormat(total);
    }

    //겸업종
    private int Yocal1(int values[], int money[], int HomeMoney1, int amount, int sadaesu, boolean sa) {
        int total = 0;
//        int sadaesu = Integer.parseInt(meter.getGAGUSU().toString());
        int cal1 = 0, cal2 = 0, cal3 = 0;
        int calUse = amount;


        int i = 0;

        //if(sadaesu == 0) sadaesu =1;


        // 15톤까지는 가정용 1단계 적용 (가구분할적용)
        //if (sadaesu > 1) {// 가구수가 1이상일 경우 겸업종으로
            if (amount > 15 * sadaesu) {
                cal3 = (15 * HomeMoney1 * sadaesu);
                calUse = amount - (15 * sadaesu);
            } else {
                cal3 = amount * HomeMoney1;
                calUse = 0;
            }
        //}

        if (calUse > 0)
        {
            for (i = 1; i < money.length; i++) {
                if (calUse > values[i]) {
                    cal1 += ((values[i]) - (values[i - 1])) * money[i - 1];
                } else break;
            }
            cal2 = (calUse - (values[i - 1])) * money[i - 1];
        }

        total = cal1 + cal2 + cal3;

        return  WonFormat(total);
    }



    //20161109
    private int WonFormat1(String won)
    {
        double a =Double.parseDouble(won) * 170;
        return (int)a;
    }


    private int WonFormat(int won)
    {
        return won/10*10;
    }




    int GuRate;
    int Used=0;
    private void ratecal()
    {
        /* int realused = Integer.parseInt( meter.getUSED());*/
        int realused = Integer.parseInt( inputAmount.getText().toString());
        int gagusu   = Integer.parseInt( meter.getGAGUSU());
        int bunhalcode = Integer.parseInt(meter.getJojeongCode());

        Used = realused * 160 ;

        Used = (int)(Used * 0.1) * 10;

        fee3.setText(String.valueOf(Used));

        fee4.setText("" + String.format("%,d", WonFormat(gugung((String) selectSize.getSelectedItem()))) + "원");
        GuRate = gugung((String) selectSize.getSelectedItem());

        if(supjong.equals("01") || hupjong.equals("21"))
        {
            Homerate(realused,gagusu,bunhalcode);
        }

        else if(supjong.equals("06") || hupjong.equals("22"))
        {
            Workrate(realused,gagusu,bunhalcode);
        }

        else if(supjong.equals("06") || hupjong.equals("23"))
        {
            BusinessRate(realused,gagusu,bunhalcode);
        }

        if(supjong.equals("07"))
        {
            BathsRate(realused,gagusu,bunhalcode);
        }

    }

    //가정용 요금 계산
    private void Homerate(int realUsed, int gagusu, int bunhalcode)
    {
        int SangsuRate = 0;
        int HaRate   = 0;
        int TotRate  = 0;
        int realused = 0;
        int mainUsed = 0;
        int doubleUsed = 0;

        if (gagusu  < 1 ) gagusu =1;

        doubleUsed = 15 * gagusu ;

        String strSangRate;
        String strHaRate;
        String strTotRate;

       /* int SangMooney[] = new int[]{480, 530, 700, 880, 1080, 1350};
        int HaMoney[]    = new int[]{72,  103, 111, 127, 138,   228 };*/
        int SangMooney[] = new int[]{480,  750, 1200};
        int HaMoney[]    = new int[]{437,  657, 833 };

        if(bunhalcode ==44)
        {
            realUsed = realUsed / gagusu ;

            if(realUsed >= 0 && realUsed <= 20)
            {
                SangsuRate = realUsed * SangMooney[0];
                HaRate     = realUsed * HaMoney[0];
            }
            else if(realUsed >= 21 && realUsed <=40)
            {
                SangsuRate = 10 * HaMoney[0];
                SangsuRate += (realUsed - 10) * SangMooney[1];

                HaRate = 10 * HaMoney[0];
                HaRate += (realUsed - 10) * HaMoney[1];
            }

            else if(realUsed >= 41)
            {
                SangsuRate = 10 * SangMooney[0];
                SangsuRate += 10 * SangMooney[1];
                SangsuRate += (realUsed - 20) * SangMooney[2];

                HaRate = 10 * HaMoney[0];
                HaRate += 10 * HaMoney[1];
                HaRate += (realUsed - 20 ) * HaMoney[2];
            }

            SangsuRate = SangsuRate * gagusu;
            HaRate = HaRate * gagusu;

        }

        else
        {
            if (realUsed >= 0 && realUsed <= 20)
            {
                SangsuRate = realUsed * SangMooney[0];
                HaRate = realUsed * HaMoney[0];
            }
            else if (realUsed >= 21 && realUsed <= 40)
            {
                // 상수도
                SangsuRate = 10 * SangMooney[0];
                SangsuRate += (realUsed - 10) * SangMooney[1];

                // 하수도
                HaRate = 10 * HaMoney[0];
                HaRate += (realUsed - 10) * HaMoney[1];
            }
            else if (realUsed >= 41)
            {
                // 상수도
                SangsuRate = 10 * SangMooney[0];
                SangsuRate += 10 * SangMooney[1];
                SangsuRate += (realUsed - 20) * SangMooney[2];

                // 하수도
                HaRate = 10 * HaMoney[0];
                HaRate += 10 * HaMoney[1];
                HaRate += (realUsed - 20) * HaMoney[2];
            }

        }
        SangsuRate = (int)(SangsuRate * 0.1) * 10;

        strSangRate = String.valueOf( SangsuRate);
        fee1.setText(strSangRate);

        HaRate = (int)(HaRate * 0.1) * 10;

        strHaRate = String.valueOf(HaRate);
        fee2.setText(strHaRate);

        TotRate = GuRate + SangsuRate + HaRate +Used;
        strTotRate = String.valueOf(TotRate);

        fee5.setText(strTotRate);

    }

    //일반 / 업무용 요금 계산
    private void Workrate(int realUsed, int gagusu, int bunhalcode)
    {
        int SangRate=0;
        int HaRate=0;
        int TotalRate=0;
        int mainUsed =0;
        int GaguUsed =0;

        String strSangrate;
        String strHaRate;
        String strTotalRate;

        int SangMoney[] = new int[]{680, 900, 1320, 1590, 1650};
        int HaMoney[]   = new int[]{551, 784, 1371, 1868, 2197};

        if(bunhalcode ==44)
        {
            GaguUsed = 15 * gagusu;

            realUsed = realUsed - GaguUsed;

            SangRate = GaguUsed * 7450;

            if(realUsed >= 0 && realUsed <=30)
            {
                SangRate += realUsed *SangMoney[0];
            }

            else if(realUsed >= 31 && realUsed <= 50)
            {
                SangRate += 30 * SangMoney[0];
                SangRate += (realUsed - 30 ) * SangMoney[1];
            }

            else if (realUsed >= 51 && realUsed <= 100)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += (realUsed - 50) * SangMoney[2];
            }
            else if (realUsed >= 101 && realUsed <= 300)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += (realUsed - 100) * SangMoney[3];
            }
            else if (realUsed >= 301)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += 200 * SangMoney[3];
                SangRate += (realUsed - 300) * SangMoney[4];
            }

            SangRate = (int)(SangRate * 0.1) * 10;

            strSangrate = String.valueOf(SangRate);

            fee1.setText(strSangrate);

            HaRate = GaguUsed * 1235;

            if(realUsed >= 0 && realUsed <=30)
            {
                HaRate += realUsed * HaMoney[0];
            }
            else if(realUsed >=31 && realUsed <=50)
            {
                HaRate += 20 * HaMoney[0];
                HaRate += (realUsed - 20) * HaMoney[1];
            }
            else if (realUsed >= 51 && realUsed <= 100)
            {
                // 하수도
                HaRate += 20 * HaMoney[0];
                HaRate += 30 * HaMoney[1];
                HaRate += (realUsed - 50) * HaMoney[2];
            }
            else if (realUsed >= 101 && realUsed <= 300)
            {
                // 상수도
                HaRate += 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += (realUsed - 100) * HaMoney[3];
            }
            else if (realUsed >= 301)
            {
                // 하수도
                HaRate += 20 * HaMoney[0];
                HaRate += 30 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += (realUsed - 300) * HaMoney[3];
            }
            HaRate =(int)(HaRate * 0.1) * 10;

            strHaRate = String.valueOf(HaRate);

            fee2.setText(strHaRate);
        }
        else
        {
            if (realUsed >= 0 && realUsed <= 30)
            {
                SangRate = realUsed * SangMoney[0];
            }
            else if (realUsed >= 31 && realUsed <= 50)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += (realUsed - 30) * SangMoney[1];
            }
            else if (realUsed >= 51 && realUsed <= 100)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += (realUsed - 50) * SangMoney[2];
            }
            else if (realUsed >= 101 && realUsed <= 300)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += (realUsed - 100) * SangMoney[3];
            }
            else if (realUsed >= 301)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += 200 * SangMoney[3];
                SangRate += (realUsed - 300) * SangMoney[4];
            }

            SangRate = (int)(SangRate * 0.1) * 10;

            strSangrate = String.valueOf(SangRate);
            fee1.setText(strSangrate);

            if (realUsed >= 0 && realUsed <= 20)
            {
                // 하수도
                HaRate = realUsed * HaMoney[0];
            }
            else if (realUsed >= 21 && realUsed <= 50)
            {
                // 하수도
                HaRate = 20 * HaMoney[0];
                HaRate += (realUsed - 20) * HaMoney[1];
            }
            else if (realUsed >= 51 && realUsed <= 300)
            {
                // 하수도
                HaRate = 20 * HaMoney[0];
                HaRate += 30 * HaMoney[1];
                HaRate += (realUsed - 50) * HaMoney[2];
            }
            else if (realUsed >= 301)
            {
                // 하수도
                HaRate = 20 * HaMoney[0];
                HaRate += 30 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += (realUsed - 300) * HaMoney[3];
            }
            HaRate = (int)(HaRate * 0.1) * 10;

            strHaRate = String.valueOf(HaRate);
            fee2.setText(strHaRate);
        }

        TotalRate = GuRate +SangRate + HaRate + Used;
        strTotalRate = String.valueOf(TotalRate);

        fee5.setText(strTotalRate);
    }

    //일반,영업용 요금 계산
    private void BusinessRate(int realUsed, int gagusu, int bunhalcode)
    {
        int SangRate = 0 ;
        int HaRate   = 0 ;
        int TotalRate  = 0 ;
        int mainUsed  = 0 ;
        int GaguUsed  = 0 ;

        String strSangRate;
        String strHaRate;
        String strTotalRate;


        int SangMoney[] = new int[] {680, 900, 1320, 1590, 1650};
        int HaMoney[]   = new int[] {551, 784, 1371, 1868, 2197};

        if(bunhalcode ==44)
        {
            GaguUsed = 15 * gagusu;

            realUsed = realUsed - GaguUsed;

            SangRate = GaguUsed * 7450;

            HaRate = GaguUsed * 1235;

            if( realUsed >= 0 && realUsed <=30)
            {

                SangRate += realUsed * SangMoney[0];
                HaRate += realUsed * HaMoney[0];
            }
            else if (realUsed >= 31 && realUsed <= 50)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += (realUsed - 30) * SangMoney[1];

                // 하수도
                HaRate += 30 * HaMoney[0];
                HaRate += (realUsed - 30) * HaMoney[1];
            }
            else if (realUsed >= 51 && realUsed <= 100)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += (realUsed - 50) * SangMoney[2];

                // 하수도
                HaRate += 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += (realUsed - 50) * HaMoney[2];
            }
            else if (realUsed >= 101 && realUsed <= 300)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += (realUsed - 100) * SangMoney[3];

                // 하수도
                HaRate += 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += (realUsed - 100) * HaMoney[3];
            }
            else if (realUsed >= 301)
            {
                // 상수도
                SangRate += 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += 200 * SangMoney[3];
                SangRate += (realUsed - 300) * SangMoney[4];

                // 하수도
                HaRate += 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += 200 * HaMoney[3];
                HaRate += (realUsed - 300) * HaMoney[4];
            }
        }
        else
        {
            if (realUsed >= 0 && realUsed <= 30)
            {
                SangRate = realUsed * SangMoney[0];
                HaRate = realUsed * HaMoney[0];
            }
            else if (realUsed >= 31 && realUsed <= 50)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += (realUsed - 30) * SangMoney[1];

                // 하수도
                HaRate = 30 * HaMoney[0];
                HaRate += (realUsed - 30) * HaMoney[1];
            }
            else if (realUsed >= 51 && realUsed <= 100)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += (realUsed - 50) * SangMoney[2];

                // 하수도
                HaRate = 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += (realUsed - 50) * HaMoney[2];
            }
            else if (realUsed >= 101 && realUsed <= 300)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += (realUsed - 100) * SangMoney[3];

                // 하수도
                HaRate = 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += (realUsed - 100) * HaMoney[3];
            }
            else if (realUsed >= 301)
            {
                // 상수도
                SangRate = 30 * SangMoney[0];
                SangRate += 20 * SangMoney[1];
                SangRate += 50 * SangMoney[2];
                SangRate += 200 * SangMoney[3];
                SangRate += (realUsed - 300) * SangMoney[4];

                // 하수도
                HaRate = 30 * HaMoney[0];
                HaRate += 20 * HaMoney[1];
                HaRate += 50 * HaMoney[2];
                HaRate += 200 * HaMoney[3];
                HaRate += (realUsed - 300) * HaMoney[4];
            }
        }

        SangRate = (int)(SangRate * 0.1) * 10;

        strSangRate = String.valueOf(SangRate);
        fee1.setText(strSangRate);

        HaRate =(int)(HaRate * 0.1) * 10;

        strHaRate = String.valueOf(HaRate);
        fee2.setText(strHaRate);

        TotalRate = GuRate+ SangRate + HaRate + Used;
        strTotalRate = String.valueOf(TotalRate);
        fee5.setText(strTotalRate);



    }

    //대주탕용 요금 계산
    private void BathsRate(int realUsed,int gagusu, int bunhalCode)
    {
        int SangRate = 0;
        int HaRate  = 0;
        int TotalRate  = 0;
        int mainUsed  = 0;

        String strSangRate;
        String strHaRate;
        String strTotalRate;

        int SangMoney[] = new int[]{500, 620, 750, 1100};
        int HaMoney[]   = new int[]{829, 860,1015, 1076};

        if (realUsed >= 0 && realUsed <= 200)
        {
            SangRate = realUsed * SangMoney[0];
        }
        else if (realUsed >= 201 && realUsed <= 300)
        {
            // 상수도
            SangRate = 200 * SangMoney[0];
            SangRate += (realUsed - 200) * SangMoney[1];
        }
        else if (realUsed >= 301 && realUsed <= 500)
        {
            // 상수도
            SangRate = 200 * SangMoney[0];
            SangRate += 100 * SangMoney[1];
            SangRate += (realUsed - 300) * SangMoney[2];
        }
        else if (realUsed >= 501)
        {
            // 상수도
            SangRate = 200 * SangMoney[0];
            SangRate += 100 * SangMoney[1];
            SangRate += 200 * SangMoney[2];
            SangRate += (realUsed - 500) * SangMoney[3];
        }

        SangRate = (int)(SangRate * 0.1) *10;

        strSangRate = String.valueOf(SangMoney);
        fee1.setText(strSangRate);



        if (realUsed >= 0 && realUsed <= 500)
        {
            // 하수도
            HaRate = realUsed * HaMoney[0];
        }

        else if (realUsed >= 501 && realUsed <= 700 )
        {
            HaRate = 500 * HaMoney[0];
            HaRate += (realUsed - 500) * HaMoney[1];
        }

        else if (realUsed >= 701 && realUsed <= 1000 )
        {
            HaRate = 500 * HaMoney[0];
            HaRate += 200 * HaMoney[1];
            HaRate += (realUsed - 700) * HaMoney[2];
        }

        else if (realUsed >= 1001)
        {
            HaRate = 500 * HaMoney[0];
            HaRate += 200 * HaMoney[1];
            HaRate += 300 * HaMoney[2];
            HaRate += (realUsed - 1000) * HaMoney[3];
        }

        HaRate = (int)(HaRate * 0.1) * 10;

        strHaRate = String.valueOf(HaRate);

        fee2.setText(strHaRate);

        TotalRate = GuRate + SangRate + HaRate + Used;
        strTotalRate = String.valueOf(TotalRate);

        fee5.setText(strTotalRate);

    }
}
