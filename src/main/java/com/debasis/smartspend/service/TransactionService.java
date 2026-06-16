package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.TransactionDto;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    TransactionDto createTransaction(TransactionDto dto, String username);

    List<TransactionDto> getAllTransactions(String username);

    TransactionDto getTransactionById(Long id, String username);

    TransactionDto updateTransaction(Long id, TransactionDto dto, String username);

    void deleteTransaction(Long id, String username);

    // ✅ Advanced filtering
    List<TransactionDto> filterTransactions(String username, String type, String category, LocalDate startDate, LocalDate endDate);

    // ✅ Pagination
    List<TransactionDto> getTransactionsWithPagination(String username, int page, int size);

    List<TransactionDto> getRecentTransactions();

    public void createTransactionWithBudget(TransactionDto request, Long budgetId, String username) ;

}
