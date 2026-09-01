package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.common.persistence.BaseEntity;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "workout_days", uniqueConstraints = {
        @UniqueConstraint(name = "uk_workout_days_plan_number", columnNames = {"workout_plan_id", "day_number"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutDay extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_plan_id", nullable = false)
    private WorkoutPlan workoutPlan;

    @Min(1)
    @Max(7)
    @Column(name = "day_number", nullable = false)
    private Byte dayNumber;

    @Column(name = "day_name", nullable = false, length = 100)
    private String dayName;

    @Column(name = "focus", length = 150)
    private String focus;

    @OneToMany(mappedBy = "workoutDay", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkoutPlanExercise> planExercises = new LinkedHashSet<>();

    public WorkoutDay(WorkoutPlan workoutPlan, Integer dayNumber, String dayName, String focus) {
        this.workoutPlan = Objects.requireNonNull(workoutPlan);
        if (dayNumber == null || dayNumber < 1 || dayNumber > 7) {
            throw new IllegalArgumentException("dayNumber must be between 1 and 7");
        }
        this.dayNumber = dayNumber.byteValue();
        this.dayName = Objects.requireNonNull(dayName);
        this.focus = focus;
    }

    public void addPlanExercise(WorkoutPlanExercise planExercise) {
        Objects.requireNonNull(planExercise);
        if (planExercise.getWorkoutDay() != this) {
            throw new IllegalArgumentException("WorkoutPlanExercise must belong to this WorkoutDay");
        }
        planExercises.add(planExercise);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        WorkoutDay other = (WorkoutDay) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
