package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.dto.GoalStatsDto;

import java.util.List;

public interface GoalService {
    GoalDto createGoal(Long userId, GoalDto goalDto);

    List<GoalDto> getAllGoals(Long userId, int page, int size);

    GoalDto getGoalById(Long userId, Long goalId);

    GoalDto updateGoal(Long userId, Long goalId, GoalDto goalDto);

    void deleteGoal(Long userId, Long goalId);

    List<GoalDto> getGoalsProgress(int page, int size);

    public GoalStatsDto getGoalStats(Long userId);
}
