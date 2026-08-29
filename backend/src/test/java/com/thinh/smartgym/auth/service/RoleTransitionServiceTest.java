package com.thinh.smartgym.auth.service;

import com.thinh.smartgym.auth.dto.admin.RoleTransitionRequest;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.auth.repository.RoleRepository;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.auth.repository.UserRoleRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleTransitionServiceTest {
    @Mock UserRepository userRepository;
    @Mock UserRoleRepository userRoleRepository;
    @Mock RoleRepository roleRepository;
    @Mock AccountStatusGuard accountStatusGuard;
    @Mock RoleTransitionAuditService auditService;

    private RoleTransitionService service;
    private AuthenticatedUserPrincipal admin;

    @BeforeEach
    void setUp() {
        service = new RoleTransitionService(userRepository, userRoleRepository, roleRepository,
                accountStatusGuard, auditService, Clock.fixed(Instant.parse("2026-08-25T08:00:00Z"), ZoneOffset.UTC));
        admin = principal(1L, "admin@smartgym.com", RoleName.ROLE_ADMIN, AccountStatus.ACTIVE);
    }

    @Test
    void promoteActiveMemberToPt_updatesOnlyRoleAndInvalidatesVersion() {
        User target = user(2L, "member@smartgym.com", RoleName.ROLE_MEMBER, AccountStatus.ACTIVE);
        UserRole memberRole = target.getUserRoles().iterator().next();
        Role ptRole = role(RoleName.ROLE_PT, 3L);
        when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(target));
        when(userRoleRepository.existsByUserIdAndRoleName(2L, RoleName.ROLE_ADMIN)).thenReturn(false);
        when(userRoleRepository.existsByUserIdAndRoleName(2L, RoleName.ROLE_PT)).thenReturn(false);
        when(userRoleRepository.existsByUserIdAndRoleName(2L, RoleName.ROLE_MEMBER)).thenReturn(true);
        when(userRoleRepository.findByUserIdAndRoleName(2L, RoleName.ROLE_MEMBER)).thenReturn(Optional.of(memberRole));
        when(roleRepository.findByName(RoleName.ROLE_PT)).thenReturn(Optional.of(ptRole));

        var response = service.promoteMemberToPt(admin, 2L, new RoleTransitionRequest("ROLE_PT"));

        assertThat(response.oldRole()).isEqualTo("ROLE_MEMBER");
        assertThat(response.newRole()).isEqualTo("ROLE_PT");
        assertThat(target.getRoleVersion()).isEqualTo(1L);
        verify(userRoleRepository).delete(memberRole);
        verify(userRepository).saveAndFlush(target);
        verify(auditService).recordSuccess(1L, 2L, "member@smartgym.com", "ROLE_MEMBER", "ROLE_PT",
                "ADMIN_MEMBER_TO_PT");
    }

    @Test
    void rejectsNonAdminActor() {
        assertThatThrownBy(() -> service.promoteMemberToPt(
                principal(2L, "member@smartgym.com", RoleName.ROLE_MEMBER, AccountStatus.ACTIVE),
                3L, new RoleTransitionRequest("ROLE_PT")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode().getCode())
                .isEqualTo("AUTH-002");
        verifyNoInteractions(userRepository);
    }

    @Test
    void rejectsSelfChange() {
        assertThatThrownBy(() -> service.promoteMemberToPt(admin, 1L, new RoleTransitionRequest("ROLE_PT")))
                .isInstanceOf(BusinessException.class);
        verify(userRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void rejectsLockedTarget() {
        User target = user(2L, "member@smartgym.com", RoleName.ROLE_MEMBER, AccountStatus.LOCKED);
        when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(target));
        assertThatThrownBy(() -> service.promoteMemberToPt(admin, 2L, new RoleTransitionRequest("ROLE_PT")))
                .isInstanceOf(BusinessException.class);
        verify(roleRepository, never()).findByName(any());
    }

    @Test
    void rejectsAdminAndPtTargets() {
        for (RoleName role : new RoleName[]{RoleName.ROLE_ADMIN, RoleName.ROLE_PT}) {
            User target = user(2L, "target@smartgym.com", role, AccountStatus.ACTIVE);
            when(userRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(target));
            when(userRoleRepository.existsByUserIdAndRoleName(2L, RoleName.ROLE_ADMIN)).thenReturn(role == RoleName.ROLE_ADMIN);
            lenient().when(userRoleRepository.existsByUserIdAndRoleName(2L, RoleName.ROLE_PT))
                    .thenReturn(role == RoleName.ROLE_PT);
            assertThatThrownBy(() -> service.promoteMemberToPt(admin, 2L, new RoleTransitionRequest("ROLE_PT")))
                    .isInstanceOf(BusinessException.class);
        }
    }

    private User user(Long id, String email, RoleName roleName, AccountStatus status) {
        User user = new User("Target", email, "hash", status);
        user.setId(id);
        user.setCreatedAt(Instant.parse("2026-08-20T08:00:00Z"));
        user.attachUserRole(new UserRole(user, role(roleName, roleName.ordinal() + 1L)));
        return user;
    }

    private Role role(RoleName name, Long id) {
        Role role = new Role(name);
        role.setId(id);
        return role;
    }

    private AuthenticatedUserPrincipal principal(Long id, String email, RoleName role, AccountStatus status) {
        User user = user(id, email, role, status);
        return AuthenticatedUserPrincipal.from(user);
    }
}
