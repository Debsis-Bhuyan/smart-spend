package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.BudgetDto;

public interface BudgetService {
    BudgetDto setBudget(String username, BudgetDto dto);

    BudgetDto getBudgetForMonth(String username, int month, int year);

    BudgetDto updateBudget(String username, Long id, BudgetDto dto);

    void deleteBudget(String username, Long id);
}
