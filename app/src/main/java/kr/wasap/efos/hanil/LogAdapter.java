package kr.wasap.efos.hanil;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.dao.SuHistoryDAO;

/**
 * Created by jeon on 2016-07-17.
 */
public class LogAdapter extends BaseAdapter {

    private LayoutInflater inflater;
    private List<SuHistoryDAO> logs;
    private int layout = R.layout.log_item;

    public LogAdapter(Context context, List<SuHistoryDAO> logs) {
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.logs = logs;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if(convertView == null) {
            convertView = inflater.inflate(layout, parent, false);
        }

        SuHistoryDAO log = logs.get(position);

        /*if(position == 0){
            ((TextView) convertView.findViewById(R.id.logDate)).setPaintFlags(((TextView) convertView.findViewById(R.id.logDate)).getPaintFlags()| Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.listLogMeter)).setPaintFlags(((TextView) convertView.findViewById(R.id.listLogMeter)).getPaintFlags()| Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logUsage    )).setPaintFlags(((TextView) convertView.findViewById(R.id.logUsage    )).getPaintFlags()| Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logCode    )).setPaintFlags(((TextView) convertView.findViewById(R.id.logCode    )).getPaintFlags()| Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logAmount)).setPaintFlags(((TextView) convertView.findViewById(R.id.logAmount)).getPaintFlags()| Paint.FAKE_BOLD_TEXT_FLAG);
        }
        else
        {
            ((TextView) convertView.findViewById(R.id.logDate)).setPaintFlags(((TextView) convertView.findViewById(R.id.logDate)).getPaintFlags() &~ Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.listLogMeter)).setPaintFlags(((TextView) convertView.findViewById(R.id.listLogMeter)).getPaintFlags()&~ Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logUsage    )).setPaintFlags(((TextView) convertView.findViewById(R.id.logUsage    )).getPaintFlags()&~ Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logCode    )).setPaintFlags(((TextView) convertView.findViewById(R.id.logCode    )).getPaintFlags()&~ Paint.FAKE_BOLD_TEXT_FLAG);
            ((TextView) convertView.findViewById(R.id.logAmount)).setPaintFlags(((TextView) convertView.findViewById(R.id.logAmount)).getPaintFlags()&~ Paint.FAKE_BOLD_TEXT_FLAG);
        }*///1005






        /*
        if(log.getGUMYYMM()!=null && log.getGUMYYMM().length()>=6) {
            ((TextView) convertView.findViewById(R.id.logDate)).setText("" + log.getGUMYYMM().toString().substring(0, 4) + "." + log.getGUMYYMM().toString().substring(4, 6));
        }
        */
        //20161108
        if(log.getNOWGUMDATE()!=null && log.getNOWGUMDATE().length()>=8) {
            ((TextView) convertView.findViewById(R.id.logDate)).setText("" + log.getNOWGUMDATE().toString().substring(4, 6) + "/" + log.getNOWGUMDATE().toString().substring(6, 8));
        }else{
            ((TextView) convertView.findViewById(R.id.logDate)).setText(log.getNOWGUMDATE()==null?"":log.getNOWGUMDATE());
        }

        ((TextView) convertView.findViewById(R.id.listLogMeter)).setText("" +  log.getNOWGUMCHIM()==null?"0":log.getNOWGUMCHIM());
        ((TextView) convertView.findViewById(R.id.logUsage    )).setText("" + log.getNOWUSED()==null?"0":log.getNOWUSED());
        ((TextView) convertView.findViewById(R.id.logCode    )).setText("" + log.getNOWGUMCODE()==null?"":log.getNOWGUMCODE());
        /*((TextView) convertView.findViewById(R.id.logAmount)).setText(""+log.getTOTAMOUNT()==null || log.getTOTAMOUNT()=="" ?"":String.format("%,d", Integer.parseInt(log.getTOTAMOUNT()))); //20170103 수납금액 추가*/
        ((TextView) convertView.findViewById(R.id.logAmount)).setText(log.getTOTAMOUNT() == null ? "" : log.getTOTAMOUNT());


        return convertView;
    }

    @Override
    public SuHistoryDAO getItem(int position) {
        return logs.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getCount() {
        return logs.size();
    }
}