package com.finpulse.expensetracker.controller;

import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.dto.transaction.ParseSmsRequest;
import com.finpulse.expensetracker.dto.transaction.SyncResultDto;
import com.finpulse.expensetracker.dto.transaction.TransactionDto;
import com.finpulse.expensetracker.dto.transaction.UpdateCategoryRequest;
import com.finpulse.expensetracker.service.TransactionService;
import com.finpulse.expensetracker.service.TransactionSyncService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionSyncService syncService;
    private final TransactionService transactionService;

    @PostMapping("/parse-sms")
    public ResponseEntity<SyncResultDto> parseSms(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ParseSmsRequest request
    ) {
        return ResponseEntity.ok(syncService.ingestFromSms(user, request.smsText()));
    }

    @GetMapping
    public ResponseEntity<List<TransactionDto>> listTransactions(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ExpenseCategory category,
            @RequestParam(required = false) PaymentMode paymentMode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ResponseEntity.ok(
                transactionService.listTransactions(user.getId(), search, category, paymentMode, fromDate, toDate)
        );
    }

    @PatchMapping("/{id}/category")
    public ResponseEntity<TransactionDto> updateCategory(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request
    ) {
        return ResponseEntity.ok(transactionService.updateCategory(user.getId(), id, request.category()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id
    ) {
        transactionService.deleteTransaction(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
