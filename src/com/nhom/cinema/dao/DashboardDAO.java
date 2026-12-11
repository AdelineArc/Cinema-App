package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public long countMovies() throws SQLException {
        return getCount("SELECT COUNT(*) FROM movies");
    }

    public long countRooms() throws SQLException {
        return getCount("SELECT COUNT(*) FROM rooms");
    }

    public long countTickets() throws SQLException {
        return getCount("SELECT COUNT(*) FROM tickets");
    }

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0;
        }
    }

    private long getCount(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        }
    }
}