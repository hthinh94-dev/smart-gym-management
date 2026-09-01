package com.thinh.smartgym.recommendation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.entity.AiRecommendation;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationPersistenceServiceTest {

    private static final Instant GENERATED_AT = Instant.parse("2026-08-20T01:00:00Z");

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private AiRecommendationRepository aiRecommendationRepository;

    private RecommendationPersistenceService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationPersistenceService(
                workoutPlanRepository,
                aiRecommendationRepository,
                new ObjectMapper(),
                Clock.fixed(GENERATED_AT, ZoneOffset.UTC)
        );
    }

    @Test
    void persist_savesCompleteDraftAndReturnsFrontendContract() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse suggestion = suggestion(1L);
        when(workoutPlanRepository.saveAndFlush(any(WorkoutPlan.class))).thenAnswer(invocation -> {
            WorkoutPlan plan = invocation.getArgument(0);
            ReflectionTestUtils.setField(plan, "id", 301L);
            return plan;
        });
        when(aiRecommendationRepository.saveAndFlush(any(AiRecommendation.class))).thenAnswer(invocation -> {
            AiRecommendation recommendation = invocation.getArgument(0);
            ReflectionTestUtils.setField(recommendation, "id", 201L);
            return recommendation;
        });

        RecommendationResponse response = service.persist(
                preparation,
                suggestion,
                WorkoutPlanSource.FALLBACK_TEMPLATE,
                "AI_TIMEOUT"
        );

        assertThat(response.recommendationId()).isEqualTo(201L);
        assertThat(response.workoutPlanId()).isEqualTo(301L);
        assertThat(response.workoutPlanStatus()).isEqualTo("DRAFT");
        assertThat(response.recommendationSource()).isEqualTo(WorkoutPlanSource.FALLBACK_TEMPLATE);
        assertThat(response.warningCode()).isEqualTo("AI_TIMEOUT");
        assertThat(response.generatedAt()).isEqualTo(GENERATED_AT);
        assertThat(response.aiSuggestion().nutritionPlan().mealStructure()).hasSize(1);

        ArgumentCaptor<AiRecommendation> captor = ArgumentCaptor.forClass(AiRecommendation.class);
        verify(aiRecommendationRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getMealSuggestions()).hasSize(1);
    }

    @Test
    void persist_recommendationFlushFailureReturnsAi001InsideTransactionBoundary() {
        RecommendationPreparation preparation = preparation(1L);
        when(workoutPlanRepository.saveAndFlush(any(WorkoutPlan.class))).thenAnswer(invocation -> {
            WorkoutPlan plan = invocation.getArgument(0);
            ReflectionTestUtils.setField(plan, "id", 301L);
            return plan;
        });
        when(aiRecommendationRepository.saveAndFlush(any(AiRecommendation.class)))
                .thenThrow(new DataIntegrityViolationException("recommendation constraint"));

        assertThatThrownBy(() -> service.persist(
                preparation, suggestion(1L), WorkoutPlanSource.AI_GENERATED, null))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> {
                    BusinessException businessException = (BusinessException) exception;
                    assertThat(businessException.getErrorCode())
                            .isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
                    assertThat(businessException.getDetails()).isEqualTo(Map.of(
                            "recommendationPersisted", false,
                            "retryable", true
                    ));
                });

        verify(aiRecommendationRepository).saveAndFlush(any(AiRecommendation.class));
    }

    @Test
    void persist_exerciseOutsidePreparedWhitelistDoesNotWritePartialData() {
        RecommendationPreparation preparation = preparation(1L);

        assertThatThrownBy(() -> service.persist(
                preparation, suggestion(99L), WorkoutPlanSource.AI_GENERATED, null))
                .isInstanceOf(BusinessException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);

        verify(workoutPlanRepository, never()).saveAndFlush(any());
        verify(aiRecommendationRepository, never()).saveAndFlush(any());
    }

    private RecommendationPreparation preparation(Long exerciseId) {
        User member = new User("Recommendation Member", "recommendation@test.local", "hash", AccountStatus.ACTIVE);
        MemberProfile profile = org.mockito.Mockito.mock(MemberProfile.class);
        when(profile.getUser()).thenReturn(member);
        when(profile.getFitnessGoal()).thenReturn(FitnessGoal.MAINTAIN);
        Exercise exercise = org.mockito.Mockito.mock(Exercise.class);
        when(exercise.getId()).thenReturn(exerciseId);
        CalculatedTargets targets = new CalculatedTargets(
                new BigDecimal("22.86"), new BigDecimal("1650.00"), new BigDecimal("2400.00"),
                new BigDecimal("2400.00"), new BigDecimal("154.00"),
                new BigDecimal("66.67"), new BigDecimal("295.83")
        );
        return new RecommendationPreparation(
                42L, profile, targets, List.of(exercise),
                org.mockito.Mockito.mock(AiRecommendationRequest.class)
        );
    }

    private AiRecommendationResponse suggestion(Long exerciseId) {
        return new AiRecommendationResponse(
                "Full Body",
                "Safe recommendation",
                List.of(new AiRecommendationResponse.WorkoutDay(
                        1,
                        "Day 1",
                        List.of(new AiRecommendationResponse.WorkoutExercise(
                                exerciseId, "Push Up", 3, 10,
                                new BigDecimal("7.0"), 90, "Controlled tempo"
                        ))
                )),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion(
                                "Breakfast", "07:00", List.of("Oatmeal - 80 g"), "Balanced breakfast"
                        )
                ))
        );
    }
}
