
package com.vyloop.backend.service;

import com.vyloop.backend.dto.CreateGoalRequest;
import com.vyloop.backend.dto.GoalResponse;
import com.vyloop.backend.dto.UpdateGoalStatusRequest;
import com.vyloop.backend.model.Goal;
import com.vyloop.backend.model.GoalStatus;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.GoalRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class GoalService {

    private static final int POINTS_PER_GOAL = 5;

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public GoalService(
            GoalRepository goalRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public GoalResponse createGoal(
            String email,
            CreateGoalRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Goal goal = new Goal();
        goal.setTitle(request.getTitle());
        goal.setDescription(request.getDescription());
        goal.setTargetDate(request.getTargetDate());
        goal.setUser(user);

        Goal savedGoal = goalRepository.save(goal);
        notificationService.createTaskNotification(
                user,
                "GOAL_CREATED",
                "Goal created",
                "Your goal \"" + savedGoal.getTitle()
                        + "\" was added.");

        return convertToResponse(savedGoal);
    }

    public Page<GoalResponse> getMyGoals(String email, Pageable pageable) {
        return goalRepository
                .findAllByUserEmailOrderByCreatedAtDesc(email, pageable)
                .map(this::convertToResponse);
    }

    public GoalResponse getGoal(Long id, String email) {
        Goal goal = goalRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new RuntimeException("Goal not found"));

        return convertToResponse(goal);
    }

    @Transactional
    public GoalResponse updateGoal(
            Long id,
            String email,
            CreateGoalRequest request) {

        Goal goal = goalRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new RuntimeException("Goal not found"));

        goal.setTitle(request.getTitle());
        goal.setDescription(request.getDescription());
        goal.setTargetDate(request.getTargetDate());

        return convertToResponse(goal);
    }

    public void deleteGoal(Long id, String email) {
        Goal goal = goalRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new RuntimeException("Goal not found"));

        goalRepository.delete(goal);
    }

    @Transactional
    public GoalResponse updateGoalStatus(
            Long id,
            String email,
            UpdateGoalStatusRequest request) {

        Goal goal = goalRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new RuntimeException("Goal not found"));

        GoalStatus previousStatus = goal.getStatus();
        GoalStatus newStatus = request.getStatus();

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Goal status cannot be empty");
        }

        // Award points only on the first transition to COMPLETED.
        if (previousStatus != GoalStatus.COMPLETED
                && newStatus == GoalStatus.COMPLETED) {

            User user = goal.getUser();

            userRepository.addPoints(
                    user.getId(), POINTS_PER_GOAL);
        }

        goal.setStatus(newStatus);

        Goal updatedGoal = goalRepository.save(goal);

        return convertToResponse(updatedGoal);
    }

    private GoalResponse convertToResponse(Goal goal) {
        return new GoalResponse(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription(),
                goal.getTargetDate(),
                goal.getStatus(),
                goal.getCreatedAt()
        );
    }
}
