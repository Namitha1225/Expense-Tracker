package com.finpulse.expensetracker.dto.analytics;

import java.math.BigDecimal;

public record SpendingTrendPointDto(
        String label,
        String dateKey,
        BigDecimal debitAmount,
        BigDecimal creditAmount
) {}
