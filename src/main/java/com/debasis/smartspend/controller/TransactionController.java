package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.debasis.smartspend.dto.TransactionDto;
import com.debasis.smartspend.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Manage personal financial transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AuthenticationService authService;

    @Operation(summary = "Add a new transaction")
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionDto>> addTransaction(@RequestBody TransactionDto transactionDto) {
        User user = authService.getCurrentUser();
        TransactionDto saved = transactionService.createTransaction(transactionDto, user.getUsername());
        ApiResponse<TransactionDto> response = ApiResponse.<TransactionDto>builder()
                .success(true)
                .message("Transaction created successfully")
                .data(saved)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get all transactions for the current user")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getUserTransactions() {
        User user = authService.getCurrentUser();
        List<TransactionDto> transactions = transactionService.getAllTransactions(user.getUsername());
        ApiResponse<List<TransactionDto>> response = ApiResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Transactions retrieved successfully")
                .data(transactions)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get a transaction by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDto>> getTransaction(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        TransactionDto dto = transactionService.getTransactionById(id, user.getUsername());
        ApiResponse<TransactionDto> response = ApiResponse.<TransactionDto>builder()
                .success(true)
                .message("Transaction retrieved successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update a transaction")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDto>> updateTransaction(@PathVariable Long id,
                                                            @RequestBody TransactionDto updatedDto) {
        User user = authService.getCurrentUser();
        TransactionDto dto = transactionService.updateTransaction(id, updatedDto, user.getUsername());
        ApiResponse<TransactionDto> response = ApiResponse.<TransactionDto>builder()
                .success(true)
                .message("Transaction updated successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a transaction")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        transactionService.deleteTransaction(id, user.getUsername());
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Transaction deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    // ✅ FILTERING ENDPOINT
    @Operation(summary = "Filter transactions by type, category, and date range")
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> filterTransactions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        User user = authService.getCurrentUser();
        List<TransactionDto> result = transactionService.filterTransactions(
                user.getUsername(), type, category, startDate, endDate);
        ApiResponse<List<TransactionDto>> response = ApiResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Filtered transactions retrieved successfully")
                .data(result)
                .build();
        return ResponseEntity.ok(response);
    }

    // ✅ PAGINATION ENDPOINT
    @Operation(summary = "Get paginated transactions for the current user")
    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getPaginatedTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User user = authService.getCurrentUser();
        List<TransactionDto> pagedResult = transactionService.getTransactionsWithPagination(
                user.getUsername(), page, size);
        ApiResponse<List<TransactionDto>> response = ApiResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Paginated transactions retrieved successfully")
                .data(pagedResult)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get recent transactions for the current user")
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getRecentTransactions() {
        List<TransactionDto> result = transactionService.getRecentTransactions();
        ApiResponse<List<TransactionDto>> response = ApiResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Recent transactions retrieved successfully")
                .data(result)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create transaction and update budget")
    @PostMapping("/budget/{budgetId}")
    public ResponseEntity<ApiResponse<String>> createTransactionWithBudget(
            @PathVariable Long budgetId,
            @RequestBody TransactionDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        transactionService.createTransactionWithBudget(request, budgetId, userDetails.getUsername());
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(true)
                .message("Transaction created and budget updated successfully.")
                .data("Transaction created and budget updated.")
                .build();
        return ResponseEntity.ok(response);
    }
}
