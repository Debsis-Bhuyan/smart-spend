package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.BudgetDto;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@Tag(name = "Budgets", description = "Manage monthly budgeting")
public class BudgetController {
    private final BudgetService budgetService;
    private final AuthenticationService authService;

    @Operation(summary = "Set a new budget")
    @PostMapping
    public ResponseEntity<ApiResponse<BudgetDto>> createBudget(@RequestBody BudgetDto dto) {
        User user = authService.getCurrentUser();
        BudgetDto saved = budgetService.setBudget(user.getUsername(), dto);
        ApiResponse<BudgetDto> response = ApiResponse.<BudgetDto>builder()
                .success(true)
                .message("Budget created successfully")
                .data(saved)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get budget for a specific month/year")
    @GetMapping("/by-month")
    public ResponseEntity<ApiResponse<BudgetDto>> getBudget(@RequestParam int month,
                                                       @RequestParam int year, @RequestParam String category) {
        User user = authService.getCurrentUser();
        BudgetDto dto = budgetService.getBudgetForMonth(user.getUsername(), month, year, category);
        ApiResponse<BudgetDto> response = ApiResponse.<BudgetDto>builder()
                .success(true)
                .message("Budget retrieved successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get All budget")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetDto>>> getBudget(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User user = authService.getCurrentUser();
        List<BudgetDto> dto = budgetService.getAllBudgets(user, page, size);
        ApiResponse<List<BudgetDto>> response = ApiResponse.<List<BudgetDto>>builder()
                .success(true)
                .message("Budgets retrieved successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update an existing budget")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetDto>> updateBudget(@PathVariable Long id,
                                                          @RequestBody BudgetDto dto) {
        User user = authService.getCurrentUser();
        BudgetDto updated = budgetService.updateBudget(user.getUsername(), id, dto);
        ApiResponse<BudgetDto> response = ApiResponse.<BudgetDto>builder()
                .success(true)
                .message("Budget updated successfully")
                .data(updated)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a budget")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBudget(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        budgetService.deleteBudget(user.getUsername(), id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Budget deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<BudgetDto>>> getBudgetSummary(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User user = authService.getCurrentUser();
        List<BudgetDto> dto = budgetService.getBudgetSummary(user.getUsername(), page, size);
        ApiResponse<List<BudgetDto>> response = ApiResponse.<List<BudgetDto>>builder()
                .success(true)
                .message("Budget summary retrieved successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }
}
