package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.CategorySpendingDto;
import com.debasis.smartspend.dto.MonthlySummaryDto;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.TransactionType;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    public MonthlySummaryDto getMonthlySummary(Long userId, YearMonth month) {
        User user = userRepository.findById(userId).orElseThrow();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, start, end);

        double totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        return MonthlySummaryDto.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .savings(totalIncome - totalExpense)
                .build();
    }

    @Override
    public List<CategorySpendingDto> getCategoryWiseSpending(Long userId, YearMonth month) {
        User user = userRepository.findById(userId).orElseThrow();

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, start, end);

        Map<String, Double> categoryTotals = new HashMap<>();

        transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .forEach(t -> categoryTotals.merge(t.getCategory(), t.getAmount(), Double::sum));

        return categoryTotals.entrySet().stream()
                .map(entry -> new CategorySpendingDto(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
