package com.nhom.cinema.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final Path CONFIG_FILE = Path.of("db.properties");

    public static Connection getConnection() throws SQLException {
        Properties config = new Properties();

        try (Reader reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
            config.load(reader);
        } catch (IOException e) {
            throw new SQLException("Không đọc được file cấu hình db.properties", e);
        }

        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password", "");

        if (url == null || user == null) {
            throw new SQLException("File db.properties thiếu db.url hoặc db.user");
        }

        return DriverManager.getConnection(url, user, password);
    }
}