package com.nicolasDomingos.finances.service;

import com.nicolasDomingos.finances.dao.BudgetDAO;
import com.nicolasDomingos.finances.dao.ConnectionFactory;
import com.nicolasDomingos.finances.dao.TransactionDAO;
import com.nicolasDomingos.finances.exception.InvalidAmountException;
import com.nicolasDomingos.finances.exception.InvalidTransactionException;
import com.nicolasDomingos.finances.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceTracker {
    TransactionDAO transactionDAO;
    BudgetDAO budgetDAO;
    public FinanceTracker(){
        try {
            startDB();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    private void startDB() throws SQLException {
        Connection connection = ConnectionFactory.createConnection();
        createTables(connection);
       transactionDAO = new TransactionDAO(connection);
       budgetDAO = new BudgetDAO(connection);
    }
    private void createTables(Connection connection) throws SQLException {
        try(Statement stmt = connection.createStatement()){
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        description TEXT NOT NULL,
                        amount TEXT NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        date TEXT NOT NULL
                    );
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS budgets (
                        year_month TEXT PRIMARY KEY,
                        limit_amount TEXT NOT NULL
                    );
            """);
        }
    }

    public void addTransaction(String description, BigDecimal amount, TransactionType type, Category category, LocalDate date) throws SQLException, InvalidAmountException {
        if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("O valor deve ser maior que zero");
        transactionDAO.saveTransaction(new Transaction(description, amount, type, category, date));
    }

    public void removeTransaction(long id) throws InvalidTransactionException, SQLException {
        if(!transactionDAO.existsById(id)) throw new InvalidTransactionException("Transação inexistente");
        transactionDAO.removeTransaction(id);
    }

    public Transaction getTransactionById(long id) throws SQLException, InvalidTransactionException {
        Transaction transaction = transactionDAO.getById(id);
        if(transaction == null) throw new InvalidTransactionException("Transação inexistente");
        return transaction;
    }
    public List<Transaction> listAllTransactions() throws SQLException {
        return transactionDAO.listAll();
    }

    public List<Transaction> searchTransactions(LocalDate startDate, LocalDate endDate, TransactionType type, Category category) throws SQLException {
        return transactionDAO.search(startDate, endDate, type, category);
    }
    public BigDecimal calculateBalance() throws SQLException {
        List<Transaction> all = transactionDAO.listAll();
        BigDecimal balance = BigDecimal.ZERO;
        for (Transaction t : all) {
            if (t.getType() == TransactionType.INCOME) {
                balance = balance.add(t.getAmount());
            } else {
                balance = balance.subtract(t.getAmount());
            }
        }
        return balance;
    }

    public Map<Category, BigDecimal> summarizeByCategory(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Transaction> expenses = transactionDAO.search(startDate, endDate, TransactionType.EXPENSE, null);
        Map<Category, BigDecimal> sum = new HashMap<>();
        for (Transaction t : expenses) {
            Category category = t.getCategory();
            BigDecimal currentAmount = sum.getOrDefault(category, BigDecimal.ZERO);
            sum.put(category, currentAmount.add(t.getAmount()));
        }
        return sum;
    }

    public void setMonthlyBudget(int year, int month, BigDecimal limitAmount) throws SQLException, InvalidAmountException {
        if (limitAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("O orçamento deve ser maior que zero");
        }
        String yearMonth = String.format("%04d-%02d", year, month);
        budgetDAO.saveOrUpdate(new Budget(yearMonth, limitAmount));
    }

    public BudgetStatus checkBudget(int year, int month) throws SQLException {
        String yearMonth = String.format("%04d-%02d", year, month);
        Budget budget = budgetDAO.findByYearMonth(yearMonth);

        if (budget == null) {
            return new BudgetStatus(false, null, null); // sem orçamento definido
        }

        LocalDate inicio = LocalDate.of(year, month, 1);
        LocalDate fim = inicio.withDayOfMonth(inicio.lengthOfMonth());

        List<Transaction> despesas = transactionDAO.search(inicio, fim, TransactionType.EXPENSE, null);

        BigDecimal totalGasto = BigDecimal.ZERO;
        for (Transaction t : despesas) {
            totalGasto = totalGasto.add(t.getAmount());
        }

        return new BudgetStatus(true, budget.getLimitAmount(), totalGasto);
    }

}
