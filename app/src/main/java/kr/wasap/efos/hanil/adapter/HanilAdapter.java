package kr.wasap.efos.hanil.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.company.Helper;
import kr.wasap.efos.dao.SuinfoListDAO;

/**
 * Created by jeon on 2016-07-15.
 */
public class HanilAdapter extends ArrayAdapter<SuinfoListDAO>
{
    private Context mContext;
    private List<SuinfoListDAO> alData;
    private List<SuinfoListDAO> originData;
    private LayoutInflater inflater;

    public HanilAdapter(Context c, List<SuinfoListDAO> alData)
    {
        super(c,R.layout.meter_item);
        this.mContext = c;
        this.alData = alData;
        this.originData = alData;
        inflater = (LayoutInflater) mContext
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    public int getCount() {
        return alData.size();
    }

    public SuinfoListDAO getItem(int position) {
        return alData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    public View getView(final int position, View convertView, ViewGroup parent)
    {
        ViewHoler holder = null;
        if (convertView == null)
        {
            convertView = inflater.inflate(R.layout.meter_item, parent, false);
            holder = new ViewHoler();
            holder.listClientNum = (TextView) convertView.findViewById(R.id.listClientNum);
            holder.listClientName = (TextView) convertView.findViewById(R.id.listClientName);
            holder.listClientAddr = (TextView) convertView.findViewById(R.id.listClientAddr);
//            holder.listClientAddr1 = (TextView) convertView.findViewById(R.id.listClientAddr1);
//            holder.listAddress = (TextView) convertView.findViewById(R.id.listAddress);
//            holder.listAddress2 = (TextView) convertView.findViewById(R.id.listAddress2);
//            holder.listTel = (TextView) convertView.findViewById(R.id.listTel);
            holder.listLogMeter = (ImageView) convertView.findViewById(R.id.listLogMeter);
            holder.listLogDate = (TextView) convertView.findViewById(R.id.listLogDate);
        //    holder.listJaDonYN = (TextView) convertView.findViewById(R.id.listJaDonYN); //20190208
//            holder.listONum = (TextView) convertView.findViewById(R.id.listONum);
            convertView.setTag(holder);

        }
        else
        {
            holder = (ViewHoler) convertView.getTag();
        }
        final SuinfoListDAO item = getItem(position);

        holder.listClientNum.setText(item.getFormatSUY_NO().trim());    //20170201 3-2-4-2-4-3 수번표시포맷
        holder.listClientName.setText(item.getSUY_NAME1().trim());
        holder.listClientAddr.setText(item.getSUY_ADDR2().trim());
        //holder.listClientAddr1.setText(item.getSuAddr2().trim());

        if(item.getGUMYN()!=null && item.getGUMYN().toUpperCase().equals("Y"))
        {
            holder.listLogMeter.setVisibility(View.VISIBLE);
            holder.listLogDate.setVisibility(View.VISIBLE);
            holder.listLogDate.setText(Helper.date(item.getRealDay()));
        }
        else
        {
            holder.listLogMeter.setVisibility(View.GONE);
            holder.listLogDate.setVisibility(View.GONE);
        }


//        if(item.getJaDonYN().toUpperCase().equals("Y")) //20190208
//        {
//            holder.listJaDonYN.setVisibility(View.VISIBLE);
//            holder.listJaDonYN.setText("자동납부");
//        }
//        else
//        {
//            holder.listJaDonYN.setVisibility(View.GONE);
//        }

        return convertView;
    }


    public class ViewHoler {
        protected TextView listClientNum;
        protected TextView listClientName;
        protected TextView listClientAddr;
 //       protected TextView listClientAddr1;
//        protected TextView listAddress;
//        protected TextView listAddress2;
//        protected TextView listTel;
        protected ImageView listLogMeter;
        protected TextView listLogDate;
        //protected TextView listJaDonYN; //20190222 김포 주사요청으로 자동납부 표시 없앰
//        protected TextView listONum;

    }

}

