package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.common.persistence.BaseEntity;
import com.thinh.smartgym.exercise.entity.Exercise;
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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "workout_plan_exercises", uniqueConstraints = {
        @UniqueConstraint(name = "uk_workout_plan_exercises_day_order",
                columnNames = {"workout_day_id", "exercise_order"}),
        @UniqueConstraint(name = "uk_workout_plan_exercises_day_exercise",
                columnNames = {"workout_day_id", "exercise_id"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutPlanExercise extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_day_id", nullable = false)
    private WorkoutDay workoutDay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Min(1)
    @Column(name = "exercise_order", nullable = false)
    private Short exerciseOrder;

    @Min(1)
    @Max(5)
    @Column(name = "planned_sets", nullable = false)
    private Byte plannedSets;

    @Min(1)
    @Max(30)
    @Column(name = "planned_reps", nullable = false)
    private Short plannedReps;

    @DecimalMin("6.0")
    @DecimalMax("9.0")
    @Column(name = "planned_rpe", nullable = false, precision = 3, scale = 1)
    private BigDecimal plannedRpe;

    @Min(30)
    @Max(300)
    @Column(name = "rest_seconds", nullable = false)
    private Short restSeconds;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public WorkoutPlanExercise(
            WorkoutDay workoutDay,
            Exercise exercise,
            Integer exerciseOrder,
            Integer plannedSets,
            Integer plannedReps,
            BigDecimal plannedRpe,
            Integer restSeconds,
            String notes
    ) {
        this.workoutDay = Objects.requireNonNull(workoutDay);
        this.exercise = Objects.requireNonNull(exercise);
        this.exerciseOrder = requireRange("exerciseOrder", exerciseOrder, 1, Short.MAX_VALUE).shortValue();
        this.plannedSets = requireRange("plannedSets", plannedSets, 1, 5).byteValue();
        this.plannedReps = requireRange("plannedReps", plannedReps, 1, 30).shortValue();
        if (plannedRpe == null || plannedRpe.compareTo(new BigDecimal("6.0")) < 0
                || plannedRpe.compareTo(new BigDecimal("9.0")) > 0) {
            throw new IllegalArgumentException("plannedRpe must be between 6.0 and 9.0");
        }
        this.plannedRpe = plannedRpe;
        this.restSeconds = requireRange("restSeconds", restSeconds, 30, 300).shortValue();
        this.notes = notes;
    }

    public void update(Exercise exercise, Integer plannedSets, Integer plannedReps,
                       BigDecimal plannedRpe, Integer restSeconds, String notes) {
        this.exercise = Objects.requireNonNull(exercise);
        this.plannedSets = requireRange("plannedSets", plannedSets, 1, 5).byteValue();
        this.plannedReps = requireRange("plannedReps", plannedReps, 1, 30).shortValue();
        if (plannedRpe == null || plannedRpe.compareTo(new BigDecimal("6.0")) < 0
                || plannedRpe.compareTo(new BigDecimal("9.0")) > 0) {
            throw new IllegalArgumentException("plannedRpe must be between 6.0 and 9.0");
        }
        this.plannedRpe = plannedRpe;
        this.restSeconds = requireRange("restSeconds", restSeconds, 30, 300).shortValue();
        this.notes = notes;
    }

    private Integer requireRange(String field, Integer value, int min, int max) {
        if (value == null || value < min || value > max) {
            throw new IllegalArgumentException(field + " is outside the allowed range");
        }
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        WorkoutPlanExercise other = (WorkoutPlanExercise) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
