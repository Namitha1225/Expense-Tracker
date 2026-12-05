package com.finpulse.expensetracker.repository;

import com.finpulse.expensetracker.domain.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

    boolean existsByUserIdAndUtrNumber(UUID userId, String utrNumber);

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    List<Transaction> findByUserIdAndTransactionTimeBetweenOrderByTransactionTimeDesc(
            UUID userId,
            OffsetDateTime start,
            OffsetDateTime end
    );
}
