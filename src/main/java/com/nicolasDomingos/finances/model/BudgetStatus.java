package com.nicolasDomingos.finances.model;

import java.math.BigDecimal;

public class BudgetStatus {
    private final boolean budgetDefined;
    private final BigDecimal limitAmount;
    private final BigDecimal spentAmount;

    public BudgetStatus(boolean budgetDefined, BigDecimal limitAmount, BigDecimal spentAmount) {
        this.budgetDefined = budgetDefined;
        this.limitAmount = limitAmount;
        this.spentAmount = spentAmount;
    }

    public boolean isBudgetDefined() {
        return budgetDefined;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public boolean isExceeded() {
        if (!budgetDefined) return false;
        return spentAmount.compareTo(limitAmount) > 0;
    }
}