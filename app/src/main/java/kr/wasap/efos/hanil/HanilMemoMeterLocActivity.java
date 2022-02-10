package kr.wasap.efos.hanil;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.SelectDialog;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuinfo;

/*
 * 메모 - 메모
 */
public class HanilMemoMeterLocActivity extends Activity implements OnClickListener, OnItemClickListener, OnItemSelectedListener {

	private String meterKey;
	private SuinfoDAO meter;
	private EditText memoNewMemo;
	
	List<Integer> imageCodeKeyList = new ArrayList<Integer>();
	List<String> imageCodeNameList = new ArrayList<String>();
	private EditText memoOldMemo;
	private Spinner memoImageCode;
	private String newLog;
	private String oldLog;
//	private SuMemoDAO oldLog;

    private Spinner selectSangyonggu;

	private boolean longclickYN;

	private ImageView btnCopy;

	private Context activity;
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_memo_meterloc);
		activity = this;

		Intent intent = getIntent();
		meterKey = intent.getStringExtra("meterKey");
		longclickYN = intent.getBooleanExtra("longclick", false);

		meter = DbSuinfo.getInstance(this).getOne(meterKey);
		if(meter == null) {		return;		}
		Calendar cal = Calendar.getInstance();
		newLog = meter.getMeterLoc();
		oldLog = meter.getPrevMeterLoc();
		//		oldLog = DbSuMemo.getInstance(this).getOne(meterKey, Helper.getPreMonth(this));

		//TODO 영상 As 코드.
//		memoImageCode = (Spinner) findViewById(R.id.memoReadCode);
//		List<CaseInsensitiveMap> imageCodeList = Dao.groupCodes.get(4); // 영상AS코드
//		for(CaseInsensitiveMap imageCode : imageCodeList) {
//			imageCodeKeyList.add((Integer) imageCode.get("CodeKey"));
//			imageCodeNameList.add((String) imageCode.get("CodeName"));
//		}
//		memoImageCode.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, imageCodeNameList));
//		if(newLog != null) {
//			Object ImageCode = newLog.get("ImageCode");
//			if(ImageCode != null) {
//				for(int i=0; i<imageCodeList.size(); i++) {
//					CaseInsensitiveMap code = imageCodeList.get(i);
//					if(code.get("CodeKey").equals(ImageCode)) {
//						memoImageCode.setSelection(i);
//						break;
//					}
//				}
//			}
//		}
//
		memoNewMemo = (EditText) findViewById(R.id.memoNewMeterLoc);
		memoOldMemo = (EditText) findViewById(R.id.memoOldMeterLoc);
		final ImageView btnSave = (ImageView) findViewById(R.id.btnSave);

		memoNewMemo.setText(newLog==null ? "" : newLog.toString());
		memoOldMemo.setText(oldLog==null ? "" : oldLog.toString());
//		memoOldMemo.setText(oldLog==null ? "" : oldLog.getCONTENT());
		btnSave.setOnClickListener(this);
		findViewById(R.id.labelNewMeterLoc).setOnClickListener(this);

		memoNewMemo.setPadding(10, 10, 10, 10);
		memoOldMemo.setPadding(10, 10, 10, 10);

        memoNewMemo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                String text = memoNewMemo.getText().toString();
                if(text!=null ||!text.isEmpty()){
                    try{
                        int len = text.getBytes("KSC5601").length;
                        if(len > 80){
                            JHelper.Toast(activity,"계량기위치는 최대 80바이트 이하입니다.");
                            memoNewMemo.setText(text.substring(0, text.length()-1));
                            memoNewMemo.setSelection(memoNewMemo.length());
                        }
                    }catch (UnsupportedEncodingException e){
                        //e.printStackTrace();
                    }

                }
            }
        });

		selectSangyonggu = (Spinner) findViewById(R.id.memoSangYonguMeterLoc);
        selectSangyonggu.setOnItemSelectedListener(this);

        selectSangyonggu.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, new ArrayList<String>(Arrays.asList(Config.MeterLocState))));
		selectSangyonggu.setSelection(0);
