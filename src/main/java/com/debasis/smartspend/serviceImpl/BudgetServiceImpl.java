package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.BudgetDto;
import com.debasis.smartspend.entity.Budget;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.exception.ResourceNotFoundException;
import com.debasis.smartspend.mapper.BudgetMapper;
import com.debasis.smartspend.repository.BudgetRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.AlertService;
import com.debasis.smartspend.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final BudgetMapper mapper;
    private final AlertService alertService;
    private final AuthenticationService userService;

    private User getUser(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public BudgetDto setBudget(String username, BudgetDto dto) {
        User user = getUser(username);

        // Check if budget already exists for month & year
        budgetRepository.findByUserAndMonthAndYearAndCategory(user, dto.getMonth(), dto.getYear(), dto.getCategory())
                .ifPresent(existing -> {
                    throw new RuntimeException("Budget already exists for this month and year.");
                });

        Budget budget = mapper.toEntity(dto);
        budget.setId(null);
        budget.setUser(user);
        return mapper.toDto(budgetRepository.save(budget));
    }

    @Override
    public BudgetDto getBudgetForMonth(String username, int month, int year, String category) {
        User user = getUser(username);
        Budget  budget = budgetRepository.findByUserAndMonthAndYearAndCategory(user, month, year, category)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found for this period"));
        return mapper.toDto(budget);
    }

    @Override
    public BudgetDto updateBudget(String username, Long id, BudgetDto dto) {
        User user = getUser(username);
        Budget budget = budgetRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        budget.setBudgetAmount(dto.getAmount());
        budget.setMonth(dto.getMonth());
        budget.setYear(dto.getYear());
        budget.setColor(dto.getColor());
        budget.setCategory(dto.getCategory());
        return mapper.toDto(budgetRepository.save(budget));
    }

    @Override
    public void deleteBudget(String username, Long id) {
        User user = getUser(username);
        Budget budget = budgetRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        budgetRepository.delete(budget);
    }
    public void checkAndNotify(User user) {
        // Example logic
        String alertMsg = "⚠️ You’ve exceeded your monthly budget!";
        alertService.sendEmailNotification(user, alertMsg);
    }
    @Override
    public List<BudgetDto> getBudgetSummary(String username, int page, int size) {
        User user = userService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return budgetRepository.findByUser(user, pageable)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public  List<BudgetDto> getAllBudgets(User user, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return budgetRepository.findByUser(user, pageable)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());    }

}
