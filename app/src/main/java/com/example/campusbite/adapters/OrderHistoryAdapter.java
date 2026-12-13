package com.example.campusbite.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.R;
import com.example.campusbite.models.CampusOrder;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {
    public interface OnOrderClickListener { void onOrderClick(CampusOrder order); }
    private final List<CampusOrder> orders = new ArrayList<>();
    private final OnOrderClickListener listener;

    public OrderHistoryAdapter(OnOrderClickListener listener) { this.listener = listener; }

    public void submitList(List<CampusOrder> next) {
        orders.clear();
        orders.addAll(next);
        notifyDataSetChanged();
    }

    @NonNull @Override public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        CampusOrder order = orders.get(position);
        holder.id.setText(order.id);
        holder.date.setText(new SimpleDateFormat("EEE, d MMM · h:mm a", Locale.getDefault())
                .format(new Date(order.createdAt)));
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < order.items.size(); i++) {
            if (i > 0) names.append(" · ");
            names.append(order.items.get(i).foodItem.name).append(" × ").append(order.items.get(i).quantity);
        }
        holder.items.setText(names.toString());
        holder.total.setText(String.format(Locale.getDefault(), "₹%d", order.total));
        holder.status.setText(statusLabel(order.status));
        holder.status.setChipBackgroundColorResource("COMPLETED".equals(order.status)
                ? R.color.status_completed_container : "READY".equals(order.status)
                ? R.color.status_ready_container : "PREPARING".equals(order.status)
                ? R.color.status_preparing_container : R.color.status_placed_container);
        holder.status.setTextColor(holder.itemView.getContext().getColor("COMPLETED".equals(order.status)
                ? R.color.status_completed : "READY".equals(order.status)
                ? R.color.status_ready : "PREPARING".equals(order.status)
                ? R.color.status_preparing : R.color.status_placed));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
    }

    private String statusLabel(String status) {
        switch (status) {
            case "PREPARING": return "Preparing";
            case "READY": return "Ready for pickup";
            case "COMPLETED": return "Completed";
            default: return "Order placed";
        }
    }

    @Override public int getItemCount() { return orders.size(); }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        final TextView id, date, items, total;
        final Chip status;
        OrderViewHolder(@NonNull View view) {
            super(view);
            id = view.findViewById(R.id.historyOrderId);
            date = view.findViewById(R.id.historyOrderDate);
            items = view.findViewById(R.id.historyOrderItems);
            total = view.findViewById(R.id.historyOrderTotal);
            status = view.findViewById(R.id.historyOrderStatus);
        }
    }
}
