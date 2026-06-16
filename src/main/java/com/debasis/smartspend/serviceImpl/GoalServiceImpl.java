
package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.GoalDto;
import com.debasis.smartspend.dto.GoalStatsDto;
import com.debasis.smartspend.entity.Goal;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.exception.ResourceNotFoundException;
import com.debasis.smartspend.mapper.GoalMapper;
import com.debasis.smartspend.repository.GoalRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final GoalMapper goalMapper;
    private final AuthenticationService userService;

    @Override
    public GoalDto createGoal(Long userId, GoalDto goalDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Goal goal = goalMapper.toEntity(goalDto);
        goal.setUser(user);
        goal.setAchieved(goal.getAchieved());
        goal.setCurrentSaved(goal.getCurrentSaved() != null ? goal.getCurrentSaved() : 0.0);

        Goal saved = goalRepository.save(goal);
        return goalMapper.toDto(saved);
    }

    @Override
    public List<GoalDto> getAllGoals(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Pageable pageable = PageRequest.of(page, size);
        return goalRepository.findByUser(user, pageable).stream()
                .map(goalMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public GoalDto getGoalById(Long userId, Long goalId) {
        Goal goal = goalRepository.findByIdAndUser(goalId, getUser(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        return goalMapper.toDto(goal);
    }

    @Override
    public GoalDto updateGoal(Long userId, Long goalId, GoalDto goalDto) {
        Goal goal = goalRepository.findByIdAndUser(goalId, getUser(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        goal.setGoalName(goalDto.getName());
        goal.setTargetAmount(goalDto.getTargetAmount());
        goal.setCurrentSaved(goalDto.getCurrentAmount());
        goal.setTargetDate(goalDto.getTargetDate());
        goal.setAchieved(goalDto.getStatus());

        return goalMapper.toDto(goalRepository.save(goal));
    }

    @Override
    public void deleteGoal(Long userId, Long goalId) {
        Goal goal = goalRepository.findByIdAndUser(goalId, getUser(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));
        goalRepository.delete(goal);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
    @Override
    public List<GoalDto> getGoalsProgress(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        User user = userService.getCurrentUser();
        return goalRepository.findByUser(user, pageable)
                .stream()
                .map(goalMapper::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public GoalStatsDto getGoalStats(Long userId) {
        User user = userService.getCurrentUser();
        List<Goal> goals = goalRepository.findByUser(user);

        int totalGoals = goals.size();
        int completedGoals = (int) goals.stream().filter(Goal::getAchieved).count();
        double totalSavedAmount = goals.stream().mapToDouble(Goal::getCurrentSaved).sum();
        double totalTargetAmount = goals.stream().mapToDouble(Goal::getTargetAmount).sum();

        return new GoalStatsDto(totalGoals, completedGoals, totalSavedAmount, totalTargetAmount);
    }
}
