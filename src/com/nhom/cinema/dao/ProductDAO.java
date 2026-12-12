
package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Lấy toàn bộ sản phẩm
    public List<Product> getAll() throws SQLException {

        List<Product> list = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Product p = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getInt("stock")
                );

                list.add(p);
            }
        }

        return list;
    }

    // Tìm kiếm sản phẩm theo mã hoặc tên
    public List<Product> search(String keyword) throws SQLException {

        List<Product> list = new ArrayList<>();

        String sql = "SELECT * FROM products "
                   + "WHERE CAST(id AS CHAR) LIKE ? "
                   + "OR name LIKE ? "
                   + "ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String value = "%" + keyword.trim() + "%";

            ps.setString(1, value);
            ps.setString(2, value);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock")
                    );

                    list.add(p);
                }
            }
        }

        return list;
    }

    // Thêm sản phẩm
    public boolean insert(Product p) throws SQLException {

        String sql = "INSERT INTO products (name, price, stock) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setInt(3, p.getStock());

            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật sản phẩm
    public boolean update(Product p) throws SQLException {

        String sql = "UPDATE products "
                   + "SET name = ?, price = ?, stock = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa sản phẩm
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
