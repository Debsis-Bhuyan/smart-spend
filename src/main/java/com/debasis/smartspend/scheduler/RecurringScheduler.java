package com.debasis.smartspend.scheduler;

import com.debasis.smartspend.entity.RecurringTransaction;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.mapper.TransactionMapper;
import com.debasis.smartspend.repository.RecurringTransactionRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecurringScheduler {
    private final RecurringTransactionRepository recurringRepo;
    private final TransactionRepository transactionRepo;
    private final TransactionMapper mapper;

    @Scheduled(cron = "0 0 0 * * ?") // Every day at 00:00
    public void generateRecurringTransactions() {
        LocalDate today = LocalDate.now();

        List<RecurringTransaction> dueList = recurringRepo.findByActiveTrueAndStartDateBefore(today);

        for (RecurringTransaction rec : dueList) {
            if (shouldGenerate(rec, today)) {
                Transaction txn = Transaction.builder()
                        .amount(rec.getAmount())
                        .category(rec.getCategory())
                        .date(today)
                        .description("[Recurring] " + rec.getDescription())
                        .type(rec.getType())
                        .user(rec.getUser())
                        .build();

                transactionRepo.save(txn);
            }
        }
    }

    private boolean shouldGenerate(RecurringTransaction rec, LocalDate today) {
        LocalDate start = rec.getStartDate();
        return switch (rec.getRecurrence()) {
            case DAILY -> true;
            case WEEKLY -> ChronoUnit.DAYS.between(start, today) % 7 == 0;
            case MONTHLY -> start.getDayOfMonth() == today.getDayOfMonth();
            default -> false;
        };
    }
}
