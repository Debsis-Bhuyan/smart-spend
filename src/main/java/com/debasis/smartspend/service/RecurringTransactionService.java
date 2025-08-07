package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.RecurringTransactionDto;
import com.debasis.smartspend.entity.RecurringTransaction;

import java.util.List;

public interface RecurringTransactionService {
    public RecurringTransactionDto createRecurring(RecurringTransactionDto dto, String username);
    List<RecurringTransactionDto> getAllForUser(String username);

    void deactivateRecurring(Long id, String username);
    RecurringTransactionDto updateRecurring(RecurringTransactionDto dto, String username);
}
