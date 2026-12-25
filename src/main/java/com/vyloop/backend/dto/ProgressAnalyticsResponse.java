package com.vyloop.backend.dto;

public class ProgressAnalyticsResponse {

    private long totalGoals;
    private long completedGoals;
    private long inProgressGoals;
    private long notStartedGoals;

    private long totalHabits;
    private long totalHabitCompletions;

    private double goalCompletionPercentage;

    public ProgressAnalyticsResponse(
            long totalGoals,
            long completedGoals,
            long inProgressGoals,
            long notStartedGoals,
            long totalHabits,
            long totalHabitCompletions,
            double goalCompletionPercentage) {

        this.totalGoals = totalGoals;
        this.completedGoals = completedGoals;
        this.inProgressGoals = inProgressGoals;
        this.notStartedGoals = notStartedGoals;
        this.totalHabits = totalHabits;
        this.totalHabitCompletions = totalHabitCompletions;
        this.goalCompletionPercentage = goalCompletionPercentage;
    }

    public long getTotalGoals() {
        return totalGoals;
    }

    public long getCompletedGoals() {
        return completedGoals;
    }

    public long getInProgressGoals() {
        return inProgressGoals;
    }

    public long getNotStartedGoals() {
        return notStartedGoals;
    }

    public long getTotalHabits() {
        return totalHabits;
    }

    public long getTotalHabitCompletions() {
        return totalHabitCompletions;
    }

    public double getGoalCompletionPercentage() {
        return goalCompletionPercentage;
    }
}
