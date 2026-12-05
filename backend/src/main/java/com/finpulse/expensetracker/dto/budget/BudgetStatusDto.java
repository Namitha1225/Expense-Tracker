package com.finpulse.expensetracker.dto.budget;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;

import java.math.BigDecimal;
import java.util.UUID;

public record BudgetStatusDto(
        UUID id,
        ExpenseCategory category,
        String budgetMonth,
        BigDecimal monthlyLimit,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        double utilizationPercent,
        String alertLevel
) {}
