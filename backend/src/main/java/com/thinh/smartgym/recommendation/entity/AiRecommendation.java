package com.thinh.smartgym.recommendation.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.persistence.BaseEntity;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "ai_recommendations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ai_recommendations_workout_plan", columnNames = "workout_plan_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiRecommendation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_plan_id", nullable = false, unique = true)
    private WorkoutPlan workoutPlan;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation_source", nullable = false, length = 30)
    private WorkoutPlanSource recommendationSource;

    @Column(name = "validation_status", nullable = false, length = 30)
    private String validationStatus;

    @Column(name = "warning_code", length = 50)
    private String warningCode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "calculated_targets", nullable = false, columnDefinition = "json")
    private String calculatedTargets;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_suggestion", nullable = false, columnDefinition = "json")
    private String aiSuggestion;

    @OneToMany(mappedBy = "recommendation", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<NutritionMealSuggestion> mealSuggestions = new LinkedHashSet<>();

    public AiRecommendation(
            User member,
            WorkoutPlan workoutPlan,
            WorkoutPlanSource recommendationSource,
            String validationStatus,
            String warningCode,
            String calculatedTargets,
            String aiSuggestion
    ) {
        this.member = Objects.requireNonNull(member);
        this.workoutPlan = Objects.requireNonNull(workoutPlan);
        this.recommendationSource = Objects.requireNonNull(recommendationSource);
        this.validationStatus = Objects.requireNonNull(validationStatus);
        this.warningCode = warningCode;
        this.calculatedTargets = Objects.requireNonNull(calculatedTargets);
        this.aiSuggestion = Objects.requireNonNull(aiSuggestion);
    }

    public void addMealSuggestion(NutritionMealSuggestion mealSuggestion) {
        Objects.requireNonNull(mealSuggestion);
        if (mealSuggestion.getRecommendation() != this) {
            throw new IllegalArgumentException("Meal suggestion must belong to this recommendation");
        }
        mealSuggestions.add(mealSuggestion);
    }
}
