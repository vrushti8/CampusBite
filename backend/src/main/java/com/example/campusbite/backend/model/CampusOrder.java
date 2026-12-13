package com.example.campusbite.backend.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campus_order", indexes = @Index(name = "idx_campus_order_student_id", columnList = "student_id"))
public class CampusOrder {
    @Id
    private String id;
    @Column(nullable = false)
    private String studentName;
    @Column(nullable = false)
    private String studentId;
    @Column(nullable = false)
    private String pickupTime;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private String status;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderLine> items = new ArrayList<>();

    protected CampusOrder() { }

    public CampusOrder(String id, String studentName, String studentId, String pickupTime, Instant createdAt) {
        this.id = id; this.studentName = studentName; this.studentId = studentId;
        this.pickupTime = pickupTime; this.createdAt = createdAt; this.status = "PLACED";
        this.total = BigDecimal.ZERO;
    }

    public void addItem(OrderLine line) { items.add(line); line.setOrder(this); }
    public void setTotal(BigDecimal total) { this.total = total; }
    public void setStatus(String status) { this.status = status; }
    public String getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getStudentId() { return studentId; }
    public String getPickupTime() { return pickupTime; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public List<OrderLine> getItems() { return items; }
}
