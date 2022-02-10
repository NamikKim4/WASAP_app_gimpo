package kr.wasap.efos.hanil.adapter;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.dao.SuinfoListDAO;

/**
 * Created by jeon on 2016-07-15.
 */
public class SortAdapter extends ArrayAdapter<SuinfoListDAO> {
    private Context mContext;
    private List<SuinfoListDAO> alData;
    private List<SuinfoListDAO> originData;
    private LayoutInflater inflater;
    private boolean isNumber;
    public SortAdapter(Context c, List<SuinfoListDAO> alData,boolean isNumber) {
        super(c,R.layout.meter_item);
        this.mContext = c;
        this.alData = alData;
        this.originData = alData;
        this.isNumber = isNumber;
        inflater = (LayoutInflater) mContext
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public int getCount() {
        return alData.size();
    }
    int selectedIndex = -1;
    public void setSelectedIndex(int index){
        selectedIndex = index;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public SuinfoListDAO getItem(int position) {
        return alData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHoler holder = null;
        if (convertView == null) {

            convertView = inflater.inflate(R.layout.sort_item, parent, false);
            holder = new ViewHoler();
            holder.listClientNum = (TextView) convertView.findViewById(R.id.listClientNum);
            holder.listClientName = (TextView) convertView.findViewById(R.id.listClientName);
            holder.listAddress = (TextView) convertView.findViewById(R.id.listAddress);
            holder.listONum = (TextView) convertView.findViewById(R.id.listONum);
            holder.listTel = (TextView) convertView.findViewById(R.id.listTel);
            holder.listLogMeter = (ImageView) convertView.findViewById(R.id.listLogMeter);
            holder.listLogDate = (TextView) convertView.findViewById(R.id.listLogDate);
            convertView.setTag(holder);

        } else {
            holder = (ViewHoler) convertView.getTag();
        }
        final SuinfoListDAO item = getItem(position);

        if(selectedIndex==position){
            convertView.setBackgroundColor(Color.YELLOW);
        }else{
            convertView.setBackgroundColor(Color.TRANSPARENT);
        }

        holder.listClientNum.setText(item.getSUY_NO().trim());
        holder.listClientName.setText(item.getSUY_NAME1().trim());
        holder.listAddress.setText(item.getSUY_ADDR2().trim());
        holder.listTel.setText(item.getSUY_TELNO().trim());
        if(isNumber) {
            holder.listONum.setVisibility(View.VISIBLE);
            holder.listONum.setText(String.valueOf(position+1));
        }else{
            holder.listONum.setVisibility(View.GONE);
        }
        if(item.getGUMYN()!=null && item.getGUMYN().toUpperCase().equals("Y")) {
            holder.listLogMeter.setVisibility(View.VISIBLE);
            holder.listLogDate.setVisibility(View.VISIBLE);
            holder.listLogDate.setText(Helper.date(item.getRealDay()));
        }else{
            holder.listLogMeter.setVisibility(View.GONE);
            holder.listLogDate.setVisibility(View.GONE);
        }

        holder.listONum.setTextSize(TypedValue.COMPLEX_UNIT_DIP,Config.style);
        holder.listClientNum.setTextSize(TypedValue.COMPLEX_UNIT_DIP,Config.style);
        holder.listClientName.setTextSize(TypedValue.COMPLEX_UNIT_DIP,Config.style);
        holder.listAddress.setTextSize(TypedValue.COMPLEX_UNIT_DIP,Config.style);
        holder.listTel.setTextSize(TypedValue.COMPLEX_UNIT_DIP,Config.style);


        return convertView;
    }
    public class ViewHoler {
        protected TextView listClientNum;
        protected TextView listClientName;
        protected TextView listAddress;
        protected TextView listTel;
        protected TextView listONum;
        protected ImageView listLogMeter;
        protected TextView listLogDate;

    }

}

