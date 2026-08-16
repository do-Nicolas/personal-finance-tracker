package com.nicolasDomingos.finances.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    private static final String URL = "jdbc:sqlite:financeTracker.db";
    public static Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
