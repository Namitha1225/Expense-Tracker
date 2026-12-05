package com.finpulse.expensetracker.domain.entity;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.SyncSource;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_account_id")
    private LinkedAccount linkedAccount;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false, length = 24)
    private PaymentMode paymentMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ExpenseCategory category;

    @Column(name = "merchant_name", nullable = false, length = 160)
    private String merchantName;

    @Column(name = "upi_vpa", length = 160)
    private String upiVpa;

    @Column(name = "utr_number", length = 64)
    private String utrNumber;

    @Column(name = "account_mask", length = 32)
    private String accountMask;

    @Column(name = "raw_narration", nullable = false, columnDefinition = "TEXT")
    private String rawNarration;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_source", nullable = false, length = 32)
    private SyncSource syncSource;

    @Column(name = "transaction_time", nullable = false)
    private OffsetDateTime transactionTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        if (transactionTime == null) {
            transactionTime = createdAt;
        }
    }
}
