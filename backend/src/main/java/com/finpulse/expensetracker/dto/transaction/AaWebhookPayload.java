package com.finpulse.expensetracker.dto.transaction;

import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AaWebhookPayload(
        @NotBlank(message = "AA provider is required")
        String aaProvider,

        @NotBlank(message = "Consent handle is required")
        String consentHandle,

        @NotBlank(message = "Event type is required")
        String eventType,

        @NotEmpty(message = "Transactions list cannot be empty")
        @Valid
        List<AaTransactionItem> transactions
) {
    public record AaTransactionItem(
            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be positive")
            BigDecimal amount,

            @NotNull(message = "Transaction type is required")
            TransactionType type,

            @NotNull(message = "Payment mode is required")
            PaymentMode paymentMode,

            @NotBlank(message = "Merchant or counterparty name is required")
            String merchantName,

            String upiVpa,
            String utrNumber,
            String accountMask,

            @NotBlank(message = "Narration is required")
            String narration,

            OffsetDateTime transactionTime
    ) {}
}
