package com.thinh.smartgym.membership.assignment.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.auth.repository.UserRoleRepository;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.assignment.dto.CreatePtMemberAssignmentRequest;
import com.thinh.smartgym.membership.assignment.dto.PtMemberAssignmentResponse;
import com.thinh.smartgym.membership.assignment.entity.PtMemberAssignment;
import com.thinh.smartgym.membership.assignment.repository.PtMemberAssignmentRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.service.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PtMemberAssignmentService {

    private final PtMemberAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;
    private final NotificationEventPublisher notificationPublisher;

    @Transactional
    public PtMemberAssignmentResponse assign(AuthenticatedUserPrincipal admin,
                                             CreatePtMemberAssignmentRequest request) {
        validateAdmin(admin);
        if (request == null || request.ptUserId() == null || request.memberUserId() == null
                || request.ptUserId() <= 0 || request.memberUserId() <= 0
                || request.ptUserId().equals(request.memberUserId())) {
            throw validation("ptUserId và memberUserId phải hợp lệ và khác nhau", Map.of());
        }
        User pt = requireRole(request.ptUserId(), RoleName.ROLE_PT, "ptUserId");
        User member = requireRole(request.memberUserId(), RoleName.ROLE_MEMBER, "memberUserId");
        Instant now = Instant.now(clock);
        PtMemberAssignment assignment = assignmentRepository
                .findPairForUpdate(pt.getId(), member.getId())
                .map(existing -> {
                    if (existing.isActive()) {
                        throw validation("PT đã được phân công cho Member này",
                                Map.of("assignmentId", existing.getId()));
                    }
                    existing.activate(now);
                    return existing;
                })
                .orElseGet(() -> new PtMemberAssignment(pt, member, now));
        try {
            PtMemberAssignment saved = assignmentRepository.saveAndFlush(assignment);
            publishAssignment(saved, NotificationType.PT_ASSIGNED, "PT đã được phân công", admin.getId());
            return PtMemberAssignmentResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            throw validation("PT đã được phân công cho Member này",
                    Map.of("ptUserId", pt.getId(), "memberUserId", member.getId()));
        }
    }

    @Transactional
    public PtMemberAssignmentResponse unassign(AuthenticatedUserPrincipal admin, Long assignmentId) {
        validateAdmin(admin);
        PtMemberAssignment assignment = assignmentRepository.findByIdForUpdate(assignmentId)
                .orElseThrow(() -> validation("Không tìm thấy phân công PT", Map.of("assignmentId", assignmentId)));
        if (!assignment.isActive()) {
            throw validation("Phân công PT đã ngừng hoạt động", Map.of("assignmentId", assignmentId));
        }
        assignment.deactivate();
        PtMemberAssignment saved = assignmentRepository.saveAndFlush(assignment);
        publishAssignment(saved, NotificationType.PT_UNASSIGNED, "Phân công PT đã kết thúc", admin.getId());
        return PtMemberAssignmentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<PtMemberAssignmentResponse> list(AuthenticatedUserPrincipal admin) {
        validateAdmin(admin);
        return assignmentRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(PtMemberAssignmentResponse::from).toList();
    }

    private User requireRole(Long userId, RoleName role, String field) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> validation("Không tìm thấy tài khoản", Map.of("field", field, "userId", userId)));
        if (!userRoleRepository.existsByUserIdAndRoleName(userId, role)) {
            throw validation("Tài khoản không có vai trò yêu cầu",
                    Map.of("field", field, "userId", userId, "expectedRole", role.name()));
        }
        return user;
    }

    private void validateAdmin(AuthenticatedUserPrincipal admin) {
        if (admin == null || admin.getId() == null || admin.getAuthorities().stream()
                .noneMatch(authority -> RoleName.ROLE_ADMIN.name().equals(authority.getAuthority()))) {
            throw new AccessDeniedException("ROLE_ADMIN is required");
        }
        accountStatusGuard.validateAccountStatusByUserId(admin.getId());
    }

    private BusinessException validation(String message, Map<String, ?> details) {
        return new BusinessException(ErrorCode.VALIDATION_ERROR,
                details.isEmpty() ? Map.of("reason", message) : details);
    }

    private void publishAssignment(PtMemberAssignment assignment, NotificationType type, String title,
                                   Long actorAdminId) {
        String action = type == NotificationType.PT_ASSIGNED ? "assigned" : "unassigned";
        notificationPublisher.publish(assignment.getPt().getId(), type, title,
                "Phân công với hội viên " + assignment.getMember().getFullName() + " đã được cập nhật.",
                "/pt/subscriptions/expiring", "pt-" + action + ":" + assignment.getId()
                        + ":recipient:" + assignment.getPt().getId());
        notificationPublisher.publish(assignment.getMember().getId(), type, title,
                "Thông tin huấn luyện viên phụ trách của bạn đã được cập nhật.",
                "/member", "pt-" + action + ":" + assignment.getId()
                        + ":recipient:" + assignment.getMember().getId());
        notificationPublisher.publish(actorAdminId, type, title,
                "Phân công giữa PT " + assignment.getPt().getFullName() + " và hội viên "
                        + assignment.getMember().getFullName() + " đã được cập nhật.",
                "/admin/pt-assignments", "pt-" + action + ":" + assignment.getId()
                        + ":recipient:" + actorAdminId);
    }
}
