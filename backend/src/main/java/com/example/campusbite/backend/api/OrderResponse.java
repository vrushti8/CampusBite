package com.example.campusbite.backend.api;

import com.example.campusbite.backend.model.CampusOrder;
import com.example.campusbite.backend.model.OrderLine;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(String id, String studentName, String studentId, String pickupTime,
                            BigDecimal total, Instant createdAt, String status, List<Item> items) {
    public record Item(String menuItemId, String name, String description, String category,
                       String emoji, BigDecimal price, int quantity) { }

    public static OrderResponse from(CampusOrder order) {
        List<Item> items = order.getItems().stream().map(line -> {
            var menuItem = line.getMenuItem();
            return new Item(menuItem.getId(), menuItem.getName(), menuItem.getDescription(),
                    menuItem.getCategory(), menuItem.getEmoji(), line.getUnitPrice(), line.getQuantity());
        }).toList();
        return new OrderResponse(order.getId(), order.getStudentName(), order.getStudentId(),
                order.getPickupTime(), order.getTotal(), order.getCreatedAt(), order.getStatus(), items);
    }
}
