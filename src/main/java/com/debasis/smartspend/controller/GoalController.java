package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.GoalDto;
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

    @PostMapping("/{userId}")
    public ResponseEntity<GoalDto> createGoal(@PathVariable Long userId, @RequestBody GoalDto dto) {
        return ResponseEntity.ok(goalService.createGoal(userId, dto));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<GoalDto>> getAllGoals(@PathVariable Long userId) {
        return ResponseEntity.ok(goalService.getAllGoals(userId));
    }

    @GetMapping("/{userId}/{goalId}")
    public ResponseEntity<GoalDto> getGoal(@PathVariable Long userId, @PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.getGoalById(userId, goalId));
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
        return ResponseEntity.ok(goalService.getGoalsProgress());    }
}
