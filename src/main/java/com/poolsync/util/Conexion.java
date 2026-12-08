package com.poolsync.util;

import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = System.getenv().getOrDefault(
            "POOLSYNC_DB_URL", "jdbc:postgresql://localhost:5433/poolsync1");
    private static final String USER = System.getenv().getOrDefault("POOLSYNC_DB_USER", "postgres");
    private static final String PASSWORD = System.getenv("POOLSYNC_DB_PASSWORD");

    public static java.sql.Connection getConnection(){
        if (PASSWORD == null || PASSWORD.isBlank()) {
            System.out.println("Configure la variable POOLSYNC_DB_PASSWORD para conectar con PostgreSQL.");
            return null;
        }
        java.sql.Connection connection = null;
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }catch (SQLException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
        return connection;
    }
}
