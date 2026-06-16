package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.RecurringTransactionDto;
import com.debasis.smartspend.service.RecurringTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring")
@RequiredArgsConstructor
public class RecurringTransactionController {

    private final RecurringTransactionService service;

    @PostMapping
    public ResponseEntity<ApiResponse<RecurringTransactionDto>> createRecurring(
            @RequestBody RecurringTransactionDto dto,
            @AuthenticationPrincipal UserDetails user) {
        RecurringTransactionDto saved = service.createRecurring(dto, user.getUsername());
        ApiResponse<RecurringTransactionDto> response = ApiResponse.<RecurringTransactionDto>builder()
                .success(true)
                .message("Recurring transaction created successfully")
                .data(saved)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecurringTransactionDto>>> getAllRecurring(
            @AuthenticationPrincipal UserDetails user) {
        List<RecurringTransactionDto> list = service.getAllForUser(user.getUsername());
        ApiResponse<List<RecurringTransactionDto>> response = ApiResponse.<List<RecurringTransactionDto>>builder()
                .success(true)
                .message("Recurring transactions retrieved successfully")
                .data(list)
                .build();
        return ResponseEntity.ok(response);
    }

    // ✅ 3. Deactivate a recurring transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deactivateRecurring(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        service.deactivateRecurring(id, user.getUsername());
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(true)
                .message("Recurring transaction deactivated successfully.")
                .data("Recurring transaction deactivated.")
                .build();
        return ResponseEntity.ok(response);
    }

    // (Optional) ✅ 4. Update a recurring transaction
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecurringTransactionDto>> updateRecurring(
            @PathVariable Long id,
            @RequestBody RecurringTransactionDto dto,
            @AuthenticationPrincipal UserDetails user) {
        dto.setId(id); // Ensure the ID matches
        RecurringTransactionDto updated = service.updateRecurring(dto, user.getUsername());
        ApiResponse<RecurringTransactionDto> response = ApiResponse.<RecurringTransactionDto>builder()
                .success(true)
                .message("Recurring transaction updated successfully")
                .data(updated)
                .build();
        return ResponseEntity.ok(response);
    }
}

