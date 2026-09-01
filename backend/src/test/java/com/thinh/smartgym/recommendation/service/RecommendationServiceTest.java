package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.ai.validation.AiRecommendationSchemaValidator;
import com.thinh.smartgym.recommendation.ai.validation.AiRecommendationValidationException;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.fallback.FallbackMealPlanGenerator;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.fallback.RuleBasedWorkoutPlanGenerator;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDay;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDraft;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanExercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RecommendationServiceTest {

    private RecommendationPrecheckService precheckService;
    private AiRecommendationClient aiClient;
    private AiRecommendationSchemaValidator schemaValidator;
    private RuleBasedWorkoutPlanGenerator fallbackGenerator;
    private FallbackMealPlanGenerator fallbackMealPlanGenerator;
    private RecommendationPersistenceService persistenceService;
    private AiRecommendationRepository recommendationRepository;
    private AccountStatusGuard accountStatusGuard;
    private RecommendationService service;

    @BeforeEach
    void setUp() {
        precheckService = mock(RecommendationPrecheckService.class);
        aiClient = mock(AiRecommendationClient.class);
        schemaValidator = mock(AiRecommendationSchemaValidator.class);
        fallbackGenerator = mock(RuleBasedWorkoutPlanGenerator.class);
        fallbackMealPlanGenerator = mock(FallbackMealPlanGenerator.class);
        persistenceService = mock(RecommendationPersistenceService.class);
        recommendationRepository = mock(AiRecommendationRepository.class);
        accountStatusGuard = mock(AccountStatusGuard.class);
        service = new RecommendationService(
                precheckService, aiClient, schemaValidator, fallbackGenerator,
                fallbackMealPlanGenerator, persistenceService, recommendationRepository,
                accountStatusGuard
        );
    }

    @Test
    void generate_aiSuccess_validatesAndPersistsAsAiGenerated() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();
        AiRecommendationResponse suggestion = mock(AiRecommendationResponse.class);
        RecommendationResponse response = response(WorkoutPlanSource.AI_GENERATED, null);

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest())).thenReturn(suggestion);
        when(persistenceService.persist(preparation, suggestion, WorkoutPlanSource.AI_GENERATED, null))
                .thenReturn(response);

        assertThat(service.generate(principal)).isSameAs(response);
        verify(schemaValidator).validate(suggestion, preparation);
        verify(persistenceService).persist(preparation, suggestion, WorkoutPlanSource.AI_GENERATED, null);
    }

    @Test
    void generate_allocatesBackendOwnedNutritionTargetsAcrossMeals() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        var profile = mock(com.thinh.smartgym.member.entity.MemberProfile.class);
        var targets = new com.thinh.smartgym.recommendation.calculator.CalculatedTargets(
                new BigDecimal("22"), new BigDecimal("1600"), new BigDecimal("2400"),
                new BigDecimal("2700"), new BigDecimal("150"), new BigDecimal("75"),
                new BigDecimal("356"));
        RecommendationPreparation preparation = new RecommendationPreparation(
                42L, profile, targets, List.of(), mock(AiRecommendationRequest.class));
        AiRecommendationResponse suggestion = new AiRecommendationResponse(
                "Full Body", "Safe plan", List.of(),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion(
                                "Breakfast", "07:00", List.of("Oatmeal - 80 g"), "Provider text"))));
        RecommendationResponse expected = response(WorkoutPlanSource.AI_GENERATED, null);
        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest())).thenReturn(suggestion);
        when(persistenceService.persist(same(preparation), any(), eq(WorkoutPlanSource.AI_GENERATED), isNull()))
                .thenReturn(expected);

        service.generate(principal);

        var captor = org.mockito.ArgumentCaptor.forClass(AiRecommendationResponse.class);
        verify(persistenceService).persist(same(preparation), captor.capture(),
                eq(WorkoutPlanSource.AI_GENERATED), isNull());
        assertThat(captor.getValue().nutritionPlan().mealStructure().getFirst().description())
                .contains("2700.00 kcal", "150.00 g protein", "356.00 g carbs", "75.00 g fat");
    }

    @Test
    void generate_aiTimeoutAndFallbackUnavailable_returnsAi001WithoutPersistence() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest()))
                .thenThrow(new AiProviderException(AiProviderException.Failure.TIMEOUT, "timeout"));
        when(fallbackGenerator.generate(any(), any())).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.generate(principal))
                .isInstanceOf(BusinessException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
        verifyNoInteractions(persistenceService);
    }

    @Test
    void generate_businessInvalidFirstResponse_regeneratesOnceAndPersistsSecondAiResponse() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();
        AiRecommendationResponse first = mock(AiRecommendationResponse.class);
        AiRecommendationResponse second = mock(AiRecommendationResponse.class);
        RecommendationResponse expected = response(WorkoutPlanSource.AI_GENERATED, null);

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest())).thenReturn(first, second);
        doThrow(new AiRecommendationValidationException("outside whitelist"))
                .doNothing()
                .when(schemaValidator).validate(any(AiRecommendationResponse.class), same(preparation));
        when(persistenceService.persist(preparation, second, WorkoutPlanSource.AI_GENERATED, null))
                .thenReturn(expected);

        assertThat(service.generate(principal)).isSameAs(expected);
        verify(aiClient, times(2)).requestRecommendation(preparation.aiRequest());
        verify(schemaValidator).validate(first, preparation);
        verify(schemaValidator).validate(second, preparation);
        verifyNoInteractions(fallbackGenerator, fallbackMealPlanGenerator);
    }

    @Test
    void generate_businessInvalidTwice_usesValidatedFallbackWithInvalidWarning() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();
        AiRecommendationResponse first = mock(AiRecommendationResponse.class);
        AiRecommendationResponse second = mock(AiRecommendationResponse.class);
        RecommendationResponse expected = response(
                WorkoutPlanSource.FALLBACK_TEMPLATE, "AI_RESPONSE_INVALID");

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest())).thenReturn(first, second);
        doThrow(new AiRecommendationValidationException("outside whitelist"))
                .doThrow(new AiRecommendationValidationException("planned values invalid"))
                .doNothing()
                .when(schemaValidator).validate(any(AiRecommendationResponse.class), same(preparation));
        prepareSafeFallback(preparation);
        when(persistenceService.persist(
                same(preparation), any(AiRecommendationResponse.class),
                eq(WorkoutPlanSource.FALLBACK_TEMPLATE), eq("AI_RESPONSE_INVALID")))
                .thenReturn(expected);

        assertThat(service.generate(principal)).isSameAs(expected);
        verify(aiClient, times(2)).requestRecommendation(preparation.aiRequest());
        verify(schemaValidator, times(3)).validate(any(AiRecommendationResponse.class), same(preparation));
    }

    @ParameterizedTest
    @EnumSource(value = AiProviderException.Failure.class, names = {
            "TIMEOUT", "RATE_LIMITED", "SERVER_ERROR"
    })
    void generate_temporaryProviderFailure_usesFallbackWithTimeoutWarning(
            AiProviderException.Failure failure
    ) {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();
        RecommendationResponse expected = response(WorkoutPlanSource.FALLBACK_TEMPLATE, "AI_TIMEOUT");

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest()))
                .thenThrow(new AiProviderException(failure, "provider unavailable"));
        prepareSafeFallback(preparation);
        when(persistenceService.persist(
                same(preparation), any(AiRecommendationResponse.class),
                eq(WorkoutPlanSource.FALLBACK_TEMPLATE), eq("AI_TIMEOUT")))
                .thenReturn(expected);

        assertThat(service.generate(principal)).isSameAs(expected);
        verify(schemaValidator).validate(any(AiRecommendationResponse.class), same(preparation));
    }

    @Test
    void generate_transportInvalidTwice_usesFallbackWithInvalidWarning() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();
        RecommendationResponse expected = response(
                WorkoutPlanSource.FALLBACK_TEMPLATE, "AI_RESPONSE_INVALID");

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest()))
                .thenThrow(new AiProviderException(
                        AiProviderException.Failure.INVALID_RESPONSE, "schema mismatch"));
        prepareSafeFallback(preparation);
        when(persistenceService.persist(
                same(preparation), any(AiRecommendationResponse.class),
                eq(WorkoutPlanSource.FALLBACK_TEMPLATE), eq("AI_RESPONSE_INVALID")))
                .thenReturn(expected);

        assertThat(service.generate(principal)).isSameAs(expected);
        verify(schemaValidator).validate(any(AiRecommendationResponse.class), same(preparation));
    }

    @Test
    void generate_fallbackFailsSharedValidator_returnsAi001WithoutPersistence() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        RecommendationPreparation preparation = preparation();

        when(precheckService.prepare(principal)).thenReturn(preparation);
        when(aiClient.requestRecommendation(preparation.aiRequest()))
                .thenThrow(new AiProviderException(AiProviderException.Failure.TIMEOUT, "timeout"));
        prepareSafeFallback(preparation);
        doThrow(new AiRecommendationValidationException("fallback outside whitelist"))
                .when(schemaValidator).validate(any(AiRecommendationResponse.class), same(preparation));

        assertThatThrownBy(() -> service.generate(principal))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> {
                    BusinessException businessException = (BusinessException) exception;
                    assertThat(businessException.getErrorCode())
                            .isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
                    assertThat(businessException.getDetails())
                            .isEqualTo(Map.of(
                                    "recommendationPersisted", false,
                                    "retryable", true,
                                    "warningCode", "AI_TIMEOUT"));
                });
        verifyNoInteractions(persistenceService);
    }

    @Test
    void latest_usesPrincipalIdAndReturnsLatestRecommendation() {
        AuthenticatedUserPrincipal principal = mock(AuthenticatedUserPrincipal.class);
        when(principal.getId()).thenReturn(42L);
        var recommendation = mock(com.thinh.smartgym.recommendation.entity.AiRecommendation.class);
        RecommendationResponse response = response(WorkoutPlanSource.FALLBACK_TEMPLATE, "AI_TIMEOUT");
        when(recommendationRepository.findTopByMember_IdOrderByCreatedAtDesc(42L))
                .thenReturn(java.util.Optional.of(recommendation));
        when(persistenceService.toResponse(recommendation)).thenReturn(response);

        assertThat(service.getLatest(principal)).isSameAs(response);
        verify(accountStatusGuard).validateAccountStatusByUserId(42L);
    }

    private RecommendationPreparation preparation() {
        return new RecommendationPreparation(
                42L,
                mock(com.thinh.smartgym.member.entity.MemberProfile.class),
                mock(com.thinh.smartgym.recommendation.calculator.CalculatedTargets.class),
                List.of(),
                mock(AiRecommendationRequest.class)
        );
    }

    private RecommendationResponse response(WorkoutPlanSource source, String warningCode) {
        return new RecommendationResponse(1L, 2L, "DRAFT", source, warningCode, null, null, null);
    }

    private void prepareSafeFallback(RecommendationPreparation preparation) {
        FallbackPlanExercise exercise = new FallbackPlanExercise(
                1L, "Push Up", 1, 3, 10, BigDecimal.valueOf(7), 90, Set.of());
        FallbackPlanDay day = new FallbackPlanDay(1, "Ngày 1", "Toàn thân", List.of(exercise));
        FallbackPlanDraft draft = new FallbackPlanDraft(
                "Giáo án dự phòng", "Full Body", FitnessGoal.MAINTAIN,
                WorkoutPlanStatus.DRAFT, WorkoutPlanSource.FALLBACK_TEMPLATE,
                "Giáo án an toàn theo whitelist.", List.of(day));
        when(fallbackGenerator.generate(preparation.profile(), preparation.exerciseWhitelist()))
                .thenReturn(Optional.of(draft));
        when(fallbackMealPlanGenerator.generate(preparation.profile()))
                .thenReturn(mock(AiRecommendationResponse.NutritionPlan.class));
    }
}
