package com.thinh.smartgym.recommendation.ai.prompt;

import java.util.Locale;

public class RecommendationInputSanitizer {

    private static final int MAX_TEXT_LENGTH = 500;

    public String sanitize(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", "").trim();
        return sanitized.substring(0, Math.min(sanitized.length(), MAX_TEXT_LENGTH));
    }

    public String normalizeFood(String value) {
        return sanitize(value).toLowerCase(Locale.ROOT);
    }
}
