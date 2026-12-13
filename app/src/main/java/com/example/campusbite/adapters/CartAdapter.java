package com.example.campusbite.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.R;
import com.example.campusbite.models.CartEntry;
import com.example.campusbite.utils.CartManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private final CartManager cartManager;
    private final Runnable onCartChanged;
    private final List<CartEntry> entries = new ArrayList<>();

    public CartAdapter(CartManager cartManager, Runnable onCartChanged) {
        this.cartManager = cartManager;
        this.onCartChanged = onCartChanged;
    }

    public void refresh() {
        entries.clear();
        entries.addAll(cartManager.getItems());
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartEntry entry = entries.get(position);
        holder.image.setImageResource(FoodAdapter.imageFor(entry.foodItem.id));
        holder.image.setContentDescription(entry.foodItem.name);
        holder.name.setText(entry.foodItem.name);
        holder.unitPrice.setText(String.format(Locale.getDefault(), "₹%d each", entry.foodItem.price));
        holder.quantity.setText(String.valueOf(entry.quantity));
        holder.lineTotal.setText(String.format(Locale.getDefault(), "₹%d", entry.getLineTotal()));
        holder.increase.setOnClickListener(v -> changeQuantity(entry.foodItem.id, true));
        holder.decrease.setOnClickListener(v -> changeQuantity(entry.foodItem.id, false));
        holder.remove.setOnClickListener(v -> {
            cartManager.remove(entry.foodItem.id);
            onCartChanged.run();
        });
    }

    private void changeQuantity(String itemId, boolean increase) {
        if (increase) cartManager.increase(itemId);
        else cartManager.decrease(itemId);
        onCartChanged.run();
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView unitPrice;
        final TextView quantity;
        final TextView lineTotal;
        final TextView remove;
        final MaterialButton increase;
        final MaterialButton decrease;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.cartFoodImage);
            name = itemView.findViewById(R.id.cartFoodName);
            unitPrice = itemView.findViewById(R.id.cartFoodUnitPrice);
            quantity = itemView.findViewById(R.id.cartQuantity);
            lineTotal = itemView.findViewById(R.id.cartLineTotal);
            remove = itemView.findViewById(R.id.removeButton);
            increase = itemView.findViewById(R.id.increaseButton);
            decrease = itemView.findViewById(R.id.decreaseButton);
        }
    }
}
