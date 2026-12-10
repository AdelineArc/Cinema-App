
package com.nhom.cinema;

import com.nhom.cinema.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.mindrot.jbcrypt.BCrypt;

public class CreateAdmin {

    public static void main(String[] args) {

        String username = "admin";
        String password = "Cinema@123";
        String fullName = "Quan tri vien";

        String checkSQL =
                "SELECT id FROM users WHERE username = ?";

        String insertSQL =
                "INSERT INTO users "
                + "(username, password_hash, full_name, role, active) "
                + "VALUES (?, ?, ?, 'MANAGER', TRUE)";

        try (Connection conn = DBConnection.getConnection()) {

            // Kiểm tra tài khoản đã tồn tại
            try (PreparedStatement check =
                    conn.prepareStatement(checkSQL)) {

                check.setString(1, username);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        System.out.println(
                                "Tai khoan admin da ton tai!"
                        );
                        return;
                    }
                }
            }

            // Mã hóa mật khẩu
            String hashedPassword = BCrypt.hashpw(
                    password,
                    BCrypt.gensalt(12)
            );

            // Tạo tài khoản quản lý
            try (PreparedStatement insert =
                    conn.prepareStatement(insertSQL)) {

                insert.setString(1, username);
                insert.setString(2, hashedPassword);
                insert.setString(3, fullName);

                insert.executeUpdate();
            }

            System.out.println(
                    "TAO TAI KHOAN ADMIN THANH CONG!"
            );

            System.out.println("Username: " + username);

        } catch (Exception e) {

            System.out.println(
                    "LOI TAO TAI KHOAN ADMIN!"
            );

            e.printStackTrace();
        }
    }
}
