package kr.wasap.efos;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import kr.wasap.efos.company.JHelper;

/*
 * 항목 수정 Dialog
 */
public class InjSayuDialog extends Dialog implements View.OnClickListener, OnItemSelectedListener {

	private boolean update = false;
	private String value = "";

	private TextView txtTitle;
	private EditText edText;
	private Spinner selectSangyonggu;
	private Button btnOk;

	private String EditText="", PDASuNo="", Title="", c="";
	private String[] sangyonggu={""};
	private int ems=80;

	public String getValue() {
		return update ? value : null;
	}
	public String getEditText() { return EditText; }


	public InjSayuDialog(Context context) {
		super(context);
	}

	public InjSayuDialog(Context context, String PDASUNO, String title, String str, String[] sangyonggu, String c) {
		this(context);
		this.Title = title;
		this.EditText = str;
		this.PDASuNo = PDASUNO;
		this.sangyonggu = sangyonggu;
		this.c = c;
	}
	public InjSayuDialog(Context context, String PDASUNO, String title, String str, String[] sangyonggu, String c, int ems) {
		this(context);
		this.Title = title;
		this.EditText = str;
		this.PDASuNo = PDASUNO;
		this.sangyonggu = sangyonggu;
		this.c = c;
		this.ems=ems;
	}



	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.dialog_injsayu);

		txtTitle = (TextView) findViewById(R.id.txtTitle);
		txtTitle.setText(Title);

		edText = (EditText) findViewById(R.id.edText);
		edText.setText(EditText);
		edText.setSelection(edText.length());
		edText.setHorizontallyScrolling(false);
		edText.setEms(ems);

		selectSangyonggu = (Spinner) findViewById(R.id.selectSangyonggu);
		selectSangyonggu.setOnItemSelectedListener(this);

		selectSangyonggu.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_item, R.id.spinnerText,  sangyonggu));
		selectSangyonggu.setSelection(0);

		btnOk = (Button) findViewById(R.id.btnOk);
		btnOk.setOnClickListener(this);
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
			case R.id.btnOk:
				EditText = edText.getText().toString().replace("\r", " ").replace("\n", " ");
				try {
					int len = EditText.getBytes("KSC5601").length;
					if (len > ems) {
						JHelper.Toast(getContext(),Title.replace(" 변경","")+"는 최대 "+ems+"바이트 이하입니다.");
						edText.setSelection(edText.length());
						return;
					} else {
						update = true;
						JHelper.downKeyboard(getContext(), edText);
						this.dismiss();
					}
				}catch (Exception e){
					JHelper.dialog(getContext(), "오류", e.getMessage());
				}
				break;
		}
	}

	@Override
	public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
		switch(parent.getId()) {
			case R.id.selectSangyonggu :
				if(position>0) {
					if(c.equals("+="))
						edText.setText(selectSangyonggu.getSelectedItem().toString() + " " + edText.getText().toString());
					else
						edText.setText(selectSangyonggu.getSelectedItem().toString());
				}
				break;
		}
	}

	@Override
	public void onNothingSelected(AdapterView<?> parent) {

	}
}
