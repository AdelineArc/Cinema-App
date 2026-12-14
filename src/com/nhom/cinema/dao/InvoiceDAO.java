
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Invoice;

import java.sql.*;
import java.math.BigDecimal;

public class InvoiceDAO {

    // Tạo hóa đơn mới và trả về ID hóa đơn
    public int createInvoice(int userId, Integer customerId,
                             BigDecimal totalAmount) throws SQLException {

        if (userId <= 0) {
            throw new SQLException("Không xác định được nhân viên đăng nhập!");
        }

        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Tổng tiền không hợp lệ!");
        }

        String sql = "INSERT INTO invoices "
                   + "(user_id, customer_id, total_amount) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);

            if (customerId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, customerId);
            }

            ps.setBigDecimal(3, totalAmount);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Không thể tạo hóa đơn!");
    }

    // Lấy hóa đơn theo ID
    public Invoice getById(int invoiceId) throws SQLException {

        String sql = "SELECT * FROM invoices WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int customerValue = rs.getInt("customer_id");
                    Integer customerId = rs.wasNull()
                            ? null : customerValue;

                    return new Invoice(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        customerId,
                        rs.getTimestamp("created_at"),
                        rs.getBigDecimal("total_amount")
                    );
                }
            }
        }

        return null;
    }
}
