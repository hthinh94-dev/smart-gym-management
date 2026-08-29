package com.thinh.smartgym.auth.service;

import com.thinh.smartgym.auth.dto.admin.RoleTransitionRequest;
import com.thinh.smartgym.auth.dto.admin.RoleTransitionResponse;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.auth.repository.RoleRepository;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.auth.repository.UserRoleRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoleTransitionService {
    private static final String ACTION = "ADMIN_MEMBER_TO_PT";
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final RoleTransitionAuditService auditService;
    private final Clock clock;

    @Transactional
    public RoleTransitionResponse promoteMemberToPt(AuthenticatedUserPrincipal actor,
                                                     Long targetUserId,
                                                     RoleTransitionRequest request) {
        Long actorId = actor == null ? null : actor.getId();
        User target = null;
        RoleName oldRole = null;
        try {
            validateActor(actor);
            if (targetUserId == null || targetUserId < 1) {
                throw validation("ID tài khoản không hợp lệ.", Map.of("field", "id"));
            }
            if (request == null || !"ROLE_PT".equals(request.targetRole())) {
                throw validation("Chỉ được chuyển Member thành ROLE_PT.",
                        Map.of("field", "targetRole", "allowed", "ROLE_PT"));
            }
            if (actorId.equals(targetUserId)) {
                throw validation("Admin không thể tự thay đổi vai trò của chính mình.",
                        Map.of("userId", targetUserId));
            }

            target = userRepository.findByIdForUpdate(targetUserId)
                    .orElseThrow(() -> validation("Không tìm thấy tài khoản người dùng.",
                            Map.of("userId", targetUserId)));
            oldRole = resolveExclusiveRole(target);
            if (target.getAccountStatus() != AccountStatus.ACTIVE) {
                throw validation("Không thể chuyển tài khoản LOCKED hoặc DISABLED.",
                        Map.of("userId", targetUserId, "accountStatus", target.getAccountStatus().name()));
            }
            if (oldRole != RoleName.ROLE_MEMBER) {
                throw validation("Chỉ tài khoản ROLE_MEMBER mới được chuyển thành ROLE_PT.",
                    Map.of("userId", targetUserId, "currentRole", oldRole.name()));
            }
            Role ptRole = roleRepository.findByName(RoleName.ROLE_PT)
                    .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
            if (userRoleRepository.existsByUserIdAndRoleName(targetUserId, RoleName.ROLE_PT)) {
                throw validation("Tài khoản đã là ROLE_PT.", Map.of("userId", targetUserId));
            }

            UserRole memberRole = userRoleRepository.findByUserIdAndRoleName(targetUserId, RoleName.ROLE_MEMBER)
                    .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
            userRoleRepository.delete(memberRole);
            target.getUserRoles().remove(memberRole);
            target.attachUserRole(new UserRole(target, ptRole));
            target.setRoleVersion((target.getRoleVersion() == null ? 0L : target.getRoleVersion()) + 1L);
            userRepository.saveAndFlush(target);
            Instant updatedAt = Instant.now(clock);
            auditService.recordSuccess(actorId, target.getId(), target.getEmail(), RoleName.ROLE_MEMBER.name(),
                    RoleName.ROLE_PT.name(), ACTION);
            return new RoleTransitionResponse(target.getId(), target.getEmail(),
                    RoleName.ROLE_MEMBER.name(), RoleName.ROLE_PT.name(), actorId, updatedAt, "SUCCESS");
        } catch (BusinessException exception) {
            auditService.recordFailure(actorId, target == null ? targetUserId : target.getId(),
                    target == null ? null : target.getEmail(), oldRole == null ? null : oldRole.name(), "ROLE_PT", ACTION,
                    exception.getMessage());
            throw exception;
        } catch (RuntimeException exception) {
            auditService.recordFailure(actorId, target == null ? targetUserId : target.getId(),
                    target == null ? null : target.getEmail(), oldRole == null ? null : oldRole.name(), "ROLE_PT", ACTION,
                    "Transaction rollback: " + exception.getClass().getSimpleName());
            throw exception;
        }
    }

    private void validateActor(AuthenticatedUserPrincipal actor) {
        if (actor == null || actor.getId() == null
                || actor.getAuthorities().stream().noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        accountStatusGuard.validateAccountStatusByUserId(actor.getId());
    }

    private RoleName resolveExclusiveRole(User user) {
        if (userRoleRepository.existsByUserIdAndRoleName(user.getId(), RoleName.ROLE_ADMIN)) return RoleName.ROLE_ADMIN;
        if (userRoleRepository.existsByUserIdAndRoleName(user.getId(), RoleName.ROLE_PT)) return RoleName.ROLE_PT;
        if (userRoleRepository.existsByUserIdAndRoleName(user.getId(), RoleName.ROLE_MEMBER)) return RoleName.ROLE_MEMBER;
        throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
    }

    private BusinessException validation(String message, Map<String, ?> details) {
        return new BusinessException(ErrorCode.VALIDATION_ERROR, message, details);
    }
}
