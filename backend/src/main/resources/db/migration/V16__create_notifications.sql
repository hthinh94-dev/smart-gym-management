CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    target_url VARCHAR(255) NULL,
    read_at TIMESTAMP(6) NULL,
    deduplication_key VARCHAR(150) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_recipient
        FOREIGN KEY (recipient_user_id) REFERENCES users(id),
    CONSTRAINT uk_notifications_deduplication_key UNIQUE (deduplication_key),
    INDEX idx_notifications_recipient_created (recipient_user_id, created_at DESC, id DESC),
    INDEX idx_notifications_recipient_read (recipient_user_id, read_at)
);
