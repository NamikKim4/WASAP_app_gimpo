package kr.wasap.efos;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import kr.wasap.efos.company.JHelper;

/*
 * 항목 수정 Dialog
 */
public class UpdateDialog extends Dialog implements View.OnClickListener {
	
	private boolean update = false;
	private String comment = "";
	private String value = "";
	private int inputType = InputType.TYPE_TEXT_FLAG_MULTI_LINE;//.TYPE_CLASS_TEXT;
	private int ems = 30;
	private EditText inputValue;
	private Button btnOk;
	
	public String getValue() {
		return update ? value : null;
	}

	public UpdateDialog(Context context) {
		super(context);
	}
	public UpdateDialog(Context context, String title, String value) {
		this(context);
		setTitle(title);
		this.comment = title;
		this.value = value;

	}

	public UpdateDialog(Context context, String title, String value, int inputType) {
		this(context);
		setTitle(title);
		this.comment = title;
		this.value = value;
		this.inputType = inputType;
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.dialog_update);
		
		((TextView) findViewById(R.id.updateComment)).setText(comment);
		inputValue = (EditText) findViewById(R.id.inputValue);
		inputValue.setText(value);
		inputValue.setInputType(inputType);
		inputValue.setHorizontallyScrolling(false);
		inputValue.setEms(ems);
		btnOk = (Button) findViewById(R.id.btnOk);
		btnOk.setOnClickListener(this);
	}
	
	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.btnOk:
			value = inputValue.getText().toString();
			update = true;
			JHelper.downKeyboard(getContext(), inputValue);
			this.dismiss();
			break;
		}
	}
}
