package com.example.calculatorapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class HistoryAdapter extends ArrayAdapter<HistoryItem> {

    public HistoryAdapter(Context context, List<HistoryItem> historyItems) {
        super(context, 0, historyItems);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        HistoryItem item = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_history, parent, false);
        }

        TextView tvDate = convertView.findViewById(R.id.tvHistoryDate);
        TextView tvExpression = convertView.findViewById(R.id.tvHistoryExpression);
        TextView tvResult = convertView.findViewById(R.id.tvHistoryResult);

        if (item != null) {
            tvDate.setText(item.getDate());
            tvExpression.setText(item.getExpression());
            tvResult.setText(item.getResult());
        }

        return convertView;
    }
}
