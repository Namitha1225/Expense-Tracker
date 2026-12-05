package com.finpulse.expensetracker.dto.analytics;

import java.math.BigDecimal;

public record PaymentModeRatioDto(
        BigDecimal upiAmount,
        BigDecimal bankTransferAmount,
        BigDecimal cardAmount,
        BigDecimal otherAmount,
        double upiSharePercent,
        double bankTransferSharePercent,
        double cardSharePercent
) {}
