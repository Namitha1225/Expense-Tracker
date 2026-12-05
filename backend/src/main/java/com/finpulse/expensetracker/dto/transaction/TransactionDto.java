package com.finpulse.expensetracker.dto.transaction;

import com.finpulse.expensetracker.domain.entity.Transaction;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.SyncSource;
import com.finpulse.expensetracker.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionDto(
        UUID id,
        BigDecimal amount,
        TransactionType type,
        PaymentMode paymentMode,
        ExpenseCategory category,
        String merchantName,
        String upiVpa,
        String utrNumber,
        String accountMask,
        String rawNarration,
        SyncSource syncSource,
        OffsetDateTime transactionTime
) {
    public static TransactionDto from(Transaction tx) {
        return new TransactionDto(
                tx.getId(),
                tx.getAmount(),
                tx.getType(),
                tx.getPaymentMode(),
                tx.getCategory(),
                tx.getMerchantName(),
                tx.getUpiVpa(),
                tx.getUtrNumber(),
                tx.getAccountMask(),
                tx.getRawNarration(),
                tx.getSyncSource(),
                tx.getTransactionTime()
        );
    }
}
