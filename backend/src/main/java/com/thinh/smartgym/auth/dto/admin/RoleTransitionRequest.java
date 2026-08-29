package com.thinh.smartgym.auth.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Yêu cầu chuyển Member thành PT")
public record RoleTransitionRequest(
        @NotNull(message = "targetRole là bắt buộc.")
        @Pattern(regexp = "ROLE_PT", message = "targetRole chỉ được phép là ROLE_PT.")
        @Schema(example = "ROLE_PT", allowableValues = {"ROLE_PT"})
        String targetRole
) {
}
