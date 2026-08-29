package com.thinh.smartgym.auth.service;

import com.thinh.smartgym.auth.entity.RoleTransitionAudit;
import com.thinh.smartgym.auth.repository.RoleTransitionAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleTransitionAuditService {
    private final RoleTransitionAuditRepository repository;

    @Transactional
    public void recordSuccess(Long actorId, Long targetId, String targetEmail, String oldRole,
                              String newRole, String action) {
        repository.save(new RoleTransitionAudit(actorId, targetId, targetEmail, oldRole,
                newRole, action, "SUCCESS", null));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long actorId, Long targetId, String targetEmail, String oldRole,
                              String newRole, String action, String reason) {
        repository.save(new RoleTransitionAudit(actorId, targetId, targetEmail, oldRole,
                newRole, action, "FAILURE", reason));
    }
}
