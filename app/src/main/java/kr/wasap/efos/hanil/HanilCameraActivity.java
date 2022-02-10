package kr.wasap.efos.hanil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ListView;

import java.io.File;

import kr.wasap.efos.CameraActivity;
import kr.wasap.efos.ImagePreViewActivity;
import kr.wasap.efos.R;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SuinfoDAO;
import kr.wasap.efos.hanil.adapter.CameraAdapter;

/*
 * 사용자 사진보기
 */
public class HanilCameraActivity extends Activity implements OnItemClickListener {

    String meterKey;
    private boolean longclickYN;
    CameraAdapter adapter;
    private final  int PICK_FROM_CAMERA = 92;
    private Context activity;
    File url;
    String[] alPicture;
    private SuinfoDAO suinfo;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hanil_detail_camera);
        meterKey = getIntent().getStringExtra("meterKey");
        longclickYN = getIntent().getBooleanExtra("longclick", false);
        activity = this;
        refresh();
        findViewById(R.id.iv_btn_camera).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v) {
               Intent intent = new Intent(getApplicationContext(), CameraActivity.class);
                intent.putExtra("meterKey",meterKey);
                // 임시 파일 경로


                int count = 0;
                while(true)
                {
                    /*url =  new File(Config.getCameraPath(), meterKey+"_"+(count++) +".jpg") ;*/
                    url =  new File(Config.getCameraPath(), meterKey+"_"+(count++) +".jpg") ;
                    if(!url.exists())
                    {
                        break;
                    }
                }
                intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, Uri.fromFile(url));
                startActivityForResult(intent, PICK_FROM_CAMERA);
            }
        });

    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {

        if(resultCode == RESULT_OK)
        {
            switch(requestCode)
            {
                case PICK_FROM_CAMERA :
                    if(data != null)
                    {
                        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                        final EditText editText = new EditText(activity);
                        editText.setMaxEms(50);
//                        builder.setTitle("메모").setCancelable(true)
//                                .setView(editText)
//                                .setNegativeButton("취소", new DialogInterface.OnClickListener() {
//                                    @Override
//                                    public void onClick(DialogInterface dialog, int which) {
//                                        refresh();
//                                    }
//                                })
//                                .setPositiveButton("확인", new DialogInterface.OnClickListener() {
//                                    @Override
//                                    public void onClick(DialogInterface dialog, int which) {
//
//                                        File saveFile;
//                                        int count = 0;
//                                        while(true){
//                                            saveFile =  new File(url.getPath().replace(".jpg","")+(count++) +"_" +editText.getText().toString()+".jpg") ;
//                                            if(!saveFile.exists()){
//                                                break;
//                                            }
//                                        }
//                                        JHelper.renameFile(url.getPath(),saveFile.getPath());
//                                        JHelper.downKeyboard(activity,editText);
//                                        refresh();
//                                    }
//                                });

                        File saveFile;
                        int count = 0;
                        while(true){
                            saveFile =  new File(url.getPath().replace(".jpg","")+(count++)  +".jpg") ;
                            if(!saveFile.exists()){
                                break;
                            }
                        }
                        JHelper.renameFile(url.getPath(),saveFile.getPath());
                        //JHelper.downKeyboard(activity,editText);
                        refresh();

                        AlertDialog dialog = builder.create();
                        dialog.show();
                    }else{
                        refresh();
                    }
                    break;
            }
        }
    }

    private void refresh() {
        alPicture =  Helper.getTitleList(meterKey);
        adapter  = new CameraAdapter(this,alPicture);
        ListView list = (ListView) findViewById(R.id.list_hanil_detail_camera);
        list.setAdapter(adapter);
        list.setOnItemClickListener(this);

    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("meterKey", meterKey);
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
//            Intent intent = new Intent(getApplicationContext(), HanilReadActivity.class);
//            intent.putExtra("meterKey", meterKey);
//            startActivity(intent);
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

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Intent intent1 = new Intent(this,ImagePreViewActivity.class);
        intent1.putExtra("uri",adapter.getItem(position));
        startActivity(intent1);
    }


}
