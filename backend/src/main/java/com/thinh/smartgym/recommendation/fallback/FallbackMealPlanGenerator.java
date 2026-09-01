package com.thinh.smartgym.recommendation.fallback;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class FallbackMealPlanGenerator {

    public AiRecommendationResponse.NutritionPlan generate(MemberProfile profile) {
        List<AiRecommendationResponse.MealSuggestion> meals = new ArrayList<>();
        List<String[]> templates = templates(profile.getDietaryPreference());
        for (int index = 0; index < profile.getMealsPerDay(); index++) {
            String[] template = templates.get(index % templates.size());
            List<String> foods = List.of(template[1].split("\\|"));
            if (foods.stream().anyMatch(food -> blocked(profile, food))) {
                return null;
            }
            meals.add(new AiRecommendationResponse.MealSuggestion(
                    template[0],
                    timeFor(index, profile.getMealsPerDay()),
                    foods,
                    "Specific fallback meal with measured portions."
            ));
        }
        return new AiRecommendationResponse.NutritionPlan(meals);
    }

    private List<String[]> templates(DietaryPreference preference) {
        if (preference == DietaryPreference.VEGAN) {
            return List.of(
                    new String[]{"Breakfast", "Oatmeal - 80 g|Banana - 120 g|Chia seeds - 15 g"},
                    new String[]{"Lunch", "Tofu - 180 g|Brown rice - 180 g|Green vegetables - 150 g"},
                    new String[]{"Snack", "Apple - 180 g|Cashews - 25 g"},
                    new String[]{"Dinner", "Lentils - 180 g|Sweet potato - 200 g|Salad - 150 g"}
            );
        }
        if (preference == DietaryPreference.VEGETARIAN) {
            return List.of(
                    new String[]{"Breakfast", "Boiled eggs - 100 g|Oatmeal - 70 g|Banana - 120 g"},
                    new String[]{"Lunch", "Tofu - 180 g|Brown rice - 180 g|Green vegetables - 150 g"},
                    new String[]{"Snack", "Yogurt - 150 g|Apple - 180 g"},
                    new String[]{"Dinner", "Eggs - 100 g|Sweet potato - 200 g|Salad - 150 g"}
            );
        }
        return List.of(
                new String[]{"Breakfast", "Boiled eggs - 100 g|Oatmeal - 70 g|Banana - 120 g"},
                new String[]{"Lunch", "Chicken breast - 180 g|Brown rice - 180 g|Green vegetables - 150 g"},
                new String[]{"Snack", "Yogurt - 150 g|Apple - 180 g"},
                new String[]{"Dinner", "Salmon - 160 g|Sweet potato - 200 g|Salad - 150 g"}
        );
    }

    private boolean blocked(MemberProfile profile, String food) {
        String normalizedFood = food.toLowerCase(Locale.ROOT);
        return profile.getFoodAllergies().stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(value -> containsBlockedTerm(normalizedFood, value))
                || profile.getExcludedFoods().stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(value -> containsBlockedTerm(normalizedFood, value));
    }

    private boolean containsBlockedTerm(String food, String blocked) {
        if (food.contains(blocked)) return true;
        return switch (blocked) {
            case "trứng" -> food.contains("egg");
            case "sữa" -> food.contains("milk") || food.contains("yogurt");
            case "thịt gà", "gà", "ức gà" -> food.contains("chicken");
            case "cá", "cá hồi" -> food.contains("fish") || food.contains("salmon");
            case "đậu phụ" -> food.contains("tofu");
            case "yến mạch" -> food.contains("oatmeal");
            case "chuối" -> food.contains("banana");
            default -> false;
        };
    }

    private String timeFor(int index, Byte mealsPerDay) {
        int minutes = 7 * 60 + (int) Math.round((13 * 60.0 / mealsPerDay) * index);
        minutes = minutes % (24 * 60);
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
