package kr.wasap.efos.company;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TabHost;
import android.widget.TabHost.OnTabChangeListener;
import android.widget.TextView;

import kr.wasap.efos.R;

/*
 * 탭 공통 부분
 */
public class TabUtil implements OnTabChangeListener {
	Context context;
	TabHost tabHost;
	public TabUtil(Context context, TabHost tabHost) {
		this.context = context;
		this.tabHost = tabHost;
	}
	
	public void init(int init) {
		tabHost.getTabWidget().setDividerDrawable(null);
	    for(int i=0;i<tabHost.getTabWidget().getChildCount();i++) {
			LinearLayout tab = (LinearLayout) tabHost.getTabWidget().getChildAt(i);
        	tab.setBackgroundResource(R.drawable.tab_bg_unselected);
			LayoutParams params = (LayoutParams) tab.getLayoutParams();
			params.setMargins(10, 7, 10, 7);
			tab.setPadding(0, 0, 0, 0);
			TextView tv = (TextView) tab.findViewById(android.R.id.title);
	        tv.setTextSize(19);
	        tv.setTextColor(context.getResources().getColor(R.color.gridBG4));
	    }
	    tabHost.getTabWidget().getChildAt(init).setBackgroundResource(R.drawable.tab_bg_selected);
		tabHost.setCurrentTab(init);
		
		tabHost.setOnTabChangedListener(this);
	}
	public void init() {
		init(0);
	}
	
	@Override
	public void onTabChanged(String tabId) {
		for(int i=0;i<tabHost.getTabWidget().getChildCount();i++) {
        	View tab = tabHost.getTabWidget().getChildAt(i);
        	tab.setBackgroundResource(R.drawable.tab_bg_unselected);
		}					
    	View tab = tabHost.getTabWidget().getChildAt(tabHost.getCurrentTab());
    	tab.setBackgroundResource(R.drawable.tab_bg_selected);
	}
}
