package com.thinh.smartgym.common.config;

import com.thinh.smartgym.auth.dto.CurrentUserResponse;
import com.thinh.smartgym.auth.dto.LoginResponse;
import com.thinh.smartgym.auth.dto.RegisterResponse;
import com.thinh.smartgym.auth.dto.admin.AdminUserResponse;
import com.thinh.smartgym.auth.dto.admin.LockUserResponse;
import com.thinh.smartgym.auth.dto.admin.UnlockUserResponse;
import com.thinh.smartgym.auth.dto.admin.RoleTransitionResponse;
import com.thinh.smartgym.common.response.ApiResponse;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.member.dto.MemberProfileResponse;
import com.thinh.smartgym.membership.dto.MembershipPackageResponse;
import com.thinh.smartgym.membership.assignment.dto.PtMemberAssignmentResponse;
import com.thinh.smartgym.membership.subscription.dto.SubscriptionResponse;
import com.thinh.smartgym.membership.subscription.dto.AdminSubscriptionRequestResponse;
import com.thinh.smartgym.membership.subscription.dto.ApprovalResponse;
import com.thinh.smartgym.membership.subscription.dto.CancelSubscriptionResponse;
import com.thinh.smartgym.membership.subscription.dto.CancelRenewalRequestResponse;
import com.thinh.smartgym.membership.subscription.dto.RenewalRequestResponse;
import com.thinh.smartgym.membership.subscription.dto.ExpiringSubscriptionResponse;
import com.thinh.smartgym.progress.dto.BodyProgressResponse;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse;
import com.thinh.smartgym.admin.statistics.dto.AdminStatisticsResponse;
import com.thinh.smartgym.exercise.dto.ExerciseResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanCurrentResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogResponse;
import com.thinh.smartgym.notification.dto.NotificationResponse;
import com.thinh.smartgym.notification.dto.UnreadCountResponse;
import com.thinh.smartgym.notification.dto.ReadAllResponse;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Concrete generic envelopes used only to expose accurate OpenAPI response schemas.
 */
public final class OpenApiResponseSchemas {

    private OpenApiResponseSchemas() {
    }

    @Schema(name = "RegisterSuccessResponse")
    public static final class RegisterSuccessResponse extends ApiResponse<RegisterResponse> {
    }

    @Schema(name = "LoginSuccessResponse")
    public static final class LoginSuccessResponse extends ApiResponse<LoginResponse> {
    }

    @Schema(name = "CurrentUserSuccessResponse")
    public static final class CurrentUserSuccessResponse extends ApiResponse<CurrentUserResponse> {
    }

    @Schema(name = "MemberProfileSuccessResponse")
    public static final class MemberProfileSuccessResponse extends ApiResponse<MemberProfileResponse> {
    }

    public static final class BodyProgressSuccessResponse extends ApiResponse<BodyProgressResponse> {
    }

    public static final class BodyProgressListSuccessResponse
            extends ApiResponse<java.util.List<BodyProgressResponse>> {
    }

    @Schema(name = "ProgressAnalyticsSuccessResponse")
    public static final class ProgressAnalyticsSuccessResponse
            extends ApiResponse<ProgressAnalyticsResponse> {
    }

    @Schema(name = "AdminStatisticsSuccessResponse")
    public static final class AdminStatisticsSuccessResponse
            extends ApiResponse<AdminStatisticsResponse> {
    }

    @Schema(name = "MembershipPackageSuccessResponse")
    public static final class MembershipPackageSuccessResponse
            extends ApiResponse<MembershipPackageResponse> {
    }

    @Schema(name = "MembershipPackageListSuccessResponse")
    public static final class MembershipPackageListSuccessResponse
            extends ApiResponse<java.util.List<MembershipPackageResponse>> {
    }

    @Schema(name = "SubscriptionSuccessResponse")
    public static final class SubscriptionSuccessResponse extends ApiResponse<SubscriptionResponse> {
    }

    @Schema(name = "RenewalRequestSuccessResponse")
    public static final class RenewalRequestSuccessResponse extends ApiResponse<RenewalRequestResponse> {
    }

