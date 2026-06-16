package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.dto.GoalStatsDto;

import java.util.List;

public interface GoalService {
    GoalDto createGoal(Long userId, GoalDto goalDto);

    List<GoalDto> getAllGoals(Long userId);

    GoalDto getGoalById(Long userId, Long goalId);

    GoalDto updateGoal(Long userId, Long goalId, GoalDto goalDto);

    void deleteGoal(Long userId, Long goalId);

    List<GoalDto> getGoalsProgress();

    public GoalStatsDto getGoalStats(Long userId);
}
