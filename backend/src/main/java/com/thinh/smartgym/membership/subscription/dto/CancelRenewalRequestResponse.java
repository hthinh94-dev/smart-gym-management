package com.thinh.smartgym.membership.subscription.dto;

import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;

import java.time.Instant;

public record CancelRenewalRequestResponse(
        Long renewalRequestId,
        RenewalRequestStatus status,
        Long activeSubscriptionId,
        String cancelledBy,
        Instant cancelledAt
) {
}
