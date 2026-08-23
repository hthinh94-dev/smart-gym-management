package com.thinh.smartgym.admin.statistics.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AdminStatisticsRepository {

    private final EntityManager entityManager;

    public long countMembers() {
        return ((Number) entityManager.createNativeQuery("""
            SELECT COUNT(DISTINCT u.id)
            FROM users u
            JOIN user_roles ur ON ur.user_id = u.id
            JOIN roles r ON r.id = ur.role_id
            WHERE r.name = 'ROLE_MEMBER'
            """).getSingleResult()).longValue();
    }

    public long countActiveSubscriptions(LocalDate today) {
        return ((Number) entityManager.createNativeQuery("""
            SELECT COUNT(*)
            FROM member_subscriptions ms
            WHERE ms.status = 'ACTIVE'
              AND ms.start_date <= :today
              AND :today < ms.end_date
            """).setParameter("today", today).getSingleResult()).longValue();
    }

    public long countExercises() {
        return ((Number) entityManager.createNativeQuery("SELECT COUNT(*) FROM exercises")
                .getSingleResult()).longValue();
    }

    public BigDecimal sumConfirmedSubscriptionValue() {
        return (BigDecimal) entityManager.createNativeQuery("""
            SELECT COALESCE(SUM(ms.package_price_snapshot), 0)
            FROM member_subscriptions ms
            WHERE ms.status IN ('ACTIVE', 'EXPIRED')
            """).getSingleResult();
    }
}
