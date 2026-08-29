package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.membership.subscription.dto.*;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.membership.subscription.repository.SubscriptionRenewalRequestRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.service.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SubscriptionApprovalService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final MemberSubscriptionRepository memberSubscriptionRepository;
    private final SubscriptionRenewalRequestRepository renewalRequestRepository;
    private final UserRepository userRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;
    private final NotificationEventPublisher notificationPublisher;

    @Transactional(readOnly = true)
    public PageResponse<AdminSubscriptionRequestResponse> listPending(
            AuthenticatedUserPrincipal principal, SubscriptionRequestType requestType,
            int page, int size) {
        User admin = currentAdminForRead(principal);
        List<AdminSubscriptionRequestResponse> items = new ArrayList<>();
        if (requestType == null || requestType == SubscriptionRequestType.NEW_SUBSCRIPTION) {
            memberSubscriptionRepository.findAllByStatusOrderByCreatedAtDesc(SubscriptionStatus.PENDING)
                    .stream().map(AdminSubscriptionRequestResponse::newSubscription).forEach(items::add);
        }
        if (requestType == null || requestType == SubscriptionRequestType.RENEWAL) {
            renewalRequestRepository.findAllByStatusOrderByCreatedAtDesc(RenewalRequestStatus.PENDING)
                    .stream().map(AdminSubscriptionRequestResponse::renewal).forEach(items::add);
        }
        items.sort(Comparator.comparing(AdminSubscriptionRequestResponse::requestedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        int from = Math.min(page * size, items.size());
        int to = Math.min(from + size, items.size());
        return new PageResponse<>(items.subList(from, to), items.size(),
                items.isEmpty() ? 0 : (int) Math.ceil((double) items.size() / size), page, size);
    }

    @Transactional
    public ApprovalResponse approve(AuthenticatedUserPrincipal principal, Long id,
                                    ApproveSubscriptionRequest request) {
        User admin = currentAdmin(principal);
        if (request == null || request.requestType() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, Map.of("field", "requestType"));
        }
        try {
            return request.requestType() == SubscriptionRequestType.NEW_SUBSCRIPTION
                    ? approveNew(admin, id)
                    : approveRenewal(admin, id);
        } catch (ObjectOptimisticLockingFailureException | DataIntegrityViolationException exception) {
            throw conflict(id, request.requestType());
        }
    }

    @Transactional
    public CancelSubscriptionResponse cancel(AuthenticatedUserPrincipal principal, Long id,
                                             CancelSubscriptionRequest request) {
        User admin = currentAdmin(principal);
        if (request == null || request.requestType() != SubscriptionRequestType.NEW_SUBSCRIPTION) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "requestType", "expected", "NEW_SUBSCRIPTION"));
        }
        MemberSubscription subscription = memberSubscriptionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND,
                        Map.of("subscriptionId", id)));
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw conflict(id, SubscriptionRequestType.NEW_SUBSCRIPTION);
        }
        if (subscription.getStatus() != SubscriptionStatus.PENDING
                && subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("subscriptionId", id, "currentStatus", subscription.getStatus().name()));
        }
        subscription.cancel(admin, Instant.now(clock));
        memberSubscriptionRepository.saveAndFlush(subscription);
        notificationPublisher.publish(subscription.getMember().getId(), NotificationType.SUBSCRIPTION_CANCELLED,
                "Gói tập đã được hủy", "Quản trị viên đã hủy gói tập của bạn.",
                "/member/subscription", "subscription-cancelled:" + subscription.getId()
                        + ":recipient:" + subscription.getMember().getId());
        return new CancelSubscriptionResponse(
                subscription.getId(), subscription.getStatus(), admin.getEmail(), subscription.getCancelledAt());
    }

    @Transactional
    public CancelRenewalRequestResponse cancelRenewal(
            AuthenticatedUserPrincipal principal, Long renewalRequestId) {
        User admin = currentAdmin(principal);
        SubscriptionRenewalRequest renewal = renewalRequestRepository.findByIdForUpdate(renewalRequestId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.SUBSCRIPTION_NOT_FOUND, Map.of("renewalRequestId", renewalRequestId)));
        if (renewal.getStatus() == RenewalRequestStatus.CANCELLED) {
            throw conflict(renewalRequestId, SubscriptionRequestType.RENEWAL);
        }
        if (renewal.getStatus() != RenewalRequestStatus.PENDING) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("renewalRequestId", renewalRequestId, "currentStatus", renewal.getStatus().name()));
        }
        renewal.cancel(admin, Instant.now(clock));
        renewalRequestRepository.saveAndFlush(renewal);
        notificationPublisher.publish(renewal.getMember().getId(), NotificationType.RENEWAL_CANCELLED,
                "Yêu cầu gia hạn đã bị hủy", "Quản trị viên đã hủy yêu cầu gia hạn của bạn.",
                "/member/subscription", "renewal-cancelled:" + renewal.getId()
                        + ":recipient:" + renewal.getMember().getId());
        return new CancelRenewalRequestResponse(
                renewal.getId(), renewal.getStatus(), renewal.getActiveSubscription().getId(),
                admin.getEmail(), renewal.getCancelledAt());
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminSubscriptionRequestResponse> listActive(
            AuthenticatedUserPrincipal principal, int page, int size) {
        currentAdminForRead(principal);
        List<AdminSubscriptionRequestResponse> items = memberSubscriptionRepository
                .findAllByStatusOrderByCreatedAtDesc(SubscriptionStatus.ACTIVE)
                .stream().map(AdminSubscriptionRequestResponse::newSubscription).toList();
        int from = Math.min(page * size, items.size());
        int to = Math.min(from + size, items.size());
        return new PageResponse<>(items.subList(from, to), items.size(),
                items.isEmpty() ? 0 : (int) Math.ceil((double) items.size() / size), page, size);
    }

    private ApprovalResponse approveNew(User admin, Long id) {
        MemberSubscription request = memberSubscriptionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> notPending(id, SubscriptionRequestType.NEW_SUBSCRIPTION));
        if (request.getStatus() != SubscriptionStatus.PENDING) throw notPending(id, SubscriptionRequestType.NEW_SUBSCRIPTION);
        if (!request.getMembershipPackage().isActive()) {
            throw new BusinessException(ErrorCode.MEMBERSHIP_PACKAGE_INACTIVE,
                    Map.of("requestId", id, "packageId", request.getMembershipPackage().getId(), "packageStatus", "INACTIVE"));
        }
        LocalDate today = businessDate();
        for (MemberSubscription subscription : memberSubscriptionRepository.findAllByMemberIdForUpdate(request.getMember().getId())) {
            if (subscription.getStatus() == SubscriptionStatus.ACTIVE
                    && subscription.getEndDate() != null && !subscription.getEndDate().isAfter(today)) {
                subscription.expire();
                memberSubscriptionRepository.save(subscription);
            }
        }
        memberSubscriptionRepository.flush();
        memberSubscriptionRepository.findCurrentByMemberId(request.getMember().getId(), today)
                .ifPresent(active -> { throw new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_ALREADY_EXISTS,
                        Map.of("requestId", id, "currentActiveSubscriptionId", active.getId())); });
        Instant now = Instant.now(clock);
        request.approve(admin, now, today);
        memberSubscriptionRepository.saveAndFlush(request);
        notificationPublisher.publish(request.getMember().getId(), NotificationType.SUBSCRIPTION_APPROVED,
                "Đăng ký gói tập đã được duyệt",
                "Gói " + request.getPackageNameSnapshot() + " đã được kích hoạt.",
                "/member/subscription", "subscription-approved:" + request.getId()
                        + ":recipient:" + request.getMember().getId());
        return new ApprovalResponse(request.getId(), request.getMember().getId(), request.getMembershipPackage().getId(),
                request.getPackageNameSnapshot(), request.getStatus().name(), SubscriptionRequestType.NEW_SUBSCRIPTION,
                null, null, request.getStartDate(), request.getEndDate(), null, null, admin.getEmail(), now);
    }

    private ApprovalResponse approveRenewal(User admin, Long id) {
        SubscriptionRenewalRequest request = renewalRequestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> notPending(id, SubscriptionRequestType.RENEWAL));
        if (request.getStatus() != RenewalRequestStatus.PENDING) throw notPending(id, SubscriptionRequestType.RENEWAL);
        if (!request.getMembershipPackage().isActive()) {
            throw new BusinessException(ErrorCode.MEMBERSHIP_PACKAGE_INACTIVE,
                    Map.of("requestId", id, "packageId", request.getMembershipPackage().getId(), "packageStatus", "INACTIVE"));
        }
        MemberSubscription subscription = memberSubscriptionRepository.findByIdForUpdate(request.getActiveSubscription().getId())
                .filter(item -> item.getStatus() == SubscriptionStatus.ACTIVE
                        && item.getStartDate() != null && item.getEndDate() != null
                        && !businessDate().isBefore(item.getStartDate())
                        && businessDate().isBefore(item.getEndDate()))
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBSCRIPTION_NOT_FOUND,
                        Map.of("renewalRequestId", id, "activeSubscriptionId", request.getActiveSubscription().getId())));
        LocalDate previousEnd = subscription.getEndDate();
        LocalDate newEnd = previousEnd.plusMonths(request.getPackageDurationMonthsSnapshot());
        Instant now = Instant.now(clock);
        subscription.extendEndDate(newEnd);
        request.process(admin, previousEnd, newEnd, now);
        memberSubscriptionRepository.saveAndFlush(subscription);
        renewalRequestRepository.saveAndFlush(request);
        notificationPublisher.publish(request.getMember().getId(), NotificationType.RENEWAL_APPROVED,
                "Gia hạn gói tập thành công", "Yêu cầu gia hạn của bạn đã được phê duyệt.",
                "/member/subscription", "renewal-approved:" + request.getId()
                        + ":recipient:" + request.getMember().getId());
        return new ApprovalResponse(subscription.getId(), subscription.getMember().getId(),
                subscription.getMembershipPackage().getId(), subscription.getPackageNameSnapshot(), subscription.getStatus().name(),
                SubscriptionRequestType.RENEWAL, request.getId(), request.getStatus().name(), subscription.getStartDate(),
                subscription.getEndDate(), previousEnd, newEnd, admin.getEmail(), now);
    }

    private User currentAdmin(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getAuthorities().stream()
                .noneMatch(a -> RoleName.ROLE_ADMIN.name().equals(a.getAuthority()))) {
            throw new AccessDeniedException("ROLE_ADMIN is required");
        }
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
        return userRepository.findByIdForUpdate(principal.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
    }

    private User currentAdminForRead(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getAuthorities().stream()
                .noneMatch(a -> RoleName.ROLE_ADMIN.name().equals(a.getAuthority()))) {
            throw new AccessDeniedException("ROLE_ADMIN is required");
        }
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR));
    }

    private LocalDate businessDate() { return LocalDate.now(clock.withZone(BUSINESS_ZONE)); }

    private BusinessException notPending(Long id, SubscriptionRequestType type) {
        return new BusinessException(ErrorCode.VALIDATION_ERROR,
                Map.of("requestId", id, "requestType", type.name(), "currentStatus", "NOT_PENDING"));
    }

    private BusinessException conflict(Long id, SubscriptionRequestType type) {
        return new BusinessException(ErrorCode.CONCURRENT_UPDATE,
                Map.of("requestId", id, "resourceType", type.name(), "retryAfterReload", true));
    }
}
