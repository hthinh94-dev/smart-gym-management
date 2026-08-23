package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.notification.dto.NotificationResponse;
import com.thinh.smartgym.notification.dto.ReadAllResponse;
import com.thinh.smartgym.notification.dto.UnreadCountResponse;
import com.thinh.smartgym.notification.entity.Notification;
import com.thinh.smartgym.notification.repository.NotificationRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(AuthenticatedUserPrincipal principal,
                                                    int page, int size, boolean unreadOnly) {
        Long recipientId = validatePrincipal(principal);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(
                Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        var result = unreadOnly
                ? notificationRepository.findByRecipient_IdAndReadAtIsNull(recipientId, pageable)
                : notificationRepository.findByRecipient_Id(recipientId, pageable);
        return PageResponse.from(result.map(NotificationResponse::from));
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount(AuthenticatedUserPrincipal principal) {
        Long recipientId = validatePrincipal(principal);
        return new UnreadCountResponse(notificationRepository.countByRecipient_IdAndReadAtIsNull(recipientId));
    }

    @Transactional
    public NotificationResponse markRead(AuthenticatedUserPrincipal principal, Long id) {
        Long recipientId = validatePrincipal(principal);
        Notification notification = notificationRepository.findByIdAndRecipientIdForUpdate(id, recipientId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND));
        notification.markRead(Instant.now(clock));
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    @Transactional
    public ReadAllResponse markAllRead(AuthenticatedUserPrincipal principal) {
        Long recipientId = validatePrincipal(principal);
        return new ReadAllResponse(notificationRepository.markAllRead(recipientId, Instant.now(clock)));
    }

    private Long validatePrincipal(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
        return principal.getId();
    }
}
