package com.thinh.smartgym.membership.subscription.dto;

import com.thinh.smartgym.membership.subscription.repository.projection.ExpiringSubscriptionProjection;

import java.time.LocalDate;

public record ExpiringSubscriptionResponse(
        Long subscriptionId,
        Long memberId,
        String memberFullName,
        String memberEmail,
        String packageName,
        LocalDate startDate,
        LocalDate endDate,
        int daysRemaining,
        ExpiryLevel expiryLevel
) {
    public static ExpiringSubscriptionResponse from(ExpiringSubscriptionProjection projection) {
        int days = projection.getDaysRemaining();
        ExpiryLevel level = days <= 5 ? ExpiryLevel.URGENT
                : days <= 15 ? ExpiryLevel.EXPIRING_SOON : ExpiryLevel.EARLY_WARNING;
        return new ExpiringSubscriptionResponse(
                projection.getSubscriptionId(), projection.getMemberId(),
                projection.getMemberFullName(), projection.getMemberEmail(),
                projection.getPackageName(), projection.getStartDate(), projection.getEndDate(),
                days, level
        );
    }
}