    @Schema(name = "AdminSubscriptionPageSuccessResponse")
    public static final class AdminSubscriptionPageSuccessResponse
            extends ApiResponse<PageResponse<AdminSubscriptionRequestResponse>> {
    }

    @Schema(name = "ApprovalSuccessResponse")
    public static final class ApprovalSuccessResponse extends ApiResponse<ApprovalResponse> {
    }

    @Schema(name = "CancelSubscriptionSuccessResponse")
    public static final class CancelSubscriptionSuccessResponse extends ApiResponse<CancelSubscriptionResponse> {
    }

    @Schema(name = "CancelRenewalRequestSuccessResponse")
    public static final class CancelRenewalRequestSuccessResponse
            extends ApiResponse<CancelRenewalRequestResponse> {
    }

    @Schema(name = "ExpiringSubscriptionListSuccessResponse")
    public static final class ExpiringSubscriptionListSuccessResponse
            extends ApiResponse<java.util.List<ExpiringSubscriptionResponse>> {
    }

    @Schema(name = "PtMemberAssignmentSuccessResponse")
    public static final class PtMemberAssignmentSuccessResponse
            extends ApiResponse<PtMemberAssignmentResponse> {
    }

    @Schema(name = "PtMemberAssignmentListSuccessResponse")
    public static final class PtMemberAssignmentListSuccessResponse
            extends ApiResponse<java.util.List<PtMemberAssignmentResponse>> {
    }

    @Schema(name = "AdminUserPageSuccessResponse")
    public static final class AdminUserPageSuccessResponse
            extends ApiResponse<PageResponse<AdminUserResponse>> {
    }

    @Schema(name = "LockUserSuccessResponse")
    public static final class LockUserSuccessResponse extends ApiResponse<LockUserResponse> {
    }

    @Schema(name = "UnlockUserSuccessResponse")
    public static final class UnlockUserSuccessResponse extends ApiResponse<UnlockUserResponse> {
    }

    @Schema(name = "RoleTransitionSuccessResponse")
    public static final class RoleTransitionSuccessResponse extends ApiResponse<RoleTransitionResponse> {
    }

    @Schema(name = "ExerciseSuccessResponse")
    public static final class ExerciseSuccessResponse extends ApiResponse<ExerciseResponse> {
    }

    @Schema(name = "ExercisePageSuccessResponse")
    public static final class ExercisePageSuccessResponse
            extends ApiResponse<PageResponse<ExerciseResponse>> {
    }

    @Schema(name = "WorkoutPlanCurrentSuccessResponse")
    public static final class WorkoutPlanCurrentSuccessResponse
            extends ApiResponse<WorkoutPlanCurrentResponse> {
    }

    @Schema(name = "WorkoutPlanActivationSuccessResponse")
    public static final class WorkoutPlanActivationSuccessResponse
            extends ApiResponse<WorkoutPlanActivationResponse> {
    }

    @Schema(name = "RecommendationSuccessResponse")
    public static final class RecommendationSuccessResponse extends ApiResponse<RecommendationResponse> {
    }

    @Schema(name = "WorkoutLogSuccessResponse")
    public static final class WorkoutLogSuccessResponse extends ApiResponse<WorkoutLogResponse> {
    }

    @Schema(name = "WorkoutLogPageSuccessResponse")
    public static final class WorkoutLogPageSuccessResponse
            extends ApiResponse<PageResponse<WorkoutLogResponse>> {
    }

    @Schema(name = "WorkoutLogHistorySuccessResponse")
    public static final class WorkoutLogHistorySuccessResponse
            extends ApiResponse<WorkoutLogHistoryResponse> {
    }

    @Schema(name = "NotificationPageSuccessResponse")
    public static final class NotificationPageSuccessResponse
            extends ApiResponse<PageResponse<NotificationResponse>> {
    }

    @Schema(name = "UnreadCountSuccessResponse")
    public static final class UnreadCountSuccessResponse
            extends ApiResponse<UnreadCountResponse> {
    }

    @Schema(name = "ReadAllNotificationsSuccessResponse")
    public static final class ReadAllNotificationsSuccessResponse
            extends ApiResponse<ReadAllResponse> {
    }
}
