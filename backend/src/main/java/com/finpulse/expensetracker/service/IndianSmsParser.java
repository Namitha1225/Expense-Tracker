package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class IndianSmsParser {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "(?:INR|Rs\\.?|₹)\\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\\.[0-9]{1,2})?|[0-9]+(?:\\.[0-9]{1,2})?)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern UTR_PATTERN = Pattern.compile(
            "(?:UPI\\s*Ref(?:\\s*No\\.?)?|Ref(?:\\s*No\\.?)?|UTR(?:\\s*No\\.?)?|RRN|Txn\\s*Id)\\s*[:#-]?\\s*([A-Za-z0-9]{8,24})",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern VPA_PATTERN = Pattern.compile(
            "\\b([a-zA-Z0-9._-]+@[a-zA-Z0-9]{2,})\\b"
    );

    private static final Pattern ACCOUNT_MASK_PATTERN = Pattern.compile(
            "(?:A/c|Ac|Acct|Account|Card)\\s*(?:No\\.?\\s*)?([X*]{1,6}\\d{3,6}|\\d{4})",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern CREDIT_PATTERN = Pattern.compile(
            "\\b(credited|received|deposited|refunded|cashback|cr)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern DEBIT_PATTERN = Pattern.compile(
            "\\b(debited|spent|paid|sent|withdrawn|deducted|dr)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern MERCHANT_TO_PATTERN = Pattern.compile(
            "\\b(?:to|at|towards)\\s+(?:VPA\\s+)?([A-Za-z0-9&._'@\\- ]{2,60}?)(?=\\s+(?:via|Ref|UPI|on\\s+\\d|UTR|Avl|Bal)|[.(,;]|$)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern SENDER_FROM_PATTERN = Pattern.compile(
            "\\bfrom\\s+(?!A/c|Ac|Acct|Account)([A-Za-z0-9&._'@\\- ]{2,60}?)(?=\\s+(?:via|Ref|UPI|on\\s+\\d|UTR)|[.(,;]|$)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern DATE_TIME_PATTERN = Pattern.compile(
            "\\b(\\d{4}-\\d{2}-\\d{2}(?:[T\\s]\\d{2}:\\d{2}(?::\\d{2})?)?|\\d{2}[-/]\\d{2}[-/]\\d{2,4}(?:\\s+\\d{2}:\\d{2}(?::\\d{2})?)?)\\b"
    );

    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yy HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yy HH:mm")
    );

    private static final List<DateTimeFormatter> DATE_ONLY_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yy"),
            DateTimeFormatter.ofPattern("dd/MM/yy")
    );

    public ParsedSmsData parse(String rawSms) {
        if (rawSms == null || rawSms.isBlank()) {
            throw new IllegalArgumentException("SMS text cannot be empty");
        }
        String normalized = rawSms.trim().replaceAll("\\s+", " ");

        BigDecimal amount = extractAmount(normalized);
        TransactionType type = extractType(normalized);
        PaymentMode paymentMode = extractPaymentMode(normalized);
        String utrNumber = extractFirstGroup(UTR_PATTERN, normalized);
        String upiVpa = extractFirstGroup(VPA_PATTERN, normalized);
        String accountMask = extractFirstGroup(ACCOUNT_MASK_PATTERN, normalized);
        String merchantName = extractMerchant(normalized, type, upiVpa);
        OffsetDateTime timestamp = extractTimestamp(normalized);

        return new ParsedSmsData(
                amount,
                type,
                paymentMode,
                merchantName,
                upiVpa,
                utrNumber,
                accountMask,
                timestamp,
                normalized
        );
    }

    private BigDecimal extractAmount(String sms) {
        Matcher matcher = AMOUNT_PATTERN.matcher(sms);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Could not detect transaction amount (INR/Rs./₹) in SMS");
        }
        String numeric = matcher.group(1).replace(",", "");
        return new BigDecimal(numeric);
    }

    private TransactionType extractType(String sms) {
        boolean hasCredit = CREDIT_PATTERN.matcher(sms).find();
        boolean hasDebit = DEBIT_PATTERN.matcher(sms).find();
        if (hasCredit && !hasDebit) {
            return TransactionType.CREDIT;
        }
        return TransactionType.DEBIT;
    }

    private PaymentMode extractPaymentMode(String sms) {
        String lower = sms.toLowerCase(Locale.ROOT);
        if (lower.contains("upi") || lower.contains("vpa") || VPA_PATTERN.matcher(sms).find()) {
            return PaymentMode.UPI;
        }
        if (lower.contains("neft")) {
            return PaymentMode.NEFT;
        }
        if (lower.contains("imps")) {
            return PaymentMode.IMPS;
        }
        if (lower.contains("card") || lower.contains("pos")) {
            return PaymentMode.CARD;
        }
        if (lower.contains("atm")) {
            return PaymentMode.ATM;
        }
        if (lower.contains("netbanking") || lower.contains("net banking")) {
            return PaymentMode.NETBANKING;
        }
        return PaymentMode.UPI;
    }

    private String extractMerchant(String sms, TransactionType type, String upiVpa) {
        if (type == TransactionType.CREDIT) {
            String sender = extractFirstGroup(SENDER_FROM_PATTERN, sms);
            if (sender != null && !sender.isBlank()) {
                return cleanMerchant(sender);
            }
        }
        String merchant = extractFirstGroup(MERCHANT_TO_PATTERN, sms);
        if (merchant != null && !merchant.isBlank()) {
            if (merchant.contains("@") && upiVpa != null) {
                return formatVpaAsName(upiVpa);
            }
            return cleanMerchant(merchant);
        }
        if (upiVpa != null && !upiVpa.isBlank()) {
            return formatVpaAsName(upiVpa);
        }
        return type == TransactionType.CREDIT ? "Bank Credit" : "Unknown Merchant";
    }

    private String formatVpaAsName(String vpa) {
        String handle = vpa.split("@")[0];
        String cleaned = handle.replaceAll("[._-]+", " ").trim();
        if (cleaned.isEmpty()) {
            return vpa;
        }
        return capitalizeWords(cleaned);
    }

    private String cleanMerchant(String raw) {
        String trimmed = raw.trim().replaceAll("\\s+", " ");
        return trimmed.length() > 160 ? trimmed.substring(0, 160) : trimmed;
    }

    private String capitalizeWords(String input) {
        String[] parts = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0)))
              .append(part.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    private OffsetDateTime extractTimestamp(String sms) {
        Matcher matcher = DATE_TIME_PATTERN.matcher(sms);
        if (!matcher.find()) {
            return OffsetDateTime.now(IST_ZONE);
        }
        String token = matcher.group(1).replace('T', ' ').trim();
        for (DateTimeFormatter fmt : DATE_TIME_FORMATTERS) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(token, fmt);
                return ldt.atZone(IST_ZONE).toOffsetDateTime();
            } catch (DateTimeParseException ignored) {
            }
        }
        for (DateTimeFormatter fmt : DATE_ONLY_FORMATTERS) {
            try {
                LocalDate ld = LocalDate.parse(token, fmt);
                LocalDateTime nowIst = LocalDateTime.now(IST_ZONE);
                return ld.atTime(nowIst.toLocalTime()).atZone(IST_ZONE).toOffsetDateTime();
            } catch (DateTimeParseException ignored) {
            }
        }
        return OffsetDateTime.now(IST_ZONE);
    }

    private String extractFirstGroup(Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    public record ParsedSmsData(
            BigDecimal amount,
            TransactionType type,
            PaymentMode paymentMode,
            String merchantName,
            String upiVpa,
            String utrNumber,
            String accountMask,
            OffsetDateTime transactionTime,
            String rawNarration
    ) {}
}
