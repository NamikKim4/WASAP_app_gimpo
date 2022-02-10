package kr.wasap.efos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.hardware.Camera;
import android.hardware.Camera.Parameters;
import android.hardware.Camera.PictureCallback;
import android.hardware.Camera.Size;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.SurfaceHolder;
import android.view.SurfaceHolder.Callback;
import android.view.SurfaceView;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import kr.wasap.efos.company.Helper;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.db.DbSuinfo;

public class CameraActivity extends Activity implements Callback, OnClickListener, PictureCallback {
	
	Camera cam;

	@Override
	public void surfaceCreated(SurfaceHolder holder) {
		cam = Camera.open();
		try {
			cam.setPreviewDisplay(holder);
		} catch (Exception e) {
		}
	}

	@Override
	public void surfaceDestroyed(SurfaceHolder holder) {
		cam.release();
		cam = null;
	}
	
	@Override
	public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
		Parameters params = cam.getParameters();
		List<Size> sizeList = params.getSupportedPreviewSizes();
		size = null;
		for(int i=0; i<sizeList.size(); i++) {
			size = sizeList.get(i);
			if(width < size.width || height < size.height) {
				break;
			}
		}
		if(size != null) {
			params.setPreviewSize(size.width, size.height);
			params.setPictureSize(size.width, size.height);
			cam.setParameters(params);
		}
		
		
		params.set("orientation", "portrait");
//		param.setRotation(90);
		cam.setDisplayOrientation(90);
		cam.startPreview();
	}

	String meterKey;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_camera);

		Intent intent = getIntent();
		meterKey = intent.getStringExtra("meterKey");


		SurfaceView cameraView = (SurfaceView) findViewById(R.id.cameraView);
		SurfaceHolder holder = cameraView.getHolder();
		
		Button btnCancel  = (Button) findViewById(R.id.btnCameraCancel);
		Button btnCapture = (Button) findViewById(R.id.btnReadSave);
		
		btnCancel .setOnClickListener(this);
		btnCapture.setOnClickListener(this);
		cameraView.setOnClickListener(this);
		
		holder.addCallback(this);
	}
	
	private boolean taking = false;
	private Size size;

	@Override
	public void onClick(View v) {
		switch(v.getId()) {
		case R.id.btnCameraCancel :
			// 촬영 취소
			this.finish();
			break;

		case R.id.btnReadSave :
			// 촬영버튼 클릭
			if(taking)
			{
				return;
			}
			long saveResult = DbSuinfo.getInstance(this).CameraY(meterKey);

			if(saveResult == 1)
			{
				cam.takePicture(null, null, this);
				((Vibrator) getSystemService(Context.VIBRATOR_SERVICE)).vibrate(100);
				JHelper.Toast(this,"카메라 사진 저장 성공");
				break;
			}
			else
			{
				JHelper.Toast(this,"카메라 사진 저장 실패");
			}
			
		case R.id.cameraView :
			// 화면 터치 -> 초점 조절
			((Vibrator) getSystemService(Context.VIBRATOR_SERVICE)).vibrate(100);
			cam.autoFocus(null);
			break;
		}
	}

	
	
	@Override
	public void onPictureTaken(byte[] data, Camera camera) {
		camera.release();
		if(data != null) {
			//BitmapFactory.Options opts = new BitmapFactory.Options();
			//opts.inSampleSize = 2;
			//Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length, opts);

			Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);

			// 지정된 경로 읽기
			Intent intent = getIntent();
			Uri uri = (Uri) intent.getParcelableExtra(android.provider.MediaStore.EXTRA_OUTPUT);
			File file = new File(uri.getPath());

			// 90도 회전
			Matrix matrix = new Matrix();
			matrix.postRotate(90);
			Bitmap newBmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, true);

			bmp.recycle();
			bmp = newBmp;			
			
			// 지정된 경로에 파일 쓰기
			OutputStream os = null;
			try
			{
				file.createNewFile();
				os = new FileOutputStream(file);
				bmp.compress(CompressFormat.JPEG, 80, os);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				try
				{
					os.close();
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}

			//20161208
			try {
				ExifInterface exif = new ExifInterface(file.getPath());
				exif.setAttribute(ExifInterface.TAG_DATETIME, Helper.getSystemCurrentday2());
				exif.saveAttributes();
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			// 사진 촬영 완료 알림
			intent.putExtra("isCaptured", true);
			this.setResult(RESULT_OK, intent);
			this.finish();
		}
	}
}
