package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.entity.Transaction;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.dto.transaction.TransactionDto;
import com.finpulse.expensetracker.repository.TransactionRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<TransactionDto> listTransactions(
            UUID userId,
            String search,
            ExpenseCategory category,
            PaymentMode paymentMode,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        OffsetDateTime start = fromDate != null ? fromDate.atStartOfDay(IST_ZONE).toOffsetDateTime() : null;
        OffsetDateTime end = toDate != null ? toDate.plusDays(1).atStartOfDay(IST_ZONE).minusNanos(1).toOffsetDateTime() : null;

        Specification<Transaction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), userId));

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (paymentMode != null) {
                predicates.add(cb.equal(root.get("paymentMode"), paymentMode));
            }
            if (start != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("transactionTime"), start));
            }
            if (end != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("transactionTime"), end));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("merchantName")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("upiVpa"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("utrNumber"), "")), pattern),
                        cb.like(cb.lower(root.get("rawNarration")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return transactionRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "transactionTime"))
                .stream()
                .map(TransactionDto::from)
                .toList();
    }

    @Transactional
    public TransactionDto updateCategory(UUID userId, UUID transactionId, ExpenseCategory category) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        tx.setCategory(category);
        return TransactionDto.from(transactionRepository.save(tx));
    }

    @Transactional
    public void deleteTransaction(UUID userId, UUID transactionId) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        transactionRepository.delete(tx);
    }
}
