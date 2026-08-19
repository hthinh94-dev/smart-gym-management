package com.thinh.smartgym.recommendation.ai.prompt;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public class RecommendationInputSanitizer {

    private static final int DEFAULT_MAX_TEXT_LENGTH = 500;

    public String sanitize(String value) {
        return sanitize(value, DEFAULT_MAX_TEXT_LENGTH);
    }

    public String sanitize(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        int effectiveMaxLength = Math.max(0, maxLength);
        String sanitized = value.replaceAll("\\p{Cntrl}", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return sanitized.substring(0, Math.min(sanitized.length(), effectiveMaxLength));
    }

    public List<String> sanitizeCollection(Collection<String> values, int maxItems, int maxItemLength) {
        if (values == null || maxItems <= 0) {
            return List.of();
        }
        LinkedHashSet<String> sanitized = new LinkedHashSet<>();
        for (String value : values) {
            String item = sanitize(value, maxItemLength);
            if (!item.isEmpty()) {
                sanitized.add(item);
            }
            if (sanitized.size() == maxItems) {
                break;
            }
        }
        return List.copyOf(sanitized);
    }

    public String normalizeFood(String value) {
        return sanitize(value).toLowerCase(Locale.ROOT);
    }
}
