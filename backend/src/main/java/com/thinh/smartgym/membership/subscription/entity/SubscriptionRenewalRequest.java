package com.thinh.smartgym.membership.subscription.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.persistence.BaseEntity;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "subscription_renewal_requests")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubscriptionRenewalRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private User member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "active_subscription_id", nullable = false)
    private MemberSubscription activeSubscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "package_id", nullable = false)
    private MembershipPackage membershipPackage;

    @Column(name = "package_duration_days_snapshot", nullable = false)
    private Short packageDurationDaysSnapshot;

    @Column(name = "package_duration_months_snapshot", nullable = false)
    private Byte packageDurationMonthsSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RenewalRequestStatus status = RenewalRequestStatus.PENDING;

    @Column(name = "previous_end_date")
    private LocalDate previousEndDate;

    @Column(name = "new_end_date")
    private LocalDate newEndDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by_user_id")
    private User processedBy;

    @Column(name = "processed_at")
    private java.time.Instant processedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by_user_id")
    private User cancelledBy;

    @Column(name = "cancelled_at")
    private java.time.Instant cancelledAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public SubscriptionRenewalRequest(User member, MemberSubscription activeSubscription,
                                     MembershipPackage membershipPackage) {
        this.member = Objects.requireNonNull(member);
        this.activeSubscription = Objects.requireNonNull(activeSubscription);
        this.membershipPackage = Objects.requireNonNull(membershipPackage);
        this.packageDurationDaysSnapshot = membershipPackage.getDurationDays();
        this.packageDurationMonthsSnapshot = membershipPackage.getDurationMonths();
        this.status = RenewalRequestStatus.PENDING;
    }

    public void cancel(User actor, java.time.Instant cancelledAt) {
        this.status = RenewalRequestStatus.CANCELLED;
        this.cancelledBy = Objects.requireNonNull(actor);
        this.cancelledAt = Objects.requireNonNull(cancelledAt);
    }

    public void process(User admin, LocalDate previousEndDate, LocalDate newEndDate,
                        java.time.Instant processedAt) {
        this.status = RenewalRequestStatus.PROCESSED;
        this.previousEndDate = Objects.requireNonNull(previousEndDate);
        this.newEndDate = Objects.requireNonNull(newEndDate);
        this.processedBy = Objects.requireNonNull(admin);
        this.processedAt = Objects.requireNonNull(processedAt);
    }

    @Override
    public String toString() {
        return "SubscriptionRenewalRequest{id=" + id + ", status=" + status + "}";
    }
}
