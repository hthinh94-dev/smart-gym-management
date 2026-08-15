package com.thinh.smartgym.exercise.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminExerciseControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ExerciseService exerciseService;

    @Test
    void adminCrud_returnsExpectedStatusCodes() throws Exception {
        when(exerciseService.create(any(), any())).thenReturn(response(true));
        when(exerciseService.update(any(), eq(1L), any())).thenReturn(response(true));
        when(exerciseService.deactivate(any(), eq(1L))).thenReturn(response(false));

        mockMvc.perform(post("/api/v1/admin/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_ADMIN)))
                        .contentType(MediaType.APPLICATION_JSON).content(validRequest()))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/api/v1/admin/exercises/1")
                        .with(authentication(authenticationToken(RoleName.ROLE_ADMIN)))
                        .contentType(MediaType.APPLICATION_JSON).content(validRequest()))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/admin/exercises/1")
                        .with(authentication(authenticationToken(RoleName.ROLE_ADMIN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isActive").value(false));
    }

    @Test
    void invalidBody_returnsVal001BeforeService() throws Exception {
        mockMvc.perform(post("/api/v1/admin/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_ADMIN)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VAL-001"));
    }

    @Test
    void adminList_returnsActiveAndInactiveRecords() throws Exception {
        when(exerciseService.adminList(any(), eq(0), eq(10), eq(null), eq(null), eq(null), eq(null)))
                .thenReturn(new PageResponse<>(List.of(response(true), response(false)), 2, 1, 0, 10));

        mockMvc.perform(get("/api/v1/admin/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_ADMIN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[1].isActive").value(false));
    }

    @Test
    void guestMemberAndPtCannotUseAdminExerciseApi() throws Exception {
        mockMvc.perform(get("/api/v1/admin/exercises"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));

        mockMvc.perform(get("/api/v1/admin/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_MEMBER))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));

        mockMvc.perform(get("/api/v1/admin/exercises")
                        .with(authentication(authenticationToken(RoleName.ROLE_PT))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
    }

    private String validRequest() {
        return """
                {"name":"Barbell Squat","primaryMuscleGroup":"LEGS","secondaryMuscleGroups":["GLUTES"],
                 "movementPattern":"SQUAT","targetBodyRegions":["LOWER_BODY"],"equipmentRequired":["BARBELL"],
                 "difficultyLevel":"BEGINNER","contraindicationTags":[],"instructionText":"Keep your back neutral."}
                """;
    }

    private ExerciseResponse response(boolean active) {
        return new ExerciseResponse(1L, "Barbell Squat", MuscleGroup.LEGS, List.of("GLUTES"), MovementPattern.SQUAT,
                List.of(BodyRegion.LOWER_BODY), List.of(Equipment.BARBELL), DifficultyLevel.BEGINNER, List.of(),
                "Keep your back neutral.", active, null, null);
    }

    private org.springframework.security.authentication.UsernamePasswordAuthenticationToken authenticationToken(RoleName roleName) {
        AuthenticatedUserPrincipal principal = principal(roleName);
        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Exercise User", "admin-exercise-controller@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(101L);
        Role role = new Role(roleName);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
