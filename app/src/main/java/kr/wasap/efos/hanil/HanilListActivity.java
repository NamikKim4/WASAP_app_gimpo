package kr.wasap.efos.hanil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import kr.wasap.efos.MenuActivity;
import kr.wasap.efos.R;
import kr.wasap.efos.SearchDialog;
import kr.wasap.efos.SortActivity;
import kr.wasap.efos.StatusActivity;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.dao.SuinfoListDAO;
import kr.wasap.efos.db.DbSuinfo;
import kr.wasap.efos.db.DbUser;
import kr.wasap.efos.hanil.adapter.HanilAdapter;

public class HanilListActivity extends Activity implements View.OnClickListener,OnItemSelectedListener, OnItemClickListener,AdapterView.OnItemLongClickListener
{
	public static Activity activity;

	public static Spinner selectStatus;
	private static Spinner selectBungu;
	private  static Spinner selectSort;
	private TextView btninit;

	public static String bunguState  = "전체" ;

	public static int spinnerState=0, sortState=0, JawonState=0;

	public static List<String> alBungu  = new ArrayList<String>();
	public static ArrayList<SuinfoListDAO> alSuinfoList  = new ArrayList<>();
	public static ArrayList<SuinfoListDAO> alSuList  = new ArrayList<>();  //20170302 수용가리스트

	public static SearchDAO searchDAO;
	public static HanilAdapter suinfoAdapter;

	private  String sql = "", sortqry="";

	boolean isFirst = true;

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_hanil_list);
		activity = this;

		reset();

		searchDAO = (SearchDAO) getIntent().getSerializableExtra("searchDAO");

		initControls();
		initData();


		Handler mHandler = new Handler();
		mHandler.postDelayed(new Runnable() { //1초 후 실행 //postDelay가 몇초 대기후 실행
			@Override
			public void run() {
				isFirst = false;
			}
		}, 1000);

	}

	private void initControls()
	{
		findViewById(R.id.btnBack).setOnClickListener(this);
		findViewById(R.id.btnHome).setOnClickListener(this);
		findViewById(R.id.btnStatus).setOnClickListener(this);
		findViewById(R.id.btnList).setOnClickListener(this);
		findViewById(R.id.btnSearch).setOnClickListener(this);
		findViewById(R.id.btnLogout).setOnClickListener(this);
		findViewById(R.id.btnUpdate).setOnClickListener(this);
		findViewById(R.id.btninit).setOnClickListener(this);


		selectStatus = (Spinner) findViewById(R.id.selectStatus);
		selectBungu  = (Spinner) findViewById(R.id.selectBungu );
		selectSort = (Spinner) findViewById(R.id.selectSort); 	//20170106
		selectStatus.setOnItemSelectedListener(this);
		selectBungu .setOnItemSelectedListener(this);
		selectSort.setOnItemSelectedListener(this);	//20170106


		ListView listTable = (ListView)findViewById(R.id.listTable);
		suinfoAdapter = new HanilAdapter(this,alSuinfoList);
		listTable.setAdapter(suinfoAdapter);
		listTable.setOnItemClickListener(this);
		listTable.setOnItemLongClickListener(this);

		((TextView)findViewById(R.id.userName)).setText(DbUser.getInstance(this).getName());
	}

	private void initData()
	{
		//분구
		ArrayList<String> bungu = DbSuinfo.getInstance(activity).getBunGuItem();
		alBungu.clear();
		alBungu.add("전체"  );
		alBungu.addAll(bungu);
		selectBungu.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, alBungu));

		//분류조건
		selectStatus.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item,
				new ArrayList<String>(Arrays.asList(Config.alState))));

		//20170106 정렬순서
		ArrayList<String> alSort = new ArrayList<>();
		alSort.add("연번순");
		alSort.add("검침순로");
		alSort.add("수용가번호");
		selectSort.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, alSort));

		//20170201 자원구분
