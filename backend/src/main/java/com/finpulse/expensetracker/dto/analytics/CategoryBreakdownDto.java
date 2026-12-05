package com.finpulse.expensetracker.dto.analytics;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;

import java.math.BigDecimal;

public record CategoryBreakdownDto(
        ExpenseCategory category,
        BigDecimal amount,
        double percentage,
        long transactionCount
) {}
