package com.thinh.smartgym.workout.log.repository;

import com.thinh.smartgym.workout.log.entity.WorkoutSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT session FROM WorkoutSession session WHERE session.member.id = :memberId AND session.sessionDate = :sessionDate")
    Optional<WorkoutSession> findForUpdate(@Param("memberId") Long memberId, @Param("sessionDate") LocalDate sessionDate);
}
