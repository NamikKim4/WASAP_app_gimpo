package kr.wasap.efos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;


import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;


/**
 * Created by moon on 2017-01-23.
 */

public class SignActivity extends Activity implements OnClickListener {
    private Paint penPaint;
    private Paint eraserPaint;
    private Canvas mCanvas;

    SignView view;
    View capView;

    public static File signFile;
    private Button btnClear, btnSave, btnView, btnClose;
    private String meterKey;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        refresh();

    }

    private void refresh()
    {
        setContentView(R.layout.signview);

        Intent intent = getIntent();
        meterKey = intent.getStringExtra("meterKey");

        signFile = new File(Config.getSignPath(), meterKey+"_sign.jpg");

        view = new SignView(this);
        //setContentView(view);

        penPaint = new Paint();
        penPaint.setAntiAlias(true);
        penPaint.setDither(true);
        penPaint.setColor(Color.BLACK);
        penPaint.setStyle(Paint.Style.STROKE);
        penPaint.setStrokeJoin(Paint.Join.ROUND);
        penPaint.setStrokeCap(Paint.Cap.ROUND);
        penPaint.setStrokeWidth(12);

        eraserPaint = new Paint();
        eraserPaint.setAlpha(0);
        eraserPaint.setColor(Color.TRANSPARENT);
        eraserPaint.setStrokeWidth(60);
        eraserPaint.setStyle(Style.STROKE);
        eraserPaint.setMaskFilter(null);
        eraserPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        eraserPaint.setAntiAlias(true);

        view.SetPaint(penPaint);

        View canvas = (View)findViewById(R.id.canvas);
        btnClear = (Button)findViewById(R.id.btnClear);
        btnSave = (Button)findViewById(R.id.btnSave);
        btnView = (Button)findViewById(R.id.btnView);
        btnClose = (Button)findViewById(R.id.btnClose);

        btnClear.setOnClickListener(this);
        btnSave.setOnClickListener(this);
        btnView.setOnClickListener(this);
        btnClose.setOnClickListener(this);

        capView = canvas;
    }

    @Override
    public void onClick(View v) {
        switch(v.getId()) {
            case R.id.btnClear :
                try{
                    refresh();

                }catch (Exception e){
                    e.printStackTrace();
                }

                //view.SetEraserMode(true, eraserPaint);
                //view.SetPaint(penPaint);
                break;
            case R.id.btnSave :
                try{
                    screenshot(capView);
                    JHelper.Toast(SignActivity.this, "저장 성공 ");
                }catch (Exception e){
                    e.printStackTrace();
                }

//                Bitmap screenshot_bitmap = view.ScreenShot();
//                try{
//                    screenshot_bitmap.compress(Bitmap.CompressFormat.JPEG, 10, new FileOutputStream(signFile));
//
//                }catch (FileNotFoundException e){
//                    e.printStackTrace();
//                }
//                screenshot_bitmap.recycle();
//                screenshot_bitmap = null;

                break;
            case R.id.btnView :
                if(signFile.exists()) {
                    Intent intent1 = new Intent(getApplicationContext(), ImagePreViewActivity.class);
                    intent1.putExtra("uri", signFile.getPath());
                    startActivity(intent1);
                }else{
                    JHelper.Toast(SignActivity.this, "저장된 서명이 없습니다. ");
                }
                break;
            case R.id.btnClose :
                this.finish();
                break;
        }
    }

    public void screenshot(View view) throws Exception{
        view.setDrawingCacheEnabled(true);

        Bitmap bmp = view.getDrawingCache();

        try{
            signFile.createNewFile();
            OutputStream outStream = new FileOutputStream(signFile);
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, outStream);
            outStream.close();
        }catch (IOException e){
            e.printStackTrace();
        }

        view.setDrawingCacheEnabled(false);
    }

    public void ClearCanvas(View view) throws Exception{
        setContentView(R.layout.signview);





//
//        view.setDrawingCacheEnabled(true);
//
//        Bitmap bmp = view.getDrawingCache();
//
//        try{
//            Canvas mCanvas = new Canvas(bmp);
//            mCanvas.drawColor(0,PorterDuff.Mode.CLEAR);
//            mCanvas.drawBitmap(bmp, 0,0,eraserPaint);
//
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//
//        view.setDrawingCacheEnabled(false);
    }


}
