package com.thinh.smartgym.auth.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Kết quả chuyển vai trò tài khoản")
public record RoleTransitionResponse(
        Long userId, String email, String oldRole, String newRole,
        Long actorUserId, Instant updatedAt, String result
) {
}
