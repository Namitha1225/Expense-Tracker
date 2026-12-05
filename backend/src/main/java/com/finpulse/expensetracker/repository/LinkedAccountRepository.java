package com.finpulse.expensetracker.repository;

import com.finpulse.expensetracker.domain.entity.LinkedAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkedAccountRepository extends JpaRepository<LinkedAccount, UUID> {
    List<LinkedAccount> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<LinkedAccount> findByConsentHandle(String consentHandle);
    Optional<LinkedAccount> findByIdAndUserId(UUID id, UUID userId);
}
