package com.debasis.smartspend.scheduler;


import com.debasis.smartspend.entity.Recurrence;
import com.debasis.smartspend.entity.RecurringTransaction;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.TransactionType;
import com.debasis.smartspend.repository.RecurringTransactionRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecurringTransactionScheduler {

    private final RecurringTransactionRepository recurringRepo;
    private final TransactionRepository transactionRepo;

    @Scheduled(cron = "0 0 0 * * *") // Every day at 12:00 AM
    @Transactional
    public void processRecurringTransactions() {
        LocalDate today = LocalDate.now();
        List<RecurringTransaction> recurringList = recurringRepo.findByActiveTrue();

        for (RecurringTransaction recurring : recurringList) {
            if (shouldTrigger(recurring, today)) {
                Transaction txn = Transaction.builder()
                        .title(recurring.getTitle())
                        .amount(recurring.getAmount())
                        .type(TransactionType.valueOf(recurring.getType().name()))
                        .category(recurring.getCategory())
                        .description("[Auto] " + recurring.getDescription())
                        .date(today)
                        .user(recurring.getUser())
                        .build();

                transactionRepo.save(txn);

                log.info("Recurring transaction triggered for user {}: {}", recurring.getUser().getEmail(), recurring.getTitle());
            }
        }
    }

    private boolean shouldTrigger(RecurringTransaction recurring, LocalDate today) {
        if (recurring.getStartDate().isAfter(today)) return false;
        if (recurring.getEndDate() != null && today.isAfter(recurring.getEndDate())) return false;

        Recurrence recurrence = recurring.getRecurrence();

        return switch (recurrence) {
            case DAILY -> true;
            case WEEKLY -> recurring.getStartDate().getDayOfWeek() == today.getDayOfWeek();
            case MONTHLY -> recurring.getStartDate().getDayOfMonth() == today.getDayOfMonth();
        };
    }
}