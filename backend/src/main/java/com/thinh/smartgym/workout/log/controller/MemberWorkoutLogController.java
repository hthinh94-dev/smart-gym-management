package com.thinh.smartgym.workout.log.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertRequest;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertResult;
import com.thinh.smartgym.workout.log.service.WorkoutLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Validated
@RequestMapping("/api/v1/member/workout-logs")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Member Workout Log", description = "Ghi và xem lịch sử nhật ký tập luyện")
public class MemberWorkoutLogController {
    private final WorkoutLogService service;
    public MemberWorkoutLogController(WorkoutLogService service) { this.service = service; }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Ghi hoặc cập nhật nhật ký tập luyện")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Ghi nhật ký mới thành công", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.WorkoutLogSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cập nhật nhật ký cùng ngày thành công", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.WorkoutLogSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ (VAL-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Thiếu Subscription ACTIVE (SUB-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy detail ACTIVE (WRK-001)", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<WorkoutLogResponse>> upsert(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @Valid @RequestBody WorkoutLogUpsertRequest request) {
        WorkoutLogUpsertResult result = service.upsert(principal, request);
        String message = result.created()
                ? "Ghi nhật ký tập luyện thành công"
                : "Nhật ký cùng ngày đã được cập nhật thành công";
        return ResponseEntity.status(result.created() ? 201 : 200)
                .body(ApiResponse.success(message, result.response()));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lấy lịch sử nhật ký tập luyện")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lấy lịch sử thành công", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.WorkoutLogPageSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Tham số phân trang hoặc khoảng ngày không hợp lệ", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<PageResponse<WorkoutLogResponse>> history(@AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) @Min(1) Long exerciseId) {
        return ApiResponse.success("Lấy lịch sử nhật ký tập luyện thành công", service.history(principal, page, size, startDate, endDate, exerciseId));
    }

    @GetMapping(value = "/exercises/{exerciseId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Lấy lịch sử nhật ký theo bài tập")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lấy lịch sử bài tập thành công", content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.WorkoutLogHistorySuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy bài tập", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<WorkoutLogHistoryResponse> exerciseHistory(@AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                                                    @PathVariable @Min(1) Long exerciseId) {
        return ApiResponse.success("Lấy lịch sử tập luyện theo bài tập thành công", service.exerciseHistory(principal, exerciseId));
    }
}
