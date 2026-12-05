package com.finpulse.expensetracker.repository;

import com.finpulse.expensetracker.domain.entity.CategoryBudget;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryBudgetRepository extends JpaRepository<CategoryBudget, UUID> {
    List<CategoryBudget> findByUserIdAndBudgetMonthOrderByCategoryAsc(UUID userId, String budgetMonth);
    Optional<CategoryBudget> findByUserIdAndCategoryAndBudgetMonth(UUID userId, ExpenseCategory category, String budgetMonth);
}
