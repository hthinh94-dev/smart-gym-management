package com.thinh.smartgym.recommendation.ai.prompt;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationInputSanitizerTest {

    private final RecommendationInputSanitizer sanitizer = new RecommendationInputSanitizer();

    @Test
    void removesControlCharactersAndTruncatesLongInput() {
        String input = "  allergy\u0000\n" + "x".repeat(600);

        String result = sanitizer.sanitize(input);

        assertThat(result).doesNotContain("\u0000").hasSize(500).startsWith("allergy");
    }

    @Test
    void normalizeFoodTrimsAndLowercases() {
        assertThat(sanitizer.normalizeFood("  Chicken Breast  ")).isEqualTo("chicken breast");
    }

    @Test
    void sanitizeCollection_removesEmptyItemsControlsDuplicatesAndHonorsLimits() {
        assertThat(sanitizer.sanitizeCollection(
                java.util.List.of("", "  Peanut\u0000 ", "Peanut", "Milk", "Egg"), 2, 50))
                .containsExactly("Peanut", "Milk");
    }
}
