package com.thinh.smartgym.recommendation.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.service.RecommendationService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/member/recommendations")
@RequiredArgsConstructor
@Tag(name = "Member Recommendation", description = "Tạo và đọc lộ trình tập luyện/dinh dưỡng cá nhân hóa")
@SecurityRequirement(name = "bearerAuth")
public class MemberRecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Tạo lộ trình Recommendation", description = "Đọc profile của Member hiện tại, gọi AI hoặc fallback và lưu DRAFT nguyên tử.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tạo recommendation thành công hoặc fallback thành công",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.RecommendationSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Profile chưa đủ dữ liệu (VAL-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT không hợp lệ (ACC-005)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Subscription không hợp lệ (SUB-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "AI và fallback đều thất bại (AI-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<RecommendationResponse> generate(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        return ApiResponse.success("Lộ trình tập luyện và dinh dưỡng đã được tạo thành công.",
                recommendationService.generate(principal));
    }

    @GetMapping(value = "/latest", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lấy recommendation mới nhất của Member hiện tại")
    public ApiResponse<RecommendationResponse> latest(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        return ApiResponse.success("Lấy lộ trình đề xuất mới nhất thành công",
                recommendationService.getLatest(principal));
    }
}
