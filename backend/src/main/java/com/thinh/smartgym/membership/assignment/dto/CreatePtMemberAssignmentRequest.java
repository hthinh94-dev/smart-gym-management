package com.thinh.smartgym.membership.assignment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePtMemberAssignmentRequest(
        @NotNull @Positive Long ptUserId,
        @NotNull @Positive Long memberUserId
) {
}
