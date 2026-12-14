
package com.nhom.cinema.model;

public class Customer {

    private int id;
    private String fullName;
    private String phone;
    private int points;

    public Customer() {
    }

    public Customer(int id, String fullName, String phone, int points) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }
    @Override
public String toString() {
    return fullName + " (" + phone + ")";
}
}
