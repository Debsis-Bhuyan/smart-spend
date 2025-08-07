package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.AdminGoalDto;
import com.debasis.smartspend.dto.AdminTransactionDto;
import com.debasis.smartspend.dto.AdminUserDto;
import com.debasis.smartspend.repository.GoalRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.service.AdminService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final GoalRepository goalRepository;

    @Override
    public List<AdminUserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> AdminUserDto.builder()
                        .id(user.getId())
                        .name(user.getFullName())
                        .email(user.getEmail())
                        .role(user.getRoles().toString())
                        .enabled(user.isEnabled())
                        .build())
                .collect(Collectors.toList());
    }
    @Override
    public List<AdminTransactionDto> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(tx -> AdminTransactionDto.builder()
                        .id(tx.getId())
                        .category(tx.getCategory())
                        .type(tx.getType().name())
                        .amount(tx.getAmount())
                        .description(tx.getDescription())
                        .date(tx.getDate())
                        .userId(tx.getUser().getId())
                        .userEmail(tx.getUser().getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminGoalDto> getAllGoals() {
        return goalRepository.findAll().stream()
                .map(goal -> AdminGoalDto.builder()
                        .id(goal.getId())
                        .title(goal.getGoalName())
                        .targetAmount(goal.getTargetAmount())
                        .currentAmount(goal.getCurrentSaved())
                        .deadline(goal.getTargetDate())
                        .userId(goal.getUser().getId())
                        .userEmail(goal.getUser().getEmail())
                        .build())
                .collect(Collectors.toList());
    }
}
