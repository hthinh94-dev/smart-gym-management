package com.thinh.smartgym.recommendation.entity;

import com.thinh.smartgym.common.persistence.BaseEntity;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "nutrition_meal_suggestions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_nutrition_meals_recommendation_order",
                columnNames = {"recommendation_id", "meal_order"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NutritionMealSuggestion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recommendation_id", nullable = false)
    private AiRecommendation recommendation;

    @Column(name = "meal_name", nullable = false, length = 100)
    private String mealName;

    @Column(name = "time_suggest", nullable = false, length = 5, columnDefinition = "CHAR(5)")
    private String timeSuggest;

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(name = "foods_list", nullable = false, columnDefinition = "json")
    private String foodsList;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "meal_order", nullable = false)
    private Byte mealOrder;

    public NutritionMealSuggestion(
            AiRecommendation recommendation,
            String mealName,
            String timeSuggest,
            String foodsList,
            String description,
            Integer mealOrder
    ) {
        this.recommendation = Objects.requireNonNull(recommendation);
        this.mealName = Objects.requireNonNull(mealName);
        this.timeSuggest = Objects.requireNonNull(timeSuggest);
        this.foodsList = Objects.requireNonNull(foodsList);
        this.description = description;
        if (mealOrder == null || mealOrder < 1 || mealOrder > Byte.MAX_VALUE) {
            throw new IllegalArgumentException("mealOrder must be positive");
        }
        this.mealOrder = mealOrder.byteValue();
    }
}
