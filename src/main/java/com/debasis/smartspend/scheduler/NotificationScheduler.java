package com.debasis.smartspend.scheduler;

import com.debasis.smartspend.entity.Goal;
import com.debasis.smartspend.entity.Notification;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.GoalRepository;
import com.debasis.smartspend.repository.NotificationRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final GoalRepository goalRepository;
    private final NotificationRepository notificationRepository;

    @Scheduled(cron = "0 0 9 * * *") // every day at 9 AM
    public void runDailyNotificationCheck() {
        log.info("🔔 Running daily notification scheduler...");

        List<User> users = userRepository.findAll();

        for (User user : users) {
            checkBudgetLimit(user);
            checkGoalDeadline(user);
        }

        log.info("✅ Daily notification check completed.");
    }

    private void checkBudgetLimit(User user) {
        Double totalSpentThisMonth = transactionRepository
                .sumAmountByUserAndMonth(user.getId(), LocalDate.now().getYear(), LocalDate.now().getMonthValue());

        Double budgetLimit = user.getBudgetLimit();

        if (budgetLimit != null && totalSpentThisMonth != null && totalSpentThisMonth > budgetLimit) {
            String message = "⚠️ Budget limit exceeded! Spent: ₹" + totalSpentThisMonth + ", Limit: ₹" + budgetLimit;
            createNotification(user, message);
        }
    }

    private void checkGoalDeadline(User user) {
        List<Goal> goals = goalRepository.findByUser(user);

        for (Goal goal : goals) {
            if (goal.getTargetDate() != null && goal.getTargetDate().isBefore(LocalDate.now().plusDays(3))) {
                String message = "📅 Goal \"" + goal.getGoalName() + "\" is nearing or has passed its deadline!";
                createNotification(user, message);
            }
        }
    }

    private void createNotification(User user, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .createdAt(LocalDateTime.now())
                .read(false)
                .build();
        notificationRepository.save(notification);
    }
}
