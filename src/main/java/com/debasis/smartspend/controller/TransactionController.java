package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.RecurringTransactionDto;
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
    public ResponseEntity<TransactionDto> addTransaction(@RequestBody TransactionDto transactionDto) {
        User user = authService.getCurrentUser();

        TransactionDto saved = transactionService.createTransaction(transactionDto, user.getUsername());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get all transactions for the current user")
    @GetMapping
    public ResponseEntity<List<TransactionDto>> getUserTransactions() {
        User user = authService.getCurrentUser();
        List<TransactionDto> transactions = transactionService.getAllTransactions(user.getUsername());
        return ResponseEntity.ok(transactions);
    }

    @Operation(summary = "Get a transaction by ID")
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto> getTransaction(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        TransactionDto dto = transactionService.getTransactionById(id, user.getUsername());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update a transaction")
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(@PathVariable Long id,
                                                            @RequestBody TransactionDto updatedDto) {
        User user = authService.getCurrentUser();

        TransactionDto dto = transactionService.updateTransaction(id, updatedDto, user.getUsername());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Delete a transaction")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        User user = authService.getCurrentUser();

        transactionService.deleteTransaction(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    // ✅ FILTERING ENDPOINT
    @Operation(summary = "Filter transactions by type, category, and date range")
    @GetMapping("/filter")
    public ResponseEntity<List<TransactionDto>> filterTransactions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        User user = authService.getCurrentUser();
        List<TransactionDto> result = transactionService.filterTransactions(
                user.getUsername(), type, category, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // ✅ PAGINATION ENDPOINT
    @Operation(summary = "Get paginated transactions for the current user")
    @GetMapping("/paginated")
    public ResponseEntity<List<TransactionDto>> getPaginatedTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User user = authService.getCurrentUser();

        List<TransactionDto> pagedResult = transactionService.getTransactionsWithPagination(
                user.getUsername(), page, size);
        return ResponseEntity.ok(pagedResult);
    }
    @GetMapping("/recent")
    public List<TransactionDto> getRecentTransactions() {
        return transactionService.getRecentTransactions();
    }

    @PostMapping("/budget/{budgetId}")
    public ResponseEntity<?> createTransactionWithBudget(
            @PathVariable Long budgetId,
            @RequestBody TransactionDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            transactionService.createTransactionWithBudget(request, budgetId, userDetails.getUsername());
            return ResponseEntity.ok("Transaction created and budget updated.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
