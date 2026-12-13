package com.example.campusbite.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_item")
public class MenuItem {
    @Id
    private String id;
    @Column(nullable = false)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private String category;
    private String emoji;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(nullable = false)
    private boolean available = true;

    protected MenuItem() { }

    public MenuItem(String id, String name, String description, String category, String emoji, BigDecimal price) {
        this.id = id; this.name = name; this.description = description; this.category = category;
        this.emoji = emoji; this.price = price; this.available = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getEmoji() { return emoji; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
}
