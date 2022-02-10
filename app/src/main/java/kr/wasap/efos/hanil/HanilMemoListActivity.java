package kr.wasap.efos.hanil;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import kr.wasap.efos.R;
import kr.wasap.efos.SelectDialog;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SuMemoDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuMemo;
import kr.wasap.efos.db.DbSuinfo;

/*
 * 메모 - 메모
 */
public class HanilMemoListActivity extends Activity implements OnClickListener, OnItemClickListener
{
	private String meterKey, GumYYMM, PrevMemo, ThisMemo;
	private boolean longclickYN;
	private SuinfoDAO meter;
	private EditText edMemo;

	private List<SuMemoDAO> memoList;
	private ListView memoListTable;
	private MemoAdapter MemoAdapter;

	private ImageView btnCopy;

	private Context activity;
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_memo_list);
		activity = this;
		Intent intent = getIntent();

		meterKey = intent.getStringExtra("meterKey");
		longclickYN = intent.getBooleanExtra("longclick", false);

		meter = DbSuinfo.getInstance(this).getOne(meterKey);
		if(meter == null) {  	return;		}

		GumYYMM = ""+meter.getNABGIDATE(); //검침년월
		/*PrevMemo = ""+meter.getPrevMemo(); //전월메모*/
		ThisMemo = ""+meter.getTHISMEMO(); //당월메모

		//메모리스트 세팅
		memoListTable = (ListView) findViewById(R.id.memoListTable);
		memoList = DbSuMemo.getInstance(this).getSUYAll(meterKey);
		MemoAdapter = new MemoAdapter(this, memoList);
		memoListTable.setAdapter(MemoAdapter);
		//

		//당월메모 세팅
		edMemo = (EditText) findViewById(R.id.memoNewMemo);
		edMemo.setText(meter.getMEMOYN().equals("Y") ? ThisMemo.toString() : "" );
		edMemo.setPadding(10, 10, 10, 10);

		edMemo.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

			}

			@Override
			public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

			}

			@Override
			public void afterTextChanged(Editable editable)
			{
				String text = edMemo.getText().toString();
				if(text!=null ||!text.isEmpty())
				{
					try{
						int len = text.getBytes("KSC5601").length;
						if(len > 60)
						{
							JHelper.Toast(activity,"메모는 최대 60바이트 이하입니다.");
							edMemo.setText(text.substring(0, text.length()-1));
							edMemo.setSelection(edMemo.length());
						}
					}catch (UnsupportedEncodingException e){
						//e.printStackTrace();
					}

				}
			}
		});

		final ImageView btnSave = (ImageView) findViewById(R.id.btnSave);
		btnSave.setOnClickListener(this);
		final ImageView btnMemoDel = (ImageView) findViewById(R.id.btnMemoDel);
		btnMemoDel.setOnClickListener(this);

		findViewById(R.id.labelNewMemo).setOnClickListener(this);

		btnCopy = (ImageView) findViewById(R.id.btnCopy);
		btnCopy.setOnClickListener(this);
		findViewById(R.id.memoNewMemo).setOnTouchListener(new View.OnTouchListener()
		{
			@Override
			public boolean onTouch(View v, MotionEvent event) {
/*				JHelper.downKeyboard(activity,edMemo);
				return false;*/
				return false;
			}
		});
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
		long result,result1;
		switch (v.getId())
		{
			case R.id.btnMemoDel :
				edMemo.setText("");
				result = DbSuinfo.getInstance(this).updateMEMO(meterKey,"");
				result1 = DbSuMemo.getInstance(this).InsertUpdateMemo(meterKey, GumYYMM, "");

				if(result==1 && result1==1) {
					Toast.makeText(this, "메모 삭제 성공", Toast.LENGTH_SHORT).show();

					if (memoList.size() > 0 && memoList.get(0).getGUMYYMM() != null && memoList.get(0).getGUMYYMM().equals(GumYYMM)) {
						memoList.remove(0);
					}

					MemoAdapter.notifyDataSetChanged();
				}

				break;
		case R.id.btnSave :
			String memo = edMemo.getText().toString();

			if(memo!=null ||!memo.isEmpty())
			{
				try
				{
					int len = memo.getBytes("KSC5601").length;
					if(len > 60)
					{
						JHelper.Toast(activity,"메모는 최대 60바이트 이하입니다.");
						edMemo.setSelection(edMemo.length());
						return;
					}
				}
				catch (UnsupportedEncodingException e)
				{
					//e.printStackTrace();
				}
			}

			//SuInfo.ThisMemo에 업데이트, SuMemo에 인서트/업데이트
			result = DbSuinfo.getInstance(this).updateMEMO(meterKey,memo);
			result1 = DbSuMemo.getInstance(this).InsertUpdateMemo(meterKey, GumYYMM, memo);

			if(result==1 && result1==1)
			{
				Toast.makeText(this, "저장 성공", Toast.LENGTH_SHORT).show();

				if(memo.length() > 0)
				{
					if (memoList.size() > 0 && memoList.get(0).getGUMYYMM() != null && memoList.get(0).getGUMYYMM().equals(GumYYMM))
					{
						memoList.set(0, new SuMemoDAO(meterKey,  GumYYMM, memo));
					}
					else
					{
						memoList.add(0, new SuMemoDAO(meterKey,  GumYYMM, memo));
					}
				}
				else
				{
					if (memoList.size() > 0 && memoList.get(0).getGUMYYMM() != null && memoList.get(0).getGUMYYMM().equals(GumYYMM))
					{
						memoList.remove(0);
					}
				}
				MemoAdapter.notifyDataSetChanged();

			}
			else
			{
				JHelper.Toast(this, "저장 실패 ");
			}
			JHelper.downKeyboard(this,edMemo);
			break;
			
		case R.id.btnCopy :
			if(PrevMemo==null || PrevMemo.length()==0)
			{
				Toast.makeText(this, "복사할 내용이 없습니다.", Toast.LENGTH_LONG).show();
			}
			else
			{
				edMemo.setText(PrevMemo);
				Toast.makeText(this, "복사 성공", Toast.LENGTH_LONG).show();
			}
			break;
			
		case R.id.labelNewMemo :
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
	protected void onActivityResult(int requestCode, int resultCode, Intent data)
	{
		if(resultCode == RESULT_OK)
		{
			switch(requestCode)
			{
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
	public void onItemClick(AdapterView<?> parent, View view, int position, long id)
	{
		switch (parent.getId())
		{
		case R.id.selectList :
			selectDialog.dismiss();
			edMemo.setText(voiceResults.get(position));
			break;
		}
	}
}
