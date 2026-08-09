package com.thinh.smartgym.membership.subscription.dto;

import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;

import java.time.Instant;

public record RenewalRequestResponse(
        Long renewalRequestId,
        RenewalRequestStatus renewalRequestStatus,
        Long activeSubscriptionId,
        Long memberId,
        Long packageId,
        Instant requestedAt
) {
}
