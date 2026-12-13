
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    // Lấy toàn bộ danh sách phòng chiếu
    public List<Room> getAll() throws SQLException {

        List<Room> list = new ArrayList<>();

        String sql = "SELECT * FROM rooms ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Room room = new Room(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("row_count"),
                    rs.getInt("col_count")
                );

                list.add(room);
            }
        }

        return list;
    }

    // Tìm kiếm phòng theo tên
    public List<Room> search(String keyword) throws SQLException {

        List<Room> list = new ArrayList<>();

        String sql = "SELECT * FROM rooms "
                   + "WHERE name LIKE ? "
                   + "ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("row_count"),
                        rs.getInt("col_count")
                    );

                    list.add(room);
                }
            }
        }

        return list;
    }

    // Thêm phòng chiếu
    public void insert(Room room) throws SQLException {

        String sql = "INSERT INTO rooms "
                   + "(name, row_count, col_count) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getRowCount());
            ps.setInt(3, room.getColCount());

            ps.executeUpdate();
        }
    }

    // Cập nhật phòng chiếu
    public void update(Room room) throws SQLException {

        String sql = "UPDATE rooms "
                   + "SET name = ?, row_count = ?, col_count = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getRowCount());
            ps.setInt(3, room.getColCount());
            ps.setInt(4, room.getId());

            ps.executeUpdate();
        }
    }

    // Xóa phòng chiếu
    public void delete(int id) throws SQLException {

        String sql = "DELETE FROM rooms WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
