package com.thinh.smartgym.recommendation.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.prompt.RecommendationPromptBuilder;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import org.springframework.beans.factory.ObjectProvider;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConfiguredAiRecommendationClientTest {

    @Test
    void configuredBoundary_isAvailableButDoesNotPerformTransportOnDay27() {
        String secret = "private-provider-secret";
        AiRecommendationProperties properties = new AiRecommendationProperties();
        properties.setEnabled(true);
        properties.setProvider("openai");
        properties.setBaseUrl("https://provider.invalid");
        properties.setModel("test-model");
        properties.setApiKey(secret);
        @SuppressWarnings("unchecked")
        ObjectProvider<com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport> provider =
                org.mockito.Mockito.mock(ObjectProvider.class);
        ConfiguredAiRecommendationClient client = new ConfiguredAiRecommendationClient(
                properties, provider, promptBuilder());

        assertThat(client.isConfigured()).isTrue();
        assertThatThrownBy(() -> client.requestRecommendation(request()))
                .isInstanceOf(com.thinh.smartgym.recommendation.ai.port.AiProviderException.class)
                .hasMessageNotContaining(secret)
                .hasMessageContaining("unavailable");
    }

    @Test
    void requestModel_containsBackendOwnedTargetsButNoAiOwnedWorkoutQuantities() {
        Set<String> componentNames = Arrays.stream(AiRecommendationRequest.class.getRecordComponents())
                .map(component -> component.getName())
                .collect(java.util.stream.Collectors.toSet());

        assertThat(componentNames).contains("calculatedTargets", "exerciseWhitelist");
        assertThat(componentNames).doesNotContain(
                "plannedSets", "plannedReps", "plannedRpe", "restSeconds", "workoutSchedule"
        );
    }

    @Test
    void repeatedProviderFailures_openCircuitAndSkipFurtherTransportCalls() {
        AiRecommendationProperties properties = new AiRecommendationProperties();
        properties.setEnabled(true);
        properties.setProvider("test");
        properties.setBaseUrl("https://provider.invalid");
        properties.setModel("test-model");
        properties.setApiKey("secret");
        properties.setCircuitFailureThreshold(3);
        properties.setMaxAttempts(1);

        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        when(transport.request(any(), eq(properties), anyString()))
                .thenThrow(new com.thinh.smartgym.recommendation.ai.port.AiProviderException(
                        com.thinh.smartgym.recommendation.ai.port.AiProviderException.Failure.SERVER_ERROR,
                        "provider failed"));
        @SuppressWarnings("unchecked")
        ObjectProvider<com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport> provider =
                org.mockito.Mockito.mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(transport);

        ConfiguredAiRecommendationClient client = new ConfiguredAiRecommendationClient(
                properties, provider, promptBuilder());

        assertThatThrownBy(() -> client.requestRecommendation(request())).isInstanceOf(
                com.thinh.smartgym.recommendation.ai.port.AiProviderException.class);
        assertThatThrownBy(() -> client.requestRecommendation(request())).isInstanceOf(
                com.thinh.smartgym.recommendation.ai.port.AiProviderException.class);
        assertThatThrownBy(() -> client.requestRecommendation(request())).isInstanceOf(
                com.thinh.smartgym.recommendation.ai.port.AiProviderException.class);
        verify(transport, times(3)).request(any(), eq(properties), anyString());
        assertThatThrownBy(() -> client.requestRecommendation(request())).isInstanceOf(
                com.thinh.smartgym.recommendation.ai.port.AiProviderException.class)
                .hasMessageContaining("circuit is open");
        verifyNoMoreInteractions(transport);
    }

    @Test
    void retryableRateLimit_retriesOnceThenReturnsSuccess() {
        AiRecommendationProperties properties = configuredProperties();
        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        AiRecommendationResponse expected = org.mockito.Mockito.mock(AiRecommendationResponse.class);
        when(transport.request(any(), eq(properties), anyString()))
                .thenThrow(new AiProviderException(AiProviderException.Failure.RATE_LIMITED, "rate limited"))
                .thenReturn(expected);

        ConfiguredAiRecommendationClient client = client(properties, transport);

        assertThat(client.requestRecommendation(request())).isSameAs(expected);
        verify(transport, times(2)).request(any(), eq(properties), anyString());
    }

    @Test
    void retryableServerError_retriesOnceThenReturnsSuccess() {
        AiRecommendationProperties properties = configuredProperties();
        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        AiRecommendationResponse expected = org.mockito.Mockito.mock(AiRecommendationResponse.class);
        when(transport.request(any(), eq(properties), anyString()))
                .thenThrow(new AiProviderException(AiProviderException.Failure.SERVER_ERROR, "server error"))
                .thenReturn(expected);

        ConfiguredAiRecommendationClient client = client(properties, transport);

        assertThat(client.requestRecommendation(request())).isSameAs(expected);
        verify(transport, times(2)).request(any(), eq(properties), anyString());
    }

    @Test
    void invalidTransportResponse_regeneratesOnceThenReturnsSuccess() {
        AiRecommendationProperties properties = configuredProperties();
        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        AiRecommendationResponse expected = org.mockito.Mockito.mock(AiRecommendationResponse.class);
        when(transport.request(any(), eq(properties), anyString()))
                .thenThrow(new AiProviderException(
                        AiProviderException.Failure.INVALID_RESPONSE, "schema mismatch"))
                .thenReturn(expected);

        ConfiguredAiRecommendationClient client = client(properties, transport);

        assertThat(client.requestRecommendation(request())).isSameAs(expected);
        verify(transport, times(2)).request(any(), eq(properties), anyString());
    }

    @Test
    void authenticationFailure_isNotRetried() {
        AiRecommendationProperties properties = configuredProperties();
        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        when(transport.request(any(), eq(properties), anyString()))
                .thenThrow(new AiProviderException(AiProviderException.Failure.AUTHENTICATION,
                        "authentication failed"));

        ConfiguredAiRecommendationClient client = client(properties, transport);

        assertThatThrownBy(() -> client.requestRecommendation(request()))
                .isInstanceOf(AiProviderException.class)
                .extracting(exception -> ((AiProviderException) exception).getFailure())
                .isEqualTo(AiProviderException.Failure.AUTHENTICATION);
        verify(transport, times(1)).request(any(), eq(properties), anyString());
    }

    @Test
    void providerTimeout_retriesWithinTotalBudgetAndReturnsTimeout() {
        AiRecommendationProperties properties = configuredProperties();
        properties.setTimeoutMs(100);
        var transport = org.mockito.Mockito.mock(
                com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport.class);
        when(transport.request(any(), eq(properties), anyString())).thenAnswer(invocation -> {
            Thread.sleep(200);
            return org.mockito.Mockito.mock(AiRecommendationResponse.class);
        });

        ConfiguredAiRecommendationClient client = client(properties, transport);

        assertThatThrownBy(() -> client.requestRecommendation(request()))
                .isInstanceOf(AiProviderException.class)
                .extracting(exception -> ((AiProviderException) exception).getFailure())
                .isEqualTo(AiProviderException.Failure.TIMEOUT);
        verify(transport, times(2)).request(any(), eq(properties), anyString());
    }

    private AiRecommendationRequest request() {
        CalculatedTargets targets = new CalculatedTargets(
                decimal("22"), decimal("1600"), decimal("2400"), decimal("2700"),
                decimal("150"), decimal("75"), decimal("356.25")
        );
        return new AiRecommendationRequest(
                FitnessGoal.MUSCLE_GAIN,
                Set.of(FitnessGoal.MUSCLE_GAIN),
                FitnessLevel.INTERMEDIATE,
                3,
                60,
                Set.of(),
                Set.of(),
                null,
                DietaryPreference.OMNIVORE,
                3,
                Set.of(),
                Set.of(),
                targets,
                List.of()
        );
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    private AiRecommendationProperties configuredProperties() {
        AiRecommendationProperties properties = new AiRecommendationProperties();
        properties.setEnabled(true);
        properties.setProvider("test");
        properties.setBaseUrl("https://provider.invalid");
        properties.setModel("test-model");
        properties.setApiKey("secret");
        return properties;
    }

    private ConfiguredAiRecommendationClient client(
            AiRecommendationProperties properties,
            com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport transport
    ) {
        @SuppressWarnings("unchecked")
        ObjectProvider<com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport> provider =
                org.mockito.Mockito.mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(transport);
        return new ConfiguredAiRecommendationClient(properties, provider, promptBuilder());
    }

    private RecommendationPromptBuilder promptBuilder() {
        return new RecommendationPromptBuilder(new ObjectMapper());
    }
}
