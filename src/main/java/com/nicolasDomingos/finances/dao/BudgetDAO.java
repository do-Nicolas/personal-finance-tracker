package com.nicolasDomingos.finances.dao;

import com.nicolasDomingos.finances.model.Budget;

import java.math.BigDecimal;
import java.sql.*;

public class BudgetDAO {
    private final Connection connection;

    public BudgetDAO(Connection connection) {
        this.connection = connection;
    }

    public void saveOrUpdate(Budget budget) throws SQLException {
        String sql = "INSERT INTO budgets (year_month, limit_amount) VALUES (?, ?) " +
                "ON CONFLICT(year_month) DO UPDATE SET limit_amount = excluded.limit_amount";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, budget.getYearMonth());
            stmt.setString(2, budget.getLimitAmount().toString());
            stmt.executeUpdate();
        }
    }

    public Budget findByYearMonth(String yearMonth) throws SQLException {
        String sql = "SELECT * FROM budgets WHERE year_month = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, yearMonth);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal limit = new BigDecimal(rs.getString("limit_amount"));
                    return new Budget(rs.getString("year_month"), limit);
                }
                return null;
            }
        }
    }
}