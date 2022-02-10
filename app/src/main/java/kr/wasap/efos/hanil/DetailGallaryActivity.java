package kr.wasap.efos.hanil;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager.LayoutParams;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.apache.commons.collections.map.CaseInsensitiveMap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kr.wasap.efos.CameraActivity;
import kr.wasap.efos.R;
import kr.wasap.efos.company.Config;

public class DetailGallaryActivity extends Activity implements OnClickListener, OnItemLongClickListener {
	
	static final int PICK_FROM_CAMERA = 1;

	private Uri uri;
	int meterKey;

	private List<File> files = new ArrayList<File>();
	private List<Bitmap> bitmaps = new ArrayList<Bitmap>();
	private List<String> times = new ArrayList<String>();
	private Map<View, Integer> map = new HashMap<View, Integer>();

	private GallaryAdapter adapter;

	private ListView gallaryList;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_detail_gallary);
		
		Intent intent = getIntent();
		meterKey = intent.getIntExtra("meterKey", 0);
		
		gallaryList = (ListView) findViewById(R.id.gallaryList);
		Button btnCamera = (Button) findViewById(R.id.btnCamera);

		adapter = new GallaryAdapter(this, bitmaps, times);
		gallaryList.setAdapter(adapter);
		
		gallaryList.setOnItemLongClickListener(this);
		btnCamera.setOnClickListener(this);

		//TODO 이미지 불러오기.
		//GallaryDao.connect(getFilesDir().getPath() + "/gallary.db");
		
		updateList();
	}
	
	void updateList() {
		// gallary/사용자키/miliseconds.jpg
		File dir = new File(Environment.getExternalStorageDirectory(), "gallary/" + meterKey + "");
		if(dir.exists()) {
			files.clear();
			bitmaps.clear();
			times.clear();
			File[] fileArray = dir.listFiles();

			// 역순으로 불러오기(최신 파일이 위로)
			for(int i = fileArray.length-1; i>=0; i--) {
				File file = fileArray[i];
				files.add(file);
				
				InputStream fis = null;
				try {
					fis = new FileInputStream(file);
					byte[] bytes = new byte[fis.available()];
					fis.read(bytes);

					BitmapFactory.Options opts = new BitmapFactory.Options();
					opts.inSampleSize = 2;
					bitmaps.add(BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts));
					
					// 파일명으로 시간 구해서 보여주기
					Calendar cal = Calendar.getInstance();
					cal.setTimeInMillis(Long.parseLong(file.getName().replace(".jpg", "")));
					int year  =  cal.get(Calendar.YEAR);
					int month = (cal.get(Calendar.MONTH)+1);
					int date  =  cal.get(Calendar.DATE);
					int hour  =  cal.get(Calendar.HOUR_OF_DAY);
					int min   =  cal.get(Calendar.MINUTE);
					int sec   =  cal.get(Calendar.SECOND);
					times.add(year
							+ "." + (month<10 ? "0"+month : month)
							+ "." + (date <10 ? "0"+date  : date )
							+ " " + (hour <10 ? "0"+hour  : hour )
							+ ":" + (min  <10 ? "0"+min   : min  )
							+ ":" + (sec  <10 ? "0"+sec   : sec  ));
					
				} catch (Exception e) {
				} finally {
					try { fis.close(); } catch (Exception e) {}
				}
			}
		} else {
			files.clear();
		}
		adapter.notifyDataSetChanged();	
		gallaryList.setSelection(0);
	}
	
	class GallaryAdapter extends BaseAdapter {

		protected LayoutInflater inflater;
		protected int layout = R.layout.gallary_item;
		protected List<Bitmap> bitmaps;
		protected List<String> times;
		
		public GallaryAdapter(Context context, List<Bitmap> bitmaps, List<String> times) {
			this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			this.bitmaps = bitmaps;
			this.times = times;
		}
		
		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if(convertView == null) {
				convertView = inflater.inflate(layout, parent, false);
			}
			
			ImageView gallaryImage = (ImageView) convertView.findViewById(R.id.gallaryImg);
			TextView gallaryDate = (TextView) convertView.findViewById(R.id.gallaryDate);
			
			BitmapFactory.Options opts = new BitmapFactory.Options();
			opts.inSampleSize = 2;
			gallaryImage.setImageBitmap(bitmaps.get(position));
			gallaryImage.setOnClickListener(DetailGallaryActivity.this);
				
			gallaryDate.setText(times.get(position));
			
			map.put(gallaryImage, position);
				
			return convertView;
		}

		@Override
		public Object getItem(int position) {
			return files.get(position);
		}

		@Override
		public long getItemId(int position) {
			return position;
		}

		@Override
		public int getCount() {
			return files.size();
		}		
	}

	File url;
	@Override
	public void onClick(View v) {
		switch(v.getId()) {
		case R.id.btnCamera :
			Intent intent = new Intent(getApplicationContext(), CameraActivity.class);

			//20161207
			int count = 0;
			while(true)
			{
				url = new File(Config.getCameraPath(), meterKey+"_"+(count++)+".jpg");
				if(!url.exists()) break;
			}
			intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(url));
			startActivityForResult(intent, PICK_FROM_CAMERA);

//			// 임시로 사용할 파일 경로
//			String url = "tmp.jpg";
//			uri = Uri.fromFile(new File(Environment.getExternalStorageDirectory(), url));
//			intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, uri);
//			startActivityForResult(intent, PICK_FROM_CAMERA);
//			// 카메라
			break;

		default :
			if(v instanceof ImageView) try {
				Bitmap photo = bitmaps.get(map.get(v));
				
				if(photo != null) {
					Dialog dialog = new Dialog(DetailGallaryActivity.this);
					dialog.setContentView(R.layout.activity_image_popup);
					dialog.setTitle("이미지");

					ImageView iv = (ImageView) dialog.findViewById(R.id.popupimage);

					iv.setImageBitmap(photo);

					LayoutParams params = dialog.getWindow().getAttributes();
					params.width = LayoutParams.MATCH_PARENT;
					params.height = LayoutParams.WRAP_CONTENT;
					dialog.getWindow().setAttributes(params);

					dialog.show();
				}
			} catch(Exception e) {}
		}
	}
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		switch (requestCode) {
		case PICK_FROM_CAMERA :
			if(resultCode == RESULT_OK) {
				File f = new File(uri.getPath());
				if(f.exists()) {
					String filename = "gallary/" + meterKey + "/" + Calendar.getInstance().getTimeInMillis() + ".jpg";
					
					// 파일 이동
					File dir = new File(Environment.getExternalStorageDirectory(), "gallary/" + meterKey);
					if(!dir.exists()) {
						dir.mkdirs();
					}
					
					FileInputStream fis = null;
					FileOutputStream fos = null;
					try {
						fis = new FileInputStream(f);
						fos = new FileOutputStream(new File(Environment.getExternalStorageDirectory(), filename));
						
						int size = 1024;
						int length = 0;
						byte[] buffer = new byte[size];
						while((size = fis.read(buffer)) > -1) {
							fos.write(buffer, 0, size);
							length += size;
						}
						
						byte[] imgData = new byte[length];
						try { fis.close(); } catch (Exception e) {}
						fis = new FileInputStream(f);
						fis.read(imgData);
						
						CaseInsensitiveMap img = new CaseInsensitiveMap();
						img.put("meterKey", meterKey);
						img.put("ImgData", imgData);
						System.out.println(img);
						//TODO 이미지 추가.
						//GallaryDao.insert(img);
						
						updateList();
						
					} catch (Exception e) {
						e.printStackTrace();
						Toast.makeText(this, "저장 실패", Toast.LENGTH_LONG).show();
	
					} finally {
						try { fis.close(); } catch (Exception e) {}
						try { fos.close(); } catch (Exception e) {}
					}
				}
			}
			break;
		}
	}
	
	int pos = 0;
	@Override
	public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
		pos = position;
		switch(parent.getId()) {
		case R.id.gallaryList :
			// 삭제 처리
			AlertDialog.Builder alert = new AlertDialog.Builder(this);
			alert.setTitle("사진 삭제");
			alert.setMessage("삭제하시겠습니까?");
			alert.setPositiveButton("예", new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					File file = files.get(pos);
					String time = file.getName().replace(".jpg", "");
					if(file.delete()) {
						//TODO 이미지 삭제.
						//GallaryDao.delete(""+meterKey, time);
						updateList();
					}
				}
			});
			alert.setNegativeButton("아니오", null);
			alert.show();
			break;
		}
		return false;
	}
}
