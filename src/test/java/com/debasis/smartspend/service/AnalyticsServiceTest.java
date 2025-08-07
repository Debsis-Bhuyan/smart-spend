package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.CategorySpendingDto;
import com.debasis.smartspend.dto.MonthlySummaryDto;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.TransactionType;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.serviceImpl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AnalyticsServiceTest {

    private AnalyticsService analyticsService;
    private TransactionRepository transactionRepository;
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        transactionRepository = mock(TransactionRepository.class);
        userRepository = mock(UserRepository.class);
        analyticsService = new AnalyticsServiceImpl(transactionRepository, userRepository);
    }

    @Test
    void testGetMonthlySummary() {
        String username = "deba@gmail.com";
        YearMonth month = YearMonth.of(2025, 8);
        User user = User.builder().id(1L).email(username).build();

        Transaction incomeTxn = Transaction.builder()
                .type(TransactionType.INCOME)
                .amount(1000.0)
                .user(user)
                .date(LocalDate.of(2025, 8, 10))
                .build();

        Transaction expenseTxn = Transaction.builder()
                .type(TransactionType.EXPENSE)
                .amount(400.0)
                .user(user)
                .date(LocalDate.of(2025, 8, 12))
                .build();

        when(userRepository.findByEmail(username)).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserAndDateBetween(
                eq(user),
                eq(month.atDay(1)),
                eq(month.atEndOfMonth())
        )).thenReturn(List.of(incomeTxn, expenseTxn));

        MonthlySummaryDto summary = analyticsService.getMonthlySummary(user.getId(), month);

        assertEquals(1000.0, summary.getTotalIncome());
        assertEquals(400.0, summary.getTotalExpense());
        assertEquals(600.0, summary.getSavings());
    }

    @Test
    void testGetCategoryStats() {
        String username = "deba@gmail.com";
        YearMonth month = YearMonth.of(2025, 8);
        User user = User.builder().id(1L).email(username).build();

        Transaction t1 = Transaction.builder().type(TransactionType.EXPENSE).amount(200.0).category("Food").user(user).date(LocalDate.of(2025, 8, 5)).build();
        Transaction t2 = Transaction.builder().type(TransactionType.EXPENSE).amount(100.0).category("Travel").user(user).date(LocalDate.of(2025, 8, 10)).build();
        Transaction t3 = Transaction.builder().type(TransactionType.EXPENSE).amount(50.0).category("Food").user(user).date(LocalDate.of(2025, 8, 15)).build();

        when(userRepository.findByEmail(username)).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserAndDateBetween(user, month.atDay(1), month.atEndOfMonth()))
                .thenReturn(List.of(t1, t2, t3));

        List<CategorySpendingDto> result = analyticsService.getCategoryWiseSpending(user.getId(), month);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCategory().equals("Food") && c.getTotalSpent() == 250.0));
        assertTrue(result.stream().anyMatch(c -> c.getCategory().equals("Travel") && c.getTotalSpent() == 100.0));
    }
}
