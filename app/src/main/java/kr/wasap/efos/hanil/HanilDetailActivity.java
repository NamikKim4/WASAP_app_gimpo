package kr.wasap.efos.hanil;

import android.Manifest;
import android.app.AlertDialog;
import android.app.TabActivity;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TabHost;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import java.util.List;

import kr.wasap.efos.MenuActivity;
import kr.wasap.efos.R;
import kr.wasap.efos.SearchDialog;
import kr.wasap.efos.SortActivity;
import kr.wasap.efos.StatusActivity;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.TabUtil;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.dao.SuChenapDAO;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.db.DbSuChenap;
import kr.wasap.efos.db.DbSuinfo;

/*
 * 상세정보
 */
@SuppressWarnings("deprecation")
public class HanilDetailActivity extends TabActivity implements OnClickListener
{
	private String meterKey;
	private SuinfoDAO meter;
	private Button btnSearch;
	private TabHost tabHost;
	private boolean longclickYN;

	
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_detail);

		Intent intent = getIntent();
		meterKey = intent.getStringExtra("meterKey");
		setupPermission();
		longclickYN = intent.getBooleanExtra("longclick", false);
		meter = DbSuinfo.getInstance(this).getOne(meterKey);
		if(meter == null) { 	return;		}
		
		TextView detailClientNum  = (TextView) findViewById(R.id.detailClientNum );
		TextView detailClientName = (TextView) findViewById(R.id.detailClientName);
		TextView detailAddress    = (TextView) findViewById(R.id.detailAddress   );
		TextView detailTel        = (TextView) findViewById(R.id.detailTel       );

		detailClientNum .setText(meter.getSUY_NO());
		detailAddress   .setText(meter.getSUY_ADDR1());
		detailClientName.setText(meter.getSUY_NAME1()==null? "": meter.getSUY_NAME1());
		detailTel       .setText(meter.getTELHP());
		
		tabHost = getTabHost();
		
		Intent i1 = new Intent(this, HanilDetailAccrueActivity.class);
		Intent i2 = new Intent(this, HanilDetailFeeActivity   .class);
		Intent i3 = new Intent(this, HanilDetailArrearActivity.class);
		Intent i4 = new Intent(this, HanilMemoMemoActivity.class);
