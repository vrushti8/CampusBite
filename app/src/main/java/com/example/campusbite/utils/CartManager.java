package com.example.campusbite.utils;

import com.example.campusbite.models.CartEntry;
import com.example.campusbite.models.FoodItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory cart shared by Activities for the lifetime of the app process. */
public final class CartManager {
    private static final CartManager INSTANCE = new CartManager();
    private final Map<String, CartEntry> entries = new LinkedHashMap<>();

    private CartManager() { }

    public static CartManager getInstance() {
        return INSTANCE;
    }

    public synchronized void add(FoodItem item, int quantity) {
        if (item == null || quantity <= 0) return;
        CartEntry existing = entries.get(item.id);
        int nextQuantity = quantity + (existing == null ? 0 : existing.quantity);
        entries.put(item.id, new CartEntry(item, nextQuantity));
    }

    public synchronized void setQuantity(FoodItem item, int quantity) {
        if (item == null) return;
        if (quantity <= 0) entries.remove(item.id);
        else entries.put(item.id, new CartEntry(item, quantity));
    }

    public synchronized int getQuantity(String itemId) {
        CartEntry entry = entries.get(itemId);
        return entry == null ? 0 : entry.quantity;
    }

    public synchronized void increase(String itemId) {
        CartEntry entry = entries.get(itemId);
        if (entry != null) entries.put(itemId, new CartEntry(entry.foodItem, entry.quantity + 1));
    }

    public synchronized void decrease(String itemId) {
        CartEntry entry = entries.get(itemId);
        if (entry == null) return;
        if (entry.quantity <= 1) entries.remove(itemId);
        else entries.put(itemId, new CartEntry(entry.foodItem, entry.quantity - 1));
    }

    public synchronized void remove(String itemId) {
        entries.remove(itemId);
    }

    public synchronized List<CartEntry> getItems() {
        return new ArrayList<>(entries.values());
    }

    public synchronized int getItemCount() {
        int count = 0;
        for (CartEntry entry : entries.values()) count += entry.quantity;
        return count;
    }

    public synchronized int getSubtotal() {
        int subtotal = 0;
        for (CartEntry entry : entries.values()) subtotal += entry.getLineTotal();
        return subtotal;
    }

    public synchronized boolean isEmpty() {
        return entries.isEmpty();
    }

    public synchronized void clear() {
        entries.clear();
    }
}
