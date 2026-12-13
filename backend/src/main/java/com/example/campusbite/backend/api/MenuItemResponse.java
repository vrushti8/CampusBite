package com.example.campusbite.backend.api;

import com.example.campusbite.backend.model.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(String id, String name, String description, String category,
                               String emoji, BigDecimal price, boolean available) {
    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getDescription(),
                item.getCategory(), item.getEmoji(), item.getPrice(), item.isAvailable());
    }
}
