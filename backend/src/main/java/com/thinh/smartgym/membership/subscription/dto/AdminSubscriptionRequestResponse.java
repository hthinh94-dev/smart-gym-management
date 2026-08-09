package com.thinh.smartgym.membership.subscription.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;

import java.time.Instant;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AdminSubscriptionRequestResponse(
        Long requestId,
        SubscriptionRequestType requestType,
        Long memberId,
        String memberName,
        String memberEmail,
        Long subscriptionId,
        Long packageId,
        String packageName,
        String status,
        Instant requestedAt,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate previousEndDate,
        LocalDate newEndDate
) {
    public static AdminSubscriptionRequestResponse newSubscription(
            com.thinh.smartgym.membership.subscription.entity.MemberSubscription subscription) {
        return new AdminSubscriptionRequestResponse(subscription.getId(), SubscriptionRequestType.NEW_SUBSCRIPTION,
                subscription.getMember().getId(), subscription.getMember().getFullName(), subscription.getMember().getEmail(),
                subscription.getId(), subscription.getMembershipPackage().getId(), subscription.getPackageNameSnapshot(),
                subscription.getStatus().name(), subscription.getCreatedAt(), subscription.getStartDate(),
                subscription.getEndDate(), null, null);
    }

    public static AdminSubscriptionRequestResponse renewal(
            com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest request) {
        return new AdminSubscriptionRequestResponse(request.getId(), SubscriptionRequestType.RENEWAL,
                request.getMember().getId(), request.getMember().getFullName(), request.getMember().getEmail(),
                request.getActiveSubscription().getId(), request.getMembershipPackage().getId(),
                request.getMembershipPackage().getName(), request.getStatus().name(), request.getCreatedAt(),
                request.getActiveSubscription().getStartDate(), request.getActiveSubscription().getEndDate(),
                request.getPreviousEndDate(), request.getNewEndDate());
    }
}