//		btnCopy = (ImageView) findViewById(R.id.btnCopy);
//		btnCopy.setOnClickListener(this);
//		findViewById(R.id.memo_container).setOnTouchListener(new View.OnTouchListener() {
//			@Override
//			public boolean onTouch(View v, MotionEvent event) {
//				JHelper.downKeyboard(activity,memoNewMemo);
//				return false;
//			}
//		});
	}

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        switch(parent.getId()) {
            case R.id.memoSangYonguMeterLoc :
            	if(position>0) memoNewMemo.setText(selectSangyonggu.getSelectedItem().toString());
                break;
        }
    }

	@Override
	public void onNothingSelected(AdapterView<?> parent) {

	}


	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if ((keyCode == KeyEvent.KEYCODE_BACK)) {
			if (longclickYN) { //목록에서 롱클릭으로 상세화면 들어온거면 백키 클릭시 검침액티비티로 이동
				Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
				intent.putExtra("meterKey", meterKey);
				startActivity(intent);
			}

			this.finish();
			return true;
		}
//		if ((keyCode == KeyEvent.KEYCODE_BACK)) {
//			Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
//			intent.putExtra("meterKey", meterKey);
//			startActivity(intent);
//			this.finish();
//			return true;
//		}
		return super.onKeyDown(keyCode, event);
	}
	
	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.btnSave :

		//	int imageCode = imageCodeKeyList.get(memoImageCode.getSelectedItemPosition());
			String memo = memoNewMemo.getText().toString();
//
//			// DB에 저장하기
//			if(newLog == null) { // 검침자료가 없었음
//				newLog = new CaseInsensitiveMap();
//				newLog.put("MeterKey"  , meterKey);
//				newLog.put("CheckMonth", newMonth);
//				newLog.put("ClientKey" , meter.get("ClientKey"));
//				newLog.put("ReadCode"  , 0);
//				newLog.put("Meter"     , oldLog==null ? 0 : oldLog.get("Meter"));
//				newLog.put("Amount"    , 0);
//				if(MLogDao.insert(newLog) == 0) {
//					Toast.makeText(this, "저장 실패", Toast.LENGTH_LONG).show();
//					return;
//				}
//			}
//			newLog.put("ImageCode", imageCode);
//			newLog.put("Memo"     , memo     );
//			if(MLogDao.update(newLog) == 0) {
//				if(MLogDao.insert(newLog) == 0) {
//					Toast.makeText(this, "저장 실패", Toast.LENGTH_LONG).show();
//					return;
//				}
//			}
			long result = DbSuinfo.getInstance(this).updateMeterLoc(meterKey,memo);
			if(result==1) {
				Toast.makeText(this, "저장 성공", Toast.LENGTH_SHORT).show();
			}else {
				JHelper.Toast(this, "저장 실패 ");
			}
			JHelper.downKeyboard(this,memoNewMemo);
			break;
			
//		case R.id.btnCopy :
//			String oldMemo = memoOldMemo.getText().toString();
//
//			if(oldMemo==null || oldMemo.length()==0) {
//				Toast.makeText(this, "복사할 내용이 없습니다.", Toast.LENGTH_SHORT).show();
//			} else {
//				memoNewMemo.setText(oldMemo);
//				Toast.makeText(this, "복사 성공", Toast.LENGTH_SHORT).show();
//			}
//			break;
			
		case R.id.labelNewMeterLoc :
			Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
			intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
			intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR");
			intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "말하기");
			startActivityForResult(intent, TEXT_FROM_VOICE);
			break;
		}
	}
	
	public static final int TEXT_FROM_VOICE = 1;
	private SelectDialog selectDialog;
	private ArrayList<String> voiceResults;
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if(resultCode == RESULT_OK) {
			switch(requestCode) {
			case TEXT_FROM_VOICE :
				voiceResults = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
				selectDialog = new SelectDialog(this, voiceResults, (OnItemClickListener) this);
				selectDialog.setTitle("선택하세요.");
				selectDialog.show();
				break;
			}
		}
	}
	
	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		switch (parent.getId()) {
		case R.id.selectList :
			selectDialog.dismiss();
			memoNewMemo.setText(voiceResults.get(position));
			break;
		}
	}
}
