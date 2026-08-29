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
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.dto.CreateRenewalRequest;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class SubscriptionRenewalServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-09T04:00:00Z");
    @Mock private MemberSubscriptionRepository subscriptionRepository;
    @Mock private SubscriptionRenewalRequestRepository renewalRepository;
    @Mock private MembershipPackageRepository packageRepository;
    @Mock private UserRepository userRepository;
    @Mock private AccountStatusGuard guard;
    @Mock private NotificationEventPublisher notificationPublisher;
    private SubscriptionRenewalService service;
    private User member;
    private MembershipPackage packageEntity;
    private MemberSubscription active;
    private AuthenticatedUserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new SubscriptionRenewalService(subscriptionRepository, renewalRepository, packageRepository,
                userRepository, guard, Clock.fixed(NOW, ZoneOffset.UTC), notificationPublisher);
        member = user(101L, RoleName.ROLE_MEMBER);
        principal = AuthenticatedUserPrincipal.from(member);
        packageEntity = new MembershipPackage("Gói 90 ngày", "goi-90", null, (short) 90, new BigDecimal("1200000"));
        packageEntity.setId(2L);
        active = new MemberSubscription(member, packageEntity);
        ReflectionTestUtils.setField(active, "id", 48L);
        ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 9, 1));
        ReflectionTestUtils.setField(active, "createdAt", NOW);
    }

    @Test
    void createRenewal_ShouldSnapshotDurationAndKeepActiveUnchanged() {
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(packageRepository.findById(2L)).thenReturn(Optional.of(packageEntity));
        when(renewalRepository.findByActiveSubscriptionIdAndStatus(48L, RenewalRequestStatus.PENDING))
                .thenReturn(Optional.empty());
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(renewalRepository.saveAndFlush(any(SubscriptionRenewalRequest.class))).thenAnswer(invocation -> {
            SubscriptionRenewalRequest request = invocation.getArgument(0);
            ReflectionTestUtils.setField(request, "id", 88L);
            ReflectionTestUtils.setField(request, "createdAt", NOW);
            return request;
        });

        var response = service.createRenewal(principal, 48L, new CreateRenewalRequest(2L));

        assertThat(response.renewalRequestId()).isEqualTo(88L);
        assertThat(response.renewalRequestStatus()).isEqualTo(RenewalRequestStatus.PENDING);
        assertThat(active.getEndDate()).isEqualTo(LocalDate.of(2026, 9, 1));
    }

    @Test
    void createRenewal_WhenPackageDoesNotMatch_ShouldReturnVal001() {
        MembershipPackage other = new MembershipPackage("Khác", "khac", null, (short) 30, new BigDecimal("500000"));
        other.setId(3L);
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(packageRepository.findById(3L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.createRenewal(principal, 48L, new CreateRenewalRequest(3L)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void createRenewal_WhenSubscriptionBelongsToAnotherMember_ShouldReturnSub005() {
        User another = user(999L, RoleName.ROLE_MEMBER);
        ReflectionTestUtils.setField(active, "member", another);
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));

        assertError(() -> service.createRenewal(principal, 48L, new CreateRenewalRequest(2L)),
                ErrorCode.SUBSCRIPTION_NOT_FOUND);
    }

    @Test
    void createRenewal_WhenPackageIsInactive_ShouldReturnSub003() {
        packageEntity.deactivate();
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(packageRepository.findById(2L)).thenReturn(Optional.of(packageEntity));

        assertError(() -> service.createRenewal(principal, 48L, new CreateRenewalRequest(2L)),
                ErrorCode.MEMBERSHIP_PACKAGE_INACTIVE);
    }

    @Test
    void createRenewal_WhenPendingExists_ShouldReturnSub006() {
        SubscriptionRenewalRequest existing = new SubscriptionRenewalRequest(member, active, packageEntity);
        ReflectionTestUtils.setField(existing, "id", 87L);
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(packageRepository.findById(2L)).thenReturn(Optional.of(packageEntity));
        when(renewalRepository.findByActiveSubscriptionIdAndStatus(48L, RenewalRequestStatus.PENDING))
                .thenReturn(Optional.of(existing));

        assertError(() -> service.createRenewal(principal, 48L, new CreateRenewalRequest(2L)),
                ErrorCode.PENDING_SUBSCRIPTION_ALREADY_EXISTS);
    }

    @Test
    void createRenewal_WhenUniqueConstraintRaces_ShouldReturnSub006() {
        when(subscriptionRepository.findByIdForUpdate(48L)).thenReturn(Optional.of(active));
        when(packageRepository.findById(2L)).thenReturn(Optional.of(packageEntity));
        when(renewalRepository.findByActiveSubscriptionIdAndStatus(48L, RenewalRequestStatus.PENDING))
                .thenReturn(Optional.empty());
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(renewalRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertError(() -> service.createRenewal(principal, 48L, new CreateRenewalRequest(2L)),
                ErrorCode.PENDING_SUBSCRIPTION_ALREADY_EXISTS);
    }

    @Test
    void cancelPendingRenewal_ShouldCancelOwnedRequestAndKeepSubscriptionUnchanged() {
        SubscriptionRenewalRequest renewal = new SubscriptionRenewalRequest(member, active, packageEntity);
        ReflectionTestUtils.setField(renewal, "id", 88L);
        ReflectionTestUtils.setField(renewal, "createdAt", NOW);
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(renewalRepository.findOwnedByIdForUpdate(88L, 101L)).thenReturn(Optional.of(renewal));
        when(renewalRepository.saveAndFlush(any(SubscriptionRenewalRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cancelPendingRenewal(principal, 88L);

        assertThat(response.status()).isEqualTo(RenewalRequestStatus.CANCELLED);
        assertThat(response.activeSubscriptionId()).isEqualTo(48L);
        assertThat(active.getEndDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(renewal.getCancelledBy()).isSameAs(member);
        assertThat(renewal.getCancelledAt()).isEqualTo(NOW);
    }

    @Test
    void cancelPendingRenewal_WhenAlreadyProcessed_ShouldReturnVal001() {
        SubscriptionRenewalRequest renewal = new SubscriptionRenewalRequest(member, active, packageEntity);
        ReflectionTestUtils.setField(renewal, "id", 88L);
        ReflectionTestUtils.setField(renewal, "status", RenewalRequestStatus.PROCESSED);
        when(userRepository.findById(101L)).thenReturn(Optional.of(member));
        when(renewalRepository.findOwnedByIdForUpdate(88L, 101L)).thenReturn(Optional.of(renewal));

        assertError(() -> service.cancelPendingRenewal(principal, 88L), ErrorCode.VALIDATION_ERROR);
    }

    private void assertError(Runnable action, ErrorCode expected) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }

    private User user(Long id, RoleName roleName) {
        User user = new User("User", "user" + id + "@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(roleName);
        role.setId(roleName == RoleName.ROLE_ADMIN ? 1L : 2L);
        user.attachUserRole(new UserRole(user, role));
        return user;
    }
}
