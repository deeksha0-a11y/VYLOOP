package com.vyloop.backend.service;

import com.vyloop.backend.dto.CreateHabitRequest;
import com.vyloop.backend.dto.HabitResponse;
import com.vyloop.backend.model.Habit;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.HabitRepository;
import com.vyloop.backend.repository.UserRepository;
import com.vyloop.backend.repository.HabitCompletionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HabitService {

    private final HabitRepository habitRepository;
    private final UserRepository userRepository;
    private final HabitCompletionRepository completionRepository;

    public HabitService(HabitRepository habitRepository,
                        UserRepository userRepository,
                        HabitCompletionRepository completionRepository) {

        this.habitRepository = habitRepository;
        this.userRepository = userRepository;
        this.completionRepository = completionRepository;
    }

    public HabitResponse createHabit(String email,
                                     CreateHabitRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Habit habit = new Habit();
        habit.setTitle(request.getTitle());
        habit.setDescription(request.getDescription());
        habit.setFrequency(request.getFrequency());
        habit.setStartDate(request.getStartDate());
        habit.setUser(user);

        Habit savedHabit = habitRepository.save(habit);

        return convertToResponse(savedHabit);
    }

    public List<HabitResponse> getMyHabits(String email) {

        return habitRepository
                .findAllByUserEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public HabitResponse getHabit(Long id, String email) {

        Habit habit = habitRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        return convertToResponse(habit);
    }

    public HabitResponse updateHabit(Long id, String email,
                                     CreateHabitRequest request) {

        Habit habit = habitRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        habit.setTitle(request.getTitle());
        habit.setDescription(request.getDescription());
        habit.setFrequency(request.getFrequency());
        habit.setStartDate(request.getStartDate());

        Habit updatedHabit = habitRepository.save(habit);

        return convertToResponse(updatedHabit);
    }

    @Transactional
    public void deleteHabit(Long id, String email) {

        Habit habit = habitRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        completionRepository.deleteAllByHabitId(id);

        habitRepository.delete(habit);
    }

    private HabitResponse convertToResponse(Habit habit) {

        return new HabitResponse(
                habit.getId(),
                habit.getTitle(),
                habit.getDescription(),
                habit.getFrequency(),
                habit.getStartDate(),
                habit.getCreatedAt()
        );
    }
}