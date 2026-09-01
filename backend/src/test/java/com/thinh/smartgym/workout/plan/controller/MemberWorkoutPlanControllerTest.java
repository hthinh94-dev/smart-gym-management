package com.thinh.smartgym.workout.plan.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusAccessDeniedException;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutDayResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanArchiveResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateRequest;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanCurrentResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseResponse;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanQueryService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanActivationService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanArchiveService;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanExerciseUpdateService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberWorkoutPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutPlanQueryService workoutPlanQueryService;

    @MockitoBean
    private WorkoutPlanActivationService workoutPlanActivationService;

    @MockitoBean
    private WorkoutPlanArchiveService workoutPlanArchiveService;

    @MockitoBean
    private WorkoutPlanExerciseUpdateService workoutPlanExerciseUpdateService;

    @Test
    void memberReadsCurrentPlanWithNestedSchedule() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanQueryService.getCurrentPlan(member)).thenReturn(response());

        mockMvc.perform(get("/api/v1/member/workout-plans/current")
                        .with(authentication(token(member))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.workoutPlanId").value(900))
                .andExpect(jsonPath("$.data.workoutSchedule[0].dayNumber").value(1))
                .andExpect(jsonPath("$.data.workoutSchedule[0].exercises[0].exerciseName")
                        .value("Barbell Squat"))
                .andExpect(jsonPath("$.data.memberId").doesNotExist());
    }

    @Test
    void noActivePlanReturnsWrk001() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanQueryService.getCurrentPlan(member))
                .thenThrow(new BusinessException(
                        ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                        "Không tìm thấy giáo án ACTIVE của hội viên.",
                        java.util.Map.of("requiredPlanStatus", "ACTIVE")
                ));

        mockMvc.perform(get("/api/v1/member/workout-plans/current")
                        .with(authentication(token(member))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WRK-001"))
                .andExpect(jsonPath("$.details.requiredPlanStatus").value("ACTIVE"));
    }

    @Test
    void missingJwtReturnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/member/workout-plans/current"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
        verify(workoutPlanQueryService, never()).getCurrentPlan(null);
    }

    @Test
    void wrongRoleReturnsAuth002() throws Exception {
        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);
        mockMvc.perform(get("/api/v1/member/workout-plans/current")
                        .with(authentication(token(admin))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
        verify(workoutPlanQueryService, never()).getCurrentPlan(admin);
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"LOCKED", "DISABLED"})
    void blockedAccountReturnsSpecificAccountCode(AccountStatus status) throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanQueryService.getCurrentPlan(member))
                .thenThrow(new AccountStatusAccessDeniedException(status));

        mockMvc.perform(get("/api/v1/member/workout-plans/current")
                        .with(authentication(token(member))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(status == AccountStatus.LOCKED
                        ? "ACC-004" : "ACC-006"));
    }

    @Test
    void openApiExposesCurrentPlanContract() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/current'].get.security[0].bearerAuth")
                        .isArray())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/current'].get.responses['200']"
                        + ".content['application/json'].schema['$ref']",
                        endsWith("/WorkoutPlanCurrentSuccessResponse")))
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/current'].get.responses['401']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/current'].get.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/current'].get.responses['404']").exists());
    }

    @Test
    void memberActivatesDraftPlan() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanActivationService.activate(member, 200L)).thenReturn(
                new WorkoutPlanActivationResponse(200L, WorkoutPlanStatus.DRAFT,
                        WorkoutPlanStatus.ACTIVE, 100L, Instant.parse("2026-08-16T03:00:00Z")));

        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/activate", 200L)
                        .with(authentication(token(member))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.workoutPlanId").value(200))
                .andExpect(jsonPath("$.data.previousStatus").value("DRAFT"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.archivedWorkoutPlanId").value(100));
    }

    @Test
    void activationWithoutJwtReturnsAcc005() throws Exception {
        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/activate", 200L))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
        verify(workoutPlanActivationService, never()).activate(null, 200L);
    }

    @Test
    void activationWithWrongRoleReturnsAuth002() throws Exception {
        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);
        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/activate", 200L)
                        .with(authentication(token(admin))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
        verify(workoutPlanActivationService, never()).activate(admin, 200L);
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"LOCKED", "DISABLED"})
    void activationWithBlockedAccountReturnsSpecificAccountCode(AccountStatus status) throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanActivationService.activate(member, 200L))
                .thenThrow(new AccountStatusAccessDeniedException(status));

        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/activate", 200L)
                        .with(authentication(token(member))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(status == AccountStatus.LOCKED
                        ? "ACC-004" : "ACC-006"));
    }

    @Test
    void activationMapsSubscriptionRequired() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanActivationService.activate(member, 200L))
                .thenThrow(new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));

        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/activate", 200L)
                        .with(authentication(token(member))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("SUB-001"));
    }

    @Test
    void activationOpenApiExposesAllRequiredResponses() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['200']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['400']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['401']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['403']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['404']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/member/workout-plans/{id}/activate'].patch.responses['409']")
                        .exists());
    }

    @Test
    void memberArchivesOwnedPlan() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanArchiveService.archive(member, 200L)).thenReturn(
                new WorkoutPlanArchiveResponse(200L, WorkoutPlanStatus.ACTIVE,
                        WorkoutPlanStatus.ARCHIVED, Instant.parse("2026-08-31T10:00:00Z")));

        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/archive", 200L)
                        .with(authentication(token(member))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.previousStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.status").value("ARCHIVED"));
    }

    @Test
    void archiveRequiresJwtAndMemberRole() throws Exception {
        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/archive", 200L))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));

        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);
        mockMvc.perform(patch("/api/v1/member/workout-plans/{id}/archive", 200L)
                        .with(authentication(token(admin))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
    }

    @Test
    void memberUpdatesOwnedExerciseDetail() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(workoutPlanExerciseUpdateService.update(eq(member), eq(200L), eq(300L), any(WorkoutPlanExerciseUpdateRequest.class)))
                .thenReturn(new WorkoutPlanExerciseUpdateResponse(
                        new WorkoutPlanExerciseResponse(12L, 300L, "Bench Press", 1, 4, 10,
                                new BigDecimal("8.0"), 120, "Controlled tempo"),
                        Instant.parse("2026-08-31T10:00:00Z")));

        mockMvc.perform(patch("/api/v1/member/workout-plans/200/exercises/300")
                        .with(authentication(token(member)))
                        .contentType("application/json")
                        .content("{\"exerciseId\":12,\"plannedSets\":4,\"plannedReps\":10,\"plannedRpe\":8,\"restSeconds\":120,\"notes\":\"Controlled tempo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.exercise.exerciseId").value(12))
                .andExpect(jsonPath("$.data.exercise.plannedSets").value(4));
    }

    @Test
    void exerciseUpdateRequiresJwtAndMemberRole() throws Exception {
        mockMvc.perform(patch("/api/v1/member/workout-plans/200/exercises/300")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);
        mockMvc.perform(patch("/api/v1/member/workout-plans/200/exercises/300")
                        .with(authentication(token(admin)))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
    }

    private WorkoutPlanCurrentResponse response() {
        return new WorkoutPlanCurrentResponse(900L, "M4 Strength", WorkoutPlanStatus.ACTIVE,
                WorkoutPlanSource.MANUAL, Instant.parse("2026-08-15T03:00:00Z"),
                List.of(new WorkoutDayResponse(1, "Lower", "Legs", List.of(
                        new WorkoutPlanExerciseResponse(1L, 1055L, "Barbell Squat", 1, 4, 8,
                                new BigDecimal("8.0"), 120, null)
                ))));
    }

    private UsernamePasswordAuthenticationToken token(AuthenticatedUserPrincipal principal) {
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Workout User", roleName.name().toLowerCase() + "@test.local",
                "hash", AccountStatus.ACTIVE);
        user.setId(roleName == RoleName.ROLE_MEMBER ? 101L : 102L);
        Role role = new Role(roleName);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
