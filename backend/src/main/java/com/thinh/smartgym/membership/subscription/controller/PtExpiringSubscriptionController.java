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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pt/subscriptions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "PT Subscriptions")
public class PtExpiringSubscriptionController {

    private final ExpiringSubscriptionService expiringService;

    @GetMapping("/expiring")
    @Operation(summary = "Subscription sắp hết hạn của Member được phân công")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.ExpiringSubscriptionListSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Thiếu ROLE_PT hoặc tài khoản bị chặn",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<List<ExpiringSubscriptionResponse>> getExpiring(
            @AuthenticationPrincipal AuthenticatedUserPrincipal pt) {
        return ApiResponse.success("Lấy danh sách Subscription sắp hết hạn thành công",
                expiringService.getForPt(pt));
    }
}
