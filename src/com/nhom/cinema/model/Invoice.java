
package com.nhom.cinema.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Invoice {

    private int id;
    private int userId;
    private Integer customerId;
    private Timestamp createdAt;
    private BigDecimal totalAmount;

    public Invoice() {
    }

    public Invoice(int id, int userId, Integer customerId,
                   Timestamp createdAt, BigDecimal totalAmount) {
        this.id = id;
        this.userId = userId;
        this.customerId = customerId;
        this.createdAt = createdAt;
        this.totalAmount = totalAmount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "Invoice #" + id
                + " - Total: " + totalAmount;
    }
}
