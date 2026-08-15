package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

    @Query("""
            SELECT DISTINCT plan
            FROM WorkoutPlan plan
            LEFT JOIN FETCH plan.workoutDays day
            LEFT JOIN FETCH day.planExercises planExercise
            LEFT JOIN FETCH planExercise.exercise exercise
            WHERE plan.member.id = :memberId
              AND plan.status = :status
            """)
    Optional<WorkoutPlan> findDetailedByMemberIdAndStatus(
            @Param("memberId") Long memberId,
            @Param("status") WorkoutPlanStatus status
    );
}
