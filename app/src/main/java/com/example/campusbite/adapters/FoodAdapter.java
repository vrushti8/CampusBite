package com.example.campusbite.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusbite.R;
import com.example.campusbite.models.FoodItem;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reusable menu item adapter for both featured and full-menu cards. */
public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {
    public interface OnFoodClickListener {
        void onFoodClick(FoodItem item);
    }

    private final boolean featured;
    private final OnFoodClickListener foodClickListener;
    private final List<FoodItem> items = new ArrayList<>();

    public FoodAdapter(boolean featured, OnFoodClickListener foodClickListener) {
        this.featured = featured;
        this.foodClickListener = foodClickListener;
    }

    public void submitList(List<FoodItem> nextItems) {
        items.clear();
        items.addAll(nextItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = featured ? R.layout.item_food_featured : R.layout.item_food;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodItem item = items.get(position);
        holder.image.setImageResource(imageFor(item.id));
        holder.image.setContentDescription(item.name);
        holder.name.setText(item.name);
        holder.price.setText(String.format(Locale.getDefault(), "₹%d", item.price));
        if (!featured) {
            holder.description.setText(item.description);
        }
        View.OnClickListener openDetails = v -> foodClickListener.onFoodClick(item);
        holder.itemView.setClickable(true);
        holder.itemView.setFocusable(true);
        holder.itemView.setOnClickListener(openDetails);
        holder.image.setOnClickListener(openDetails);
        holder.name.setOnClickListener(openDetails);
        if (holder.description != null) holder.description.setOnClickListener(openDetails);
        holder.price.setOnClickListener(openDetails);
        holder.addButton.setOnClickListener(openDetails);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static int imageFor(String id) {
        switch (id) {
            case "masala_dosa":
            case "uttapam":
                return R.drawable.food_masala_dosa;
            case "samosa":
                return R.drawable.food_samosa;
            case "veg_fried_rice":
                return R.drawable.food_fried_rice;
            case "vada_pav":
            case "pav_bhaji":
                return R.drawable.food_vada_pav;
            case "idli_vada":
            case "medu_vada":
                return R.drawable.food_idli_vada;
            case "hakka_noodles":
                return R.drawable.food_hakka_noodles;
            default:
                return R.drawable.food_idli_vada;
        }
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView description;
        final TextView price;
        final MaterialButton addButton;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.foodImage);
            name = itemView.findViewById(R.id.foodName);
            description = itemView.findViewById(R.id.foodDescription);
            price = itemView.findViewById(R.id.foodPrice);
            addButton = itemView.findViewById(R.id.addButton);
        }
    }
}
