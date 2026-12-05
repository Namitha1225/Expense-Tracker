package com.finpulse.expensetracker.dto.transaction;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import jakarta.validation.constraints.NotNull;

public record UpdateCategoryRequest(
        @NotNull(message = "Category is required")
        ExpenseCategory category
) {}
