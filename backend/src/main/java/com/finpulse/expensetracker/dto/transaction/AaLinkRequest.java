package com.finpulse.expensetracker.dto.transaction;

import jakarta.validation.constraints.NotBlank;

public record AaLinkRequest(
        @NotBlank(message = "AA provider (e.g., SETU or FINVU) is required")
        String aaProvider,

        @NotBlank(message = "Bank name is required")
        String bankName,

        @NotBlank(message = "Masked account number is required")
        String maskedAccountNumber,

        String upiVpa,

        String consentHandle
) {}
