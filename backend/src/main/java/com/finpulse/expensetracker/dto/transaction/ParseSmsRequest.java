package com.finpulse.expensetracker.dto.transaction;

import jakarta.validation.constraints.NotBlank;

public record ParseSmsRequest(
        @NotBlank(message = "SMS text is required")
        String smsText
) {}
