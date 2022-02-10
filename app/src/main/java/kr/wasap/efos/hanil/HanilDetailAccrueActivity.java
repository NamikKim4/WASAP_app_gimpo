package kr.wasap.efos.hanil;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.ListView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.dao.SuHistoryDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuHistory;
import kr.wasap.efos.db.DbSuinfo;

/*
 * 상세정보 - 사용내역
 */
public class HanilDetailAccrueActivity extends Activity
{
	private String meterKey;
	private boolean longclickYN;
	private SuinfoDAO meter;
	private List<SuHistoryDAO> logList;
	private ListView logListTable;
	private LogAdapter logAdapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_detail_accrue);
		
		Intent intent = getIntent();
		meterKey = intent.getStringExtra("meterKey");
		longclickYN = intent.getBooleanExtra("longclick", false);
		meter =  DbSuinfo.getInstance(this).getOne(meterKey);
		if(meter == null) {
			return;
		}

		// 이번 달 제외하고 불러오기
		logList = DbSuHistory.getInstance(this).getSUYAll(meterKey);
		//이번달
/*		if(meter.getGUMYN()!=null && meter.getGUMYN().equals("Y"))
		{
			logList.add(0,new SuHistoryDAO(meter. getSUY_NO(),Helper.getCurrentMonth(this),meter.getGUMDATE(),meter.getGUMCODE(),
					meter.getJICHIM(),meter.getUSED(), ""));


		}*/
		logListTable = (ListView) findViewById(R.id.logListTable);
		logAdapter = new LogAdapter(this, logList);
		logListTable.setAdapter(logAdapter);
	}
	
	public boolean onKeyDown(int keyCode, KeyEvent event)
	{
		if ((keyCode == KeyEvent.KEYCODE_BACK))
		{
			if(longclickYN){ //목록에서 롱클릭으로 상세화면 들어온거면 백키 클릭시 검침액티비티로 이동
				Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
				intent.putExtra("meterKey", meterKey);
				startActivity(intent);
			}
			this.finish();
			
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}
	
}
