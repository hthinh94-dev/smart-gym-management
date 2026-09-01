package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.persistence.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "workout_plans", uniqueConstraints = {
        @UniqueConstraint(name = "uk_workout_plans_one_active", columnNames = "active_member_key")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutPlan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    @Column(name = "plan_name", nullable = false, length = 150)
    private String planName;

    @Column(name = "split_model", nullable = false, length = 100)
    private String splitModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal", nullable = false, length = 20)
    private FitnessGoal goal;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WorkoutPlanStatus status = WorkoutPlanStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation_source", nullable = false, length = 30)
    private WorkoutPlanSource recommendationSource = WorkoutPlanSource.AI_GENERATED;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "active_member_key", insertable = false, updatable = false)
    private Long activeMemberKey;

    @OneToMany(mappedBy = "workoutPlan", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkoutDay> workoutDays = new LinkedHashSet<>();

    public WorkoutPlan(
            User member,
            String planName,
            String splitModel,
            FitnessGoal goal,
            String explanation,
            WorkoutPlanStatus status,
            WorkoutPlanSource recommendationSource,
            Instant activatedAt
    ) {
        this.member = Objects.requireNonNull(member);
        this.planName = Objects.requireNonNull(planName);
        this.splitModel = Objects.requireNonNull(splitModel);
        this.goal = requireWorkoutGoal(goal);
        this.explanation = explanation;
        this.status = Objects.requireNonNull(status);
        this.recommendationSource = Objects.requireNonNull(recommendationSource);
        this.activatedAt = activatedAt;
    }

    public void addWorkoutDay(WorkoutDay workoutDay) {
        Objects.requireNonNull(workoutDay);
        if (workoutDay.getWorkoutPlan() != this) {
            throw new IllegalArgumentException("WorkoutDay must belong to this WorkoutPlan");
        }
        workoutDays.add(workoutDay);
    }

    public void archive() {
        if (status != WorkoutPlanStatus.ACTIVE && status != WorkoutPlanStatus.DRAFT) {
            throw new IllegalStateException("Only a DRAFT or ACTIVE workout plan can be archived");
        }
        status = WorkoutPlanStatus.ARCHIVED;
    }

    public void activate(Instant activationTime) {
        if (status != WorkoutPlanStatus.DRAFT) {
            throw new IllegalStateException("Only a DRAFT workout plan can be activated");
        }
        status = WorkoutPlanStatus.ACTIVE;
        activatedAt = Objects.requireNonNull(activationTime, "activationTime is required");
    }

    private FitnessGoal requireWorkoutGoal(FitnessGoal value) {
        if (value != FitnessGoal.BULK && value != FitnessGoal.CUT && value != FitnessGoal.MAINTAIN) {
            throw new IllegalArgumentException("Workout plan goal must be BULK, CUT or MAINTAIN");
        }
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        WorkoutPlan other = (WorkoutPlan) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
