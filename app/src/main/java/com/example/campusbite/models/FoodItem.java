package com.example.campusbite.models;

public class FoodItem {
    public final String id;
    public final String name;
    public final String description;
    public final String category;
    public final String emoji;
    public final int price;

    public FoodItem(String id, String name, String description, String category, String emoji, int price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.emoji = emoji;
        this.price = price;
    }
}
