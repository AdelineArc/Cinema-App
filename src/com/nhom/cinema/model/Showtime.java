
package com.nhom.cinema.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Showtime {

    private int id;
    private int movieId;
    private int roomId;
    private Timestamp start;
    private BigDecimal basePrice;

    public Showtime() {
    }

    public Showtime(int id, int movieId, int roomId,
                    Timestamp start, BigDecimal basePrice) {
        this.id = id;
        this.movieId = movieId;
        this.roomId = roomId;
        this.start = start;
        this.basePrice = basePrice;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public Timestamp getStart() {
        return start;
    }

    public void setStart(Timestamp start) {
        this.start = start;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    @Override
    public String toString() {
        return "Showtime #" + id
                + " - Movie: " + movieId
                + " - Room: " + roomId
                + " - Start: " + start;
    }
}
