package com.thinh.smartgym.notification.repository;

import com.thinh.smartgym.notification.entity.Notification;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByDeduplicationKey(String deduplicationKey);

    Optional<Notification> findByDeduplicationKey(String deduplicationKey);

    Page<Notification> findByRecipient_Id(Long recipientId, Pageable pageable);

    Page<Notification> findByRecipient_IdAndReadAtIsNull(Long recipientId, Pageable pageable);

    long countByRecipient_IdAndReadAtIsNull(Long recipientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT notification FROM Notification notification WHERE notification.id = :id AND notification.recipient.id = :recipientId")
    Optional<Notification> findByIdAndRecipientIdForUpdate(@Param("id") Long id,
                                                            @Param("recipientId") Long recipientId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Notification notification
            SET notification.readAt = :readAt
            WHERE notification.recipient.id = :recipientId
              AND notification.readAt IS NULL
            """)
    int markAllRead(@Param("recipientId") Long recipientId, @Param("readAt") Instant readAt);
}
