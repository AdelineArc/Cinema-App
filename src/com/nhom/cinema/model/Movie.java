
package com.nhom.cinema.model;

import java.sql.Date;

public class Movie {

    private int id;
    private String title;
    private String genre;
    private int durationMin;
    private String ageRating;
    private Date releaseDate;
    private String status;
    private String posterPath;

    // Constructor rỗng
    public Movie() {
    }

    // Constructor cũ
    public Movie(int id, String title, String genre,
                 int durationMin, String ageRating,
                 Date releaseDate, String status) {

        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMin = durationMin;
        this.ageRating = ageRating;
        this.releaseDate = releaseDate;
        this.status = status;
    }

    // Constructor có poster
    public Movie(int id, String title, String genre,
                 int durationMin, String ageRating,
                 Date releaseDate, String status, String posterPath) {

        this(id, title, genre, durationMin, ageRating, releaseDate, status);
        this.posterPath = posterPath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(int durationMin) {
        this.durationMin = durationMin;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(String ageRating) {
        this.ageRating = ageRating;
    }

    public Date getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    @Override
    public String toString() {
        return title + " (" + durationMin + " phút)";
    }
}
