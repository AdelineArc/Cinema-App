package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Tìm tài khoản đang hoạt động, trả về null nếu không có
    public User findActiveByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, full_name, role "
                   + "FROM users WHERE username = ? AND active = TRUE";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("full_name"),
                            rs.getString("role"));
                }
                return null;
            }
        }
    }
    public String findActivePasswordHash(int userId) throws SQLException {
    String sql = "SELECT password_hash FROM users WHERE id = ? AND active = TRUE";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("password_hash");
            }
            return null;
        }
    }
}

public boolean updatePasswordHash(int userId, String newHash) throws SQLException {
    String sql = "UPDATE users SET password_hash = ? WHERE id = ? AND active = TRUE";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, newHash);
        ps.setInt(2, userId);

        return ps.executeUpdate() > 0;
    }
}
}