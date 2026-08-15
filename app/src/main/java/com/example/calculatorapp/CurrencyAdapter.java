package com.example.calculatorapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CurrencyAdapter extends RecyclerView.Adapter<CurrencyAdapter.ViewHolder> {

    private List<CurrencyItem> items;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(CurrencyItem item);
    }

    public CurrencyAdapter(List<CurrencyItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }
    
    public void updateList(List<CurrencyItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }
    
    public List<CurrencyItem> getCurrentList() {
        return items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_currency, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CurrencyItem item = items.get(position);
        holder.tvCurrencyNameCode.setText(item.getName() + " " + item.getCode());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCurrencyNameCode;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCurrencyNameCode = itemView.findViewById(R.id.tvCurrencyNameCode);
        }
    }
}
