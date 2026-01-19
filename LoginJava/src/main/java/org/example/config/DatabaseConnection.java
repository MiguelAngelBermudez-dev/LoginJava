package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mariadb://localhost:3306/test";

    private static final String DB_NAME = "login_java_db";
    private static final String BASE_URL = "jdbc:mariadb://localhost:3306/";
    private static final String USER = "login_user";
    private static final String PASS = "login123";

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(BASE_URL + DB_NAME, USER, PASS);
        } catch (SQLException e) {
            throw new SQLException("Could not connect to database '" + DB_NAME + "'. Ensure it exists.", e);
        }
    }

    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASS);
                Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);

            try (Connection dbConn = DriverManager.getConnection(BASE_URL + DB_NAME, USER, PASS);
                    Statement dbStmt = dbConn.createStatement()) {

                String sql = "CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "nombre VARCHAR(100) NOT NULL, " +
                        "apellidos VARCHAR(100) NOT NULL, " +
                        "direccion VARCHAR(255), " +
                        "rol VARCHAR(50) DEFAULT 'USER', " +
                        "fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                        "password VARCHAR(255) NOT NULL" +
                        ")";
                dbStmt.executeUpdate(sql);
                System.out.println("Database and Table 'users' initialized successfully.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
}
