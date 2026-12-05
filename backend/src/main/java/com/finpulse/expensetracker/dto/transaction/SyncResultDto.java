package com.finpulse.expensetracker.dto.transaction;

import java.util.List;

public record SyncResultDto(
        int ingestedCount,
        int deduplicatedCount,
        String message,
        List<TransactionDto> transactions
) {}
