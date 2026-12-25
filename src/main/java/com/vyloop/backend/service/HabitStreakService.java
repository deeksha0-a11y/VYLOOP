package com.vyloop.backend.service;

import com.vyloop.backend.dto.HabitStreakResponse;
import com.vyloop.backend.model.Habit;
import com.vyloop.backend.model.HabitCompletion;
import com.vyloop.backend.repository.HabitCompletionRepository;
import com.vyloop.backend.repository.HabitRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.TreeSet;

@Service
public class HabitStreakService {

    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;

    public HabitStreakService(
            HabitRepository habitRepository,
            HabitCompletionRepository completionRepository) {
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
    }

    public HabitStreakResponse getStreak(Long habitId, String email) {

        Habit habit = habitRepository
                .findByIdAndUserEmail(habitId, email)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        List<HabitCompletion> completions =
                completionRepository
                        .findAllByHabitIdOrderByCompletedDateDesc(habitId);

        TreeSet<LocalDate> periods = new TreeSet<>();

        for (HabitCompletion completion : completions) {
            periods.add(getPeriodStart(
                    completion.getCompletedDate(),
                    habit.getFrequency()
            ));
        }

        LocalDate today = LocalDate.now();
        LocalDate currentPeriod =
                getPeriodStart(today, habit.getFrequency());

        LocalDate previousPeriod =
                getPreviousPeriod(currentPeriod, habit);

        int streak = 0;
        LocalDate lastCompletedDate = null;

        if (!periods.isEmpty()) {

            LocalDate latestPeriod = periods.last();

            if (latestPeriod.equals(currentPeriod)
                    || latestPeriod.equals(previousPeriod)) {

                LocalDate expectedPeriod = latestPeriod;

                for (LocalDate period : periods.descendingSet()) {

                    if (!period.equals(expectedPeriod)) {
                        break;
                    }

                    streak++;

                    expectedPeriod = getPreviousPeriod(
                            expectedPeriod, habit);
                }
            }

            lastCompletedDate = completions.get(0).getCompletedDate();
        }

        return new HabitStreakResponse(
                habitId,
                streak,
                habit.getFrequency(),
                lastCompletedDate
        );
    }

    private LocalDate getPeriodStart(
            LocalDate date,
            com.vyloop.backend.model.HabitFrequency frequency) {

        if (frequency == com.vyloop.backend.model.HabitFrequency.DAILY) {
            return date;
        }

        return date.with(DayOfWeek.MONDAY);
    }

    private LocalDate getPreviousPeriod(
            LocalDate date, Habit habit) {

        if (habit.getFrequency()
                == com.vyloop.backend.model.HabitFrequency.DAILY) {
            return date.minusDays(1);
        }

        return date.minusWeeks(1);
    }
}