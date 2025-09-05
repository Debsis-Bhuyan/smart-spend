package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.BudgetDto;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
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
    public ResponseEntity<BudgetDto> createBudget(@RequestBody BudgetDto dto) {
        User user = authService.getCurrentUser();
        BudgetDto saved = budgetService.setBudget(user.getUsername(), dto);
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get budget for a specific month/year")
    @GetMapping("/by-month")
    public ResponseEntity<BudgetDto> getBudget(@RequestParam int month,
                                               @RequestParam int year,@RequestParam String category) {
        User user = authService.getCurrentUser();

        BudgetDto dto = budgetService.getBudgetForMonth(user.getUsername(), month, year,category );
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Get All budget")
    @GetMapping
    public ResponseEntity<List<BudgetDto>> getBudget() {
        User user = authService.getCurrentUser();
        List<BudgetDto> dto = budgetService.getAllBudgets(user);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update an existing budget")
    @PutMapping("/{id}")
    public ResponseEntity<BudgetDto> updateBudget(@PathVariable Long id,
                                                  @RequestBody BudgetDto dto) {
        User user = authService.getCurrentUser();

        BudgetDto updated = budgetService.updateBudget(user.getUsername(), id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a budget")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        budgetService.deleteBudget(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<List<BudgetDto>> getBudgetSummary() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(budgetService.getBudgetSummary(user.getUsername()));
    }
}
