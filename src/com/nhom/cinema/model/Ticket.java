
package com.nhom.cinema.model;

import java.math.BigDecimal;

public class Ticket {

    private int id;
    private int invoiceId;
    private int showtimeId;
    private int seatId;
    private BigDecimal price;

    public Ticket() {
    }

    public Ticket(int id, int invoiceId, int showtimeId,
                  int seatId, BigDecimal price) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.showtimeId = showtimeId;
        this.seatId = seatId;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(int showtimeId) {
        this.showtimeId = showtimeId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Ticket #" + id
                + " - Showtime: " + showtimeId
                + " - Seat: " + seatId
                + " - Price: " + price;
    }
}
