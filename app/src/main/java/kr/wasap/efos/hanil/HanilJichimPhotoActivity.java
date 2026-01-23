package kr.wasap.efos.hanil;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;

import kr.wasap.efos.CameraActivity;
import kr.wasap.efos.R;
import kr.wasap.efos.company.Config;

public class HanilJichimPhotoActivity extends Activity {

    private static final int REQ_TAKE_PHOTO = 2001;

    private String meterKey;      // 수용가번호
    private ImageView imgJichim;
    private Button btnRetake;

    private File meterPhotoFile;  // meterphoto/수용가번호.jpg

    /** meterphoto 폴더의 "수용가번호.jpg" 한 장만 */
    private File getMeterPhotoFile() {
        // ✅ Q+ 앱전용 경로 세팅 + 폴더 생성 보장
        Config.ensureAllWASAPFolders(this);

        File dir = Config.getMeterPhotoDir(); // File 리턴
        if (!dir.exists()) dir.mkdirs();

        String safeKey = (meterKey == null ? "" : meterKey.trim());
        safeKey = safeKey.replace("/", "_"); // 혹시라도 들어오면 방지

        return new File(dir, safeKey + ".jpg");
    }

    private boolean hasMeterPhoto() {
        File f = getMeterPhotoFile();
        return f.exists() && f.length() > 0;
    }

    private void updateRetakeButtonState() {
        boolean enabled = hasMeterPhoto();
        btnRetake.setEnabled(enabled);
        btnRetake.setAlpha(enabled ? 1.0f : 0.4f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hanil_jichim_photo);

        meterKey = getIntent().getStringExtra("meterKey");
        if (meterKey == null || meterKey.trim().isEmpty()) {
            Toast.makeText(this, "meterKey(수용가번호) 없음", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        imgJichim = findViewById(R.id.imgJichim);
        btnRetake = findViewById(R.id.btnRetakePhoto);

        // 최초 진입 시 사진 로드 + 버튼 상태 갱신
        loadPhotoIfExists();
        updateRetakeButtonState();

        // ✅ 재촬영: "기존 사진이 있는 경우에만" 활성화되어 누를 수 있음
        btnRetake.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!hasMeterPhoto()) {
                    // 이 경우는 버튼이 비활성이라 거의 안 타지만, 안전장치
                    Toast.makeText(HanilJichimPhotoActivity.this, "재촬영할 사진이 없습니다.", Toast.LENGTH_SHORT).show();
                    updateRetakeButtonState();
                    return;
                }

                meterPhotoFile = getMeterPhotoFile();

                // 덮어쓰기 안정성: 기존 파일 삭제
                if (meterPhotoFile.exists()) meterPhotoFile.delete();

                Intent i = new Intent(getApplicationContext(), CameraActivity.class);
                i.putExtra("meterKey", meterKey);

                // 저장 위치 강제
                i.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, Uri.fromFile(meterPhotoFile));

                startActivityForResult(i, REQ_TAKE_PHOTO);
            }
        });
    }

    /** meterphoto/수용가번호.jpg 있으면 화면에 표시 */
    private void loadPhotoIfExists() {
        File f = getMeterPhotoFile();
        if (!f.exists() || f.length() <= 0) {
            imgJichim.setImageBitmap(null);
            return;
        }

        Bitmap bm = BitmapFactory.decodeFile(f.getAbsolutePath());
        imgJichim.setImageBitmap(bm);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_TAKE_PHOTO) {
            if (resultCode == RESULT_OK) {
                loadPhotoIfExists();
            } else {
                Toast.makeText(this, "촬영 취소", Toast.LENGTH_SHORT).show();
            }
            // 촬영 성공/실패 상관없이 버튼 상태는 다시 갱신
            updateRetakeButtonState();
        }
    }
}
