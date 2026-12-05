package com.finpulse.expensetracker.service;

import com.finpulse.expensetracker.config.JwtService;
import com.finpulse.expensetracker.domain.entity.CategoryBudget;
import com.finpulse.expensetracker.domain.entity.User;
import com.finpulse.expensetracker.domain.enums.ExpenseCategory;
import com.finpulse.expensetracker.dto.auth.AuthResponse;
import com.finpulse.expensetracker.dto.auth.LoginRequest;
import com.finpulse.expensetracker.dto.auth.RegisterRequest;
import com.finpulse.expensetracker.repository.CategoryBudgetRepository;
import com.finpulse.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CategoryBudgetRepository categoryBudgetRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        BigDecimal defaultMonthlyBudget = request.monthlyBudgetLimit() != null
                ? request.monthlyBudgetLimit()
                : new BigDecimal("50000.00");

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .monthlyBudgetLimit(defaultMonthlyBudget)
                .build();

        User savedUser = userRepository.save(user);
        seedDefaultCategoryBudgets(savedUser);

        String token = jwtService.generateToken(savedUser, Map.of(
                "userId", savedUser.getId().toString(),
                "fullName", savedUser.getFullName()
        ));

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getMonthlyBudgetLimit()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(user, Map.of(
                "userId", user.getId().toString(),
                "fullName", user.getFullName()
        ));

        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMonthlyBudgetLimit()
        );
    }

    private void seedDefaultCategoryBudgets(User user) {
        String currentMonth = YearMonth.now(ZoneId.of("Asia/Kolkata")).toString();
        List<CategoryBudget> defaults = List.of(
                budget(user, ExpenseCategory.FOOD, currentMonth, "8000.00"),
                budget(user, ExpenseCategory.TRAVEL, currentMonth, "5000.00"),
                budget(user, ExpenseCategory.BILLS, currentMonth, "12000.00"),
                budget(user, ExpenseCategory.SHOPPING, currentMonth, "7500.00"),
                budget(user, ExpenseCategory.TRANSFERS, currentMonth, "10000.00")
        );
        categoryBudgetRepository.saveAll(defaults);
    }

    private CategoryBudget budget(User user, ExpenseCategory category, String month, String amount) {
        return CategoryBudget.builder()
                .user(user)
                .category(category)
                .budgetMonth(month)
                .monthlyLimit(new BigDecimal(amount))
                .build();
    }
}
