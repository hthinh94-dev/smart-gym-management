package com.thinh.smartgym.recommendation.controller;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.service.RecommendationService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
class MemberRecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecommendationService recommendationService;

    @Test
    void generateReturnsSafeRecommendationContractWithoutMemberIdInput() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(recommendationService.generate(member)).thenReturn(response());

        mockMvc.perform(post("/api/v1/member/recommendations")
                        .with(authentication(token(member)))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.recommendationId").value(201))
                .andExpect(jsonPath("$.data.workoutPlanStatus").value("DRAFT"))
                .andExpect(jsonPath("$.data.recommendationSource").value("AI_GENERATED"))
                .andExpect(jsonPath("$.data.memberId").doesNotExist());

        verify(recommendationService).generate(member);
    }

    @Test
    void latestMapsMissingRecommendationToWrk001() throws Exception {
        AuthenticatedUserPrincipal member = principal(RoleName.ROLE_MEMBER);
        when(recommendationService.getLatest(member))
                .thenThrow(new BusinessException(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND));

        mockMvc.perform(get("/api/v1/member/recommendations/latest")
                        .with(authentication(token(member))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WRK-001"));
    }

    @Test
    void missingTokenReturnsAcc005() throws Exception {
        mockMvc.perform(get("/api/v1/member/recommendations/latest"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("ACC-005"));
        verify(recommendationService, never()).getLatest(null);
    }

    @Test
    void adminRoleReturnsAuth002() throws Exception {
        AuthenticatedUserPrincipal admin = principal(RoleName.ROLE_ADMIN);

        mockMvc.perform(post("/api/v1/member/recommendations")
                        .with(authentication(token(admin)))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("AUTH-002"));
        verify(recommendationService, never()).generate(admin);
    }

    private RecommendationResponse response() {
        AiRecommendationResponse.WorkoutExercise exercise =
                new AiRecommendationResponse.WorkoutExercise(12L, "Squat", 3, 8,
                        new BigDecimal("8.0"), 90, "Controlled tempo");
        AiRecommendationResponse suggestion = new AiRecommendationResponse(
                "Full Body", "Validated recommendation", List.of(
                new AiRecommendationResponse.WorkoutDay(1, "Day 1", List.of(exercise))),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion("Breakfast", "07:00",
                                List.of("Oats - 80 g"), "Balanced meal"))));
        return new RecommendationResponse(201L, 301L, "DRAFT", WorkoutPlanSource.AI_GENERATED,
                null, Instant.parse("2026-08-18T04:00:00Z"),
                new CalculatedTargets(decimal("22"), decimal("1600"), decimal("2400"),
                        decimal("2700"), decimal("150"), decimal("75"), decimal("356.25")),
                new RecommendationResponse.AiSuggestionResponse(suggestion.splitModel(),
                        suggestion.explanation(), suggestion.workoutSchedule(), suggestion.nutritionPlan()));
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    private UsernamePasswordAuthenticationToken token(AuthenticatedUserPrincipal principal) {
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Recommendation User", roleName.name().toLowerCase() + "@test.local",
                "hash", AccountStatus.ACTIVE);
        user.setId(roleName == RoleName.ROLE_MEMBER ? 201L : 202L);
        Role role = new Role(roleName);
        role.setId(1L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
