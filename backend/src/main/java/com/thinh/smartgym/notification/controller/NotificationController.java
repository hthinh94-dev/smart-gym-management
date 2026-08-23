package com.thinh.smartgym.notification.controller;

import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.notification.dto.NotificationResponse;
import com.thinh.smartgym.notification.dto.ReadAllResponse;
import com.thinh.smartgym.notification.dto.UnreadCountResponse;
import com.thinh.smartgym.notification.service.NotificationService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Validated
@Tag(name = "Notifications", description = "Notification Center theo principal")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lấy danh sách thông báo")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Danh sách thông báo",
                content = @Content(schema = @Schema(implementation = com.thinh.smartgym.common.config.OpenApiResponseSchemas.NotificationPageSuccessResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT thiếu/sai/hết hạn (ACC-005)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Tài khoản bị khóa/vô hiệu hóa (ACC-004/ACC-006)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<PageResponse<NotificationResponse>> list(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "false") boolean unreadOnly
    ) {
        return ApiResponse.success("Lấy danh sách thông báo thành công",
                notificationService.list(principal, page, size, unreadOnly));
    }

    @GetMapping(value = "/unread-count", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lấy số thông báo chưa đọc")
    public ApiResponse<UnreadCountResponse> unreadCount(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        return ApiResponse.success("Lấy số thông báo chưa đọc thành công",
                notificationService.unreadCount(principal));
    }

    @PatchMapping(value = "/{id}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Đánh dấu một thông báo đã đọc")
    public ApiResponse<NotificationResponse> markRead(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable @Min(1) Long id) {
        return ApiResponse.success("Đánh dấu thông báo đã đọc thành công",
                notificationService.markRead(principal, id));
    }

    @PatchMapping(value = "/read-all", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Đánh dấu tất cả thông báo đã đọc")
    public ApiResponse<ReadAllResponse> markAllRead(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        return ApiResponse.success("Đánh dấu tất cả thông báo đã đọc thành công",
                notificationService.markAllRead(principal));
    }
}
