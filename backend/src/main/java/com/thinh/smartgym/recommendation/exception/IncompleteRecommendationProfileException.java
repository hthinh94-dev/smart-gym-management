package com.thinh.smartgym.recommendation.exception;

import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class IncompleteRecommendationProfileException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public IncompleteRecommendationProfileException(Collection<String> fields) {
        super(
                ErrorCode.VALIDATION_ERROR,
                "Hồ sơ thể trạng và dinh dưỡng chưa đầy đủ để tạo gợi ý.",
                Map.of("fields", fields == null ? List.of() : List.copyOf(fields))
        );
    }
}
