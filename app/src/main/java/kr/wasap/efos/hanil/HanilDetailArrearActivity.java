package kr.wasap.efos.hanil;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.dao.SuChenapDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuChenap;
import kr.wasap.efos.db.DbSuinfo;

/*
 * 상세정보 - 체납
 */
public class HanilDetailArrearActivity extends Activity
{

	private String meterKey;
	private boolean longclickYN;
	private SuinfoDAO meter;
	private List<SuChenapDAO> arrearList;
	private ListView logListTable;
	private TextView arrearTotal;
	private TextView arrearCount;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_detail_arrear);

		Intent intent = getIntent();
		meterKey = intent.getStringExtra("meterKey");
		longclickYN = intent.getBooleanExtra("longclick", false);
		meter = DbSuinfo.getInstance(this).getOne(meterKey);
		if(meter == null) {
			return;
		}

		arrearList = DbSuChenap.getInstance(this).getSUYList(meterKey);

		logListTable = (ListView) findViewById(R.id.arrearListTable);
		ArrearAdapter logAdapter = new ArrearAdapter(this, arrearList);
		logListTable.setAdapter(logAdapter);
		
		arrearTotal = (TextView) findViewById(R.id.arrearTotal);
		arrearCount = (TextView) findViewById(R.id.arrearCount);
		int total = 0;

		/*
		for(SuChenapDAO arrear : arrearList) {
			if( arrear.getJANABGUM()!=null &&  !arrear.getJANABGUM().isEmpty()) total += Integer.valueOf(arrear.getJANABGUM());
			if( arrear.getHANABGUM()!=null &&  !arrear.getHANABGUM().isEmpty()) total += Integer.valueOf(arrear.getHANABGUM());
			if( arrear.getSANABGUM()!=null &&  !arrear.getSANABGUM().isEmpty()) total += Integer.valueOf(arrear.getSANABGUM());
		}
		*/

		//20161108
		for(SuChenapDAO arrear : arrearList)
		{
			if( arrear.getChenapPay()!=null &&  !arrear.getChenapPay().isEmpty()) total += Integer.valueOf(arrear.getChenapPay());
		}

		arrearTotal.setText("총체납액 " + String.format("%,d", total) + "원");
		arrearCount.setText("체납횟수 " + arrearList.size() + "회");
	}
	
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if ((keyCode == KeyEvent.KEYCODE_BACK)) {
//			Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
//			intent.putExtra("meterKey", meterKey);
//			startActivity(intent);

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
	
	public static class ArrearAdapter extends ArrayAdapter<SuChenapDAO> {
		
		private LayoutInflater inflater;
		private List<SuChenapDAO> arrears;

		public ArrearAdapter(Context context, List<SuChenapDAO> arrears) {
			super(context, R.layout.arrear_item);
			inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			this.arrears = arrears;
		}		

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if(convertView == null) {
				convertView = inflater.inflate(R.layout.arrear_item, parent, false);
			}

			SuChenapDAO arrear = arrears.get(position);

			if(arrear.getGOJIYYMM()!=null && arrear.getGOJIYYMM().length()>=6) {
				((TextView) convertView.findViewById(R.id.arrearDate)).setText("" + arrear.getGOJIYYMM().toString().substring(0, 4) + "." + arrear.getGOJIYYMM().toString().substring(4, 6));
			} else {
				((TextView) convertView.findViewById(R.id.arrearDate)).setText("" + arrear.getGOJIYYMM());
			}

			//((TextView) convertView.findViewById(R.id.arrearDate)).setText("" + arrear.getGOJIYYMM());
			((TextView) convertView.findViewById(R.id.arrearFee4 )).setText(arrear.getChenapPay()==null?"0" : String.format("%,d", Integer.parseInt(arrear.getChenapPay()))+"원"); //20161109
			/*
			((TextView) convertView.findViewById(R.id.arrearFee1 )).setText(arrear.getSANABGUM()==null?"0" : arrear.getSANABGUM()+"원");
			((TextView) convertView.findViewById(R.id.arrearFee2 )).setText(arrear.getHANABGUM()==null?"0" : arrear.getHANABGUM()+"원");
			((TextView) convertView.findViewById(R.id.arrearFee3 )).setText(arrear.getJANABGUM()==null?"0" : arrear.getJANABGUM()+"원");
*/
			
			return convertView;
		}

		@Override
		public SuChenapDAO getItem(int position) {
			return arrears.get(position);
		}

		@Override
		public long getItemId(int position) {
			return position;
		}

		@Override
		public int getCount() {
			return arrears.size();
		}
		
	}
}
