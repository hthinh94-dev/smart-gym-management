package com.thinh.smartgym.membership.assignment.controller;

import com.thinh.smartgym.common.config.OpenApiResponseSchemas;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.ErrorResponse;
import com.thinh.smartgym.membership.assignment.dto.CreatePtMemberAssignmentRequest;
import com.thinh.smartgym.membership.assignment.dto.PtMemberAssignmentResponse;
import com.thinh.smartgym.membership.assignment.service.PtMemberAssignmentService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/pt-assignments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin PT Assignments")
public class AdminPtAssignmentController {

    private final PtMemberAssignmentService assignmentService;

    @PostMapping
    @Operation(summary = "Phân công PT cho Member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.PtMemberAssignmentSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "User không tồn tại, sai role hoặc assignment trùng (VAL-001)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT thiếu, sai hoặc hết hạn (ACC-005)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Thiếu ROLE_ADMIN hoặc tài khoản bị chặn",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<PtMemberAssignmentResponse>> assign(
            @AuthenticationPrincipal AuthenticatedUserPrincipal admin,
            @Valid @RequestBody CreatePtMemberAssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Phân công PT thành công", assignmentService.assign(admin, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Ngừng phân công PT cho Member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.PtMemberAssignmentSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<PtMemberAssignmentResponse> unassign(
            @AuthenticationPrincipal AuthenticatedUserPrincipal admin, @PathVariable Long id) {
        return ApiResponse.success("Ngừng phân công PT thành công", assignmentService.unassign(admin, id));
    }

    @GetMapping
    @Operation(summary = "Danh sách phân công PT-Member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    content = @Content(schema = @Schema(implementation = OpenApiResponseSchemas.PtMemberAssignmentListSuccessResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ApiResponse<List<PtMemberAssignmentResponse>> list(
            @AuthenticationPrincipal AuthenticatedUserPrincipal admin) {
        return ApiResponse.success("Lấy danh sách phân công thành công", assignmentService.list(admin));
    }
}
