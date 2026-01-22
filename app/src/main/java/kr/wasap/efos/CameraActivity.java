package kr.wasap.efos;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.*;
import android.media.ExifInterface;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.*;

import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import android.view.WindowManager;
import kr.wasap.efos.company.Helper;

/** [2025-11-07] CameraActivity 안정화 버전 (기존 변수명 유지) */
public class CameraActivity extends Activity implements View.OnClickListener {

	private TextureView cameraView;
	private Button btnReadSave;
	private Button btnCameraCancel;
	private CameraDevice cam;
	private CameraCaptureSession session;
	private boolean taking = false;
	private ImageReader imageReader;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_camera);

		cameraView = findViewById(R.id.cameraView);
		btnReadSave = findViewById(R.id.btnReadSave);
		btnCameraCancel = findViewById(R.id.btnCameraCancel);

		btnReadSave.setOnClickListener(this);
		btnCameraCancel.setOnClickListener(this);
		cameraView.setOnClickListener(this);

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
				requestPermissions(new String[]{Manifest.permission.CAMERA}, 101);
				return;
			}
		}

		cameraView.setSurfaceTextureListener(surfaceTextureListener);
	}

	private final TextureView.SurfaceTextureListener surfaceTextureListener = new TextureView.SurfaceTextureListener() {
		@Override
		public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
			openCamera();
		}

		@Override public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {}
		@Override public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) { return true; }
		@Override public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
	};

	private void openCamera() {
		try {
			CameraManager manager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
			String cameraId = manager.getCameraIdList()[0];

			if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
				return;

			manager.openCamera(cameraId, new CameraDevice.StateCallback() {
				@Override
				public void onOpened(@NonNull CameraDevice camera) {
					cam = camera;
					startPreview();
				}

				@Override
				public void onDisconnected(@NonNull CameraDevice camera) {
					camera.close();
				}

				@Override
				public void onError(@NonNull CameraDevice camera, int error) {
					camera.close();
				}
			}, new Handler(Looper.getMainLooper()));

		} catch (Exception e) {
			Toast.makeText(this, "카메라 열기 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
		}
	}

	private void startPreview() {
		try {
			if (cam == null) return;
			SurfaceTexture texture = cameraView.getSurfaceTexture();
			texture.setDefaultBufferSize(1920, 1080);
			Surface surface = new Surface(texture);

			imageReader = ImageReader.newInstance(1920, 1080, ImageFormat.JPEG, 1);
			cam.createCaptureSession(Arrays.asList(surface, imageReader.getSurface()),
					new CameraCaptureSession.StateCallback() {
						@Override
						public void onConfigured(@NonNull CameraCaptureSession session_) {
							session = session_;
							try {
								CaptureRequest.Builder builder =
										cam.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
								builder.addTarget(surface);
								builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO);
								session.setRepeatingRequest(builder.build(), null, null);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}

						@Override
						public void onConfigureFailed(@NonNull CameraCaptureSession session) {
							Toast.makeText(CameraActivity.this, "미리보기 실패", Toast.LENGTH_SHORT).show();
						}
					}, null);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void takePicture() {
		if (cam == null || taking) return;
		taking = true;
		((Vibrator) getSystemService(Context.VIBRATOR_SERVICE)).vibrate(100);

		imageReader.setOnImageAvailableListener(reader -> {
			Image image = null;
			try {
				image = reader.acquireLatestImage();
				if (image == null) return;
				ByteBuffer buffer = image.getPlanes()[0].getBuffer();
				byte[] bytes = new byte[buffer.remaining()];
				buffer.get(bytes);

				Intent intent = getIntent();
				Uri uri = intent.getParcelableExtra(android.provider.MediaStore.EXTRA_OUTPUT);
				File file = new File(uri.getPath());

				try (OutputStream output = new FileOutputStream(file)) {
					output.write(bytes);
				}

				Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);

				try (OutputStream out = new FileOutputStream(file)) {
					bmp.compress(Bitmap.CompressFormat.JPEG, 80, out);
				}

				ExifInterface exif = new ExifInterface(file.getPath());
				exif.setAttribute(ExifInterface.TAG_ORIENTATION,
						String.valueOf(ExifInterface.ORIENTATION_ROTATE_90));
				exif.setAttribute(ExifInterface.TAG_DATETIME, Helper.getSystemCurrentday2());
				exif.saveAttributes();

				intent.putExtra("isCaptured", true);
				setResult(RESULT_OK, intent);
				finish();


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				if (image != null) image.close();
			}
		}, new Handler(Looper.getMainLooper()));

		try {
			CaptureRequest.Builder builder =
					cam.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
			builder.addTarget(imageReader.getSurface());
			builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO);
			builder.set(CaptureRequest.JPEG_ORIENTATION, 90);
			session.capture(builder.build(), null, null);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
			case R.id.btnCameraCancel:
				finish();
				break;
			case R.id.btnReadSave:
				takePicture();
				break;
			case R.id.cameraView:
				((Vibrator) getSystemService(Context.VIBRATOR_SERVICE)).vibrate(100);
				break;
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		if (cam != null) {
			cam.close();
			cam = null;
		}
	}
	@Override
	public void finish() {
		try {
			if (cam != null) {
				cam.close();
				cam = null;
			}
			if (cameraView != null) {
				cameraView.setSurfaceTextureListener(null);
				cameraView = null;
			}
			// 🔸 여기서 미리보기 세션 정리
			if (session != null) {
				session.close();
				session = null;
			}
			// 🔸 TextureView Surface 완전 해제 (Android 12+ 중요)
			runOnUiThread(() -> {
				getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
			});

			// 🔸 시스템에 “이 윈도우 다 닫았어” 신호를 보냄
			getWindow().getDecorView().postDelayed(() -> {
				super.finish();
				overridePendingTransition(0, 0); // 전환 애니메이션 제거
			}, 300); // 약 0.3초 대기 후 완전 종료

		} catch (Exception e) {
			e.printStackTrace();
			super.finish();
		}
	}
}
