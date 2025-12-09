package com.ecom.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
public class DeliveryTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String orderId; // Link to ProductOrder.orderId
    private String status;  // e.g., "Pending", "Dispatched", "Delivered"

    private LocalDateTime updatedAt;

    public DeliveryTracking() {
        this.updatedAt = LocalDateTime.now();
    }

    public DeliveryTracking(String orderId, String status) {
        this.orderId = orderId;
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
