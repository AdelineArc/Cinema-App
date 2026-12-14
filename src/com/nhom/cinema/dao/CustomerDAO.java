
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // Lấy toàn bộ danh sách khách hàng
    public List<Customer> getAll() throws SQLException {
        List<Customer> list = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer(
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("phone"),
                    rs.getInt("points")
                );

                list.add(customer);
            }
        }

        return list;
    }

    // Tìm kiếm theo tên hoặc số điện thoại
    public List<Customer> search(String keyword) throws SQLException {
        List<Customer> list = new ArrayList<>();

        String sql = "SELECT * FROM customers "
                   + "WHERE full_name LIKE ? OR phone LIKE ? "
                   + "ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            ps.setString(1, value);
            ps.setString(2, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer customer = new Customer(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getInt("points")
                    );

                    list.add(customer);
                }
            }
        }

        return list;
    }

    // Thêm khách hàng
    public void insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers "
                   + "(full_name, phone, points) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getPoints());

            ps.executeUpdate();
        }
    }

    // Cập nhật khách hàng
    public void update(Customer customer) throws SQLException {
        String sql = "UPDATE customers "
                   + "SET full_name = ?, phone = ?, points = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getPoints());
            ps.setInt(4, customer.getId());

            ps.executeUpdate();
        }
    }

    // Xóa khách hàng
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

