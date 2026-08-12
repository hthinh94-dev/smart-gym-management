ALTER TABLE member_subscriptions
    DROP CHECK ck_member_subscriptions_state,
    ADD CONSTRAINT ck_member_subscriptions_state CHECK (
        (
            status = 'PENDING'
            AND start_date IS NULL
            AND end_date IS NULL
            AND approved_at IS NULL
            AND cancelled_at IS NULL
        )
        OR
        (
            status IN ('ACTIVE', 'EXPIRED')
            AND start_date IS NOT NULL
            AND end_date IS NOT NULL
            AND approved_at IS NOT NULL
            AND end_date > start_date
            AND cancelled_at IS NULL
        )
        OR
        (
            status = 'CANCELLED'
            AND cancelled_at IS NOT NULL
            AND cancelled_by_user_id IS NOT NULL
            AND (
                (start_date IS NULL AND end_date IS NULL AND approved_at IS NULL)
                OR
                (start_date IS NOT NULL AND end_date IS NOT NULL AND approved_at IS NOT NULL)
            )
        )
    );
