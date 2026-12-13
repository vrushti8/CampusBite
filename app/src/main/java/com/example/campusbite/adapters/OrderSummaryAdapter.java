package com.example.campusbite.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.R;
import com.example.campusbite.models.CartEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderSummaryAdapter extends RecyclerView.Adapter<OrderSummaryAdapter.SummaryViewHolder> {
    private final List<CartEntry> items = new ArrayList<>();

    public OrderSummaryAdapter(List<CartEntry> items) {
        this.items.addAll(items);
    }

    @NonNull
    @Override
    public SummaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_summary, parent, false);
        return new SummaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SummaryViewHolder holder, int position) {
        CartEntry entry = items.get(position);
        holder.name.setText(entry.foodItem.name);
        holder.quantity.setText(String.format(Locale.getDefault(), "%d × ₹%d",
                entry.quantity, entry.foodItem.price));
        holder.total.setText(String.format(Locale.getDefault(), "₹%d", entry.getLineTotal()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SummaryViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView quantity;
        final TextView total;

        SummaryViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.summaryItemName);
            quantity = itemView.findViewById(R.id.summaryItemQuantity);
            total = itemView.findViewById(R.id.summaryItemTotal);
        }
    }
}
