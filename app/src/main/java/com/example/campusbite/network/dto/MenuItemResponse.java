package com.example.campusbite.network.dto;

import com.google.gson.annotations.SerializedName;

public class MenuItemResponse {
    @SerializedName(value="id", alternate={"menuItemId"}) public String id;
    @SerializedName(value="name", alternate={"itemName","title"}) public String name;
    @SerializedName(value="description", alternate={"details"}) public String description;
    @SerializedName(value="category", alternate={"categoryName"}) public String category;
    @SerializedName(value="emoji", alternate={"imageEmoji"}) public String emoji;
    @SerializedName(value="price", alternate={"priceInRupees"}) public double price;
    @SerializedName(value="available", alternate={"isAvailable","active"}) public Boolean available;
}
