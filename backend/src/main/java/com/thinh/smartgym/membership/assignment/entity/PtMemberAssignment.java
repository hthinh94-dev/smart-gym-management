package com.thinh.smartgym.membership.assignment.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "pt_member_assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_pt_member_assignments_pair",
                columnNames = {"pt_user_id", "member_user_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PtMemberAssignment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pt_user_id", nullable = false)
    private User pt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_user_id", nullable = false)
    private User member;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    public PtMemberAssignment(User pt, User member, Instant assignedAt) {
        this.pt = Objects.requireNonNull(pt, "pt is required");
        this.member = Objects.requireNonNull(member, "member is required");
        this.assignedAt = Objects.requireNonNull(assignedAt, "assignedAt is required");
        this.active = true;
    }

    public void activate(Instant assignedAt) {
        this.assignedAt = Objects.requireNonNull(assignedAt, "assignedAt is required");
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
