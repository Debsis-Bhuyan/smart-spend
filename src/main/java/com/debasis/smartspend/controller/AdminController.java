package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.*;
import com.debasis.smartspend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<AdminUserDto> users = adminService.getAllUsers(page, size);
        ApiResponse<List<AdminUserDto>> response = ApiResponse.<List<AdminUserDto>>builder()
                .success(true)
                .message("All users retrieved successfully")
                .data(users)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<AdminTransactionDto>>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<AdminTransactionDto> transactions = adminService.getAllTransactions(page, size);
        ApiResponse<List<AdminTransactionDto>> response = ApiResponse.<List<AdminTransactionDto>>builder()
                .success(true)
                .message("All transactions retrieved successfully")
                .data(transactions)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/goals")
    public ResponseEntity<ApiResponse<List<AdminGoalDto>>> getAllGoals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<AdminGoalDto> goals = adminService.getAllGoals(page, size);
        ApiResponse<List<AdminGoalDto>> response = ApiResponse.<List<AdminGoalDto>>builder()
                .success(true)
                .message("All goals retrieved successfully")
                .data(goals)
                .build();
        return ResponseEntity.ok(response);
    }
}
