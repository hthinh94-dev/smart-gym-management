package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.ai.validation.AiRecommendationSchemaValidator;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.fallback.FallbackMealPlanGenerator;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.fallback.RuleBasedWorkoutPlanGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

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
}
