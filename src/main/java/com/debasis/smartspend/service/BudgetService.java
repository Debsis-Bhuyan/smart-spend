package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.BudgetDto;
import com.debasis.smartspend.entity.User;

import java.util.List;

public interface BudgetService {
    BudgetDto setBudget(String username, BudgetDto dto);

    BudgetDto getBudgetForMonth(String username, int month, int year,String category);

    BudgetDto updateBudget(String username, Long id, BudgetDto dto);

    void deleteBudget(String username, Long id);

    List<BudgetDto> getBudgetSummary(String username, int page, int size);

    List<BudgetDto> getAllBudgets(User user, int page, int size);
}
