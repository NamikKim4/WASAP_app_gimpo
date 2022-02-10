package kr.wasap.efos.hanil;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

import kr.wasap.efos.R;
import kr.wasap.efos.dao.SuMemoDAO;

/**
 * 20170104 메모리스트
 */
public class MemoAdapter extends BaseAdapter {

    private LayoutInflater inflater;
    private List<SuMemoDAO> memos;
    private int layout = R.layout.memo_item;

    public MemoAdapter(Context context, List<SuMemoDAO> logs) {
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.memos = logs;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent)
    {
        if(convertView == null)
        {
            convertView = inflater.inflate(layout, parent, false);
        }

        SuMemoDAO log = memos.get(position);

        if(log.getGUMYYMM()!=null && log.getGUMYYMM().length()>=6)
        {
            ((TextView) convertView.findViewById(R.id.memoYYMM)).setText("" + log.getGUMYYMM().toString().substring(0, 4) + "." + log.getGUMYYMM().toString().substring(4, 6));
        }
        else
        {
            ((TextView) convertView.findViewById(R.id.memoYYMM)).setText("" + log.getGUMYYMM());
        }

        ((TextView) convertView.findViewById(R.id.memoContent)).setText("" +  log.getCONTENT()==null?"":log.getCONTENT());


        return convertView;
    }

    @Override
    public SuMemoDAO getItem(int position) {
        return memos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getCount() {
        return memos.size();
    }
}