package kr.wasap.efos.company;

import android.widget.ListView;
import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
/**
 * Created by User on 2016-08-23.
 */

    public class ListViewScrollable extends ListView {

        public ListViewScrollable(Context context) {
            super(context);
        }

        public ListViewScrollable(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public ListViewScrollable(Context context, AttributeSet attrs,
                                  int defStyle) {
            super(context, attrs, defStyle);
        }


        @Override
        public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {

            int expandSpec = MeasureSpec.makeMeasureSpec(
                    Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, expandSpec);

            ViewGroup.LayoutParams params = getLayoutParams();
            params.height = getMeasuredHeight();
        }
    }