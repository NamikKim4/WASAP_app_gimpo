package kr.wasap.efos;

import java.io.FileInputStream;
import java.io.FileOutputStream;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * Created by moon on 2017-01-23.
 */

public class SignView extends View {
    private static final float MINP = 0.25f;
    private static final float MAXP = 0.75f;
    private Bitmap mBitmap;
    private Canvas mCanvas;
    private Path mPath;
    private Paint mBitmapPaint;

    int width, height;

    private  Paint mPaint;
    private boolean isEraser;

    private boolean flag = true;

    public SignView(Context context){
        super(context);

        mPath = new Path();

        mBitmapPaint = new Paint();
        mBitmapPaint.setDither(true);
        mBitmapPaint.setAntiAlias(true);

    }

    public SignView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SignView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public void SetPaint(Paint _paint){
        mPaint = _paint;
        invalidate();
    }

    public void SetEraserMode(boolean _isEraser, Paint clearPaint){
        isEraser = _isEraser;

        mCanvas.drawBitmap(mBitmap, 0, 0, clearPaint);

        //mCanvas.drawColor(0,PorterDuff.Mode.CLEAR);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh){
        super.onSizeChanged(w, h, oldw, oldh);
        width = w;
        height = h;
        mBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

        mCanvas = new Canvas(mBitmap);
    }

    @Override
    protected void onDraw(Canvas canvas){
        if(mPath == null)
            mPath = new Path();
        if(mPaint == null){
            mPaint = new Paint();
            mPaint.setAntiAlias(true);
            mPaint.setDither(true);
            mPaint.setColor(Color.BLACK);
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeJoin(Paint.Join.ROUND);
            mPaint.setStrokeCap(Paint.Cap.ROUND);
            mPaint.setStrokeWidth(12);
        }

        if(mBitmapPaint == null)
            mBitmapPaint = new Paint();


        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(mBitmap, 0,0,mBitmapPaint);
        canvas.drawPath(mPath, mPaint);


//        //저장한 서명이 있을경우 보여주기 //지우기하면 백지상태로 만들기 구현해야됨.
//        if(SignActivity.signFile.exists() && flag)
//        {
//            try{
//            FileInputStream fis = new FileInputStream(SignActivity.signFile);
//            byte[] bytes = new byte[fis.available()];
//            fis.read(bytes);
//
//            BitmapFactory.Options opts = new BitmapFactory.Options();
//            opts.inSampleSize = 2;
//            mBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
//
//            canvas.drawBitmap(mBitmap, 0,0,mBitmapPaint);
//                fis.close();
//
//                flag = false;
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        }
    }

    public Bitmap ScreenShot(){
        Bitmap scbitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(scbitmap);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(mBitmap, 0, 0, mBitmapPaint);
        return scbitmap;
    }


    private float mX, mY;
    private static final float TOUCH_TOLERANCE = 4;
    private void touch_start(float x, float y){
        mPath.reset();
        mPath.moveTo(x,y);
        mX = x;
        mY = y;
    }

    private void touch_move(float x, float y){
        float dx = Math.abs(x - mX);
        float dy = Math.abs(y - mY);
        if(dx >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
            mPath.quadTo(mX, mY, (x + mX)/2, (y + mY)/2);
            mX = x;
            mY = y;
        }
    }

    private void touch_up(){
        mPath.lineTo(mX, mY);
        mCanvas.drawPath(mPath, mPaint);
        mPath.reset();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event){
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()){
            case MotionEvent.ACTION_DOWN:
                touch_start(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
//                if(isEraser){
//                    mCanvas.drawCircle(x, y, 20, mPaint);
//                }else
                {
                    touch_move(x, y);
                }
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                touch_up();
                invalidate();
                break;
        }
        return true;
    }
}
