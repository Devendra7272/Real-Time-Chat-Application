package com.chat.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides plain JDBC connections to PostgreSQL (no connection-pool
 * framework, per project requirements). Caller must close the connection
 * (use try-with-resources).
 */
public class DBConnection {

    private static final String URL      = "jdbc:postgresql://localhost:5432/realtimechat";
    private static final String USER     = "darshan";
    private static final String PASSWORD = "darshan";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found on classpath.", e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
