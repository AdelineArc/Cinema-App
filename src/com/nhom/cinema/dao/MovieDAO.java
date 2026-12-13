
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    // Chuyển dữ liệu MySQL thành đối tượng Movie
    private Movie mapMovie(ResultSet rs) throws SQLException {

        Movie movie = new Movie();

        movie.setId(rs.getInt("id"));
        movie.setTitle(rs.getString("title"));
        movie.setGenre(rs.getString("genre"));
        movie.setDurationMin(rs.getInt("duration_min"));
        movie.setAgeRating(rs.getString("age_rating"));
        movie.setReleaseDate(rs.getDate("release_date"));
        movie.setStatus(rs.getString("status"));
        movie.setPosterPath(rs.getString("poster_path"));

        return movie;
    }

    // 1. Lấy toàn bộ danh sách phim
    public List<Movie> getAll() throws SQLException {

        List<Movie> list = new ArrayList<>();

        String sql = "SELECT * FROM movies ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapMovie(rs));
            }
        }

        return list;
    }

    // 2. Tìm kiếm phim theo tên
    public List<Movie> searchByTitle(String keyword)
            throws SQLException {

        List<Movie> list = new ArrayList<>();

        String sql = "SELECT * FROM movies "
                   + "WHERE title LIKE ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapMovie(rs));
                }
            }
        }

        return list;
    }

    // 3. Thêm phim
    public boolean insert(Movie movie) throws SQLException {

        String sql = "INSERT INTO movies "
                   + "(title, genre, duration_min, age_rating, "
                   + "release_date, status, poster_path) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getGenre());
            ps.setInt(3, movie.getDurationMin());
            ps.setString(4, movie.getAgeRating());

            if (movie.getReleaseDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, movie.getReleaseDate());
            }

            ps.setString(6, movie.getStatus());
            ps.setString(7, movie.getPosterPath());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. Sửa thông tin phim
    public boolean update(Movie movie) throws SQLException {

        String sql = "UPDATE movies SET "
                   + "title = ?, genre = ?, duration_min = ?, "
                   + "age_rating = ?, release_date = ?, status = ?, "
                   + "poster_path = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getGenre());
            ps.setInt(3, movie.getDurationMin());
            ps.setString(4, movie.getAgeRating());

            if (movie.getReleaseDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, movie.getReleaseDate());
            }

            ps.setString(6, movie.getStatus());
            ps.setString(7, movie.getPosterPath());
            ps.setInt(8, movie.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Xóa phim theo ID
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM movies WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
