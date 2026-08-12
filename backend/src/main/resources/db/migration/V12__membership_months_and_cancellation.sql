ALTER TABLE membership_packages
    ADD COLUMN duration_months TINYINT NULL AFTER duration_days;

UPDATE membership_packages
SET duration_months = CASE duration_days
    WHEN 30 THEN 1
    WHEN 90 THEN 3
    WHEN 180 THEN 6
    WHEN 365 THEN 12
    ELSE LEAST(36, GREATEST(1, ROUND(duration_days / 30.4375)))
END;

ALTER TABLE membership_packages
    MODIFY duration_months TINYINT NOT NULL,
    ADD CONSTRAINT chk_membership_packages_duration_months
        CHECK (duration_months BETWEEN 1 AND 36);

ALTER TABLE member_subscriptions
    ADD COLUMN package_duration_months_snapshot TINYINT NULL
        AFTER package_duration_days_snapshot;

UPDATE member_subscriptions subscription
JOIN membership_packages package_item ON package_item.id = subscription.package_id
SET subscription.package_duration_months_snapshot = package_item.duration_months;

ALTER TABLE member_subscriptions
    MODIFY package_duration_months_snapshot TINYINT NOT NULL,
    ADD CONSTRAINT chk_member_subscriptions_duration_months
        CHECK (package_duration_months_snapshot BETWEEN 1 AND 36);

ALTER TABLE subscription_renewal_requests
    ADD COLUMN package_duration_months_snapshot TINYINT NULL
        AFTER package_duration_days_snapshot,
    ADD COLUMN cancelled_by_user_id BIGINT NULL AFTER processed_at,
    ADD COLUMN cancelled_at TIMESTAMP(6) NULL AFTER cancelled_by_user_id;

UPDATE subscription_renewal_requests renewal
JOIN membership_packages package_item ON package_item.id = renewal.package_id
SET renewal.package_duration_months_snapshot = package_item.duration_months;

ALTER TABLE subscription_renewal_requests
    MODIFY package_duration_months_snapshot TINYINT NOT NULL,
    DROP CHECK chk_subscription_renewal_requests_status,
    DROP CHECK ck_subscription_renewal_requests_state,
    ADD CONSTRAINT fk_subscription_renewal_requests_canceller
        FOREIGN KEY (cancelled_by_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    ADD CONSTRAINT chk_subscription_renewal_requests_status
        CHECK (status IN ('PENDING', 'PROCESSED', 'CANCELLED')),
    ADD CONSTRAINT chk_subscription_renewal_requests_duration_months
        CHECK (package_duration_months_snapshot BETWEEN 1 AND 36),
    ADD CONSTRAINT ck_subscription_renewal_requests_state CHECK (
        (
            status = 'PENDING'
            AND previous_end_date IS NULL
            AND new_end_date IS NULL
            AND processed_at IS NULL
            AND cancelled_at IS NULL
        )
        OR
        (
            status = 'PROCESSED'
            AND previous_end_date IS NOT NULL
            AND new_end_date IS NOT NULL
            AND new_end_date > previous_end_date
            AND processed_at IS NOT NULL
            AND cancelled_at IS NULL
        )
        OR
        (
            status = 'CANCELLED'
            AND previous_end_date IS NULL
            AND new_end_date IS NULL
            AND processed_at IS NULL
            AND cancelled_at IS NOT NULL
            AND cancelled_by_user_id IS NOT NULL
        )
    );

CREATE INDEX idx_renewal_requests_status_cancelled_at
    ON subscription_renewal_requests (status, cancelled_at);
