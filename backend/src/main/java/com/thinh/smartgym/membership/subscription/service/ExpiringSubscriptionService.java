package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.subscription.dto.ExpiringSubscriptionResponse;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExpiringSubscriptionService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int MAX_REMINDER_DAYS = 30;

    private final MemberSubscriptionRepository subscriptionRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<ExpiringSubscriptionResponse> getForAdmin(AuthenticatedUserPrincipal admin, int withinDays) {
        validateRole(admin, RoleName.ROLE_ADMIN);
        validateWithinDays(withinDays);
        return subscriptionRepository.findExpiringForAdmin(businessDate(), withinDays).stream()
                .map(ExpiringSubscriptionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpiringSubscriptionResponse> getForPt(AuthenticatedUserPrincipal pt) {
        validateRole(pt, RoleName.ROLE_PT);
        return subscriptionRepository.findExpiringForPt(pt.getId(), businessDate(), MAX_REMINDER_DAYS).stream()
                .map(ExpiringSubscriptionResponse::from).toList();
    }

    private void validateRole(AuthenticatedUserPrincipal principal, RoleName requiredRole) {
        if (principal == null || principal.getId() == null || principal.getAuthorities().stream()
                .noneMatch(authority -> requiredRole.name().equals(authority.getAuthority()))) {
            throw new AccessDeniedException(requiredRole.name() + " is required");
        }
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
    }

    private void validateWithinDays(int withinDays) {
        if (withinDays < 1 || withinDays > MAX_REMINDER_DAYS) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "withinDays", "constraint", "withinDays phải từ 1 đến 30"));
        }
    }

    private LocalDate businessDate() {
        return LocalDate.now(clock.withZone(BUSINESS_ZONE));
    }
}
