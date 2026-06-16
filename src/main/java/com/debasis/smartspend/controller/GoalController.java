package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.dto.GoalStatsDto;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import org.springframework.web.bind.annotation.RequestParam;
import com.debasis.smartspend.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {
    private final GoalService goalService;
    private final AuthenticationService authService;

    @PostMapping
    public ResponseEntity<ApiResponse<GoalDto>> createGoal(@RequestBody GoalDto dto) {
        User user = authService.getCurrentUser();
        GoalDto saved = goalService.createGoal(user.getId(), dto);
        ApiResponse<GoalDto> response = ApiResponse.<GoalDto>builder()
                .success(true)
                .message("Goal created successfully")
                .data(saved)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalDto>>> getAllGoals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = authService.getCurrentUser();
        List<GoalDto> goals = goalService.getAllGoals(user.getId(), page, size);
        ApiResponse<List<GoalDto>> response = ApiResponse.<List<GoalDto>>builder()
                .success(true)
                .message("Goals retrieved successfully")
                .data(goals)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalDto>> getGoal(@PathVariable Long goalId) {
        User user = authService.getCurrentUser();
        GoalDto goal = goalService.getGoalById(user.getId(), goalId);
        ApiResponse<GoalDto> response = ApiResponse.<GoalDto>builder()
                .success(true)
                .message("Goal retrieved successfully")
                .data(goal)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalDto>> updateGoal(@PathVariable Long goalId,
                                                      @RequestBody GoalDto dto) {
        User user = authService.getCurrentUser();
        GoalDto updated = goalService.updateGoal(user.getId(), goalId, dto);
        ApiResponse<GoalDto> response = ApiResponse.<GoalDto>builder()
                .success(true)
                .message("Goal updated successfully")
                .data(updated)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{goalId}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long goalId) {
        User user = authService.getCurrentUser();
        goalService.deleteGoal(user.getId(), goalId);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Goal deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<List<GoalDto>>> getGoalsProgress(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<GoalDto> progress = goalService.getGoalsProgress(page, size);
        ApiResponse<List<GoalDto>> response = ApiResponse.<List<GoalDto>>builder()
                .success(true)
                .message("Goals progress retrieved successfully")
                .data(progress)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<GoalStatsDto>> getGoalStats() {
        User user = authService.getCurrentUser();
        GoalStatsDto stats = goalService.getGoalStats(user.getId());
        ApiResponse<GoalStatsDto> response = ApiResponse.<GoalStatsDto>builder()
                .success(true)
                .message("Goal stats retrieved successfully")
                .data(stats)
                .build();
        return ResponseEntity.ok(response);
    }
}
