package com.thinh.smartgym.auth.repository;

import com.thinh.smartgym.auth.entity.RoleTransitionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleTransitionAuditRepository extends JpaRepository<RoleTransitionAudit, Long> {
}
