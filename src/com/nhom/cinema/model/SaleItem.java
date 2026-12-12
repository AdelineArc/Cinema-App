package com.nhom.cinema.model;

import java.math.BigDecimal;

public class SaleItem {

    private int id;
    private String name;
    private BigDecimal price;
    private int quantity;

    public SaleItem(int id, String name, BigDecimal price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    @Override
public String toString() {
    return name + " x " + quantity;
}
}
