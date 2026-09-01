package com.thinh.smartgym.workout.log.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertRequest;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertResult;
import com.thinh.smartgym.workout.log.service.WorkoutLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberWorkoutLogControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private WorkoutLogService service;

    @Test
    void createsWorkoutLogWith201() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        WorkoutLogUpsertRequest request = request();
        when(service.upsert(member, request)).thenReturn(new WorkoutLogUpsertResult(response(), true));

        mockMvc.perform(post("/api/v1/member/workout-logs")
                        .with(authentication(token(member)))
                        .contentType("application/json")
                        .content("""
                                {"exerciseId":12,"workoutPlanDetailId":1055,"logDate":"2026-08-21",
                                 "actualSets":4,"actualReps":10,"weightUsedKg":22.5,"actualRpe":8}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.logId").value(8801));
    }

    @Test
    void repeatedWorkoutLogUses200UpdateResponse() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(service.upsert(eq(member), any(WorkoutLogUpsertRequest.class)))
                .thenReturn(new WorkoutLogUpsertResult(response(), false));

        mockMvc.perform(post("/api/v1/member/workout-logs")
                        .with(authentication(token(member)))
                        .contentType("application/json")
                        .content(validJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Nhật ký cùng ngày đã được cập nhật thành công"));
    }

    @Test
    void invalidActualBoundsReturnVal001WithoutCallingService() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);

        mockMvc.perform(post("/api/v1/member/workout-logs")
                        .with(authentication(token(member)))
                        .contentType("application/json")
                        .content("""
                                {"exerciseId":12,"workoutPlanDetailId":1055,"logDate":"2026-08-21",
                                 "actualSets":11,"actualReps":0,"weightUsedKg":-1,"actualRpe":11}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VAL-001"));
        verify(service, never()).upsert(any(), any());
    }

    @Test
    void missingJwtReturnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/member/workout-logs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
    }

    @Test
    void wrongRoleReturnsAuth002() throws Exception {
        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);
        mockMvc.perform(get("/api/v1/member/workout-logs")
                        .with(authentication(token(admin))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
        verify(service, never()).history(any(), any(Integer.class), any(Integer.class), any(), any(), any());
    }

    @Test
    void memberCanReadPagedAndExerciseHistory() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(service.history(eq(member), eq(0), eq(20), eq(LocalDate.of(2026, 8, 1)),
                eq(LocalDate.of(2026, 8, 21)), isNull()))
                .thenReturn(new PageResponse<>(List.of(), 0, 0, 0, 20));
        when(service.exerciseHistory(member, 12L))
                .thenReturn(new WorkoutLogHistoryResponse(12L, "Bench Press", List.of()));

        mockMvc.perform(get("/api/v1/member/workout-logs")
                        .with(authentication(token(member)))
                        .param("page", "0").param("size", "20")
                        .param("startDate", "2026-08-01").param("endDate", "2026-08-21"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageSize").value(20));

        mockMvc.perform(get("/api/v1/member/workout-logs/exercises/12")
                        .with(authentication(token(member))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.exerciseName").value("Bench Press"));
    }

    private String validJson() {
        return """
                {"exerciseId":12,"workoutPlanDetailId":1055,"logDate":"2026-08-21",
                 "actualSets":4,"actualReps":10,"weightUsedKg":22.5,"actualRpe":8}
                """;
    }

    private WorkoutLogUpsertRequest request() {
        return new WorkoutLogUpsertRequest(12L, 1055L, LocalDate.of(2026, 8, 21),
                4, 10, new BigDecimal("22.5"), new BigDecimal("8"), null);
    }

    private WorkoutLogResponse response() {
        return new WorkoutLogResponse(8801L, 42L, 12L, "Bench Press", 1055L,
                LocalDate.of(2026, 8, 21), 4, 10, new BigDecimal("22.5"),
                new BigDecimal("8"), null, Instant.parse("2026-08-21T10:00:00Z"),
                Instant.parse("2026-08-21T10:00:00Z"));
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Test User", "test-" + roleName + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(42L);
        Role role = new Role(roleName);
        role.setId(roleName == RoleName.ROLE_ADMIN ? 1L : 2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }

    private UsernamePasswordAuthenticationToken token(AuthenticatedUserPrincipal principal) {
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }
}
