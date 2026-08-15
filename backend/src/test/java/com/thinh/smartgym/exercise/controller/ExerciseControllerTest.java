package com.thinh.smartgym.exercise.controller;

import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.exercise.dto.ExerciseResponse;
import com.thinh.smartgym.exercise.dto.ExerciseUpsertRequest;
import com.thinh.smartgym.exercise.service.ExerciseService;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExerciseControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ExerciseService exerciseService;

    @Test
    void listWithMember_returnsPageContract() throws Exception {
        when(exerciseService.list(any(), eq(0), eq(10), eq("squat"), eq(MuscleGroup.LEGS),
                eq(Equipment.BARBELL), eq(DifficultyLevel.BEGINNER)))
                .thenReturn(new PageResponse<>(List.of(response()), 1, 1, 0, 10));

        mockMvc.perform(get("/api/v1/exercises")
                        .param("search", "squat")
                        .param("muscleGroup", "LEGS")
                        .param("equipment", "BARBELL")
                        .param("difficulty", "BEGINNER")
                        .with(authentication(authenticationToken(RoleName.ROLE_MEMBER))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Barbell Squat"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void getById_withInvalidId_returnsVal001() throws Exception {
        mockMvc.perform(get("/api/v1/exercises/0")
                        .with(authentication(authenticationToken(RoleName.ROLE_MEMBER))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VAL-001"));
    }

    @Test
    void invalidPageSize_returnsVal001() throws Exception {
        mockMvc.perform(get("/api/v1/exercises")
                        .param("size", "101")
                        .with(authentication(authenticationToken(RoleName.ROLE_MEMBER))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VAL-001"));
    }

    @Test
    void missingToken_returnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/exercises"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
    }

    @Test
    void ptCanReadActiveLibrary() throws Exception {
        when(exerciseService.list(any(), eq(0), eq(10), eq(null), eq(null), eq(null), eq(null)))
                .thenReturn(new PageResponse<>(List.of(response()), 1, 1, 0, 10));

        mockMvc.perform(get("/api/v1/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_PT))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(1));
    }

    private ExerciseResponse response() {
        return new ExerciseResponse(1L, "Barbell Squat", MuscleGroup.LEGS,
                List.of("GLUTES"), MovementPattern.SQUAT, List.of(BodyRegion.LOWER_BODY),
                List.of(Equipment.BARBELL), DifficultyLevel.BEGINNER, List.of(),
                "Keep your back neutral.", true, null, null);
    }

    private org.springframework.security.authentication.UsernamePasswordAuthenticationToken authenticationToken(RoleName roleName) {
        AuthenticatedUserPrincipal principal = principal(roleName);
        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Exercise User", "exercise-controller@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(101L);
        Role role = new Role(roleName);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
