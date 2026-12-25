package com.vyloop.backend.service;

import com.vyloop.backend.dto.ProgressAnalyticsResponse;
import com.vyloop.backend.model.GoalStatus;
import com.vyloop.backend.repository.GoalRepository;
import com.vyloop.backend.repository.HabitRepository;
import com.vyloop.backend.repository.HabitCompletionRepository;

import org.springframework.stereotype.Service;

@Service
public class ProgressAnalyticsService {

    private final GoalRepository goalRepository;
    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;

    public ProgressAnalyticsService(
            GoalRepository goalRepository,
            HabitRepository habitRepository,
            HabitCompletionRepository completionRepository) {

        this.goalRepository = goalRepository;
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
    }

    public ProgressAnalyticsResponse getAnalytics(String email) {

        long totalGoals = goalRepository.countByUserEmail(email);

        long completedGoals =
                goalRepository.countByUserEmailAndStatus(
                        email, GoalStatus.COMPLETED);

        long inProgressGoals =
                goalRepository.countByUserEmailAndStatus(
                        email, GoalStatus.IN_PROGRESS);

        long notStartedGoals =
                goalRepository.countByUserEmailAndStatus(
                        email, GoalStatus.NOT_STARTED);

        long totalHabits = habitRepository.countByUserEmail(email);

        long totalHabitCompletions =
                completionRepository.countByHabitUserEmail(email);

        double completionPercentage = totalGoals == 0
                ? 0.0
                : (completedGoals * 100.0) / totalGoals;

        return new ProgressAnalyticsResponse(
                totalGoals,
                completedGoals,
                inProgressGoals,
                notStartedGoals,
                totalHabits,
                totalHabitCompletions,
                Math.round(completionPercentage * 100.0) / 100.0
        );
    }
}
