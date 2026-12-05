package com.finpulse.expensetracker.controller;

import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.dto.budget.BudgetStatusDto;
import com.finpulse.expensetracker.dto.budget.BudgetUpsertRequest;
import com.finpulse.expensetracker.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public ResponseEntity<List<BudgetStatusDto>> getBudgets(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String month
    ) {
        return ResponseEntity.ok(budgetService.getBudgetsForMonth(user.getId(), month));
    }

    @PutMapping
    public ResponseEntity<BudgetStatusDto> upsertBudget(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody BudgetUpsertRequest request
    ) {
        return ResponseEntity.ok(budgetService.upsertBudget(user, request));
    }
}
