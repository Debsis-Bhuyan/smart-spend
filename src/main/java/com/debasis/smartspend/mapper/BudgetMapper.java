package com.debasis.smartspend.mapper;

import com.debasis.smartspend.dto.BudgetDto;
import com.debasis.smartspend.entity.Budget;
import org.springframework.stereotype.Component;

@Component
public class BudgetMapper {
    public Budget toEntity(BudgetDto dto) {
        if (dto == null) {
            return null;
        }

        Budget budget = new Budget();
        budget.setId(dto.getId());
        budget.setMonth(dto.getMonth());
        budget.setYear(dto.getYear());
        budget.setBudgetAmount(dto.getAmount());
        budget.setUser(dto.getUser());
        return budget;
    }

    public BudgetDto toDto(Budget budget) {
        if (budget == null) {
            return null;
        }

        return BudgetDto.builder()
                .id(budget.getId())
                .month(budget.getMonth())
                .year(budget.getYear())
                .amount(budget.getBudgetAmount())
                .build();
    }
}
