package com.nicolasDomingos.finances.dao;

import com.nicolasDomingos.finances.model.Category;
import com.nicolasDomingos.finances.model.Transaction;
import com.nicolasDomingos.finances.model.TransactionType;

import java.lang.reflect.Type;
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

    public void removeTransaction(long id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public Transaction getById(long id) throws SQLException {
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

    public boolean existsById(long id) throws SQLException{
        String sql = "SELECT 1 FROM transactions WHERE id = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setLong(1, id);
            try(ResultSet rs = stmt.executeQuery()){
                return rs.next();
            }
        }
    }

    public List<Transaction> search(LocalDate startDate, LocalDate endDate, TransactionType type, Category category) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM transactions WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (startDate != null) {
            sql.append(" AND date >= ?");
            params.add(startDate.toString());
        }
        if (endDate != null) {
            sql.append(" AND date <= ?");
            params.add(endDate.toString());
        }
        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type.name());
        }
        if (category != null) {
            sql.append(" AND category = ?");
            params.add(category.name());
        }

        List<Transaction> transactions = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        }
        return transactions;
    }


}