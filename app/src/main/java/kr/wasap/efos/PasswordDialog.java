package kr.wasap.efos;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.db.DbUser;

/*
 * 항목 수정 Dialog
 */
public class PasswordDialog extends Dialog implements View.OnClickListener {

	private boolean update = false;
	private String value = "";

	private TextView txtTitle;
	private EditText edText;

	private String EditText="", Title="";

	public boolean getValue() {
		return update;
	}
	public String getEditText() { return EditText; }


	public PasswordDialog(Context context) {
		super(context);
	}

	public PasswordDialog(Context context, String title) {
		this(context);
		this.Title = title;
	}


	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.dialog_password);

		txtTitle = (TextView) findViewById(R.id.txtTitle);
		txtTitle.setText(Title);

		edText = (EditText) findViewById(R.id.inputPW);

		((Button) findViewById(R.id.btnOk)).setOnClickListener(this);
		((Button) findViewById(R.id.btnCancel)).setOnClickListener(this);
	}

	@Override
	public void onClick(View v) {
		JHelper.downKeyboard(getContext(), edText);
		switch (v.getId()) {
			case R.id.btnOk:
				if(!edText.getText().toString().isEmpty())
				{
					try {
						update = DbUser.getInstance(getContext()).isPassword(edText.getText().toString());
					} catch (Exception e) {
						e.printStackTrace();
						JHelper.Toast(getContext(),"자료정보가 존재 하지 않습니다. 자료를복사해주세요.\n경로 : "+ Config.BACKUP_DB_INPUT_PATH());
						return;
					}
				}

				if(update) this.dismiss();
				else{ JHelper.Toast(getContext(),"비밀번호 불일치"); }
				break;
			case R.id.btnCancel:
				update=false;
				this.dismiss();
				break;
		}
	}

}
