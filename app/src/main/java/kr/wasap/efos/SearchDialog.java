package kr.wasap.efos;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.db.DbSuinfo;
import kr.wasap.efos.hanil.HanilListActivity;


public class SearchDialog extends Dialog implements View.OnClickListener
{

	private Spinner searchStatus;
	//private Spinner searchJawon; //20170201
	private Spinner searchBungu;	//20170201
	private EditText searchClientNum;
	private EditText searchClientName;
	private EditText searchAddr, searchMeterNum;
//	private EditText searchTel;
//	private EditText searchArrearNum;
//	private EditText searchArrearFee;
//	private EditText searchMemo;

	public boolean search = false;
	public SearchDAO searchDAO;

	public SearchDialog(Context context)
	{
		super(context, android.R.style.Theme_Translucent_NoTitleBar);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);

		setContentView(R.layout.dialog_search);

		SearchDAO searchDAO = HanilListActivity.searchDAO;

		initControls();
		initData();

		//searchStatus.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_item, R.id.spinnerText, Arrays.asList(Config.alState)));

		if(searchDAO !=null)
		{
			searchClientNum.setText(searchDAO.getSUY_NO() == null ? "" : searchDAO.getSUY_NO());
			searchClientName.setText(searchDAO.getSUY_NAME1()== null ? "" : searchDAO.getSUY_NAME1());
			searchAddr.setText(searchDAO.getSUY_ADDR() == null ?"" : searchDAO.getSUY_ADDR());
			searchClientNum.setText("");
			searchClientName.setText("");
			searchAddr.setText("");
			searchMeterNum.setText("");

//			searchAddress.setText(searchDAO.getSUY_ADDR() == null ? "" : searchDAO.getSUY_ADDR());
//			searchTel.setText(searchDAO.getSUY_TELNO() == null ? "" : searchDAO.getSUY_TELNO());
//			searchArrearNum.setText(searchDAO.getCHENAPCNT() == null ? "" : searchDAO.getCHENAPCNT());
//			//searchArrearFee.setText(searchDAO.getC().searchArrearFee == null ? "" : ListActivity.searchArrearFee);
//			searchMemo.setText(searchDAO.getMEMO() == null ? "" : searchDAO.getMEMO());
		}
	}

	private void initControls()
	{
		findViewById(R.id.outside  ).setOnClickListener(this);
		findViewById(R.id.btnCancel ).setOnClickListener(this);
		findViewById(R.id.btnSearch).setOnClickListener(this);

		searchStatus     = (Spinner ) findViewById(R.id.searchStatus    );
		//searchJawon		= (Spinner) findViewById(R.id.searchJawon);	//20170201
		searchBungu		 = (Spinner) findViewById(R.id.searchBungu); 	//20170201
		searchClientNum  = (EditText) findViewById(R.id.searchClientNum );
		searchAddr       = (EditText) findViewById(R.id.searchClientAddr);
        searchMeterNum       = (EditText) findViewById(R.id.searchMeterNum);

		searchClientName = (EditText) findViewById(R.id.searchClientName);
//		searchAddress    = (EditText) findViewById(R.id.searchAddress   );
//		searchTel        = (EditText) findViewById(R.id.searchTel       );
//		searchArrearNum  = (EditText) findViewById(R.id.searchArrearNum );
//		searchArrearFee  = (EditText) findViewById(R.id.searchArrearFee );
//		searchMemo       = (EditText) findViewById(R.id.searchMemo      );


		searchClientNum  .setOnEditorActionListener(action);
		searchClientName .setOnEditorActionListener(action);
		searchAddr       .setOnEditorActionListener(action);
        searchMeterNum       .setOnEditorActionListener(action);
//		searchTel        .setOnEditorActionListener(action);
//		searchArrearNum  .setOnEditorActionListener(action);
//		searchArrearFee  .setOnEditorActionListener(action);
//		searchMemo       .setOnEditorActionListener(action);
	}

	private void initData()
	{

		//분구
		ArrayList<String> bungu = DbSuinfo.getInstance(getContext()).getBunGuItem();
		List<String> alBungu  = new ArrayList<String>();
		alBungu.clear();
		alBungu.add("전체"  );
		alBungu.addAll(bungu);
		searchBungu.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_item, R.id.spinnerText,  alBungu));

		//분류조건
		searchStatus.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_item, R.id.spinnerText, Arrays.asList(Config.alState)));

		//20170201 자원구분
//		ArrayList<String> alJawon = new ArrayList<>();
//		alJawon.add("전체");
//		alJawon.add("상수");
//		alJawon.add("지하수");
//		searchJawon.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_item, R.id.spinnerText, alJawon));

		for(int i=0; i<alBungu.size(); i++)
		{
			if(HanilListActivity.bunguState.equals(alBungu.get(i).toString()))
			{
				searchBungu.setSelection(i);
				break;
			}
		}

		searchStatus.setSelection(HanilListActivity.spinnerState);
		//searchJawon.setSelection(HanilListActivity.JawonState);

		searchClientNum  .setText(null);
		searchClientName .setText(null);
		searchAddr       .setText(null);
        searchMeterNum       .setText(null);
//		searchAddress    .setText(null);
//		searchTel        .setText(null);
//		searchArrearNum  .setText(null);
//		searchArrearFee  .setText(null);
//		searchMemo       .setText(null);
	}


	TextView.OnEditorActionListener action = new TextView.OnEditorActionListener(){

		@Override
		public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
			goSearch();

			return false;
		}
	};


	@Override
	public void onClick(View v)
	{
		switch (v.getId())
		{
//		case R.id.outside :
		case R.id.btnCancel:
			this.cancel();
			break;
			
		case R.id.btnSearch :
			goSearch();
			break;

		default:
			break;
		}
	}

	private void goSearch()
	{
		int status = searchStatus.getSelectedItemPosition();
		int nbungu = searchBungu.getSelectedItemPosition();

		String bungu = searchBungu.getSelectedItem().toString();	//20170201
		HanilListActivity.spinnerState = status;
		HanilListActivity.bunguState = bungu;

		/*searchDAO = new SearchDAO(status, nbungu, bungu, searchClientNum.getText().toString(),searchClientName.getText().toString() );*/
		searchDAO = new SearchDAO(status, nbungu, bungu, searchClientNum.getText().toString(),
				        searchClientName.getText().toString(),searchAddr.getText().toString() ,searchMeterNum.getText().toString() );
		search = true;
		this.dismiss();
	}

}
