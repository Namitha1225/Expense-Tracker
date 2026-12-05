package com.finpulse.expensetracker.controller;

import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.dto.transaction.AaLinkRequest;
import com.finpulse.expensetracker.dto.transaction.AaWebhookPayload;
import com.finpulse.expensetracker.dto.transaction.LinkedAccountDto;
import com.finpulse.expensetracker.dto.transaction.SyncResultDto;
import com.finpulse.expensetracker.service.TransactionSyncService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/aa")
@RequiredArgsConstructor
public class AccountAggregatorController {

    private final TransactionSyncService syncService;

    @Value("${app.aa.webhook-secret}")
    private String webhookSecret;

    @PostMapping("/webhook")
    public ResponseEntity<SyncResultDto> receiveAaWebhook(
            @RequestHeader(value = "X-AA-Signature", required = false) String signature,
            @Valid @RequestBody AaWebhookPayload payload
    ) {
        if (signature != null && !signature.equals(webhookSecret)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid AA webhook signature");
        }
        return ResponseEntity.ok(syncService.ingestFromAccountAggregatorWebhook(payload));
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<LinkedAccountDto>> listLinkedAccounts(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(syncService.getLinkedAccounts(user.getId()));
    }

    @PostMapping("/accounts/link")
    public ResponseEntity<LinkedAccountDto> linkAccount(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AaLinkRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(syncService.linkAccount(user, request));
    }

    @PostMapping("/accounts/{accountId}/sync")
    public ResponseEntity<SyncResultDto> syncLinkedAccount(
            @AuthenticationPrincipal User user,
            @PathVariable UUID accountId
    ) {
        return ResponseEntity.ok(syncService.triggerSimulatedAaSync(user, accountId));
    }
}
