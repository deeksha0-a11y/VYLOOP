
package com.vyloop.backend.service;

import com.vyloop.backend.model.Habit;
import com.vyloop.backend.model.HabitCompletion;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.HabitCompletionRepository;
import com.vyloop.backend.repository.HabitRepository;
import com.vyloop.backend.repository.UserRepository;
import com.vyloop.backend.exception.DuplicateHabitCompletionException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class HabitCompletionService {

    private final HabitCompletionRepository completionRepository;
    private final HabitRepository habitRepository;
    private final UserRepository userRepository;

    public HabitCompletionService(
            HabitCompletionRepository completionRepository,
            HabitRepository habitRepository,
            UserRepository userRepository) {

        this.completionRepository = completionRepository;
        this.habitRepository = habitRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public HabitCompletion completeHabit(Long habitId, String email) {

        Habit habit = habitRepository
                .findByIdAndUserEmail(habitId, email)
                .orElseThrow(() ->
                        new RuntimeException("Habit not found"));

        LocalDate today = LocalDate.now();

        if (completionRepository.existsByHabitIdAndCompletedDate(
                habitId, today)) {

            throw new DuplicateHabitCompletionException(
                    "Habit already completed today");
        }

        HabitCompletion completion = new HabitCompletion();
        completion.setHabit(habit);
        completion.setCompletedDate(today);

        // Save the completion first.
        HabitCompletion savedCompletion =
                completionRepository.save(completion);

        // Award +1 streak only after successful completion.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        int currentStreaks =
                user.getStreaks() == null ? 0 : user.getStreaks();

        user.setStreaks(currentStreaks + 1);

        userRepository.save(user);

        return savedCompletion;
    }
}
