package com.nicolasDomingos.finances.dao;

import com.nicolasDomingos.finances.model.Category;
import com.nicolasDomingos.finances.model.Transaction;
import com.nicolasDomingos.finances.model.TransactionType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private final Connection connection;

    public TransactionDAO(Connection connection) {
        this.connection = connection;
    }

    public void saveTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (description, amount, type, category, date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, transaction.getDescription());
            stmt.setString(2, transaction.getAmount().toString());
            stmt.setString(3, transaction.getType().name());
            stmt.setString(4, transaction.getCategory().name());
            stmt.setString(5, transaction.getDate().toString());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transaction.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    public void removeTransaction(Long id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public Transaction getById(Long id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Transaction> listAll() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
        }
        return transactions;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String description = rs.getString("description");
        BigDecimal amount = new BigDecimal(rs.getString("amount"));
        TransactionType type = TransactionType.valueOf(rs.getString("type"));
        Category category = Category.valueOf(rs.getString("category"));
        LocalDate date = LocalDate.parse(rs.getString("date"));

        return new Transaction(id, description, amount, type, category, date);
    }
}