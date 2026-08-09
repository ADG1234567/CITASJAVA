package com.agenda.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/agenda_app?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        String createDatabaseSql = "CREATE DATABASE IF NOT EXISTS agenda_app";
        String createUsersTable = "CREATE TABLE IF NOT EXISTS agenda_app.users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(255) NOT NULL, "
                + "full_name VARCHAR(100), "
                + "profile_image_path VARCHAR(255) DEFAULT NULL"
                + ")";
        String createCitasTable = "CREATE TABLE IF NOT EXISTS agenda_app.citas ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "user_id INT NOT NULL, "
                + "nombre VARCHAR(100) NOT NULL, "
                + "fecha DATE NOT NULL, "
                + "hora TIME NOT NULL, "
                + "comentarios TEXT, "
                + "FOREIGN KEY (user_id) REFERENCES agenda_app.users(id) ON DELETE CASCADE"
                + ")";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(createDatabaseSql);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createCitasTable);

            createDefaultUserIfAbsent();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createDefaultUserIfAbsent() {
        String checkSql = "SELECT id FROM agenda_app.users WHERE username = ?";
        String insertSql = "INSERT INTO agenda_app.users (username, password, full_name, profile_image_path) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, "admin");
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, "admin");
                        insertStmt.setString(2, "1234");
                        insertStmt.setString(3, "Administrador");
                        insertStmt.setString(4, null);
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
