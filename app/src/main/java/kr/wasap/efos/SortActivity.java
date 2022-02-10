package kr.wasap.efos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SuinfoListDAO;
import kr.wasap.efos.db.DbSuinfo;
import kr.wasap.efos.hanil.adapter.SortAdapter;

/**
 * Created by jeon on 2016-07-20.
 */
public class SortActivity extends Activity implements View.OnClickListener{
    Activity activity;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sort);
        activity = this;

        initControls();
    }
    SortAdapter adapter1,adapter2;
    ListView listTable2;
    ArrayList<SuinfoListDAO> tempSuinfo2;
    private void initControls() {
        findViewById(R.id.btnBack).setOnClickListener(this);
        findViewById(R.id.btnHome).setOnClickListener(this);


        final ArrayList<SuinfoListDAO> tempSuinfo1 = DbSuinfo.getInstance(activity).getSuinfoListGumSunro(false);
        tempSuinfo2 = DbSuinfo.getInstance(activity).getSuinfoListGumSunro(true);

        View view = LayoutInflater.from(this).inflate(R.layout.empty_item,null);
        final ListView listTable1 = (ListView)findViewById(R.id.listTable1);
        listTable2 = (ListView)findViewById(R.id.listTable2);

        listTable2.addFooterView(view);
        adapter1 = new SortAdapter(this,tempSuinfo1,false);
        adapter2 = new SortAdapter(this,tempSuinfo2,true);


        listTable1.setAdapter(adapter1);
        listTable2.setAdapter(adapter2);
        listTable1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                adapter1.setSelectedIndex(position);
                adapter1.notifyDataSetChanged();
            }
        });
        listTable2.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SuinfoListDAO temp = null;
                if(adapter1.getSelectedIndex()<0) {
                    return;
                }
                temp = tempSuinfo1.get(adapter1.getSelectedIndex());
                for(int i = 0 ;i <tempSuinfo2.size();i++){
                    if(tempSuinfo2.get(i).getSUY_NO().equals(temp.getSUY_NO())){
                        tempSuinfo2.remove(i);
                        adapter2.notifyDataSetChanged();
                        notifyData();
                        if(position >= tempSuinfo2.size()) position = tempSuinfo2.size();
                        break;
//                        JHelper.Toast(activity,"이미 추가된 수용가 입니다.");
//                        return;
                    }
                }
                    tempSuinfo2.add(position,temp);
                    adapter1.setSelectedIndex(-1);
                    adapter1.notifyDataSetChanged();
                    adapter2.notifyDataSetChanged();
            }
        });
        listTable2.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, final int position, long id) {
                AlertDialog.Builder alert = new AlertDialog.Builder(activity);
                alert.setTitle("검침순로 삭제");
                alert.setMessage("해당 수용가의 검침 순로를 삭제 하시겠습니까?");
                alert.setPositiveButton("예", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        tempSuinfo2.remove(position);
                        adapter2.notifyDataSetChanged();
                        notifyData();
                    }
                });
                alert.setNegativeButton("아니오", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                alert.show();
                return false;
            }
        });
                if(adapter1.getSelectedIndex()>=0) {
                    tempSuinfo2.add(tempSuinfo1.get(adapter1.getSelectedIndex()));
                    adapter1.setSelectedIndex(-1);
                    adapter1.notifyDataSetChanged();
                    adapter2.notifyDataSetChanged();
                    notifyData();
                }
    }
    private void notifyData(){
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()){
            case R.id.btnBack:
                this.finish();
                break;
            case R.id.btnHome:
                DbSuinfo.getInstance(activity).updateGumsunro(tempSuinfo2);
                this.finish();
                break;
        }
    }
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_VOLUME_UP :
                for(int i=0; i<Config.styles.length; i++) {
                    if(Config.styles[i] == Config.style) {
                        if(i > 0) {
                            setTheme(Config.style = Config.styles[i-1]);
                            adapter1.notifyDataSetChanged();
                            adapter2.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "가장 큰 크기입니다.", Toast.LENGTH_LONG).show();
                        }
                        break;
                    }
                }
                return true;

            case KeyEvent.KEYCODE_VOLUME_DOWN :
                for(int i=0; i<Config.styles.length; i++) {
                    if(Config.styles[i] == Config.style) {
                        if(i < Config.styles.length-1) {
                            setTheme(Config.style = Config.styles[i+1]);
                            adapter1.notifyDataSetChanged();
                            adapter2.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "가장 작은 크기입니다.", Toast.LENGTH_LONG).show();
                        }
                        break;
                    }
                }
                return true;

            default :
                return super.onKeyDown(keyCode, event);
        }
    }
}
