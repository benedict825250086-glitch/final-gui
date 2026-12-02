package com.benedicts.footwear.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/benedicts_footwear";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "2021";

    private static final String URL = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    private static final String USER = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
