package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.subscription.dto.*;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.membership.subscription.repository.SubscriptionRenewalRequestRepository;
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

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionApprovalServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-09T04:00:00Z");
    @Mock private MemberSubscriptionRepository subscriptionRepository;
    @Mock private SubscriptionRenewalRequestRepository renewalRepository;
    @Mock private UserRepository userRepository;
    @Mock private AccountStatusGuard guard;
    @Mock private NotificationEventPublisher notificationPublisher;
    private SubscriptionApprovalService service;
    private User admin;
    private User member;
    private MembershipPackage packageEntity;
    private MemberSubscription pending;
    private AuthenticatedUserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new SubscriptionApprovalService(subscriptionRepository, renewalRepository, userRepository, guard,
                Clock.fixed(NOW, ZoneOffset.UTC), notificationPublisher);
        admin = user(202L, RoleName.ROLE_ADMIN);
        member = user(101L, RoleName.ROLE_MEMBER);
        principal = AuthenticatedUserPrincipal.from(admin);
        packageEntity = new MembershipPackage("Gói 90 ngày", "goi-90", null, (short) 90, new BigDecimal("1200000"));
        packageEntity.setId(2L);
        pending = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(pending, "id", 55L);
        ReflectionTestUtils.setField(pending, "createdAt", NOW);
    }

    @Test
    void approveNew_ShouldActivateWithSnapshotDuration() {
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.findAllByMemberIdForUpdate(101L)).thenReturn(List.of(pending));
        when(subscriptionRepository.findCurrentByMemberId(101L, LocalDate.of(2026, 8, 9))).thenReturn(Optional.empty());
        when(subscriptionRepository.saveAndFlush(any(MemberSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalResponse response = service.approve(principal, 55L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION));

        assertThat(response.status()).isEqualTo("ACTIVE");
        assertThat(response.startDate()).isEqualTo(LocalDate.of(2026, 8, 9));
        assertThat(response.endDate()).isEqualTo(LocalDate.of(2026, 11, 9));
        assertThat(pending.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
    }

    @Test
    void approveNew_ShouldExpireOldActiveBeforeActivating() {
        MemberSubscription old = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(old, "id", 48L);
        ReflectionTestUtils.setField(old, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(old, "startDate", LocalDate.of(2026, 7, 1));
        ReflectionTestUtils.setField(old, "endDate", LocalDate.of(2026, 8, 9));
        ReflectionTestUtils.setField(old, "approvedAt", NOW);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.findAllByMemberIdForUpdate(101L)).thenReturn(List.of(old, pending));
        when(subscriptionRepository.findCurrentByMemberId(101L, LocalDate.of(2026, 8, 9))).thenReturn(Optional.empty());
        when(subscriptionRepository.saveAndFlush(any(MemberSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.approve(principal, 55L, new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION));

        assertThat(old.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(pending.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
    }

    @Test
    void approveRenewal_ShouldExtendExistingSubscriptionWithoutCreatingNewOne() {
        SubscriptionRenewalRequest request = new SubscriptionRenewalRequest(member, pending, packageEntity);
        ReflectionTestUtils.setField(request, "id", 88L);
        ReflectionTestUtils.setField(request, "createdAt", NOW);
        MemberSubscription active = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(active, "id", 48L);
        ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 10, 1));
        ReflectionTestUtils.setField(active, "approvedAt", NOW);
        ReflectionTestUtils.setField(request, "activeSubscription", active);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(renewalRepository.findByIdForUpdate(88L)).thenReturn(Optional.of(request));
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(subscriptionRepository.saveAndFlush(any(MemberSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(renewalRepository.saveAndFlush(any(SubscriptionRenewalRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalResponse response = service.approve(principal, 88L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.RENEWAL));

        assertThat(response.renewalRequestStatus()).isEqualTo("PROCESSED");
        assertThat(response.previousEndDate()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(response.newEndDate()).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(active.getEndDate()).isEqualTo(LocalDate.of(2027, 1, 1));
    }

    @Test
    void cancelPendingRenewal_AsAdmin_ShouldKeepActiveSubscriptionUnchanged() {
        SubscriptionRenewalRequest request = new SubscriptionRenewalRequest(member, pending, packageEntity);
        ReflectionTestUtils.setField(request, "id", 88L);
        MemberSubscription active = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(active, "id", 48L);
        ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 10, 1));
        ReflectionTestUtils.setField(request, "activeSubscription", active);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(renewalRepository.findByIdForUpdate(88L)).thenReturn(Optional.of(request));
        when(renewalRepository.saveAndFlush(any(SubscriptionRenewalRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cancelRenewal(principal, 88L);

        assertThat(response.status()).isEqualTo(RenewalRequestStatus.CANCELLED);
        assertThat(response.cancelledBy()).isEqualTo(admin.getEmail());
        assertThat(active.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(active.getEndDate()).isEqualTo(LocalDate.of(2026, 10, 1));
    }

    @Test
    void cancelPending_ShouldKeepRecordAndSetCancelledStatus() {
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.saveAndFlush(any(MemberSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cancel(principal, 55L,
                new CancelSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION));

        assertThat(response.status()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(pending.getCancelledBy()).isSameAs(admin);
        assertThat(pending.getCancelledAt()).isEqualTo(NOW);
    }

    @Test
    void cancelAlreadyCancelledSubscription_ShouldReturnConflict() {
        ReflectionTestUtils.setField(pending, "status", SubscriptionStatus.CANCELLED);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.cancel(principal, 55L,
                new CancelSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION)))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.CONCURRENT_UPDATE));
    }

    @Test
    void approveProcessedRequest_ShouldReturnValidationError() {
        ReflectionTestUtils.setField(pending, "status", SubscriptionStatus.CANCELLED);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.approve(principal, 55L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void approveNew_WhenPackageInactive_ShouldReturnSub003() {
        packageEntity.deactivate();
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));

        assertError(() -> service.approve(principal, 55L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION)),
                ErrorCode.MEMBERSHIP_PACKAGE_INACTIVE);
    }

    @Test
    void approveNew_WhenAnotherActiveExists_ShouldReturnSub004() {
        MemberSubscription active = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(active, "id", 48L);
        ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 9, 1));
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.findAllByMemberIdForUpdate(101L)).thenReturn(List.of(active, pending));
        when(subscriptionRepository.findCurrentByMemberId(101L, LocalDate.of(2026, 8, 9))).thenReturn(Optional.of(active));

        assertError(() -> service.approve(principal, 55L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION)),
                ErrorCode.ACTIVE_SUBSCRIPTION_ALREADY_EXISTS);
    }

    @Test
    void cancelActive_ShouldImmediatelyCancelWithoutChangingSnapshot() {
        pending.approve(admin, NOW, LocalDate.of(2026, 8, 1));
        String snapshot = pending.getPackageNameSnapshot();
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.cancel(principal, 55L, new CancelSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION));

        assertThat(pending.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(pending.getPackageNameSnapshot()).isEqualTo(snapshot);
    }

    @Test
    void approveRenewal_WhenTargetExpired_ShouldReturnSub005() {
        SubscriptionRenewalRequest request = new SubscriptionRenewalRequest(member, pending, packageEntity);
        ReflectionTestUtils.setField(request, "id", 88L);
        MemberSubscription expired = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(expired, "id", 48L);
        ReflectionTestUtils.setField(expired, "status", SubscriptionStatus.EXPIRED);
        ReflectionTestUtils.setField(request, "activeSubscription", expired);
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(renewalRepository.findByIdForUpdate(88L)).thenReturn(Optional.of(request));
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(expired));

        assertError(() -> service.approve(principal, 88L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.RENEWAL)), ErrorCode.SUBSCRIPTION_NOT_FOUND);
    }

    @Test
    void approveNew_WhenPersistenceConflictOccurs_ShouldReturnCon001() {
        when(userRepository.findByIdForUpdate(202L)).thenReturn(Optional.of(admin));
        when(subscriptionRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(pending));
        when(subscriptionRepository.findAllByMemberIdForUpdate(101L)).thenReturn(List.of(pending));
        when(subscriptionRepository.findCurrentByMemberId(101L, LocalDate.of(2026, 8, 9))).thenReturn(Optional.empty());
        when(subscriptionRepository.saveAndFlush(any(MemberSubscription.class)))
                .thenThrow(new DataIntegrityViolationException("concurrent approval"));

        assertError(() -> service.approve(principal, 55L,
                new ApproveSubscriptionRequest(SubscriptionRequestType.NEW_SUBSCRIPTION)),
                ErrorCode.CONCURRENT_UPDATE);
    }

    private void assertError(Runnable action, ErrorCode expected) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }

    private User user(Long id, RoleName roleName) {
        User user = new User(roleName.name(), roleName.name().toLowerCase() + "@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(roleName);
        role.setId(roleName == RoleName.ROLE_ADMIN ? 1L : 2L);
        user.attachUserRole(new UserRole(user, role));
        return user;
    }
}
