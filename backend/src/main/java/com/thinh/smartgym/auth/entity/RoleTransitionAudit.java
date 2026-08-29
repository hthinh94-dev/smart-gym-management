package com.thinh.smartgym.auth.entity;

import com.thinh.smartgym.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "role_transition_audits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoleTransitionAudit extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long actorUserId;
    private Long targetUserId;
    @Column(length = 150) private String targetEmail;
    @Column(length = 50) private String oldRole;
    @Column(length = 50) private String newRole;
    @Column(nullable = false, length = 80) private String action;
    @Column(nullable = false, length = 20) private String result;
    @Column(length = 500) private String failureReason;

    public RoleTransitionAudit(Long actorUserId, Long targetUserId, String targetEmail,
                               String oldRole, String newRole, String action,
                               String result, String failureReason) {
        this.actorUserId = actorUserId;
        this.targetUserId = targetUserId;
        this.targetEmail = targetEmail;
        this.oldRole = oldRole;
        this.newRole = newRole;
        this.action = action;
        this.result = result;
        this.failureReason = failureReason;
    }
}
