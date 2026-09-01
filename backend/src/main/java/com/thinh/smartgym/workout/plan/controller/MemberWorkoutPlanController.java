package com.thinh.smartgym.workout.plan.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanCurrentResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanArchiveResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateRequest;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateResponse;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanArchiveService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanExerciseUpdateService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanActivationService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanQueryService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/member/workout-plans")
@RequiredArgsConstructor
@Tag(name = "Member Workout Plan", description = "Giáo án tập luyện hiện hành của hội viên")
@SecurityRequirement(name = "bearerAuth")
public class MemberWorkoutPlanController {

    private final WorkoutPlanQueryService workoutPlanQueryService;
    private final WorkoutPlanActivationService workoutPlanActivationService;
    private final WorkoutPlanArchiveService workoutPlanArchiveService;
    private final WorkoutPlanExerciseUpdateService workoutPlanExerciseUpdateService;

    @GetMapping(value = "/current", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Lấy giáo án ACTIVE hiện hành",
            description = "Đọc giáo án theo User ID trong principal; không nhận memberId từ client và không yêu cầu Subscription ACTIVE."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Lấy giáo án hiện hành thành công",
                content = @Content(schema = @Schema(
                        implementation = OpenApiResponseSchemas.WorkoutPlanCurrentSuccessResponse.class
                ))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Thiếu ROLE_MEMBER (AUTH-002) hoặc tài khoản bị chặn (ACC-004/ACC-006)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Chưa có giáo án ACTIVE (WRK-001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ApiResponse<WorkoutPlanCurrentResponse> getCurrentPlan(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal
    ) {
        return ApiResponse.success(
                "Lấy giáo án hiện hành thành công",
                workoutPlanQueryService.getCurrentPlan(principal)
        );
    }

    @PatchMapping(value = "/{id}/activate", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Kích hoạt giáo án DRAFT",
            description = "Kích hoạt giáo án thuộc Member hiện tại và archive giáo án ACTIVE cũ trong cùng transaction."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Kích hoạt giáo án thành công",
                content = @Content(schema = @Schema(
                        implementation = OpenApiResponseSchemas.WorkoutPlanActivationSuccessResponse.class
                ))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "ID, trạng thái hoặc cấu trúc giáo án không hợp lệ (VAL-001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "403",
                description = "Thiếu ROLE_MEMBER, tài khoản bị chặn hoặc không có Subscription hợp lệ",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Không tìm thấy hoặc không sở hữu giáo án (WRK-001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "409",
                description = "Xung đột cập nhật đồng thời (CON-001)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ApiResponse<WorkoutPlanActivationResponse> activate(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                "Kích hoạt giáo án thành công",
                workoutPlanActivationService.activate(principal, id)
        );
    }

    @PatchMapping(value = "/{id}/archive", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Hủy giáo án", description = "Chuyển giáo án DRAFT hoặc ACTIVE thuộc Member hiện tại sang ARCHIVED; không xóa lịch sử.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Hủy giáo án thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Trạng thái không hợp lệ (VAL-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT không hợp lệ (ACC-005)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sai role hoặc account status", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy hoặc không sở hữu giáo án (WRK-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Cập nhật đồng thời (CON-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<WorkoutPlanArchiveResponse> archive(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.success("Đã hủy giáo án thành công", workoutPlanArchiveService.archive(principal, id));
    }

    @PatchMapping(value = "/{planId}/exercises/{detailId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Chỉnh sửa bài tập trong giáo án",
            description = "Cập nhật detail thuộc Member hiện tại; detail ACTIVE đã có log được bảo vệ lịch sử.")
    public ApiResponse<WorkoutPlanExerciseUpdateResponse> updateExercise(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @PathVariable Long planId, @PathVariable Long detailId,
            @Valid @org.springframework.web.bind.annotation.RequestBody WorkoutPlanExerciseUpdateRequest request) {
        return ApiResponse.success("Đã cập nhật bài tập trong giáo án", workoutPlanExerciseUpdateService.update(
                principal, planId, detailId, request));
    }
}
