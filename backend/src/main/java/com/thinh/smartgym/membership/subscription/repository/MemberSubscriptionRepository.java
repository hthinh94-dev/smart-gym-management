package com.thinh.smartgym.membership.subscription.repository;

import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.thinh.smartgym.membership.subscription.repository.projection.ExpiringSubscriptionProjection;

public interface MemberSubscriptionRepository extends JpaRepository<MemberSubscription, Long> {

    Optional<MemberSubscription> findByMemberIdAndStatus(Long memberId, SubscriptionStatus status);

    @Query("""
            SELECT subscription
            FROM MemberSubscription subscription
            WHERE subscription.member.id = :memberId
              AND subscription.status = com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus.ACTIVE
              AND subscription.startDate <= :businessDate
              AND subscription.endDate > :businessDate
            """)
    Optional<MemberSubscription> findCurrentByMemberId(
            @Param("memberId") Long memberId,
            @Param("businessDate") LocalDate businessDate
    );

    Optional<MemberSubscription> findByIdAndMemberId(Long subscriptionId, Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT subscription FROM MemberSubscription subscription WHERE subscription.id = :id")
    Optional<MemberSubscription> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"member", "membershipPackage"})
    @Query("SELECT subscription FROM MemberSubscription subscription WHERE subscription.status = :status ORDER BY subscription.createdAt DESC, subscription.id DESC")
    List<MemberSubscription> findAllByStatusOrderByCreatedAtDesc(SubscriptionStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT subscription
            FROM MemberSubscription subscription
            WHERE subscription.member.id = :memberId
            ORDER BY subscription.id
            """)
    List<MemberSubscription> findAllByMemberIdForUpdate(@Param("memberId") Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE MemberSubscription subscription
            SET subscription.status = com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus.EXPIRED
            WHERE subscription.status = com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus.ACTIVE
              AND subscription.endDate <= :businessDate
            """)
    int expireActiveSubscriptionsEndingOnOrBefore(@Param("businessDate") LocalDate businessDate);

    @Query(value = """
            SELECT ms.id AS subscriptionId,
                   u.id AS memberId,
                   u.full_name AS memberFullName,
                   u.email AS memberEmail,
                   ms.package_name_snapshot AS packageName,
                   ms.start_date AS startDate,
                   ms.end_date AS endDate,
                   DATEDIFF(ms.end_date, :businessDate) AS daysRemaining
            FROM member_subscriptions ms
            JOIN users u ON u.id = ms.member_id
            WHERE ms.status = 'ACTIVE'
              AND ms.start_date <= :businessDate
              AND DATEDIFF(ms.end_date, :businessDate) BETWEEN 1 AND :withinDays
            ORDER BY daysRemaining ASC, ms.id ASC
            """, nativeQuery = true)
    List<ExpiringSubscriptionProjection> findExpiringForAdmin(
            @Param("businessDate") LocalDate businessDate,
            @Param("withinDays") int withinDays);

    @Query(value = """
            SELECT ms.id AS subscriptionId,
                   u.id AS memberId,
                   u.full_name AS memberFullName,
                   u.email AS memberEmail,
                   ms.package_name_snapshot AS packageName,
                   ms.start_date AS startDate,
                   ms.end_date AS endDate,
                   DATEDIFF(ms.end_date, :businessDate) AS daysRemaining
            FROM member_subscriptions ms
            JOIN users u ON u.id = ms.member_id
            JOIN pt_member_assignments assignment
              ON assignment.member_user_id = ms.member_id
             AND assignment.pt_user_id = :ptId
             AND assignment.is_active = TRUE
            WHERE ms.status = 'ACTIVE'
              AND ms.start_date <= :businessDate
              AND DATEDIFF(ms.end_date, :businessDate) BETWEEN 1 AND :withinDays
            ORDER BY daysRemaining ASC, ms.id ASC
            """, nativeQuery = true)
    List<ExpiringSubscriptionProjection> findExpiringForPt(
            @Param("ptId") Long ptId,
            @Param("businessDate") LocalDate businessDate,
            @Param("withinDays") int withinDays);
}
