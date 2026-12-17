
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesHistoryDAO {

    // Lịch sử vé đã bán
    public List<Object[]> getTickets(String keyword)
            throws SQLException {

        List<Object[]> result = new ArrayList<>();

        String sql =
                "SELECT "
                + "i.id AS MaHoaDon, "
                + "i.created_at AS NgayBan, "
                + "m.title AS Phim, "
                + "sh.start_time AS SuatChieu, "
                + "r.name AS Phong, "
                + "CONCAT(s.row_label, s.seat_number) AS Ghe, "
                + "t.price AS GiaVe "
                + "FROM tickets t "
                + "JOIN invoices i ON t.invoice_id = i.id "
                + "JOIN showtimes sh ON t.showtime_id = sh.id "
                + "JOIN movies m ON sh.movie_id = m.id "
                + "JOIN rooms r ON sh.room_id = r.id "
                + "JOIN seats s ON t.seat_id = s.id ";

        if (keyword != null && !keyword.isEmpty()) {
            sql += "WHERE CAST(i.id AS CHAR) LIKE ? ";
        }

        sql += "ORDER BY i.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getInt("MaHoaDon"),
                        rs.getString("NgayBan"),
                        rs.getString("Phim"),
                        rs.getString("SuatChieu"),
                        rs.getString("Phong"),
                        rs.getString("Ghe"),
                        rs.getBigDecimal("GiaVe")
                    });
                }
            }
        }

        return result;
    }

    // Lịch sử bắp nước đã bán
    public List<Object[]> getProducts(String keyword)
            throws SQLException {

        List<Object[]> result = new ArrayList<>();

        String sql =
                "SELECT "
                + "i.id AS MaHoaDon, "
                + "i.created_at AS NgayBan, "
                + "p.name AS SanPham, "
                + "ii.quantity AS SoLuong, "
                + "ii.unit_price AS DonGia, "
                + "(ii.quantity * ii.unit_price) AS ThanhTien "
                + "FROM invoice_items ii "
                + "JOIN invoices i ON ii.invoice_id = i.id "
                + "JOIN products p ON ii.product_id = p.id ";

        if (keyword != null && !keyword.isEmpty()) {
            sql += "WHERE CAST(i.id AS CHAR) LIKE ? ";
        }

        sql += "ORDER BY i.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getInt("MaHoaDon"),
                        rs.getString("NgayBan"),
                        rs.getString("SanPham"),
                        rs.getInt("SoLuong"),
                        rs.getBigDecimal("DonGia"),
                        rs.getBigDecimal("ThanhTien")
                    });
                }
            }
        }

        return result;
    }
}

