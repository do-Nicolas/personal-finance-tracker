package com.nicolasDomingos.finances.service;

import com.nicolasDomingos.finances.dao.ConnectionFactory;
import com.nicolasDomingos.finances.dao.TransactionDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class FinanceTracker {
    public FinanceTracker(){
        try {
            startDB();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void startDB() throws SQLException {
        Connection connection = ConnectionFactory.createConnection();
        createTables(connection);
        new TransactionDAO(connection);
    }
    private void createTables(Connection connection) throws SQLException {
        try(Statement stmt = connection.createStatement()){
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        description TEXT NOT NULL,
                        amount REAL NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        date TEXT NOT NULL
                    );
                    """);
        }
    }



}
