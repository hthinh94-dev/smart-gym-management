package com.thinh.smartgym.workout.log.repository;

import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {
    boolean existsByWorkoutPlanExercise_Id(Long workoutPlanExerciseId);
    @EntityGraph(attributePaths = "exercise")
    @Query("""
            SELECT log FROM WorkoutLog log
            WHERE log.member.id = :memberId
              AND (:startDate IS NULL OR log.logDate >= :startDate)
              AND (:endDate IS NULL OR log.logDate <= :endDate)
              AND (:exerciseId IS NULL OR log.exercise.id = :exerciseId)
            ORDER BY log.logDate DESC, log.id DESC
            """)
    Page<WorkoutLog> findHistory(@Param("memberId") Long memberId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate,
                                 @Param("exerciseId") Long exerciseId,
                                 Pageable pageable);

    @EntityGraph(attributePaths = "exercise")
    @Query("SELECT log FROM WorkoutLog log WHERE log.member.id = :memberId AND log.exercise.id = :exerciseId ORDER BY log.logDate ASC, log.id ASC")
    List<WorkoutLog> findExerciseHistory(@Param("memberId") Long memberId, @Param("exerciseId") Long exerciseId);

    @EntityGraph(attributePaths = "exercise")
    @Query("""
            SELECT log FROM WorkoutLog log
            WHERE log.member.id = :memberId
              AND (:startDate IS NULL OR log.logDate >= :startDate)
              AND (:endDate IS NULL OR log.logDate <= :endDate)
            ORDER BY log.logDate ASC, log.id ASC
            """)
    List<WorkoutLog> findForAnalytics(@Param("memberId") Long memberId,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    @Query("SELECT log FROM WorkoutLog log WHERE log.member.id = :memberId AND log.logDate = :logDate AND log.exercise.id = :exerciseId")
    Optional<WorkoutLog> findByMemberDateExercise(@Param("memberId") Long memberId,
                                                   @Param("logDate") LocalDate logDate,
                                                   @Param("exerciseId") Long exerciseId);
}
