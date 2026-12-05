package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.entity.LinkedAccount;
import com.finpulse.expensetracker.domain.entity.Transaction;
import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.domain.enums.*;
import com.finpulse.expensetracker.dto.transaction.*;
import com.finpulse.expensetracker.repository.LinkedAccountRepository;
import com.finpulse.expensetracker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionSyncService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private final IndianSmsParser smsParser;
    private final AutoCategorizationService categorizer;
    private final TransactionRepository transactionRepository;
    private final LinkedAccountRepository linkedAccountRepository;

    @Transactional
    public SyncResultDto ingestFromSms(User user, String rawSms) {
        IndianSmsParser.ParsedSmsData parsed = smsParser.parse(rawSms);

        if (parsed.utrNumber() != null && !parsed.utrNumber().isBlank()
                && transactionRepository.existsByUserIdAndUtrNumber(user.getId(), parsed.utrNumber())) {
            return new SyncResultDto(
                    0,
                    1,
                    "Duplicate transaction ignored (UTR " + parsed.utrNumber() + " already exists)",
                    List.of()
            );
        }

        ExpenseCategory category = categorizer.categorize(
                parsed.merchantName(),
                parsed.upiVpa(),
                parsed.rawNarration(),
                parsed.type(),
                parsed.paymentMode()
        );

        Transaction tx = Transaction.builder()
                .user(user)
                .amount(parsed.amount())
                .type(parsed.type())
                .paymentMode(parsed.paymentMode())
                .category(category)
                .merchantName(parsed.merchantName())
                .upiVpa(parsed.upiVpa())
                .utrNumber(parsed.utrNumber())
                .accountMask(parsed.accountMask())
                .rawNarration(parsed.rawNarration())
                .syncSource(SyncSource.SMS)
                .transactionTime(parsed.transactionTime())
                .build();

        Transaction saved = transactionRepository.save(tx);
        return new SyncResultDto(
                1,
                0,
                "SMS parsed and synced under " + category.name(),
                List.of(TransactionDto.from(saved))
        );
    }

    @Transactional
    public SyncResultDto ingestFromAccountAggregatorWebhook(AaWebhookPayload payload) {
        LinkedAccount account = linkedAccountRepository.findByConsentHandle(payload.consentHandle())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Unknown AA consent handle: " + payload.consentHandle()
                ));

        if (account.getConsentStatus() == ConsentStatus.REVOKED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Consent handle has been revoked");
        }

        User user = account.getUser();
        List<TransactionDto> ingested = new ArrayList<>();
        int deduplicated = 0;

        for (AaWebhookPayload.AaTransactionItem item : payload.transactions()) {
            if (item.utrNumber() != null && !item.utrNumber().isBlank()
                    && transactionRepository.existsByUserIdAndUtrNumber(user.getId(), item.utrNumber())) {
                deduplicated++;
                continue;
            }

            ExpenseCategory category = categorizer.categorize(
                    item.merchantName(),
                    item.upiVpa(),
                    item.narration(),
                    item.type(),
                    item.paymentMode()
            );

            Transaction tx = Transaction.builder()
                    .user(user)
                    .linkedAccount(account)
                    .amount(item.amount())
                    .type(item.type())
                    .paymentMode(item.paymentMode())
                    .category(category)
                    .merchantName(item.merchantName())
                    .upiVpa(item.upiVpa())
                    .utrNumber(item.utrNumber())
                    .accountMask(item.accountMask() != null ? item.accountMask() : account.getMaskedAccountNumber())
                    .rawNarration(item.narration())
                    .syncSource(SyncSource.ACCOUNT_AGGREGATOR)
                    .transactionTime(item.transactionTime() != null ? item.transactionTime() : OffsetDateTime.now(IST_ZONE))
                    .build();

            ingested.add(TransactionDto.from(transactionRepository.save(tx)));
        }

        account.setConsentStatus(ConsentStatus.ACTIVE);
        account.setLastSyncedAt(OffsetDateTime.now(IST_ZONE));
        linkedAccountRepository.save(account);

        String message = String.format(
                "AA feed processed (%s): %d synced, %d deduplicated",
                payload.aaProvider(), ingested.size(), deduplicated
        );
        return new SyncResultDto(ingested.size(), deduplicated, message, ingested);
    }

    @Transactional
    public LinkedAccountDto linkAccount(User user, AaLinkRequest request) {
        String provider = request.aaProvider().trim().toUpperCase();
        String handle = (request.consentHandle() != null && !request.consentHandle().isBlank())
                ? request.consentHandle().trim()
                : provider.toLowerCase() + "-" + UUID.randomUUID().toString().substring(0, 8) + "@finvu";

        LinkedAccount account = LinkedAccount.builder()
                .user(user)
                .aaProvider(provider)
                .consentHandle(handle)
                .consentStatus(ConsentStatus.ACTIVE)
                .bankName(request.bankName().trim())
                .maskedAccountNumber(request.maskedAccountNumber().trim().toUpperCase())
                .upiVpa(request.upiVpa() != null ? request.upiVpa().trim() : null)
                .build();

        return LinkedAccountDto.from(linkedAccountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<LinkedAccountDto> getLinkedAccounts(UUID userId) {
        return linkedAccountRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(LinkedAccountDto::from)
                .toList();
    }

    @Transactional
    public SyncResultDto triggerSimulatedAaSync(User user, UUID accountId) {
        LinkedAccount account = linkedAccountRepository.findByIdAndUserId(accountId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Linked account not found"));

        OffsetDateTime now = OffsetDateTime.now(IST_ZONE);
        String suffix = String.valueOf(System.currentTimeMillis()).substring(7);

        AaWebhookPayload simulatedPayload = new AaWebhookPayload(
                account.getAaProvider(),
                account.getConsentHandle(),
                "FI_DATA_READY",
                List.of(
                        new AaWebhookPayload.AaTransactionItem(
                                new BigDecimal("649.00"),
                                TransactionType.DEBIT,
                                PaymentMode.UPI,
                                "Swiggy Instamart",
                                "swiggyinstamart@icici",
                                "AA" + suffix + "01",
                                account.getMaskedAccountNumber(),
                                "UPI/SWIGGY INSTAMART/" + account.getBankName() + "/AA" + suffix + "01",
                                now.minusHours(3)
                        ),
                        new AaWebhookPayload.AaTransactionItem(
                                new BigDecimal("1499.00"),
                                TransactionType.DEBIT,
                                PaymentMode.UPI,
                                "Airtel Broadband",
                                "airtelbb@axisbank",
                                "AA" + suffix + "02",
                                account.getMaskedAccountNumber(),
                                "UPI/AIRTEL FIBER BILLPAY/AA" + suffix + "02",
                                now.minusDays(1)
                        ),
                        new AaWebhookPayload.AaTransactionItem(
                                new BigDecimal("8500.00"),
                                TransactionType.DEBIT,
                                PaymentMode.NEFT,
                                "House Rent Transfer",
                                null,
                                "NEFT" + suffix + "03",
                                account.getMaskedAccountNumber(),
                                "NEFT/RENT/" + account.getBankName() + "/UTR NEFT" + suffix + "03",
                                now.minusDays(2)
                        )
                )
        );

        return ingestFromAccountAggregatorWebhook(simulatedPayload);
    }
}
