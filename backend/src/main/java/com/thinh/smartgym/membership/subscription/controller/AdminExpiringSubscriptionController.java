package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.membership.subscription.dto.ExpiringSubscriptionResponse;
import com.thinh.smartgym.membership.subscription.service.ExpiringSubscriptionService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/subscriptions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Subscriptions")
public class AdminExpiringSubscriptionController {

    private final ExpiringSubscriptionService expiringService;

    @GetMapping("/expiring")
    @Operation(summary = "Danh sách Subscription sắp hết hạn trong 1-30 ngày")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.ExpiringSubscriptionListSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "withinDays ngoài 1-30 (VAL-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Thiếu ROLE_ADMIN hoặc tài khoản bị chặn",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<List<ExpiringSubscriptionResponse>> getExpiring(
            @AuthenticationPrincipal AuthenticatedUserPrincipal admin,
            @RequestParam(defaultValue = "30") int withinDays) {
        return ApiResponse.success("Lấy danh sách Subscription sắp hết hạn thành công",
                expiringService.getForAdmin(admin, withinDays));
    }
}
