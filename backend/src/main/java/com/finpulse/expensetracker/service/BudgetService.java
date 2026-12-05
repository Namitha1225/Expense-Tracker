package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.entity.CategoryBudget;
import com.finpulse.expensetracker.domain.entity.Transaction;
import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import com.finpulse.expensetracker.dto.budget.BudgetStatusDto;
import com.finpulse.expensetracker.dto.budget.BudgetUpsertRequest;
import com.finpulse.expensetracker.repository.CategoryBudgetRepository;
import com.finpulse.expensetracker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private final CategoryBudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<BudgetStatusDto> getBudgetsForMonth(UUID userId, String month) {
        YearMonth yearMonth = parseMonthOrDefault(month);
        String monthKey = yearMonth.toString();

        OffsetDateTime start = yearMonth.atDay(1).atStartOfDay(IST_ZONE).toOffsetDateTime();
        OffsetDateTime end = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay(IST_ZONE).minusNanos(1).toOffsetDateTime();

        List<Transaction> monthTxs = transactionRepository
                .findByUserIdAndTransactionTimeBetweenOrderByTransactionTimeDesc(userId, start, end);

        Map<ExpenseCategory, BigDecimal> spendByCategory = new EnumMap<>(ExpenseCategory.class);
        for (Transaction tx : monthTxs) {
            if (tx.getType() == TransactionType.DEBIT) {
                spendByCategory.merge(tx.getCategory(), tx.getAmount(), BigDecimal::add);
            }
        }

        return budgetRepository.findByUserIdAndBudgetMonthOrderByCategoryAsc(userId, monthKey)
                .stream()
                .map(budget -> toStatusDto(budget, spendByCategory.getOrDefault(budget.getCategory(), BigDecimal.ZERO)))
                .toList();
    }

    @Transactional
    public BudgetStatusDto upsertBudget(User user, BudgetUpsertRequest request) {
        YearMonth yearMonth = parseMonthOrDefault(request.budgetMonth());
        String monthKey = yearMonth.toString();

        CategoryBudget budget = budgetRepository
                .findByUserIdAndCategoryAndBudgetMonth(user.getId(), request.category(), monthKey)
                .orElseGet(() -> CategoryBudget.builder()
                        .user(user)
                        .category(request.category())
                        .budgetMonth(monthKey)
                        .build());

        budget.setMonthlyLimit(request.monthlyLimit());
        CategoryBudget saved = budgetRepository.save(budget);

        OffsetDateTime start = yearMonth.atDay(1).atStartOfDay(IST_ZONE).toOffsetDateTime();
        OffsetDateTime end = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay(IST_ZONE).minusNanos(1).toOffsetDateTime();
        BigDecimal spent = transactionRepository
                .findByUserIdAndTransactionTimeBetweenOrderByTransactionTimeDesc(user.getId(), start, end)
                .stream()
                .filter(tx -> tx.getType() == TransactionType.DEBIT && tx.getCategory() == request.category())
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return toStatusDto(saved, spent);
    }

    private BudgetStatusDto toStatusDto(CategoryBudget budget, BigDecimal spent) {
        BigDecimal limit = budget.getMonthlyLimit();
        BigDecimal remaining = limit.subtract(spent);
        double pct = limit.compareTo(BigDecimal.ZERO) > 0
                ? spent.multiply(BigDecimal.valueOf(100))
                        .divide(limit, 2, RoundingMode.HALF_UP)
                        .doubleValue()
                : 0.0;

        String alertLevel;
        if (pct >= 100.0) {
            alertLevel = "EXCEEDED";
        } else if (pct >= 80.0) {
            alertLevel = "WARNING";
        } else {
            alertLevel = "SAFE";
        }

        return new BudgetStatusDto(
                budget.getId(),
                budget.getCategory(),
                budget.getBudgetMonth(),
                limit,
                spent,
                remaining,
                pct,
                alertLevel
        );
    }

    private YearMonth parseMonthOrDefault(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now(IST_ZONE);
        }
        return YearMonth.parse(month.trim());
    }
}
