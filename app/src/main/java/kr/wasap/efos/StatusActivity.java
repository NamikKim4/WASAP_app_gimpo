package kr.wasap.efos;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.db.DbSuChenap;
import kr.wasap.efos.db.DbSuinfo;
import kr.wasap.efos.hanil.HanilListActivity;

public class StatusActivity extends Activity implements OnClickListener {
    
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_status);

		findViewById(R.id.btnBack  ).setOnClickListener(this);
		findViewById(R.id.btnHome  ).setOnClickListener(this);
		findViewById(R.id.btnList  ).setOnClickListener(this);
		findViewById(R.id.btnSearch).setOnClickListener(this);
		findViewById(R.id.btnUpdate).setOnClickListener(this);
		findViewById(R.id.btnStatus).setOnClickListener(this);
		findViewById(R.id.btnLogout).setOnClickListener(this);


		all    = (int) DbSuinfo.getInstance(this).getTotalCount();
		end    = (int) DbSuinfo.getInstance(this).getEndCount();
		yet    = all-end;
		sended = 0;
		arrear = (int) DbSuChenap.getInstance(this).getCount();

		((TextView) findViewById(R.id.value1)).setText(""+all   );
		((TextView) findViewById(R.id.value2)).setText(""+end   );
		((TextView) findViewById(R.id.value3)).setText(""+yet   );
		((TextView) findViewById(R.id.value4)).setText(""+sended);
		((TextView) findViewById(R.id.value5)).setText(""+arrear);

		ProgressBar progress1 = (ProgressBar) findViewById(R.id.bar1);
		progress1.setMax(all);
		progress1.setProgress(all);

		ProgressBar progress2 = (ProgressBar) findViewById(R.id.bar2);
		progress2.setMax(all);
		progress2.setProgress(end);

		ProgressBar progress3 = (ProgressBar) findViewById(R.id.bar3);
		progress3.setMax(all);
		progress3.setProgress(yet);
	}
	
	private int all;
	private int yet;
	private int end;
	private int sended;
	private int arrear;

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.btnBack :
			this.finish();
			break;
		case R.id.btnHome :
			Intent intent1 = new Intent(getApplicationContext(), MenuActivity.class);
			intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
			startActivity(intent1);
			this.finish();
			break;

		case R.id.btnList : {
			@SuppressWarnings("rawtypes")
				Intent intent = new Intent(getApplicationContext(), HanilListActivity.class);
				startActivity(intent);
				this.finish();
			break;
		}
			
		case R.id.btnSearch :
			SearchDialog dialog = new SearchDialog(this);
			dialog.show();
			dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
				@Override
				public void onDismiss(DialogInterface dialog) {
					if(((SearchDialog) dialog).search) {
						dialog.dismiss();
//						SearchDAO searchDAO =  ((SearchDialog) dialog).searchDAO;
//						Intent intent = new Intent(getApplicationContext(), HanilListActivity.class);
//						intent.putExtra("searchDAO",searchDAO);
//						startActivity(intent);
						SearchDAO searchDAO =  ((SearchDialog) dialog).searchDAO;
						Intent returnIntent = new Intent();
						returnIntent.putExtra("searchDAO", searchDAO);
						setResult(0x09, returnIntent);

						StatusActivity.this.finish();
					}
				}
			});
			break;
			
		case R.id.btnStatus :
			Toast.makeText(this, "현재 검침현황입니다.", Toast.LENGTH_LONG).show();
			break;
			
		case R.id.btnLogout :
			this.finish();
			MenuActivity.activity.finish();
			break;
		case R.id.btnUpdate:

			startActivityForResult(new Intent(getApplicationContext(), SortActivity.class),0x03);
			break;
			
		default :
			System.out.println("기능 미구현");
			Toast.makeText(this, "기능 미구현", Toast.LENGTH_LONG).show();
			break;
		}
	}
}
