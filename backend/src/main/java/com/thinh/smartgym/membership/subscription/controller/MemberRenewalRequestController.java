package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.membership.subscription.dto.CancelRenewalRequestResponse;
import com.thinh.smartgym.membership.subscription.service.SubscriptionRenewalService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/member/renewal-requests")
@RequiredArgsConstructor
@Tag(name = "Member Subscriptions", description = "Quản lý yêu cầu gia hạn của hội viên")
@SecurityRequirement(name = "bearerAuth")
public class MemberRenewalRequestController {
    private final SubscriptionRenewalService subscriptionRenewalService;

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Hủy yêu cầu gia hạn đang chờ của hội viên")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.CancelRenewalRequestSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<CancelRenewalRequestResponse> cancel(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long id) {
        return ApiResponse.success("Đã hủy yêu cầu gia hạn gói tập",
                subscriptionRenewalService.cancelPendingRenewal(principal, id));
    }
}
