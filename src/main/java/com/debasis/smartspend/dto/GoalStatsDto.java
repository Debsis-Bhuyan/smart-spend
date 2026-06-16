package com.debasis.smartspend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoalStatsDto {
    private int totalGoals;
    private int completedGoals;
    private double totalSavedAmount;
    private double totalTargetAmount;
}
