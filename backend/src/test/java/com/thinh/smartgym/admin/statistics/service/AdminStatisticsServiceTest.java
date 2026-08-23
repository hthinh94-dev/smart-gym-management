package com.thinh.smartgym.admin.statistics.service;

import com.thinh.smartgym.admin.statistics.dto.AdminStatisticsResponse;
import com.thinh.smartgym.admin.statistics.repository.AdminStatisticsRepository;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminStatisticsServiceTest {

    @Mock private AdminStatisticsRepository statisticsRepository;
    @Mock private AccountStatusGuard accountStatusGuard;

    private AdminStatisticsService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-08-25T09:00:00Z"), ZoneOffset.UTC);
        service = new AdminStatisticsService(statisticsRepository, accountStatusGuard, clock);
    }

    @Test
    void returnsAggregateSummaryForAdmin() {
        AuthenticatedUserPrincipal admin = principal();
        when(statisticsRepository.countMembers()).thenReturn(52L);
        when(statisticsRepository.countActiveSubscriptions(java.time.LocalDate.of(2026, 8, 25))).thenReturn(38L);
        when(statisticsRepository.countExercises()).thenReturn(48L);
        when(statisticsRepository.sumConfirmedSubscriptionValue()).thenReturn(new BigDecimal("58400000.00"));

        AdminStatisticsResponse response = service.getSummary(admin);

        assertThat(response.totalMembers()).isEqualTo(52L);
        assertThat(response.activeSubscriptions()).isEqualTo(38L);
        assertThat(response.totalExercises()).isEqualTo(48L);
        assertThat(response.totalConfirmedSubscriptionValue()).isEqualByComparingTo("58400000.00");
        assertThat(response.generatedAt()).isEqualTo(Instant.parse("2026-08-25T09:00:00Z"));
        verify(accountStatusGuard).validateAccountStatusByUserId(1L);
    }

    @Test
    void rejectsNonAdminPrincipal() {
        assertThatThrownBy(() -> service.getSummary(principal(RoleName.ROLE_MEMBER)))
                .isInstanceOf(com.thinh.smartgym.common.exception.BusinessException.class)
                .hasMessageContaining("quyền");
    }

    private AuthenticatedUserPrincipal principal() {
        return principal(RoleName.ROLE_ADMIN);
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Local Admin", "admin@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(1L);
        Role role = new Role(roleName);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
