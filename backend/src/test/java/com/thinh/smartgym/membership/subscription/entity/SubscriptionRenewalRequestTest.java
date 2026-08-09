package com.thinh.smartgym.membership.subscription.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SubscriptionRenewalRequestTest {
    @Test
    void constructor_ShouldSnapshotPackageDurationAndStayPending() {
        User member = new User("Member", "member@smartgym.test", "hash", AccountStatus.ACTIVE);
        MembershipPackage packageEntity = packageEntity();
        SubscriptionRenewalRequest request = new SubscriptionRenewalRequest(
                member, new MemberSubscription(member, packageEntity), packageEntity);

        assertThat(request.getStatus()).isEqualTo(RenewalRequestStatus.PENDING);
        assertThat(request.getPackageDurationDaysSnapshot()).isEqualTo((short) 90);
        assertThat(request.getPreviousEndDate()).isNull();
        assertThat(request.toString()).isEqualTo("SubscriptionRenewalRequest{id=null, status=PENDING}");
    }

    @Test
    void process_ShouldRecordDatesProcessorAndStatus() {
        User member = new User("Member", "member@smartgym.test", "hash", AccountStatus.ACTIVE);
        User admin = new User("Admin", "admin@smartgym.test", "hash", AccountStatus.ACTIVE);
        MembershipPackage packageEntity = packageEntity();
        SubscriptionRenewalRequest request = new SubscriptionRenewalRequest(
                member, new MemberSubscription(member, packageEntity), packageEntity);
        Instant processedAt = Instant.parse("2026-08-09T04:00:00Z");

        request.process(admin, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 30), processedAt);

        assertThat(request.getStatus()).isEqualTo(RenewalRequestStatus.PROCESSED);
        assertThat(request.getPreviousEndDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(request.getNewEndDate()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(request.getProcessedBy()).isSameAs(admin);
        assertThat(request.getProcessedAt()).isEqualTo(processedAt);
    }

    private MembershipPackage packageEntity() {
        return new MembershipPackage("Gói 90 ngày", "goi-90", null, (short) 90, new BigDecimal("1200000"));
    }
}
