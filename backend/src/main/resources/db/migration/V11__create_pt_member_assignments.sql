CREATE TABLE pt_member_assignments (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    pt_user_id      BIGINT       NOT NULL,
    member_user_id  BIGINT       NOT NULL,
    is_active       TINYINT(1)   NOT NULL DEFAULT 1,
    assigned_at     TIMESTAMP(6) NOT NULL,
    created_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_pt_member_assignments PRIMARY KEY (id),
    CONSTRAINT fk_pt_member_assignments_pt FOREIGN KEY (pt_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pt_member_assignments_member FOREIGN KEY (member_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT uk_pt_member_assignments_pair UNIQUE (pt_user_id, member_user_id),
    CONSTRAINT chk_pt_member_assignments_distinct_users CHECK (pt_user_id <> member_user_id),
    CONSTRAINT chk_pt_member_assignments_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_pt_member_assignments_pt_active
    ON pt_member_assignments (pt_user_id, is_active);

CREATE INDEX idx_pt_member_assignments_member_active
    ON pt_member_assignments (member_user_id, is_active);
