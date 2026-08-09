package com.thinh.smartgym.membership.subscription.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateRenewalRequest(
        @NotNull(message = "packageId là bắt buộc")
        @Positive(message = "packageId phải lớn hơn 0")
        Long packageId
) {
}
