package com.example.campusbite.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderResponse {
    @SerializedName(value="id", alternate={"orderId"}) public String id;
    @SerializedName(value="studentName", alternate={"customerName"}) public String studentName;
    @SerializedName(value="studentId", alternate={"studentCode"}) public String studentId;
    @SerializedName(value="pickupTime", alternate={"pickupSlot"}) public String pickupTime;
    @SerializedName(value="total", alternate={"totalAmount","totalPrice"}) public double total;
    @SerializedName(value="createdAt", alternate={"orderTime","createdDate"}) public String createdAt;
    public String status;
    @SerializedName(value="items", alternate={"orderItems"}) public List<Item> items;
    public static class Item {
        @SerializedName(value="menuItemId", alternate={"foodId","id"}) public String menuItemId;
        @SerializedName(value="name", alternate={"itemName"}) public String name;
        public String description;
        public String category;
        public String emoji;
        @SerializedName(value="price", alternate={"unitPrice"}) public double price;
        @SerializedName(value="quantity", alternate={"count"}) public int quantity;
    }
}
