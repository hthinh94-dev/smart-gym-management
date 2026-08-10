package com.thinh.smartgym.membership.subscription.guard;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionGuardTest {
    @Mock MemberSubscriptionRepository repository;
    @Mock AccountStatusGuard accountStatusGuard;
    private SubscriptionGuard guard;

    @BeforeEach
    void setUp() {
        guard = new SubscriptionGuard(repository, accountStatusGuard,
                Clock.fixed(Instant.parse("2026-08-09T17:30:00Z"), ZoneOffset.UTC));
    }

    @Test
    void activeSubscription_ShouldPassAndUseVietnamBusinessDate() {
        when(repository.findCurrentByMemberId(10L, LocalDate.of(2026, 8, 10)))
                .thenReturn(Optional.of(mock(MemberSubscription.class)));

        assertThatCode(() -> guard.requireActiveSubscription(10L)).doesNotThrowAnyException();
        verify(accountStatusGuard).validateAccountStatusByUserId(10L);
    }

    @Test
    void missingPendingCancelledOrExpiredSubscription_ShouldReturnSub001() {
        when(repository.findCurrentByMemberId(anyLong(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guard.requireActiveSubscription(10L))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));
    }

    @Test
    void activeEndingToday_ShouldBeRejectedByDynamicQueryContract() {
        when(repository.findCurrentByMemberId(10L, LocalDate.of(2026, 8, 10))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> guard.requireActiveSubscription(10L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void activeEndingTomorrow_ShouldPassByDynamicQueryContract() {
        when(repository.findCurrentByMemberId(10L, LocalDate.of(2026, 8, 10)))
                .thenReturn(Optional.of(mock(MemberSubscription.class)));
        guard.requireActiveSubscription(10L);
        ArgumentCaptor<LocalDate> date = ArgumentCaptor.forClass(LocalDate.class);
        verify(repository).findCurrentByMemberId(eq(10L), date.capture());
        assertThat(date.getValue()).isEqualTo(LocalDate.of(2026, 8, 10));
    }

    @Test
    void hasActiveSubscription_ShouldUseAuthenticatedPrincipal() {
        AuthenticatedUserPrincipal principal = principal(10L);
        when(repository.findCurrentByMemberId(10L, LocalDate.of(2026, 8, 10)))
                .thenReturn(Optional.of(mock(MemberSubscription.class)));
        var authentication = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        assertThat(guard.hasActiveSubscription(authentication)).isTrue();
        assertThat(guard.hasActiveSubscription(null)).isFalse();
    }

    private AuthenticatedUserPrincipal principal(Long id) {
        User user = new User("Member", "member@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
