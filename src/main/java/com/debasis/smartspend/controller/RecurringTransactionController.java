package com.debasis.smartspend.controller;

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
    public ResponseEntity<RecurringTransactionDto> createRecurring(
            @RequestBody RecurringTransactionDto dto,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(service.createRecurring(dto, user.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<RecurringTransactionDto>> getAllRecurring(
            @AuthenticationPrincipal UserDetails user) {
        List<RecurringTransactionDto> list = service.getAllForUser(user.getUsername());
        return ResponseEntity.ok(list);
    }

    // ✅ 3. Deactivate a recurring transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deactivateRecurring(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        service.deactivateRecurring(id, user.getUsername());
        return ResponseEntity.ok("Recurring transaction deactivated.");
    }

    // (Optional) ✅ 4. Update a recurring transaction
    @PutMapping("/{id}")
    public ResponseEntity<RecurringTransactionDto> updateRecurring(
            @PathVariable Long id,
            @RequestBody RecurringTransactionDto dto,
            @AuthenticationPrincipal UserDetails user) {
        dto.setId(id); // Ensure the ID matches
        RecurringTransactionDto updated = service.updateRecurring(dto, user.getUsername());
        return ResponseEntity.ok(updated);
    }
}

