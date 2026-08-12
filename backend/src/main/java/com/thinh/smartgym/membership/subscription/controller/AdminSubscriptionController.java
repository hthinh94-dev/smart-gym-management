package com.thinh.smartgym.membership.subscription.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.membership.subscription.dto.*;
import com.thinh.smartgym.membership.subscription.service.SubscriptionApprovalService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Admin Subscriptions", description = "Duyệt và hủy yêu cầu subscription")
@SecurityRequirement(name = "bearerAuth")
public class AdminSubscriptionController {

    private final SubscriptionApprovalService approvalService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Danh sách yêu cầu subscription PENDING")
    public ApiResponse<PageResponse<AdminSubscriptionRequestResponse>> list(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(required = false) SubscriptionRequestType requestType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new com.thinh.smartgym.common.exception.BusinessException(
                    com.thinh.smartgym.common.exception.ErrorCode.VALIDATION_ERROR,
                    java.util.Map.of("field", "page/size", "constraint", "page >= 0 và size từ 1 đến 100"));
        }
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return ApiResponse.success("Lấy danh sách subscription ACTIVE thành công",
                    approvalService.listActive(principal, page, size));
        }
        if (!"PENDING".equalsIgnoreCase(status)) {
            return ApiResponse.success("Không có request phù hợp", new PageResponse<>(java.util.List.of(), 0, 0, page, size));
        }
        return ApiResponse.success("Lấy danh sách yêu cầu subscription thành công",
                approvalService.listPending(principal, requestType, page, size));
    }

    @PostMapping(value = "/{id}/approve", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Phê duyệt đăng ký mới hoặc renewal")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.ApprovalSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<ApprovalResponse> approve(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody ApproveSubscriptionRequest request) {
        return ApiResponse.success("Phê duyệt yêu cầu subscription thành công",
                approvalService.approve(principal, id, request));
    }

    @PostMapping(value = "/{id}/cancel", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Hủy subscription PENDING hoặc ACTIVE")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.CancelSubscriptionSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<CancelSubscriptionResponse> cancel(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CancelSubscriptionRequest request) {
        return ApiResponse.success("Hủy subscription thành công", approvalService.cancel(principal, id, request));
    }
}
