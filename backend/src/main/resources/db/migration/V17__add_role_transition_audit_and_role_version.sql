ALTER TABLE users
    ADD COLUMN role_version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE role_transition_audits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_user_id BIGINT NULL,
    target_user_id BIGINT NULL,
    target_email VARCHAR(150) NULL,
    old_role VARCHAR(50) NULL,
    new_role VARCHAR(50) NULL,
    action VARCHAR(80) NOT NULL,
    result VARCHAR(20) NOT NULL,
    failure_reason VARCHAR(500) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_role_transition_audits_target_created (target_user_id, created_at DESC),
    INDEX idx_role_transition_audits_actor_created (actor_user_id, created_at DESC)
);
