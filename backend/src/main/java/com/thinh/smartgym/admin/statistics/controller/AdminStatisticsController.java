package com.thinh.smartgym.admin.statistics.controller;

import com.thinh.smartgym.admin.statistics.dto.AdminStatisticsResponse;
import com.thinh.smartgym.admin.statistics.service.AdminStatisticsService;
import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/statistics")
@RequiredArgsConstructor
@Tag(name = "Admin Statistics", description = "Số liệu tổng quan cho Dashboard Admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminStatisticsController {

    private final AdminStatisticsService statisticsService;

    @GetMapping(value = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Lấy số liệu thống kê tổng quan",
            description = "Đếm trực tiếp trên DB số Member, subscription ACTIVE, tổng bài tập gốc và tổng giá trị subscription đã xác nhận."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Lấy số liệu thống kê tổng quan thành công",
                content = @Content(schema = @Schema(
                        implementation = OpenApiResponseSchemas.AdminStatisticsSuccessResponse.class
                ))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Thiếu ROLE_ADMIN (AUTH-002) hoặc Admin bị chặn (ACC-004/ACC-006)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ApiResponse<AdminStatisticsResponse> getSummary(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        return ApiResponse.success(
                "Lấy số liệu thống kê tổng quan thành công",
                statisticsService.getSummary(principal)
        );
    }
}
