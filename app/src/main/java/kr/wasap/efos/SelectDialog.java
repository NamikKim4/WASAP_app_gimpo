package kr.wasap.efos;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.List;

public class SelectDialog extends Dialog
{

	private Context context;
	private List<String> values;
	private OnItemClickListener listener;
	private ListView selectList;

	public SelectDialog(Context context) {
		super(context);
		this.context = context;
	}
	public SelectDialog(Context context, List<String> values, OnItemClickListener listener) {
		this(context);
		this.values = values;
		this.listener = listener;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.dialog_select);
		
		selectList = (ListView) findViewById(R.id.selectList);
		selectList.setAdapter(new ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, values));
		selectList.setOnItemClickListener(listener);
	}
}
