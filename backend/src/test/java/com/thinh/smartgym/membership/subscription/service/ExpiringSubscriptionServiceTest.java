package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.auth.entity.*;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.subscription.dto.ExpiryLevel;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.membership.subscription.repository.projection.ExpiringSubscriptionProjection;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpiringSubscriptionServiceTest {
    @Mock MemberSubscriptionRepository repository;
    @Mock AccountStatusGuard accountStatusGuard;
    ExpiringSubscriptionService service;

    @BeforeEach
    void setUp() {
        service = new ExpiringSubscriptionService(repository, accountStatusGuard,
                Clock.fixed(Instant.parse("2026-08-10T01:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void admin_ShouldReceiveDay30AndDay1SortedProjectionWithoutNPlusOne() {
        when(repository.findExpiringForAdmin(LocalDate.of(2026, 8, 10), 30))
                .thenReturn(List.of(projection(1, 1L), projection(30, 2L)));
        var response = service.getForAdmin(principal(1L, RoleName.ROLE_ADMIN), 30);
        assertThat(response).extracting(item -> item.daysRemaining()).containsExactly(1, 30);
        assertThat(response).extracting(item -> item.expiryLevel())
                .containsExactly(ExpiryLevel.URGENT, ExpiryLevel.EARLY_WARNING);
        assertThat(response.getFirst().memberEmail()).isEqualTo("member1@test.local");
    }

    @Test
    void pt_ShouldQueryOnlyAssignmentsOfCurrentPrincipal() {
        when(repository.findExpiringForPt(20L, LocalDate.of(2026, 8, 10), 30))
                .thenReturn(List.of(projection(5, 101L)));
        var response = service.getForPt(principal(20L, RoleName.ROLE_PT));
        assertThat(response).hasSize(1);
        verify(repository).findExpiringForPt(20L, LocalDate.of(2026, 8, 10), 30);
        verify(repository, never()).findExpiringForAdmin(any(), anyInt());
    }

    private ExpiringSubscriptionProjection projection(int days, Long id) {
        return new ExpiringSubscriptionProjection() {
            public Long getSubscriptionId() { return id; }
            public Long getMemberId() { return id; }
            public String getMemberFullName() { return "Member " + id; }
            public String getMemberEmail() { return "member" + id + "@test.local"; }
            public String getPackageName() { return "Package"; }
            public LocalDate getStartDate() { return LocalDate.of(2026, 7, 1); }
            public LocalDate getEndDate() { return LocalDate.of(2026, 8, 10).plusDays(days); }
            public Integer getDaysRemaining() { return days; }
        };
    }

    private AuthenticatedUserPrincipal principal(Long id, RoleName roleName) {
        User user = new User(roleName.name(), id + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(roleName);
        role.setId(id);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
