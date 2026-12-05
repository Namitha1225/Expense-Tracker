package com.finpulse.expensetracker.domain.entity;

import com.finpulse.expensetracker.domain.enums.ConsentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "linked_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LinkedAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "aa_provider", nullable = false, length = 32)
    private String aaProvider;

    @Column(name = "consent_handle", nullable = false, unique = true, length = 160)
    private String consentHandle;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_status", nullable = false, length = 24)
    private ConsentStatus consentStatus;

    @Column(name = "bank_name", nullable = false, length = 120)
    private String bankName;

    @Column(name = "masked_account_number", nullable = false, length = 32)
    private String maskedAccountNumber;

    @Column(name = "upi_vpa", length = 160)
    private String upiVpa;

    @Column(name = "last_synced_at")
    private OffsetDateTime lastSyncedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
