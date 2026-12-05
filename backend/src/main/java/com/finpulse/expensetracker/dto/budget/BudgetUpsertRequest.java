package com.finpulse.expensetracker.dto.budget;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record BudgetUpsertRequest(
        @NotNull(message = "Category is required")
        ExpenseCategory category,

        @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "Month must be in YYYY-MM format")
        String budgetMonth,

        @NotNull(message = "Monthly limit is required")
        @DecimalMin(value = "100.00", message = "Monthly limit must be at least ₹100")
        BigDecimal monthlyLimit
) {}
