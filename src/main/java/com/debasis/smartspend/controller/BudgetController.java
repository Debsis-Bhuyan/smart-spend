package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.BudgetDto;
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

    @Operation(summary = "Set a new budget")
    @PostMapping
    public ResponseEntity<BudgetDto> createBudget(@RequestBody BudgetDto dto,
                                                  @AuthenticationPrincipal Principal principal) {
        BudgetDto saved = budgetService.setBudget(principal.getName(), dto);
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get budget for a specific month/year")
    @GetMapping
    public ResponseEntity<BudgetDto> getBudget(@RequestParam int month,
                                               @RequestParam int year,
                                               @AuthenticationPrincipal Principal principal) {
        BudgetDto dto = budgetService.getBudgetForMonth(principal.getName(), month, year);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update an existing budget")
    @PutMapping("/{id}")
    public ResponseEntity<BudgetDto> updateBudget(@PathVariable Long id,
                                                  @RequestBody BudgetDto dto,
                                                  @AuthenticationPrincipal Principal principal) {
        BudgetDto updated = budgetService.updateBudget(principal.getName(), id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a budget")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id,
                                             @AuthenticationPrincipal Principal principal) {
        budgetService.deleteBudget(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<List<BudgetDto>> getBudgetSummary(Authentication auth) {
        return ResponseEntity.ok(budgetService.getBudgetSummary(auth.getName()));
    }
}
