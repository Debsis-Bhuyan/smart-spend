package com.debasis.smartspend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.debasis.smartspend.dto.TransactionDto;
import com.debasis.smartspend.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Manage personal financial transactions")
public class TransactionController {


    private final TransactionService transactionService;

    @Operation(summary = "Add a new transaction")
    @PostMapping
    public ResponseEntity<TransactionDto> addTransaction(@RequestBody TransactionDto transactionDto,
                                                         @AuthenticationPrincipal Principal principal) {
        TransactionDto saved = transactionService.createTransaction(transactionDto, principal.getName());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get all transactions for the current user")
    @GetMapping
    public ResponseEntity<List<TransactionDto>> getUserTransactions(@AuthenticationPrincipal Principal principal) {
        List<TransactionDto> transactions = transactionService.getAllTransactions(principal.getName());
        return ResponseEntity.ok(transactions);
    }

    @Operation(summary = "Get a transaction by ID")
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto> getTransaction(@PathVariable Long id,
                                                         @AuthenticationPrincipal Principal principal) {
        TransactionDto dto = transactionService.getTransactionById(id, principal.getName());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update a transaction")
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(@PathVariable Long id,
                                                            @RequestBody TransactionDto updatedDto,
                                                            @AuthenticationPrincipal Principal principal) {
        TransactionDto dto = transactionService.updateTransaction(id, updatedDto, principal.getName());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Delete a transaction")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id,
                                                  @AuthenticationPrincipal Principal principal) {
        transactionService.deleteTransaction(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // ✅ FILTERING ENDPOINT
    @Operation(summary = "Filter transactions by type, category, and date range")
    @GetMapping("/filter")
    public ResponseEntity<List<TransactionDto>> filterTransactions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal Principal principal
    ) {
        List<TransactionDto> result = transactionService.filterTransactions(
                principal.getName(), type, category, startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // ✅ PAGINATION ENDPOINT
    @Operation(summary = "Get paginated transactions for the current user")
    @GetMapping("/paginated")
    public ResponseEntity<List<TransactionDto>> getPaginatedTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Principal principal
    ) {
        List<TransactionDto> pagedResult = transactionService.getTransactionsWithPagination(
                principal.getName(), page, size);
        return ResponseEntity.ok(pagedResult);
    }
    @GetMapping("/recent")
    public List<TransactionDto> getRecentTransactions() {
        return transactionService.getRecentTransactions();
    }
}
