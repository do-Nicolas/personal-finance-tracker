package com.nicolasDomingos.finances.model;

import java.math.BigDecimal;

public class Budget {
    private final String yearMonth; // formato "2026-08"
    private final BigDecimal limitAmount;

    public Budget(String yearMonth, BigDecimal limitAmount) {
        this.yearMonth = yearMonth;
        this.limitAmount = limitAmount;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }
}