package com.thinh.smartgym.membership.assignment.dto;

import com.thinh.smartgym.membership.assignment.entity.PtMemberAssignment;

import java.time.Instant;

public record PtMemberAssignmentResponse(
        Long id,
        Long ptUserId,
        String ptFullName,
        String ptEmail,
        Long memberUserId,
        String memberFullName,
        String memberEmail,
        boolean active,
        Instant assignedAt
) {
    public static PtMemberAssignmentResponse from(PtMemberAssignment assignment) {
        return new PtMemberAssignmentResponse(
                assignment.getId(),
                assignment.getPt().getId(), assignment.getPt().getFullName(), assignment.getPt().getEmail(),
                assignment.getMember().getId(), assignment.getMember().getFullName(), assignment.getMember().getEmail(),
                assignment.isActive(), assignment.getAssignedAt()
        );
    }
}
