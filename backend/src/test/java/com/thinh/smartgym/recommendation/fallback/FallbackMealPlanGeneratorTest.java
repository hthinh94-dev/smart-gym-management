package com.thinh.smartgym.recommendation.fallback;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.member.entity.MemberProfile;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FallbackMealPlanGeneratorTest {

    private final FallbackMealPlanGenerator generator = new FallbackMealPlanGenerator();

    @Test
    void generate_veganProfile_returnsRequestedMealCountWithoutAnimalFoods() {
        MemberProfile profile = profile(DietaryPreference.VEGAN, 4, Set.of(), Set.of());

        var result = generator.generate(profile);

        assertThat(result).isNotNull();
        assertThat(result.mealStructure()).hasSize(4);
        assertThat(result.mealStructure())
                .flatExtracting(meal -> meal.foods())
                .noneMatch(food -> containsAny(food.toLowerCase(),
                        "trứng", "sữa", "thịt", "gà", "cá"));
        assertThat(result.mealStructure()).flatExtracting(meal -> meal.foods())
                .allMatch(food -> food.matches("(?iu)^.+\\s-\\s\\d+(?:[.,]\\d+)?\\s*(g|ml)$"));
    }

    @Test
    void generate_allergyConflictsWithTemplate_returnsUnavailable() {
        MemberProfile profile = profile(
                DietaryPreference.OMNIVORE, 3, Set.of("trứng"), Set.of());

        assertThat(generator.generate(profile)).isNull();
    }

    @Test
    void generate_excludedFoodConflictsWithTemplate_returnsUnavailable() {
        MemberProfile profile = profile(
                DietaryPreference.VEGETARIAN, 3, Set.of(), Set.of("đậu phụ"));

        assertThat(generator.generate(profile)).isNull();
    }

    private MemberProfile profile(
            DietaryPreference preference,
            int mealsPerDay,
            Set<String> allergies,
            Set<String> excludedFoods
    ) {
        MemberProfile profile = mock(MemberProfile.class);
        when(profile.getDietaryPreference()).thenReturn(preference);
        when(profile.getMealsPerDay()).thenReturn((byte) mealsPerDay);
        when(profile.getFoodAllergies()).thenReturn(allergies);
        when(profile.getExcludedFoods()).thenReturn(excludedFoods);
        return profile;
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) {
            if (value.contains(term)) {
                return true;
            }
        }
        return false;
    }
}
