package com.example.campusbite.network.dto;

import java.util.List;

public class CreateOrderRequest {
    public String studentName;
    public String studentId;
    public String pickupTime;
    public List<Item> items;
    public static class Item {
        public String menuItemId;
        public int quantity;
        public Item(String id, int quantity) { this.menuItemId = id; this.quantity = quantity; }
    }
}
