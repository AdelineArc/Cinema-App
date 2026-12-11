
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserManagementDAO {

    public List<Object[]> getAll() throws SQLException {
        String sql = "SELECT id, full_name, username, role, active "
                   + "FROM users ORDER BY id";

        return executeQuery(sql, null);
    }

    public List<Object[]> search(String keyword) throws SQLException {
        String sql = "SELECT id, full_name, username, role, active "
                   + "FROM users "
                   + "WHERE username LIKE ? OR full_name LIKE ? "
                   + "ORDER BY id";

        return executeQuery(sql, keyword);
    }

    private List<Object[]> executeQuery(String sql, String keyword)
            throws SQLException {

        List<Object[]> result = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (keyword != null) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("active")
                    });
                }
            }
        }

        return result;
    }

    public void insert(String username, String passwordHash,
                       String fullName, String role)
            throws SQLException {

        String sql = "INSERT INTO users "
                   + "(username, password_hash, full_name, role, active) "
                   + "VALUES (?, ?, ?, ?, TRUE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, role);

            ps.executeUpdate();
        }
    }

    public boolean updateStatus(int id, boolean active)
            throws SQLException {

        String sql = "UPDATE users SET active = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }
}
