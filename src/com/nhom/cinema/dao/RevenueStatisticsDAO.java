
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RevenueStatisticsDAO {

    // Tổng quan doanh thu
    public Object[] getSummary() throws SQLException {

        String invoiceSql =
                "SELECT COUNT(*) AS invoice_count, " +
                "COALESCE(SUM(total_amount), 0) AS total_revenue " +
                "FROM invoices";

        String ticketSql =
                "SELECT COALESCE(SUM(price), 0) AS revenue FROM tickets";

        String productSql =
                "SELECT COALESCE(SUM(quantity * unit_price), 0) AS revenue " +
                "FROM invoice_items";

        try (Connection conn = DBConnection.getConnection()) {

            int invoiceCount = 0;
            double totalRevenue = 0;
            double ticketRevenue = 0;
            double productRevenue = 0;

            try (PreparedStatement ps = conn.prepareStatement(invoiceSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    invoiceCount = rs.getInt("invoice_count");
                    totalRevenue = rs.getDouble("total_revenue");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(ticketSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    ticketRevenue = rs.getDouble("revenue");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(productSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    productRevenue = rs.getDouble("revenue");
                }
            }

            return new Object[]{
                invoiceCount,
                totalRevenue,
                ticketRevenue,
                productRevenue
            };
        }
    }

    // Doanh thu theo ngày
    public List<Object[]> getDailyRevenue() throws SQLException {

        List<Object[]> result = new ArrayList<>();

        String sql =
                "SELECT DATE(created_at) AS sale_date, " +
                "COUNT(*) AS invoice_count, " +
                "SUM(total_amount) AS revenue " +
                "FROM invoices " +
                "GROUP BY DATE(created_at) " +
                "ORDER BY sale_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new Object[]{
                    rs.getDate("sale_date"),
                    rs.getInt("invoice_count"),
                    rs.getDouble("revenue")
                });
            }
        }

        return result;
    }

    // Doanh thu theo phim
    public List<Object[]> getMovieRevenue() throws SQLException {

        List<Object[]> result = new ArrayList<>();

        String sql =
                "SELECT m.title AS movie_name, " +
                "COUNT(t.id) AS ticket_count, " +
                "COALESCE(SUM(t.price), 0) AS revenue " +
                "FROM tickets t " +
                "JOIN showtimes sh ON t.showtime_id = sh.id " +
                "JOIN movies m ON sh.movie_id = m.id " +
                "GROUP BY m.id, m.title " +
                "ORDER BY revenue DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new Object[]{
                    rs.getString("movie_name"),
                    rs.getInt("ticket_count"),
                    rs.getDouble("revenue")
                });
            }
        }

        return result;
    }

    // Doanh thu theo sản phẩm
    public List<Object[]> getProductRevenue() throws SQLException {

        List<Object[]> result = new ArrayList<>();

        String sql =
                "SELECT p.name AS product_name, " +
                "SUM(ii.quantity) AS quantity_sold, " +
                "SUM(ii.quantity * ii.unit_price) AS revenue " +
                "FROM invoice_items ii " +
                "JOIN products p ON ii.product_id = p.id " +
                "GROUP BY p.id, p.name " +
                "ORDER BY revenue DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new Object[]{
                    rs.getString("product_name"),
                    rs.getInt("quantity_sold"),
                    rs.getDouble("revenue")
                });
            }
        }

        return result;
    }
}
