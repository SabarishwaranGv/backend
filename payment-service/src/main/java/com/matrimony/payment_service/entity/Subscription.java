package com.matrimony.payment_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;
    private String razorpayOrderId;
    private String planType;
    private boolean active;
    private LocalDate expiryDate;
    public Subscription() {}

    public Subscription(String username, String razorpayOrderId,
                        String planType, boolean active, LocalDate expiryDate) {
        this.username = username;
        this.razorpayOrderId = razorpayOrderId;
        this.planType = planType;
        this.active = active;
        this.expiryDate = expiryDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
}