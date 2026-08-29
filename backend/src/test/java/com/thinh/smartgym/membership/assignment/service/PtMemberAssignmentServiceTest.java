package com.thinh.smartgym.membership.assignment.service;

import com.thinh.smartgym.auth.entity.*;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.auth.repository.UserRoleRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.assignment.dto.CreatePtMemberAssignmentRequest;
import com.thinh.smartgym.membership.assignment.entity.PtMemberAssignment;
import com.thinh.smartgym.membership.assignment.repository.PtMemberAssignmentRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.notification.service.NotificationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PtMemberAssignmentServiceTest {
    @Mock PtMemberAssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock UserRoleRepository userRoleRepository;
    @Mock AccountStatusGuard accountStatusGuard;
    @Mock NotificationEventPublisher notificationPublisher;
    PtMemberAssignmentService service;
    AuthenticatedUserPrincipal admin;
    User pt;
    User member;

    @BeforeEach
    void setUp() {
        service = new PtMemberAssignmentService(assignmentRepository, userRepository, userRoleRepository,
                accountStatusGuard, Clock.fixed(Instant.parse("2026-08-10T01:00:00Z"), ZoneOffset.UTC),
                notificationPublisher);
        admin = principal(1L, RoleName.ROLE_ADMIN);
        pt = user(20L, "PT Local");
        member = user(101L, "Member Local");
    }

    @Test
    void assign_ShouldRequireCorrectRolesAndPersistActiveRelation() {
        when(userRepository.findById(20L)).thenReturn(Optional.of(pt));
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(userRoleRepository.existsByUserIdAndRoleName(20L, RoleName.ROLE_PT)).thenReturn(true);
        when(userRoleRepository.existsByUserIdAndRoleName(101L, RoleName.ROLE_MEMBER)).thenReturn(true);
        when(assignmentRepository.findPairForUpdate(20L, 101L)).thenReturn(Optional.empty());
        when(assignmentRepository.saveAndFlush(any())).thenAnswer(invocation -> {
            PtMemberAssignment assignment = invocation.getArgument(0);
            ReflectionTestUtils.setField(assignment, "id", 8L);
            return assignment;
        });

        var response = service.assign(admin, new CreatePtMemberAssignmentRequest(20L, 101L));
        assertThat(response.id()).isEqualTo(8L);
        assertThat(response.active()).isTrue();
        assertThat(response.ptUserId()).isEqualTo(20L);
        assertThat(response.memberUserId()).isEqualTo(101L);
    }

    @Test
    void duplicateActiveAssignment_ShouldBeRejected() {
        PtMemberAssignment existing = new PtMemberAssignment(pt, member, Instant.now());
        ReflectionTestUtils.setField(existing, "id", 8L);
        prepareRoles();
        when(assignmentRepository.findPairForUpdate(20L, 101L)).thenReturn(Optional.of(existing));
        assertThatThrownBy(() -> service.assign(admin, new CreatePtMemberAssignmentRequest(20L, 101L)))
                .isInstanceOf(BusinessException.class);
        verify(assignmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void concurrentDuplicateInsert_ShouldReturnValidationError() {
        prepareRoles();
        when(assignmentRepository.findPairForUpdate(20L, 101L)).thenReturn(Optional.empty());
        when(assignmentRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("uk_pt_member_assignments_pair"));

        assertThatThrownBy(() -> service.assign(admin, new CreatePtMemberAssignmentRequest(20L, 101L)))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void wrongPtRole_ShouldBeRejected() {
        when(userRepository.findById(20L)).thenReturn(Optional.of(pt));
        when(userRoleRepository.existsByUserIdAndRoleName(20L, RoleName.ROLE_PT)).thenReturn(false);
        assertThatThrownBy(() -> service.assign(admin, new CreatePtMemberAssignmentRequest(20L, 101L)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void unassign_ShouldSoftDeactivate() {
        PtMemberAssignment existing = new PtMemberAssignment(pt, member, Instant.now());
        ReflectionTestUtils.setField(existing, "id", 8L);
        when(assignmentRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(existing));
        when(assignmentRepository.saveAndFlush(existing)).thenReturn(existing);
        assertThat(service.unassign(admin, 8L).active()).isFalse();
    }

    private void prepareRoles() {
        when(userRepository.findById(20L)).thenReturn(Optional.of(pt));
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(userRoleRepository.existsByUserIdAndRoleName(20L, RoleName.ROLE_PT)).thenReturn(true);
        when(userRoleRepository.existsByUserIdAndRoleName(101L, RoleName.ROLE_MEMBER)).thenReturn(true);
    }

    private User user(Long id, String name) {
        User user = new User(name, id + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        return user;
    }

    private AuthenticatedUserPrincipal principal(Long id, RoleName roleName) {
        User user = user(id, roleName.name());
        Role role = new Role(roleName);
        role.setId(id);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
