package com.thinh.smartgym.membership.subscription.guard;

import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SubscriptionGuard {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final MemberSubscriptionRepository subscriptionRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;

    public void requireActiveSubscription(Long memberId) {
        if (memberId == null || memberId <= 0) {
            throw new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED);
        }
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        if (subscriptionRepository.findCurrentByMemberId(memberId, today).isEmpty()) {
            throw new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED,
                    Map.of("memberId", memberId, "businessDate", today));
        }
    }

    public boolean hasActiveSubscription(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof AuthenticatedUserPrincipal principal)
                || principal.getId() == null) {
            return false;
        }
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        return subscriptionRepository.findCurrentByMemberId(principal.getId(), today).isPresent();
    }
}
