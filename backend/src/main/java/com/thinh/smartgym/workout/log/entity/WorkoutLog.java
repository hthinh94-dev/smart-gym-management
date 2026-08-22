package com.thinh.smartgym.workout.log.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.persistence.BaseEntity;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "workout_logs", uniqueConstraints = @UniqueConstraint(
        name = "uk_workout_logs_member_date_exercise",
        columnNames = {"member_id", "log_date", "exercise_id"}
))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_session_id", nullable = false)
    private WorkoutSession workoutSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_plan_exercise_id", nullable = false)
    private WorkoutPlanExercise workoutPlanExercise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Min(1) @Max(10)
    @Column(name = "actual_sets", nullable = false)
    private Byte actualSets;

    @Min(1) @Max(100)
    @Column(name = "actual_reps", nullable = false)
    private Short actualReps;

    @DecimalMin("1.0") @jakarta.validation.constraints.DecimalMax("10.0")
    @Column(name = "actual_rpe", nullable = false, precision = 3, scale = 1)
    private BigDecimal actualRpe;

    @DecimalMin("0.0")
    @Column(name = "weight_used_kg", nullable = false, precision = 7, scale = 2)
    private BigDecimal weightUsedKg;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public WorkoutLog(WorkoutSession workoutSession, User member, LocalDate logDate,
                      WorkoutPlanExercise workoutPlanExercise, Exercise exercise,
                      Integer actualSets, Integer actualReps, BigDecimal actualRpe,
                      BigDecimal weightUsedKg, String notes) {
        this.workoutSession = Objects.requireNonNull(workoutSession);
        this.member = Objects.requireNonNull(member);
        this.logDate = Objects.requireNonNull(logDate);
        this.workoutPlanExercise = Objects.requireNonNull(workoutPlanExercise);
        this.exercise = Objects.requireNonNull(exercise);
        this.actualSets = requireRange("actualSets", actualSets, 1, 10).byteValue();
        this.actualReps = requireRange("actualReps", actualReps, 1, 100).shortValue();
        if (actualRpe == null || actualRpe.compareTo(new BigDecimal("1.0")) < 0
                || actualRpe.compareTo(new BigDecimal("10.0")) > 0) {
            throw new IllegalArgumentException("actualRpe must be between 1.0 and 10.0");
        }
        if (weightUsedKg == null || weightUsedKg.signum() < 0) {
            throw new IllegalArgumentException("weightUsedKg must be greater than or equal to zero");
        }
        this.actualRpe = actualRpe;
        this.weightUsedKg = weightUsedKg;
        this.notes = notes;
    }

    public void update(Integer actualSets, Integer actualReps, BigDecimal actualRpe,
                       BigDecimal weightUsedKg, String notes) {
        this.actualSets = requireRange("actualSets", actualSets, 1, 10).byteValue();
        this.actualReps = requireRange("actualReps", actualReps, 1, 100).shortValue();
        if (actualRpe == null || actualRpe.compareTo(new BigDecimal("1.0")) < 0
                || actualRpe.compareTo(new BigDecimal("10.0")) > 0) {
            throw new IllegalArgumentException("actualRpe must be between 1.0 and 10.0");
        }
        if (weightUsedKg == null || weightUsedKg.signum() < 0) {
            throw new IllegalArgumentException("weightUsedKg must be greater than or equal to zero");
        }
        this.actualRpe = actualRpe;
        this.weightUsedKg = weightUsedKg;
        this.notes = notes;
    }

    private Integer requireRange(String field, Integer value, int min, int max) {
        if (value == null || value < min || value > max) {
            throw new IllegalArgumentException(field + " is outside the allowed range");
        }
        return value;
    }

    @Override public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        WorkoutLog other = (WorkoutLog) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override public int hashCode() { return Hibernate.getClass(this).hashCode(); }
}
