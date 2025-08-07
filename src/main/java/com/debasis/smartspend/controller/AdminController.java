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
    public ResponseEntity<List<AdminUserDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<AdminTransactionDto>> getAllTransactions() {
        return ResponseEntity.ok(adminService.getAllTransactions());
    }

    @GetMapping("/goals")
    public ResponseEntity<List<AdminGoalDto>> getAllGoals() {
        return ResponseEntity.ok(adminService.getAllGoals());
    }
}
