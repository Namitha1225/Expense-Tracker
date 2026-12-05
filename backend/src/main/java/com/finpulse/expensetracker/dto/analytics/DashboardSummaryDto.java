package com.finpulse.expensetracker.dto.analytics;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryDto(
        String month,
        BigDecimal totalMonthlySpend,
        BigDecimal totalMonthlyIncome,
        BigDecimal totalBudget,
        BigDecimal remainingBudget,
        BigDecimal totalUpiSpend,
        ExpenseCategory highestSpendCategory,
        BigDecimal highestSpendCategoryAmount,
        PaymentModeRatioDto paymentModeRatio,
        List<CategoryBreakdownDto> categoryBreakdown,
        List<SpendingTrendPointDto> dailyTrend,
        List<SpendingTrendPointDto> monthlyTrend
) {}
