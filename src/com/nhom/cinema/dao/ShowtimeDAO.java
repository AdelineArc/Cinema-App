
package com.nhom.cinema.dao;

import com.nhom.cinema.model.Showtime;
import com.nhom.cinema.config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShowtimeDAO {

    // Lấy toàn bộ danh sách suất chiếu
    public List<Showtime> getAll() throws SQLException {

        List<Showtime> list = new ArrayList<>();

        String sql = "SELECT * FROM showtimes ORDER BY start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResult(rs));
            }
        }

        return list;
    }

    // Tìm kiếm suất chiếu
    public List<Showtime> search(String keyword) throws SQLException {

        List<Showtime> list = new ArrayList<>();

        String sql = "SELECT * FROM showtimes "
                   + "WHERE CAST(movie_id AS CHAR) LIKE ? "
                   + "OR CAST(room_id AS CHAR) LIKE ? "
                   + "OR CAST(id AS CHAR) LIKE ? "
                   + "ORDER BY start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResult(rs));
                }
            }
        }

        return list;
    }

    // Lấy danh sách phim đang chiếu
    public List<Object[]> getShowingMovies() throws SQLException {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT id, title FROM movies "
                   + "WHERE status = 'SHOWING' ORDER BY title";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title")
                });
            }
        }

        return list;
    }

    // Lấy danh sách phòng
    public List<Object[]> getRooms() throws SQLException {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT id, name FROM rooms ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name")
                });
            }
        }

        return list;
    }

    // Lấy tên phim và tên phòng theo ID
    public Object[] getMovieAndRoomNames(
            int movieId,
            int roomId
    ) throws SQLException {

        String sql = "SELECT m.title, r.name "
                   + "FROM movies m, rooms r "
                   + "WHERE m.id = ? AND r.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, movieId);
            ps.setInt(2, roomId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Object[]{
                        rs.getString("title"),
                        rs.getString("name")
                    };
                }
            }
        }

        return new Object[]{"", ""};
    }

    // Thêm suất chiếu
    public boolean insert(Showtime showtime) throws SQLException {

        String sql = "INSERT INTO showtimes "
                   + "(movie_id, room_id, start_time, base_price) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, showtime);

            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật suất chiếu
    public boolean update(Showtime showtime) throws SQLException {

        String sql = "UPDATE showtimes SET "
                   + "movie_id = ?, "
                   + "room_id = ?, "
                   + "start_time = ?, "
                   + "base_price = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParameters(ps, showtime);
            ps.setInt(5, showtime.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa suất chiếu
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM showtimes WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Gán dữ liệu vào câu lệnh SQL
    private void setParameters(
            PreparedStatement ps,
            Showtime showtime
    ) throws SQLException {

        ps.setInt(1, showtime.getMovieId());
        ps.setInt(2, showtime.getRoomId());
        ps.setTimestamp(3, showtime.getStart());
        ps.setBigDecimal(4, showtime.getBasePrice());
    }

    // Chuyển dữ liệu database thành đối tượng Showtime
    private Showtime mapResult(ResultSet rs) throws SQLException {

        return new Showtime(
            rs.getInt("id"),
            rs.getInt("movie_id"),
            rs.getInt("room_id"),
            rs.getTimestamp("start_time"),
            rs.getBigDecimal("base_price")
        );
    }
}
