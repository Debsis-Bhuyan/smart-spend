package com.debasis.smartspend.mapper;

import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.entity.Goal;
import org.springframework.stereotype.Component;

@Component
public class GoalMapper {
    public Goal toEntity(GoalDto dto) {
        if (dto == null) {
            return null;
        }

        Goal goal = new Goal();
        goal.setId(dto.getId());
        goal.setGoalName(dto.getName());
        goal.setTargetAmount(dto.getTargetAmount());
        goal.setCurrentSaved(dto.getCurrentAmount());
        goal.setTargetDate(dto.getTargetDate());
        goal.setAchieved(dto.getStatus());
        return goal;
    }
    public GoalDto toDto(Goal goal) {
        if (goal == null) {
            return null;
        }

        return GoalDto.builder()
                .id(goal.getId())
                .name(goal.getGoalName())
                .targetAmount(goal.getTargetAmount())
                .currentAmount(goal.getCurrentSaved())
                .targetDate(goal.getTargetDate())
                .status(goal.getAchieved())
                .build();
    }
}
