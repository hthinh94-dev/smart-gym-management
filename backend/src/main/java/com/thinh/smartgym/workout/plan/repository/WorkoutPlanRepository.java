package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.repository.projection.WorkoutPlanLockSnapshot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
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

    @Query("""
            SELECT new com.thinh.smartgym.workout.plan.repository.projection.WorkoutPlanLockSnapshot(
                plan.id, plan.status, plan.version
            )
            FROM WorkoutPlan plan
            WHERE plan.member.id = :memberId
            ORDER BY plan.id
            """)
    List<WorkoutPlanLockSnapshot> findLockSnapshotsByMemberId(@Param("memberId") Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT plan
            FROM WorkoutPlan plan
            WHERE plan.member.id = :memberId
            ORDER BY plan.id
            """)
    List<WorkoutPlan> findAllByMemberIdForUpdate(@Param("memberId") Long memberId);

    @Query("""
            SELECT DISTINCT plan
            FROM WorkoutPlan plan
            LEFT JOIN FETCH plan.workoutDays day
            LEFT JOIN FETCH day.planExercises planExercise
            WHERE plan.id = :planId
              AND plan.member.id = :memberId
            """)
    Optional<WorkoutPlan> findDetailedByIdAndMemberId(
            @Param("planId") Long planId,
            @Param("memberId") Long memberId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT plan FROM WorkoutPlan plan WHERE plan.id = :planId AND plan.member.id = :memberId")
    Optional<WorkoutPlan> findByIdAndMemberIdForUpdate(
            @Param("planId") Long planId,
            @Param("memberId") Long memberId
    );

    long countByMemberIdAndStatus(Long memberId, WorkoutPlanStatus status);

}
