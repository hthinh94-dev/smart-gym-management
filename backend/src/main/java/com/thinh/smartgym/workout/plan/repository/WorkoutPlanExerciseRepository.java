package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface WorkoutPlanExerciseRepository extends JpaRepository<WorkoutPlanExercise, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT detail FROM WorkoutPlanExercise detail
            JOIN FETCH detail.workoutDay day
            JOIN FETCH day.workoutPlan plan
            JOIN FETCH detail.exercise exercise
            WHERE detail.id = :detailId
              AND plan.id = :planId
              AND plan.member.id = :memberId
              AND plan.status IN (com.thinh.smartgym.common.enums.WorkoutPlanStatus.DRAFT,
                                  com.thinh.smartgym.common.enums.WorkoutPlanStatus.ACTIVE)
            """)
    Optional<WorkoutPlanExercise> findEditableOwnedDetailForUpdate(
            @Param("planId") Long planId,
            @Param("detailId") Long detailId,
            @Param("memberId") Long memberId
    );
    @Query("""
            SELECT detail FROM WorkoutPlanExercise detail
            JOIN FETCH detail.workoutDay day
            JOIN FETCH day.workoutPlan plan
            JOIN FETCH detail.exercise exercise
            WHERE detail.id = :detailId
              AND plan.member.id = :memberId
              AND plan.status = com.thinh.smartgym.common.enums.WorkoutPlanStatus.ACTIVE
            """)
    Optional<WorkoutPlanExercise> findActiveOwnedDetail(@Param("detailId") Long detailId,
                                                        @Param("memberId") Long memberId);
}
