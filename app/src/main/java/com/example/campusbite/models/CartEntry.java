package com.example.campusbite.models;

public class CartEntry {
    public final FoodItem foodItem;
    public final int quantity;

    public CartEntry(FoodItem foodItem, int quantity) {
        this.foodItem = foodItem;
        this.quantity = quantity;
    }

    public int getLineTotal() {
        return foodItem.price * quantity;
    }
}
