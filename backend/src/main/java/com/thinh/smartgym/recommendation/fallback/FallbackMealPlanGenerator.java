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
                    "Thực đơn mẫu được lọc theo hồ sơ dinh dưỡng của bạn."
            ));
        }
        return new AiRecommendationResponse.NutritionPlan(meals);
    }

    private List<String[]> templates(DietaryPreference preference) {
        if (preference == DietaryPreference.VEGAN) {
            return List.of(
                    new String[]{"Bữa sáng", "yến mạch|chuối|hạt chia"},
                    new String[]{"Bữa trưa", "đậu phụ|cơm gạo lứt|rau xanh"},
                    new String[]{"Bữa phụ", "táo|hạt điều"},
                    new String[]{"Bữa tối", "đậu lăng|khoai lang|salad"}
            );
        }
        if (preference == DietaryPreference.VEGETARIAN) {
            return List.of(
                    new String[]{"Bữa sáng", "trứng luộc|yến mạch|chuối"},
                    new String[]{"Bữa trưa", "đậu phụ|cơm gạo lứt|rau xanh"},
                    new String[]{"Bữa phụ", "sữa chua|táo"},
                    new String[]{"Bữa tối", "trứng|khoai lang|salad"}
            );
        }
        return List.of(
                new String[]{"Bữa sáng", "trứng luộc|yến mạch|chuối"},
                new String[]{"Bữa trưa", "ức gà|cơm gạo lứt|rau xanh"},
                new String[]{"Bữa phụ", "sữa chua|táo"},
                new String[]{"Bữa tối", "cá hồi|khoai lang|salad"}
        );
    }

    private boolean blocked(MemberProfile profile, String food) {
        String normalizedFood = food.toLowerCase(Locale.ROOT);
        return profile.getFoodAllergies().stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(normalizedFood::contains)
                || profile.getExcludedFoods().stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .anyMatch(normalizedFood::contains);
    }

    private String timeFor(int index, Byte mealsPerDay) {
        int minutes = 7 * 60 + (int) Math.round((13 * 60.0 / mealsPerDay) * index);
        minutes = minutes % (24 * 60);
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
