package com.thinh.smartgym.recommendation.repository;

import com.thinh.smartgym.recommendation.entity.AiRecommendation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {

    @EntityGraph(attributePaths = {
            "workoutPlan.workoutDays",
            "workoutPlan.workoutDays.planExercises",
            "workoutPlan.workoutDays.planExercises.exercise",
            "mealSuggestions"
    })
    Optional<AiRecommendation> findTopByMember_IdOrderByCreatedAtDesc(Long memberId);

    Optional<AiRecommendation> findByWorkoutPlan_Id(Long workoutPlanId);
}
