package com.thinh.smartgym.membership.subscription.repository;

import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRenewalRequestRepository extends JpaRepository<SubscriptionRenewalRequest, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT request FROM SubscriptionRenewalRequest request WHERE request.id = :id")
    Optional<SubscriptionRenewalRequest> findByIdForUpdate(@Param("id") Long id);

    Optional<SubscriptionRenewalRequest> findByActiveSubscriptionIdAndStatus(
            Long activeSubscriptionId, RenewalRequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT request FROM SubscriptionRenewalRequest request " +
            "WHERE request.id = :id AND request.member.id = :memberId")
    Optional<SubscriptionRenewalRequest> findOwnedByIdForUpdate(
            @Param("id") Long id, @Param("memberId") Long memberId);

    @EntityGraph(attributePaths = {"member", "membershipPackage", "activeSubscription"})
    List<SubscriptionRenewalRequest> findAllByStatusOrderByCreatedAtDesc(RenewalRequestStatus status);
}
