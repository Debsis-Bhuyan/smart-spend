package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.dto.GoalStatsDto;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {
    private final GoalService goalService;
    private final AuthenticationService authService;

    @PostMapping
    public ResponseEntity<GoalDto> createGoal(@RequestBody GoalDto dto) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(goalService.createGoal(user.getId(), dto));
    }

    @GetMapping
    public ResponseEntity<List<GoalDto>> getAllGoals() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(goalService.getAllGoals(user.getId()));
    }

    @GetMapping("/{goalId}")
    public ResponseEntity<GoalDto> getGoal(@PathVariable Long goalId) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(goalService.getGoalById(user.getId(), goalId));
    }

    @PutMapping("/{userId}/{goalId}")
    public ResponseEntity<GoalDto> updateGoal(@PathVariable Long userId,
                                              @PathVariable Long goalId,
                                              @RequestBody GoalDto dto) {
        return ResponseEntity.ok(goalService.updateGoal(userId, goalId, dto));
    }

    @DeleteMapping("/{userId}/{goalId}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long userId,
                                           @PathVariable Long goalId) {
        goalService.deleteGoal(userId, goalId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/progress")
    public ResponseEntity<List<GoalDto>> getGoalsProgress() {

        return ResponseEntity.ok(goalService.getGoalsProgress());
    }
    @GetMapping("/stats")
    public ResponseEntity<GoalStatsDto> getGoalStats() {
        User user = authService.getCurrentUser();
        GoalStatsDto stats = goalService.getGoalStats(user.getId());
        return ResponseEntity.ok(stats);
    }
}
