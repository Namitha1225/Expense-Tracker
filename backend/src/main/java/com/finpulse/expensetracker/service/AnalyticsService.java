package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.entity.CategoryBudget;
import com.finpulse.expensetracker.domain.entity.Transaction;
import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import com.finpulse.expensetracker.dto.analytics.*;
import com.finpulse.expensetracker.repository.CategoryBudgetRepository;
import com.finpulse.expensetracker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter DAY_LABEL_FMT = DateTimeFormatter.ofPattern("dd MMM");
    private static final DateTimeFormatter MONTH_LABEL_FMT = DateTimeFormatter.ofPattern("MMM yy");

    private final TransactionRepository transactionRepository;
    private final CategoryBudgetRepository categoryBudgetRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary(User user, String month) {
        YearMonth targetMonth = (month == null || month.isBlank())
                ? YearMonth.now(IST_ZONE)
                : YearMonth.parse(month.trim());

        OffsetDateTime monthStart = targetMonth.atDay(1).atStartOfDay(IST_ZONE).toOffsetDateTime();
        OffsetDateTime monthEnd = targetMonth.atEndOfMonth().plusDays(1).atStartOfDay(IST_ZONE).minusNanos(1).toOffsetDateTime();

        List<Transaction> monthTxs = transactionRepository
                .findByUserIdAndTransactionTimeBetweenOrderByTransactionTimeDesc(user.getId(), monthStart, monthEnd);

        BigDecimal totalSpend = BigDecimal.ZERO;
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalUpiSpend = BigDecimal.ZERO;
        BigDecimal bankTransferSpend = BigDecimal.ZERO;
        BigDecimal cardSpend = BigDecimal.ZERO;
        BigDecimal otherModeSpend = BigDecimal.ZERO;

        Map<ExpenseCategory, BigDecimal> categoryTotals = new EnumMap<>(ExpenseCategory.class);
        Map<ExpenseCategory, Long> categoryCounts = new EnumMap<>(ExpenseCategory.class);

        for (Transaction tx : monthTxs) {
            if (tx.getType() == TransactionType.CREDIT) {
                totalIncome = totalIncome.add(tx.getAmount());
                continue;
            }
            BigDecimal amt = tx.getAmount();
            totalSpend = totalSpend.add(amt);
            categoryTotals.merge(tx.getCategory(), amt, BigDecimal::add);
            categoryCounts.merge(tx.getCategory(), 1L, Long::sum);

            switch (tx.getPaymentMode()) {
                case UPI -> totalUpiSpend = totalUpiSpend.add(amt);
                case NEFT, IMPS, NETBANKING -> bankTransferSpend = bankTransferSpend.add(amt);
                case CARD -> cardSpend = cardSpend.add(amt);
                case ATM -> otherModeSpend = otherModeSpend.add(amt);
            }
        }

        BigDecimal categoryBudgetSum = categoryBudgetRepository
                .findByUserIdAndBudgetMonthOrderByCategoryAsc(user.getId(), targetMonth.toString())
                .stream()
                .map(CategoryBudget::getMonthlyLimit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBudget = categoryBudgetSum.compareTo(BigDecimal.ZERO) > 0
                ? categoryBudgetSum
                : user.getMonthlyBudgetLimit();
        BigDecimal remainingBudget = totalBudget.subtract(totalSpend);

        ExpenseCategory highestCategory = null;
        BigDecimal highestAmount = BigDecimal.ZERO;
        for (Map.Entry<ExpenseCategory, BigDecimal> entry : categoryTotals.entrySet()) {
            if (entry.getValue().compareTo(highestAmount) > 0) {
                highestAmount = entry.getValue();
                highestCategory = entry.getKey();
            }
        }

        final BigDecimal spendDenominator = totalSpend;
        List<CategoryBreakdownDto> breakdown = categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<ExpenseCategory, BigDecimal>comparingByValue().reversed())
                .map(e -> new CategoryBreakdownDto(
                        e.getKey(),
                        e.getValue(),
                        percentage(e.getValue(), spendDenominator),
                        categoryCounts.getOrDefault(e.getKey(), 0L)
                ))
                .toList();

        PaymentModeRatioDto ratio = new PaymentModeRatioDto(
                totalUpiSpend,
                bankTransferSpend,
                cardSpend,
                otherModeSpend,
                percentage(totalUpiSpend, totalSpend),
                percentage(bankTransferSpend, totalSpend),
                percentage(cardSpend, totalSpend)
        );

        List<SpendingTrendPointDto> dailyTrend = buildDailyTrend(targetMonth, monthTxs);
        List<SpendingTrendPointDto> monthlyTrend = buildMonthlyTrend(user.getId(), targetMonth);

        return new DashboardSummaryDto(
                targetMonth.toString(),
                totalSpend,
                totalIncome,
                totalBudget,
                remainingBudget,
                totalUpiSpend,
                highestCategory,
                highestAmount,
                ratio,
                breakdown,
                dailyTrend,
                monthlyTrend
        );
    }

    private List<SpendingTrendPointDto> buildDailyTrend(YearMonth targetMonth, List<Transaction> monthTxs) {
        Map<LocalDate, BigDecimal> debits = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> credits = new LinkedHashMap<>();

        int daysInMonth = targetMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = targetMonth.atDay(day);
            debits.put(date, BigDecimal.ZERO);
            credits.put(date, BigDecimal.ZERO);
        }

        for (Transaction tx : monthTxs) {
            LocalDate txDate = tx.getTransactionTime().atZoneSameInstant(IST_ZONE).toLocalDate();
            if (!debits.containsKey(txDate)) continue;
            if (tx.getType() == TransactionType.DEBIT) {
                debits.merge(txDate, tx.getAmount(), BigDecimal::add);
            } else {
                credits.merge(txDate, tx.getAmount(), BigDecimal::add);
            }
        }

        List<SpendingTrendPointDto> points = new ArrayList<>(daysInMonth);
        for (LocalDate date : debits.keySet()) {
            points.add(new SpendingTrendPointDto(
                    date.format(DAY_LABEL_FMT),
                    date.toString(),
                    debits.get(date),
                    credits.get(date)
            ));
        }
        return points;
    }

    private List<SpendingTrendPointDto> buildMonthlyTrend(UUID userId, YearMonth endMonth) {
        YearMonth startMonth = endMonth.minusMonths(5);
        OffsetDateTime rangeStart = startMonth.atDay(1).atStartOfDay(IST_ZONE).toOffsetDateTime();
        OffsetDateTime rangeEnd = endMonth.atEndOfMonth().plusDays(1).atStartOfDay(IST_ZONE).minusNanos(1).toOffsetDateTime();

        List<Transaction> rangeTxs = transactionRepository
                .findByUserIdAndTransactionTimeBetweenOrderByTransactionTimeDesc(userId, rangeStart, rangeEnd);

        Map<YearMonth, BigDecimal> debits = new LinkedHashMap<>();
        Map<YearMonth, BigDecimal> credits = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = startMonth.plusMonths(i);
            debits.put(ym, BigDecimal.ZERO);
            credits.put(ym, BigDecimal.ZERO);
        }

        for (Transaction tx : rangeTxs) {
            YearMonth ym = YearMonth.from(tx.getTransactionTime().atZoneSameInstant(IST_ZONE));
            if (!debits.containsKey(ym)) continue;
            if (tx.getType() == TransactionType.DEBIT) {
                debits.merge(ym, tx.getAmount(), BigDecimal::add);
            } else {
                credits.merge(ym, tx.getAmount(), BigDecimal::add);
            }
        }

        List<SpendingTrendPointDto> points = new ArrayList<>(6);
        for (YearMonth ym : debits.keySet()) {
            points.add(new SpendingTrendPointDto(
                    ym.format(MONTH_LABEL_FMT),
                    ym.toString(),
                    debits.get(ym),
                    credits.get(ym)
            ));
        }
        return points;
    }

    private double percentage(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        return part.multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
