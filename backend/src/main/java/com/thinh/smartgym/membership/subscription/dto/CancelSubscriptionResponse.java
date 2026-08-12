package com.thinh.smartgym.membership.subscription.dto;

import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;

import java.time.Instant;

public record CancelSubscriptionResponse(
        Long subscriptionId,
        SubscriptionStatus status,
        String cancelledBy,
        Instant cancelledAt
) {
}
