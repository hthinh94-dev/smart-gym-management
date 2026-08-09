package com.thinh.smartgym.membership.subscription.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApprovalResponse(
        Long subscriptionId,
        Long memberId,
        Long packageId,
        String packageName,
        String status,
        SubscriptionRequestType requestType,
        Long renewalRequestId,
        String renewalRequestStatus,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate previousEndDate,
        LocalDate newEndDate,
        String approvedBy,
        Instant approvedAt
) {
}