//		ArrayList<String> alJawon = new ArrayList<>();
//		alJawon.add("자원선택");
//		alJawon.add("상수");
//		alJawon.add("지하수");
//		selectJawon.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, alJawon));

		refresh();
	}

	private void refresh()
	{
		String Jawonqry="", Stateqry="", Bunguqry="", Searchqry="";
		Config.searchDAO=null;
		if(searchDAO!=null)
		{
			spinnerState = searchDAO.getState();
			JawonState = searchDAO.getJawon();
			bunguState = searchDAO.getBungu();
			selectStatus.setSelection(spinnerState);
			//selectJawon.setSelection(JawonState);
			selectBungu.setSelection(searchDAO.getnBungu());

			if(!TextUtils.isEmpty(searchDAO.getSUY_NO()))
			{
				Searchqry += " and SuNo like '%" + searchDAO.getSUY_NO()+"%' ";
			}
			if(!TextUtils.isEmpty(searchDAO.getSUY_NAME1()))
			{
				Searchqry += " and SuName like '%" + searchDAO.getSUY_NAME1()+"%' ";
			}
			/*if(!TextUtils.isEmpty(searchDAO.getSUY_ADDR()))
			{
				Searchqry += " and (SuAddr like '%" + searchDAO.getSUY_ADDR()+"%'  ";
			}*/
			if(!TextUtils.isEmpty(searchDAO.getSUY_TELNO()))
			{
				Searchqry += " and SuTel like '%" + searchDAO.getSUY_TELNO()+"%' ";
			}

			if(!TextUtils.isEmpty(searchDAO.getMEMO()))
			{
				Searchqry += " and Memo like  '%" + searchDAO.getMEMO()+"%' ";
			}
			if(!TextUtils.isEmpty(searchDAO.getSUY_ADDR()))
			{
				Searchqry += " and SuAddr like '%" + searchDAO.getSUY_ADDR()+"%' ";
			}
			if(!TextUtils.isEmpty(searchDAO.getMETERNUM()))
			{
				Searchqry += " and MeterNo like '%" + searchDAO.getMETERNUM()+"%' ";
			}
		}

		switch (spinnerState)
		{
			case 0 : Stateqry= ""; break;
			case 1 : Stateqry = " and GUMYN like 'Y' ";  break; //검침완료
			case 2 : Stateqry = " and GUMYN like 'N' ";  break; //미검
			case 3 : Stateqry = " and MEMOYN like 'Y' "; break; //당월메모
			case 4 : Stateqry = " and ImageYN = 'Y' ";   break; //영상
			case 5 : Stateqry = " and OmrCodeYN='Y' "; break; //AS //" and (Length(OmrCode) > 0 and OmrCode != '00') "; break; //AS
			case 6 : Stateqry = " and ChenapCnt > 0 ";   break; //체납			//20190207
			case 7 : Stateqry = " and JeonGamYN = 'Y' ";   break; //증감
			case 8 : Stateqry = " and CamImgYN = 'Y' ";   break; //카메라
		}

		if(bunguState.equals("전체")) Bunguqry = "";

		else Bunguqry = " and Bungu = '"+bunguState+"' ";

		switch (sortState){
			case 0 : sortqry = " order by cast (seq as INTEGER), SuNo"; break;
			case 1 : sortqry = " order by Sunro, SuNo "; break;
			case 2 : sortqry = " order by SuNo "; break;
		}

        sql = Stateqry + Bunguqry + Searchqry;
        if(sql.length() > 0 ) sql = " where " + sql.substring(5);

        Log.d("moon", sql);


		ArrayList<SuinfoListDAO> tempSuinfo = DbSuinfo.getInstance(activity).getSuinfoList(sql, sortqry);
		alSuinfoList.clear();
		alSuinfoList.addAll(tempSuinfo);

		//리스트(전체수용가)
		String sql1 = Stateqry + Bunguqry;
		if(sql1.length() > 0 ) sql1 = " where " + sql1.substring(5);
		alSuList.clear();
		alSuList.addAll(DbSuinfo.getInstance(activity).getSuinfoList(sql1, sortqry));

		suinfoAdapter.getFilter().filter(null);  //20170106 추가해주니 검색에서 조회하고 난 뒤 수용가목록에서 조회시 잘됨.
		suinfoAdapter.notifyDataSetChanged();

		//20161207 검침대상 수 위치변경
		refreshComplete();
	}

	private void refreshComplete(){
		if(sql != "") {
			((TextView) findViewById(R.id.listCount)).setText("검침 대상 : " + DbSuinfo.getInstance(activity).getCount(sql));
		}
		else {
			((TextView) findViewById(R.id.listCount)).setText("검침 대상 : " + DbSuinfo.getInstance(activity).getCount());
		}
	}




	@Override
	protected void onResume() {
		super.onResume();
//		if(searchDAO!=null) {
//			refreshComplete();
//		}

	}


	@Override
	public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
		switch(parent.getId()) {
			case R.id.selectStatus :
				spinnerState = position;
				break;
			case R.id.selectBungu :
				bunguState = alBungu.get(position);
				break;
			case R.id.selectSort :
				sortState = position;
				break;
			case R.id.selectJawon :	//20170201
				JawonState = position;
				break;
		}

		searchDAO = null;
		if(!isFirst)
		{
			refresh();
		}

	}



	@Override
	public void onNothingSelected(AdapterView<?> parent) {

	}

	private void reset()
	{
		searchDAO = null;
		spinnerState = 0; sortState=0; //JawonState=0;
		bunguState= "전체";
		sql = "";
	}

	@Override
	public void onClick(View v)
	{

		switch (v.getId())
		{
			case R.id.btnList :
				Toast.makeText(this, "현재 수용가목록입니다.", Toast.LENGTH_LONG).show();
				break;

			case R.id.btnHome:

				AlertDialog.Builder builder1 = new AlertDialog.Builder(activity);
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
			case R.id.btnBack:
				Intent intent1 = new Intent(getApplicationContext(), MenuActivity.class);
				intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				startActivity(intent1);

				break;
			case R.id.btnLogout : //로그아웃
				this.finish();
				MenuActivity.activity.finish();
				break;

			case R.id.btnStatus :
				startActivityForResult(new Intent(getApplicationContext(), StatusActivity.class),0x03);
				break;


			case R.id.btnSearch :
				SearchDialog dialog = new SearchDialog(this);
				dialog.show();
				dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
					@Override
					public void onDismiss(DialogInterface dialog) {
						// 검색
						if(((SearchDialog) dialog).search) {
							dialog.dismiss();
							searchDAO =  ((SearchDialog) dialog).searchDAO;
							isFirst = true;
							refresh();
							Handler mHandler = new Handler();
							mHandler.postDelayed(new Runnable() { //1초 후 실행 //postDelay가 몇초 대기후 실행
								@Override
								public void run() {
									isFirst = false;
								}
							}, 1000);
//							suinfoAdapter.getFilter().filter(null);
//							suinfoAdapter.notifyDataSetChanged();
						}
					}
				});
				break;
			case R.id.btnUpdate:
				startActivityForResult(new Intent(activity, SortActivity.class),0x03);
				break;

			case R.id.btninit:
				initControls();
				initData();
				break;
		}


	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data)
	{
		super.onActivityResult(requestCode, resultCode, data);
		if(requestCode == 0x03)
		{
			if(resultCode == 0x09)
			{
				searchDAO = (SearchDAO) data.getSerializableExtra("searchDAO");
				isFirst = true;

				refresh();

				Handler mHandler = new Handler();
				mHandler.postDelayed(new Runnable() { //1초 후 실행 //postDelay가 몇초 대기후 실행
					@Override
					public void run() {
						isFirst = false;
					}
				}, 1000);

			}
			else if(resultCode == 0x07)
			{
				Intent intent = new Intent(activity, HanilReadActivity.class);
				intent.putExtra("meterKey", data.getStringExtra("meterKey"));
				intent.putExtra("position", data.getIntExtra("position",-1));
				startActivityForResult(intent,0x03);
			}
			else
			{
				searchDAO = Config.searchDAO;
				if(searchDAO != null)
				{
					isFirst = true;

					refresh();

					Handler mHandler = new Handler();
					mHandler.postDelayed(new Runnable() { //1초 후 실행 //postDelay가 몇초 대기후 실행
						@Override
						public void run() {
							isFirst = false;
						}
					}, 1000);
				}
				else
				{
					//검침화면에서 백했을 때 수용가목록이 갱신됨.(검침완료여부등) //현재 보고 있던 위치는 그대로 유지됨.
					ArrayList<SuinfoListDAO> tempSuinfo = DbSuinfo.getInstance(activity).getSuinfoList(sql, sortqry);
					alSuinfoList.clear();
					alSuinfoList.addAll(tempSuinfo);

					suinfoAdapter.notifyDataSetChanged();

					refreshComplete();
				}
			}
		}
		else if(requestCode == 0x04)
		{
			searchDAO = null;
			spinnerState = 0;
			bunguState= "전체";
			selectStatus.setSelection(spinnerState);
			selectBungu.setSelection(0);
			selectSort.setSelection(0); //20170106 //초기순서 : 검침순로
			refresh();
		}
	}


	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id)
	{
		Intent intent = new Intent(activity, HanilReadActivity.class);
		intent.putExtra("meterKey", suinfoAdapter.getItem(position).getSUY_NO());
		intent.putExtra("position", position);
		startActivityForResult(intent,0x03);
	}

	@Override
	public boolean onItemLongClick(AdapterView<?> parent, View view, final int position, long id)
	{
		AlertDialog.Builder alertBuilder = new AlertDialog.Builder(HanilListActivity.this);
		alertBuilder.setIcon(R.drawable.ic_launcher);
		// List Adapter 생성
		final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
				HanilListActivity.this,
				android.R.layout.select_dialog_item);
		adapter.add("상세");
		adapter.add("체납");
		adapter.add("메모");

		// 버튼 생성
		alertBuilder.setNegativeButton("취소",
				new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog,
										int which) {
						dialog.dismiss();
					}
				});
		alertBuilder.setAdapter(adapter,
				new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog,
										int id) {
						switch (id){
							case 0:
								Intent intent0 = new Intent(getApplicationContext(), HanilDetailActivity.class);
								intent0.putExtra("meterKey",  suinfoAdapter.getItem(position).getSUY_NO());
								intent0.putExtra("tab", 0);
								intent0.putExtra("longclick", true);
								startActivityForResult(intent0,0x03);
								//startActivity(intent0);
								break;
							case 1:
								Intent intent1 = new Intent(getApplicationContext(), HanilDetailActivity.class);
								intent1.putExtra("meterKey",  suinfoAdapter.getItem(position).getSUY_NO());
								intent1.putExtra("tab", 2);
								intent1.putExtra("longclick", true);
								startActivityForResult(intent1,0x03);
								//startActivity(intent1);
								break;
							case 2:
								Intent intent2 = new Intent(getApplicationContext(), HanilDetailActivity.class);
								intent2.putExtra("meterKey",  suinfoAdapter.getItem(position).getSUY_NO());
								intent2.putExtra("tab", 3);
								intent2.putExtra("longclick", true);
								startActivityForResult(intent2,0x03);
								//startActivity(intent2);
								break;
						}
					}
				});
		alertBuilder.show();

		return true;
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		switch (keyCode) {
			case KeyEvent.KEYCODE_VOLUME_UP :
				for(int i=0; i<Config.styles.length; i++)
				{
					if(Config.styles[i] == Config.style)
					{
						if(i > 0)
						{
							setTheme(Config.style = Config.styles[i-1]);
							suinfoAdapter.notifyDataSetChanged();
						}
						else
						{
							Toast.makeText(this, "가장 큰 크기입니다.", Toast.LENGTH_LONG).show();
						}
						break;
					}
				}
				return true;

			case KeyEvent.KEYCODE_VOLUME_DOWN :
				for(int i=0; i<Config.styles.length; i++)
				{
					if(Config.styles[i] == Config.style)
					{
						if(i < Config.styles.length-1)
						{
							setTheme(Config.style = Config.styles[i+1]);
							suinfoAdapter.notifyDataSetChanged();
						} else {
							Toast.makeText(this, "가장 작은 크기입니다.", Toast.LENGTH_LONG).show();
						}
						break;
					}
				}
				return true;
			case KeyEvent.KEYCODE_BACK :
				reset();
                this.finish();
				//startActivityForResult(new Intent(getApplicationContext(), MenuActivity.class),0x04);
			default :
				return super.onKeyDown(keyCode, event);
		}
	}

}


