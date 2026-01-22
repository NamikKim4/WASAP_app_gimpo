package kr.wasap.efos;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.io.InputStream;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.photoview.PhotoViewAttacher;

/**
 * Created by junpj on 2016-08-06.
 */
public class ImagePreViewActivity extends AppCompatActivity
{
    String uri;
    Bitmap bitmap;

    static final String PHOTO_TAP_TOAST_STRING = "Photo Tap! X: %.2f %% Y:%.2f %% ID: %d";
    static final String SCALE_TOAST_STRING = "Scaled to: %.2ff";
    static final String FLING_LOG_STRING = "Fling velocityX: %.2f, velocityY: %.2f";

    private PhotoViewAttacher mAttacher;

    private Toast mCurrentToast;

    ImageView imageView;
    private int rotaion = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photoview);
        imageView = (ImageView) findViewById(R.id.iv_photoview);
        uri = getIntent().getStringExtra("uri");
        System.out.println("path -= "+uri);
        InputStream fis = null;
        try
        {
            fis = new FileInputStream(uri);
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);

        } catch (Exception e) {        }
        finally
        {
            try { fis.close(); } catch (Exception e) {}
        }
        bitmap =  Config.urlToBitmap(uri);

        if(bitmap==null)
        {
            JHelper.Toast(this,"이미지를 불러올 수 없습니다.");
            finish();
        }
        else
        {
            imageView.setImageBitmap(bitmap);
        }

        // The MAGIC happens here!
        mAttacher = new PhotoViewAttacher(imageView);
        mAttacher.setOnPhotoTapListener(new PhotoTapListener());
        mAttacher.setOnSingleFlingListener(new SingleFlingListener());

        findViewById(R.id.btn_photoview_rotation).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                rotaion+=90;
                if(rotaion>=360) rotaion = 0;
                imageView.setImageBitmap(rotateImage(bitmap,rotaion));
                mAttacher = new PhotoViewAttacher(imageView);
                mAttacher.setOnPhotoTapListener(new PhotoTapListener());
                mAttacher.setOnSingleFlingListener(new SingleFlingListener());
            }
        });
    }
    // 이미지 회전 함수
    public Bitmap rotateImage(Bitmap src, float degree)
    {
        // Matrix 객체 생성
        Matrix matrix = new Matrix();
        // 회전 각도 셋팅
        matrix.postRotate(degree);
        // 이미지와 Matrix 를 셋팅해서 Bitmap 객체 생성
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(),
                src.getHeight(), matrix, true);
    }
    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        if(bitmap!=null)
        {
            bitmap.recycle();
            bitmap = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState)
    {
        super.onSaveInstanceState(outState);
        outState.putString("uri",uri);
    }


    private class PhotoTapListener implements PhotoViewAttacher.OnPhotoTapListener
    {
        @Override
        public void onPhotoTap(View view, float x, float y)
        {
            float xPercentage = x * 100f;
            float yPercentage = y * 100f;

            //showToast(String.format(PHOTO_TAP_TOAST_STRING, xPercentage, yPercentage, view == null ? 0 : view.getId()));
            finish();
        }
        @Override
        public void onOutsidePhotoTap()
        {
            showToast("You have a tap event on the place where out of the photo.");
        }
    }

    private void showToast(CharSequence text)
    {
        if (null != mCurrentToast)
        {
            mCurrentToast.cancel();
        }
        mCurrentToast = Toast.makeText(ImagePreViewActivity.this, text, Toast.LENGTH_SHORT);
        mCurrentToast.show();
    }


    private class SingleFlingListener implements PhotoViewAttacher.OnSingleFlingListener
    {
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY)
        {
            if (BuildConfig.DEBUG)
            {
                Log.d("PhotoView", String.format(FLING_LOG_STRING, velocityX, velocityY));
            }
            return true;
        }
    }


}

