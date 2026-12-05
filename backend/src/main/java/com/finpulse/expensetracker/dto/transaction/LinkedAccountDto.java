package com.finpulse.expensetracker.dto.transaction;

import com.finpulse.expensetracker.domain.entity.LinkedAccount;
import com.finpulse.expensetracker.domain.enums.ConsentStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record LinkedAccountDto(
        UUID id,
        String aaProvider,
        String consentHandle,
        ConsentStatus consentStatus,
        String bankName,
        String maskedAccountNumber,
        String upiVpa,
        OffsetDateTime lastSyncedAt,
        OffsetDateTime createdAt
) {
    public static LinkedAccountDto from(LinkedAccount account) {
        return new LinkedAccountDto(
                account.getId(),
                account.getAaProvider(),
                account.getConsentHandle(),
                account.getConsentStatus(),
                account.getBankName(),
                account.getMaskedAccountNumber(),
                account.getUpiVpa(),
                account.getLastSyncedAt(),
                account.getCreatedAt()
        );
    }
}
