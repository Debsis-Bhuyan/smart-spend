package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.TransactionDto;
import com.debasis.smartspend.entity.Budget;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.TransactionType;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.exception.ResourceNotFoundException;
import com.debasis.smartspend.mapper.TransactionMapper;
import com.debasis.smartspend.repository.BudgetRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.NotificationService;
import com.debasis.smartspend.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper mapper;
    private final NotificationService notificationService;
    private final AuthenticationService userService;
    private final BudgetRepository budgetRepository;

    private User getUser(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public TransactionDto createTransaction(TransactionDto dto, String username) {
        User user = getUser(username);
        Transaction transaction = mapper.toEntity(dto);
        transaction.setUser(user);
        Transaction savedTransaction = transactionRepository.save(transaction);

        // ✅ Check only for EXPENSE transactions
        if (transaction.getType() == TransactionType.EXPENSE) {
            LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
            LocalDate endOfMonth = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());

            // Calculate total expenses for current month
            List<Transaction> monthlyExpenses = transactionRepository.findByUserAndDateBetween(user, startOfMonth, endOfMonth)
                    .stream()
                    .filter(txn -> txn.getType() == TransactionType.EXPENSE)
                    .toList();

            double totalMonthlyExpense = monthlyExpenses.stream()
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            // 🔔 Budget alert condition — you can replace this limit with user.getBudgetLimit() if stored
            double budgetLimit = 10000.0; // 👈 placeholder — replace with real value later

            if (totalMonthlyExpense > budgetLimit) {
                notificationService.createNotification("⚠️ You have exceeded your monthly budget limit.");
            }
        }

        return mapper.toDto(savedTransaction);
    }

    @Override
    public List<TransactionDto> getAllTransactions(String username) {
        User user = getUser(username);
        return transactionRepository.findByUser(user).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getTransactionById(Long id, String username) {
        User user = getUser(username);
        Transaction txn = transactionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return mapper.toDto(txn);
    }

    @Override
    public TransactionDto updateTransaction(Long id, TransactionDto dto, String username) {
        User user = getUser(username);
        Transaction txn = transactionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        txn.setAmount(dto.getAmount());
        txn.setCategory(dto.getCategory());
        txn.setType(dto.getType());
        txn.setDate(dto.getDate());
        txn.setDescription(dto.getDescription());

        return mapper.toDto(transactionRepository.save(txn));
    }

    @Override
    public void deleteTransaction(Long id, String username) {
        User user = getUser(username);
        Transaction txn = transactionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        transactionRepository.delete(txn);
    }

    @Override
    public List<TransactionDto> filterTransactions(String username, String type, String category, LocalDate startDate, LocalDate endDate) {
        User user = getUser(username);
        List<Transaction> filtered = transactionRepository.findByUserWithFilters(user, type, category, startDate, endDate);
        return filtered.stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Override
    public List<TransactionDto> getTransactionsWithPagination(String username, int page, int size) {
        User user = getUser(username);
        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> transactionPage = transactionRepository.findByUser(user,pageable);

        return transactionPage.getContent()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public List<TransactionDto> getRecentTransactions() {
        User user=userService.getCurrentUser();
        return transactionRepository.findTop10ByUserOrderByDateDesc(user)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    // In TransactionService.java

    public void createTransactionWithBudget(TransactionDto request, Long budgetId, String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to this budget");
        }

        double amount = request.getAmount();
        if (request.getType() == TransactionType.EXPENSE) {
            double remaining = budget.getBudgetAmount() - budget.getSpent();
            if (amount > remaining) {
                throw new RuntimeException("Transaction exceeds budget limit. Remaining: $" + remaining);
            }
            budget.setSpent(budget.getSpent() + amount);
        }

        // Save budget update
        budgetRepository.save(budget);

        // Save transaction
        Transaction transaction = Transaction.builder()
                .user(user)
                .description(request.getDescription())
                .amount(request.getType() == TransactionType.EXPENSE ? -amount : amount)
                .category(request.getCategory())
                .type(request.getType())
                .date(request.getDate() != null ? request.getDate() : LocalDate.now())
                .description(request.getDescription())
                .build();

        transactionRepository.save(transaction);
    }

}
