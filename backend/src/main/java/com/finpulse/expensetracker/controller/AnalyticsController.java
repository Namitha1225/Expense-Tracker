package com.finpulse.expensetracker.controller;

import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.dto.analytics.CategoryBreakdownDto;
import com.finpulse.expensetracker.dto.analytics.DashboardSummaryDto;
import com.finpulse.expensetracker.dto.analytics.PaymentModeRatioDto;
import com.finpulse.expensetracker.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDto> getSummary(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String month
    ) {
        return ResponseEntity.ok(analyticsService.getDashboardSummary(user, month));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryBreakdownDto>> getCategoryBreakdown(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String month
    ) {
        return ResponseEntity.ok(analyticsService.getDashboardSummary(user, month).categoryBreakdown());
    }

    @GetMapping("/payment-modes")
    public ResponseEntity<PaymentModeRatioDto> getPaymentModeRatio(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String month
    ) {
        return ResponseEntity.ok(analyticsService.getDashboardSummary(user, month).paymentModeRatio());
    }
}
