package com.thinh.smartgym.admin.statistics.service;

import com.thinh.smartgym.admin.statistics.dto.AdminStatisticsResponse;
import com.thinh.smartgym.admin.statistics.repository.AdminStatisticsRepository;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AdminStatisticsService {

    private final AdminStatisticsRepository statisticsRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;

    @Transactional(readOnly = true)
    public AdminStatisticsResponse getSummary(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null
                || principal.getAuthorities().stream().noneMatch(authority ->
                RoleName.ROLE_ADMIN.name().equals(authority.getAuthority()))) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
        LocalDate today = LocalDate.now(clock.withZone(java.time.ZoneId.of("Asia/Ho_Chi_Minh")));
        return new AdminStatisticsResponse(
                statisticsRepository.countMembers(),
                statisticsRepository.countActiveSubscriptions(today),
                statisticsRepository.countExercises(),
                statisticsRepository.sumConfirmedSubscriptionValue(),
                java.time.Instant.now(clock)
        );
    }
}
