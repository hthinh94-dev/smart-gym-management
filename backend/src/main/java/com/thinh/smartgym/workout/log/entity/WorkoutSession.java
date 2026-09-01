package com.thinh.smartgym.workout.log.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.persistence.BaseEntity;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "workout_sessions", uniqueConstraints = @UniqueConstraint(
        name = "uk_workout_sessions_member_date", columnNames = {"member_id", "session_date"}
))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_day_id", nullable = false)
    private WorkoutDay workoutDay;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "workoutSession", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkoutLog> logs = new LinkedHashSet<>();

    public WorkoutSession(User member, WorkoutDay workoutDay, LocalDate sessionDate) {
        this.member = Objects.requireNonNull(member);
        this.workoutDay = Objects.requireNonNull(workoutDay);
        this.sessionDate = Objects.requireNonNull(sessionDate);
    }

    public void addLog(WorkoutLog log) {
        Objects.requireNonNull(log);
        if (log.getWorkoutSession() != this) {
            throw new IllegalArgumentException("WorkoutLog must belong to this WorkoutSession");
        }
        logs.add(log);
    }
}
