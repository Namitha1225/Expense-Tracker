package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AutoCategorizationService {

    private static final Map<ExpenseCategory, List<String>> KEYWORD_RULES = new LinkedHashMap<>();

    static {
        KEYWORD_RULES.put(ExpenseCategory.FOOD, List.of(
                "zomato", "swiggy", "zepto", "blinkit", "bigbasket", "instamart",
                "starbucks", "dominos", "pizza", "kfc", "mcdonald", "burger",
                "chai", "cafe", "coffee", "restaurant", "bakery", "eatfit", "dunzo"
        ));
        KEYWORD_RULES.put(ExpenseCategory.TRAVEL, List.of(
                "uber", "ola", "rapido", "irctc", "indigo", "airindia", "vistara",
                "makemytrip", "goibibo", "redbus", "metro", "fastag", "petrol",
                "diesel", "hpcl", "bpcl", "iocl", "shell", "fuel", "cab", "railway"
        ));
        KEYWORD_RULES.put(ExpenseCategory.BILLS, List.of(
                "airtel", "jio", "vodafone", "vi ", "bsnl", "bescom", "tata power",
                "adani", "mahavitaran", "electricity", "broadband", "actcorp",
                "gas", "lpg", "indane", "bharatgas", "recharge", "billpay",
                "rent", "nobroker", "cred", "emi", "insurance", "lic"
        ));
        KEYWORD_RULES.put(ExpenseCategory.SHOPPING, List.of(
                "amazon", "flipkart", "myntra", "ajio", "nykaa", "meesho",
                "croma", "reliance digital", "decathlon", "ikea", "zara",
                "tata cliq", "firstcry", "lenskart", "dmart", "mall"
        ));
        KEYWORD_RULES.put(ExpenseCategory.HEALTH, List.of(
                "apollo", "pharmeasy", "1mg", "netmeds", "practo", "hospital",
                "clinic", "pharmacy", "medical", "cultfit", "medplus", "diagnostic"
        ));
        KEYWORD_RULES.put(ExpenseCategory.ENTERTAINMENT, List.of(
                "netflix", "spotify", "hotstar", "primevideo", "amazon prime",
                "bookmyshow", "pvr", "inox", "steam", "playstation", "youtube", "sony"
        ));
        KEYWORD_RULES.put(ExpenseCategory.TRANSFERS, List.of(
                "neft", "imps", "rtgs", "self transfer", "p2p", "fund transfer"
        ));
    }

    public ExpenseCategory categorize(
            String merchantName,
            String upiVpa,
            String rawNarration,
            TransactionType type,
            PaymentMode paymentMode
    ) {
        if (type == TransactionType.CREDIT) {
            return ExpenseCategory.INCOME;
        }

        String haystack = String.join(" ",
                merchantName != null ? merchantName : "",
                upiVpa != null ? upiVpa : "",
                rawNarration != null ? rawNarration : ""
        ).toLowerCase(Locale.ROOT);

        for (Map.Entry<ExpenseCategory, List<String>> entry : KEYWORD_RULES.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (haystack.contains(keyword)) {
                    return entry.getKey();
                }
            }
        }

        if (paymentMode == PaymentMode.NEFT || paymentMode == PaymentMode.IMPS || paymentMode == PaymentMode.NETBANKING) {
            return ExpenseCategory.TRANSFERS;
        }

        return ExpenseCategory.OTHER;
    }
}