//		Intent i4 = new Intent(this, HanilMemoListActivity.class); //20170105
		Intent i5 = new Intent(this, HanilCameraActivity.class); //20161207
		Intent i6 = new Intent(this, HanilMemoMeterLocActivity.class); //계량기위치 추가
		Intent i7 = new Intent(this, HanilJichimPhotoActivity.class); // 20260122 지침사진 추가


		i1.putExtra("meterKey", meterKey);
		i1.putExtra("longclick", longclickYN);
		i2.putExtra("meterKey", meterKey);
		i2.putExtra("longclick", longclickYN);
		i3.putExtra("meterKey", meterKey);
		i3.putExtra("longclick", longclickYN);
		i4.putExtra("meterKey", meterKey);
		i4.putExtra("longclick", longclickYN);
		i5.putExtra("meterKey", meterKey); //20161207
		i5.putExtra("longclick", longclickYN);
		i6.putExtra("meterKey", meterKey);		//계량기위치 추가
		i6.putExtra("longclick", longclickYN);
		i7.putExtra("meterKey", meterKey);	//20260122 지침사진 추가
		i7.putExtra("longclick", longclickYN);

		tabHost.addTab(tabHost.newTabSpec("1").setIndicator("누적").setContent(i1));
		tabHost.addTab(tabHost.newTabSpec("2").setIndicator("요금").setContent(i2));
		tabHost.addTab(tabHost.newTabSpec("3").setIndicator("체납").setContent(i3));
		tabHost.addTab(tabHost.newTabSpec("4").setIndicator("메모").setContent(i4));
		tabHost.addTab(tabHost.newTabSpec("5").setIndicator("카메라").setContent(i5)); //20161207
		tabHost.addTab(tabHost.newTabSpec("6").setIndicator("계기위치").setContent(i6));	//계량기위치 추가
		tabHost.addTab(tabHost.newTabSpec("7").setIndicator("지침사진").setContent(i7)); // 20260122 지침사진 추가

		tabUtil = new TabUtil(this, tabHost);
		tabUtil.init(intent.getIntExtra("tab", 0));

		TextView topGumYN   = (TextView) findViewById(R.id.btnRead  );
		TextView topMemo   = (TextView) findViewById(R.id.topMemo  );
		TextView topChenap = (TextView) findViewById(R.id.topChenap);
		

		List<SuChenapDAO> arrearList = DbSuChenap.getInstance(this).getSUYList(meterKey);
		if(arrearList.size() > 0) { // 체납이 있을경우
			topChenap.setBackgroundResource(R.drawable.memo_red_border);
		}

		if(meter.getMEMOYN()!=null && meter.getMEMOYN().equals("Y")){
			topMemo.setBackgroundResource(R.drawable.memo_red_border);
		}

		if(meter.getGUMYN()!=null && meter.getGUMYN().equals("Y")){
			topGumYN.setBackgroundResource(R.drawable.memo_red_border);
		}


		findViewById(R.id.btnRead).setOnClickListener(this);
		topChenap.setOnClickListener(this);
		topMemo  .setOnClickListener(this);		

		
		findViewById(R.id.btnList).setOnClickListener(this);
		btnSearch = (Button) findViewById(R.id.btnSearch);
		btnSearch.setOnClickListener(this);
		findViewById(R.id.btnUpdate).setOnClickListener(this);
		findViewById(R.id.btnStatus).setOnClickListener(this);
		findViewById(R.id.btnLogout).setOnClickListener(this);

		findViewById(R.id.btnBack).setOnClickListener(this);
		findViewById(R.id.btnHome).setOnClickListener(this);


	}
	
	boolean first = true;
	private TabUtil tabUtil;
	@Override
	public void onWindowFocusChanged(boolean hasFocus)
	{
		if(first)
		{
			LayoutParams params = (LayoutParams) tabHost.getLayoutParams();
			params.height = tabHost.getMeasuredHeight();
			params.weight = 0;
			tabHost.setLayoutParams(params);
			
			View info = findViewById(R.id.LinearLayout2);
			params = (LayoutParams) info.getLayoutParams();
			params.weight = 1;
			info.setLayoutParams(params);
			
			first = false;
		}
	}


	@Override
	public void onClick(View v)
	{
		Intent intent;
		switch(v.getId())
		{
		case R.id.btnRead :
//			intent = new Intent(getApplicationContext(), HanilReadActivity.class);
//			intent.putExtra("meterKey", meterKey);
//			startActivity(intent);
			if(longclickYN){ //목록에서 롱클릭으로 상세화면 들어온거면 검침액티비티 생성해서 이동
				intent = new Intent(getApplicationContext(), HanilReadActivity.class);
				intent.putExtra("meterKey", meterKey);
				startActivity(intent);
			}

			this.finish();
			break;
			
		case R.id.topChenap :
			tabUtil.init(2);
			break;
			
		case R.id.topMemo :
			tabUtil.init(3);
			break;
			
		case R.id.btnList :
			setResult(0x07, null);
			this.finish();
			break;
		case R.id.btnUpdate:
			startActivity(new Intent(getApplicationContext(), SortActivity.class));
			//this.finish();
			break;
			
		case R.id.btnSearch :
			SearchDialog dialog = new SearchDialog(this);
			dialog.show();
			dialog.setOnDismissListener(new OnDismissListener() {
				@Override
				public void onDismiss(DialogInterface dialog) {
					// 검색
					if(((SearchDialog) dialog).search) {
						dialog.dismiss();

//						SearchDAO searchDAO =  ((SearchDialog) dialog).searchDAO;
//						Intent intent = new Intent(getApplicationContext(), HanilListActivity.class);
//						intent.putExtra("searchDAO",searchDAO);
//						startActivity(intent);
//						HanilReadActivity.activity.finish();
						SearchDAO searchDAO =  ((SearchDialog) dialog).searchDAO;
						Intent returnIntent = new Intent();
						returnIntent.putExtra("searchDAO", searchDAO);
						setResult(0x09, returnIntent);
						Config.searchDAO = searchDAO;

						HanilDetailActivity.this.finish();
					}
				}
			});
			break;

		case R.id.btnStatus :
			startActivityForResult(new Intent(getApplicationContext(), StatusActivity.class),0x03);

//			startActivity(new Intent(getApplicationContext(), StatusActivity.class));
//			this.finish();
//			HanilListActivity.activity.finish();
			break;
			
		case R.id.btnLogout :
			this.finish();
			HanilListActivity.activity.finish();
			MenuActivity.activity.finish();
			break;
			
		case R.id.btnHome :
			AlertDialog.Builder builder1 = new AlertDialog.Builder(this);
			builder1.setTitle("화면이동").setMessage("홈으로 이동하시겠습니까?").setCancelable(true)
					.setPositiveButton("확인", new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which)
						{
							Intent intent1 = new Intent(getApplicationContext(), MenuActivity.class);
							intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
							startActivity(intent1);
						}
					})
					.setNegativeButton("취소", new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {

						}
					});

			AlertDialog dialog1 = builder1.create();
			dialog1.show();
			break;

			case R.id.btnBack :
				if(longclickYN){ //목록에서 롱클릭으로 상세화면 들어온거면 검침액티비티 생성해서 이동
					intent = new Intent(getApplicationContext(), HanilReadActivity.class);
					intent.putExtra("meterKey", meterKey);
					startActivity(intent);
				}
			this.finish();
			break;
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if(resultCode == 0x09) {
			SearchDAO searchDAO =  (SearchDAO) data.getSerializableExtra("searchDAO");//((SearchDialog) dialog).searchDAO;
			Intent returnIntent = new Intent();
			returnIntent.putExtra("searchDAO", searchDAO);
			setResult(0x09, returnIntent);

			HanilDetailActivity.this.finish();
		}
	}
	private void setupPermission()
	{
		if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
		{
			if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)== PackageManager.PERMISSION_DENIED)
			{
				requestPermissions(new String[]{Manifest.permission.CAMERA},0);
			}
		}
	}

	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if ((keyCode == KeyEvent.KEYCODE_BACK)) {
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
