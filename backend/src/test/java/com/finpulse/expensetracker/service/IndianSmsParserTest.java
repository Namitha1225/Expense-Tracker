package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.domain.enums.PaymentMode;
import com.finpulse.expensetracker.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class IndianSmsParserTest {

    private final IndianSmsParser parser = new IndianSmsParser();

    @Test
    void parsesStandardUpiDebitSms() {
        String sms = "Debited INR 450.00 from A/c XX1234 via UPI to Zomato Ref No 412345678901";
        IndianSmsParser.ParsedSmsData data = parser.parse(sms);

        assertEquals(new BigDecimal("450.00"), data.amount());
        assertEquals(TransactionType.DEBIT, data.type());
        assertEquals(PaymentMode.UPI, data.paymentMode());
        assertEquals("Zomato", data.merchantName());
        assertEquals("XX1234", data.accountMask());
        assertEquals("412345678901", data.utrNumber());
    }

    @Test
    void parsesVpaWithIndianCommaAmount() {
        String sms = "Rs.1,250.50 debited from a/c **5678 on 04-12-26 to VPA swiggy@axisbank (UPI Ref No 633912345678).";
        IndianSmsParser.ParsedSmsData data = parser.parse(sms);

        assertEquals(new BigDecimal("1250.50"), data.amount());
        assertEquals(TransactionType.DEBIT, data.type());
        assertEquals(PaymentMode.UPI, data.paymentMode());
        assertEquals("swiggy@axisbank", data.upiVpa());
        assertEquals("Swiggy", data.merchantName());
        assertEquals("633912345678", data.utrNumber());
    }

    @Test
    void parsesNeftCreditSms() {
        String sms = "Dear Customer, Acct XX9012 is credited with Rs 75,000.00 on 01-12-2026 from ACME TECH PVT LTD via NEFT UTR HDFC0001928374.";
        IndianSmsParser.ParsedSmsData data = parser.parse(sms);

        assertEquals(new BigDecimal("75000.00"), data.amount());
        assertEquals(TransactionType.CREDIT, data.type());
        assertEquals(PaymentMode.NEFT, data.paymentMode());
        assertEquals("ACME TECH PVT LTD", data.merchantName());
        assertEquals("HDFC0001928374", data.utrNumber());
    }
}
