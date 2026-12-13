package com.example.campusbite.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A temporary local preorder snapshot. */
public class CampusOrder {
    public final String id;
    public final String studentName;
    public final String studentId;
    public final String pickupTime;
    public final int total;
    public final List<CartEntry> items;
    public final long createdAt;
    public final String status;

    public CampusOrder(String id, String studentName, String studentId, String pickupTime,
                       int total, List<CartEntry> items) {
        this(id, studentName, studentId, pickupTime, total, items,
                System.currentTimeMillis(), "PLACED");
    }

    public CampusOrder(String id, String studentName, String studentId, String pickupTime,
                       int total, List<CartEntry> items, long createdAt, String status) {
        this.id = id;
        this.studentName = studentName;
        this.studentId = studentId;
        this.pickupTime = pickupTime;
        this.total = total;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.createdAt = createdAt;
        this.status = status;
    }
}
