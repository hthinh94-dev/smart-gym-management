package com.thinh.smartgym.membership.subscription.repository.projection;

import java.time.LocalDate;

public interface ExpiringSubscriptionProjection {
    Long getSubscriptionId();
    Long getMemberId();
    String getMemberFullName();
    String getMemberEmail();
    String getPackageName();
    LocalDate getStartDate();
    LocalDate getEndDate();
    Integer getDaysRemaining();
}
