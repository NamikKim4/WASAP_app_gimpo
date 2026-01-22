package kr.wasap.efos.hanil.adapter;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.ExifInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.nostra13.universalimageloader.core.ImageLoader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.db.DbSuinfo;

public class CameraAdapter extends ArrayAdapter {

    private List<String> array;
    private LayoutInflater inflater;
    private Context context;

    public CameraAdapter(Context context, String[] array) {
        super(context, 0, array);

        this.context = context;
        this.array = new ArrayList<String>(Arrays.asList(array));;
        inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

    }


    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return array.size();
    }

    @Override
    public String getItem(int position) {
        // TODO Auto-generated method stub
        return array.get(position);
    }

    @Override
    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub

        RoomHolder holder = null;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_camera, null);
            holder = new RoomHolder();
            holder.iv_camera = (ImageView) convertView.findViewById(R.id.iv_camera);
            holder.tv_camera_content = (TextView) convertView.findViewById(R.id.tv_camera_content);
            holder.tv_camera_memo = (TextView) convertView.findViewById(R.id.tv_camera_memo);
            holder.iv_more = (ImageView)convertView.findViewById(R.id.iv_more);
            convertView.setTag(holder);


        } else {
            holder = (RoomHolder) convertView.getTag();
        }
        final String item = getItem(position);

        Log.d("moon", item);
        Log.d("moon", "file://"+item);

        ImageLoader.getInstance().displayImage("file://"+item, holder.iv_camera);
        String[] path = item.split("/");
        String[] name = path[path.length-1].split("_");
        holder.tv_camera_memo.setText(name[name.length-1].replace(".jpg",""));

        try {
            ExifInterface exif = new ExifInterface(item);
            holder.tv_camera_content.setText(showExif(exif));
        } catch (IOException e) {
            e.printStackTrace();
        }

        Log.d("moon11", holder.tv_camera_content.getText().toString());


        holder.iv_more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("사진삭제")
                        .setMessage("선택한 사진을 삭제 하시겠습니까?")
                        .setCancelable(true)
                        .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String SUY_NO = item.substring(33, 47).replace("_", "");

                                // Log SUY_NO value for debugging
                                Log.d("onClick", "SUY_NO: " + SUY_NO);

                                long saveResult = DbSuinfo.getInstance(context).CameraN(SUY_NO); //24.07.15 추가

                                if (saveResult == 1) {
                                    File file = new File(item);
                                    array.remove(position);
                                    boolean deleted = file.delete();

                                    if (deleted) {
                                        notifyDataSetChanged();
                                        JHelper.Toast(context, "삭제성공");
                                    } else {
                                        JHelper.Toast(context, "파일 삭제 실패");
                                    }
                                } else {
                                    JHelper.Toast(context, "삭제실패");
                                }
                            }
                        })
                        .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // 취소 버튼 눌렀을 때의 동작 정의
                            }
                        });

                AlertDialog dialog = builder.create();
                dialog.show();
            }




//
//                AlertDialog.Builder alertBuilder = new AlertDialog.Builder(
//                        context);
//                alertBuilder.setIcon(R.drawable.ic_launcher);
//                // List Adapter 생성
//                final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
//                        context,
//                        android.R.layout.select_dialog_item);
//                //adapter.add("메모 수정");
//                adapter.add("사진 삭제");
//                // 버튼 생성
//                alertBuilder.setNegativeButton("취소",null);
//                alertBuilder.setAdapter(adapter,
//                        new DialogInterface.OnClickListener() {
//                            public void onClick(DialogInterface dialog,
//                                                int id) {
//                                switch (id){
//                                    case 0:
////                                        AlertDialog.Builder builder = new AlertDialog.Builder(context);
////                                        final EditText editText = new EditText(context);
////                                        String[] path = item.split("/");
////                                        String[] path2 = path[path.length-1].split("_");
////
////
////                                        editText.setText(path2[path2.length-1].replace(".jpg",""));
////                                        editText.setMaxEms(50);
////                                        builder.setTitle("메모").setCancelable(true)
////                                                .setView(editText)
////                                                .setNegativeButton("취소", null)
////                                                .setPositiveButton("확인", new DialogInterface.OnClickListener() {
////                                                    @Override
////                                                    public void onClick(DialogInterface dialog, int which) {
////                                                        String url = item;
////                                                        String replacUrl = url.replace(".jpg","")+"_" +editText.getText().toString()+".jpg";
////                                                        JHelper.renameFile(url,replacUrl);
////                                                       array.set(position,replacUrl);
////                                                        notifyDataSetChanged();
////                                                    }
////                                                });
////
////                                        AlertDialog dialog2 = builder.create();
////                                        dialog2.show();
////
////                                        break;
////                                    case 1:
//                                        File file = new File (item);
//                                        array.remove(position);
//                                        file.delete();
//                                        notifyDataSetChanged();
//
//                                        break;
//
//                                }
//                            }
//                        });
//                alertBuilder.show();
//
//            }
        });

        return convertView;
    }


    class RoomHolder {
        ImageView iv_camera;
        TextView tv_camera_content;
        TextView tv_camera_memo;
        ImageView iv_more;
    }
    private String showExif(ExifInterface exif) {

        String myAttribute = "" ;

        String date = exif.getAttribute(ExifInterface.TAG_DATETIME);

        Log.d("moon", "date : " + date);

        if(date!=null) {
            myAttribute += date+"\n";
        }
        myAttribute += exif.getAttribute(ExifInterface.TAG_IMAGE_LENGTH) + " * " + exif.getAttribute(ExifInterface.TAG_IMAGE_WIDTH);

        Log.d("moon", "showExif : " + myAttribute);

      return myAttribute;
    }
}
