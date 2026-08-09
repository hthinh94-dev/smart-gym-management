package com.thinh.smartgym.membership.subscription.dto;

import jakarta.validation.constraints.NotNull;

public record ApproveSubscriptionRequest(
        @NotNull(message = "requestType là bắt buộc")
        SubscriptionRequestType requestType
) {
}
