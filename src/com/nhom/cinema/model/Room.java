
package com.nhom.cinema.model;

public class Room {

    private int id;
    private String name;
    private int rowCount;
    private int colCount;

    // Constructor mặc định
    public Room() {
    }

    // Constructor đầy đủ
    public Room(int id, String name, int rowCount, int colCount) {
        this.id = id;
        this.name = name;
        this.rowCount = rowCount;
        this.colCount = colCount;
    }

    // Getter và Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    public int getColCount() {
        return colCount;
    }

    public void setColCount(int colCount) {
        this.colCount = colCount;
    }

    @Override
    public String toString() {
        return name + " (" + rowCount + "x" + colCount + ")";
    }
}
