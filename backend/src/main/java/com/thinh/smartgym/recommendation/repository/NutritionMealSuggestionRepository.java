package com.thinh.smartgym.recommendation.repository;

import com.thinh.smartgym.recommendation.entity.NutritionMealSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NutritionMealSuggestionRepository extends JpaRepository<NutritionMealSuggestion, Long> {
}
