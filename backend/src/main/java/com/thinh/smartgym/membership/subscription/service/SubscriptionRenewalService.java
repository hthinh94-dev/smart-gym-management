package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.dto.CreateRenewalRequest;
import com.thinh.smartgym.membership.subscription.dto.CancelRenewalRequestResponse;
import com.thinh.smartgym.membership.subscription.dto.RenewalRequestResponse;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.membership.subscription.repository.SubscriptionRenewalRequestRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.service.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SubscriptionRenewalService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final MemberSubscriptionRepository memberSubscriptionRepository;
    private final SubscriptionRenewalRequestRepository renewalRequestRepository;
    private final MembershipPackageRepository membershipPackageRepository;
    private final UserRepository userRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;
    private final NotificationEventPublisher notificationPublisher;

    @Transactional
    public RenewalRequestResponse createRenewal(AuthenticatedUserPrincipal principal,
                                                 Long activeSubscriptionId,
                                                 CreateRenewalRequest request) {
        Long memberId = validateMember(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        if (request == null || request.packageId() == null || request.packageId() < 1) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "packageId", "constraint", "packageId phải lớn hơn 0"));
        }
        MemberSubscription subscription = memberSubscriptionRepository
                .findByIdForUpdate(activeSubscriptionId)
                .filter(item -> item.getMember().getId().equals(memberId)
                        && item.getStatus().name().equals("ACTIVE")
                        && item.getStartDate() != null && item.getEndDate() != null
                        && !businessDate().isBefore(item.getStartDate())
                        && businessDate().isBefore(item.getEndDate()))
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND,
                        Map.of("activeSubscriptionId", activeSubscriptionId)));

        MembershipPackage membershipPackage = membershipPackageRepository.findById(request.packageId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBERSHIP_PACKAGE_NOT_FOUND,
                        Map.of("packageId", request.packageId())));
        if (!membershipPackage.getId().equals(subscription.getMembershipPackage().getId())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, Map.of(
                    "activeSubscriptionId", activeSubscriptionId,
                    "currentPackageId", subscription.getMembershipPackage().getId(),
                    "requestedPackageId", request.packageId()));
        }
        if (!membershipPackage.isActive()) {
            throw new BusinessException(ErrorCode.MEMBERSHIP_PACKAGE_INACTIVE,
                    Map.of("packageId", membershipPackage.getId(), "packageStatus", "INACTIVE"));
        }
        renewalRequestRepository.findByActiveSubscriptionIdAndStatus(activeSubscriptionId, RenewalRequestStatus.PENDING)
                .ifPresent(existing -> { throw pendingConflict(existing.getId(), activeSubscriptionId); });

        User member = userRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
        SubscriptionRenewalRequest renewal = new SubscriptionRenewalRequest(member, subscription, membershipPackage);
        try {
            SubscriptionRenewalRequest saved = renewalRequestRepository.saveAndFlush(renewal);
            notificationPublisher.publishAll(
                    userRepository.findActiveUserIdsByRole(RoleName.ROLE_ADMIN),
                    NotificationType.RENEWAL_REQUESTED,
                    "Yêu cầu gia hạn gói tập",
                    member.getFullName() + " đã gửi yêu cầu gia hạn gói tập.",
                    "/admin/subscriptions",
                    "renewal-requested:" + saved.getId());
            return new RenewalRequestResponse(saved.getId(), saved.getStatus(), subscription.getId(),
                    memberId, membershipPackage.getId(), saved.getCreatedAt());
        } catch (DataIntegrityViolationException exception) {
            throw pendingConflict(null, activeSubscriptionId);
        }
    }

    @Transactional
    public CancelRenewalRequestResponse cancelPendingRenewal(
            AuthenticatedUserPrincipal principal, Long renewalRequestId) {
        Long memberId = validateMember(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        User member = userRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
        SubscriptionRenewalRequest renewal = renewalRequestRepository
                .findOwnedByIdForUpdate(renewalRequestId, memberId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.SUBSCRIPTION_NOT_FOUND, Map.of("renewalRequestId", renewalRequestId)));
        if (renewal.getStatus() == RenewalRequestStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE,
                    Map.of("renewalRequestId", renewalRequestId, "retryAfterReload", true));
        }
        if (renewal.getStatus() != RenewalRequestStatus.PENDING) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("renewalRequestId", renewalRequestId, "currentStatus", renewal.getStatus().name()));
        }
        renewal.cancel(member, Instant.now(clock));
        renewalRequestRepository.saveAndFlush(renewal);
        notificationPublisher.publishAll(
                userRepository.findActiveUserIdsByRole(RoleName.ROLE_ADMIN),
                NotificationType.RENEWAL_CANCELLED,
                "Yêu cầu gia hạn đã được hủy",
                member.getFullName() + " đã hủy yêu cầu gia hạn.",
                "/admin/subscriptions",
                "renewal-cancelled:" + renewal.getId());
        return new CancelRenewalRequestResponse(
                renewal.getId(), renewal.getStatus(), renewal.getActiveSubscription().getId(),
                member.getEmail(), renewal.getCancelledAt());
    }

    private Long validateMember(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        boolean member = principal.getAuthorities().stream()
                .anyMatch(authority -> RoleName.ROLE_MEMBER.name().equals(authority.getAuthority()));
        if (!member) throw new AccessDeniedException("ROLE_MEMBER is required");
        return principal.getId();
    }

    private LocalDate businessDate() {
        return LocalDate.now(clock.withZone(BUSINESS_ZONE));
    }

    private BusinessException pendingConflict(Long id, Long subscriptionId) {
        return new BusinessException(ErrorCode.PENDING_SUBSCRIPTION_ALREADY_EXISTS,
                id == null ? Map.of("activeSubscriptionId", subscriptionId)
                        : Map.of("activeSubscriptionId", subscriptionId, "pendingRenewalRequestId", id));
    }
}
