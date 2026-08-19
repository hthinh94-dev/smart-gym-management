package com.thinh.smartgym.recommendation.ai.adapter;

import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.prompt.RecommendationPromptBuilder;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Component
@ConditionalOnProperty(
        prefix = "application.recommendation.ai",
        name = "enabled",
        havingValue = "true"
)
public class ConfiguredAiRecommendationClient implements AiRecommendationClient {

    private final AiRecommendationProperties properties;
    private final AiRecommendationTransport transport;
    private final RecommendationPromptBuilder promptBuilder;
    private final CircuitBreaker circuitBreaker;
    private final TimeLimiter timeLimiter;

    public ConfiguredAiRecommendationClient(
            AiRecommendationProperties properties,
            ObjectProvider<AiRecommendationTransport> transportProvider,
            RecommendationPromptBuilder promptBuilder
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.transport = transportProvider.getIfAvailable();
        this.promptBuilder = Objects.requireNonNull(promptBuilder, "promptBuilder must not be null");
        this.circuitBreaker = CircuitBreaker.of("ai-recommendation", circuitBreakerConfig(properties));
        this.timeLimiter = TimeLimiter.of(TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofMillis(properties.getAttemptTimeoutMs()))
                .cancelRunningFuture(true)
                .build());
    }

    @Override
    public boolean isConfigured() {
        return properties.isConfigured();
    }

    @Override
    public AiRecommendationResponse requestRecommendation(AiRecommendationRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        if (!properties.isConfigured()) {
            throw new IllegalStateException("AI recommendation provider configuration is incomplete.");
        }
        if (transport == null) {
            throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                    "AI provider transport is unavailable.");
        }
        String prompt = promptBuilder.build(request);
        AiProviderException lastFailure = null;
        for (int attempt = 1; attempt <= properties.getMaxAttempts(); attempt++) {
            try {
                return circuitBreaker.executeSupplier(
                        () -> executeTimedAttempt(request, prompt));
            } catch (CallNotPermittedException exception) {
                throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                        "AI provider circuit is open.");
            } catch (AiProviderException exception) {
                lastFailure = exception;
                if (!exception.isRetryable() || attempt == properties.getMaxAttempts()) {
                    throw exception;
                }
            }
        }
        throw lastFailure != null ? lastFailure : new AiProviderException(
                AiProviderException.Failure.TIMEOUT, "AI provider request timed out.");
    }

    private AiRecommendationResponse executeTimedAttempt(AiRecommendationRequest request, String prompt) {
        try {
            return timeLimiter.executeFutureSupplier(() -> CompletableFuture.supplyAsync(
                    () -> transport.request(request, properties, prompt)));
        } catch (TimeoutException exception) {
            throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                    "AI provider request timed out.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                    "AI provider request was interrupted.");
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof AiProviderException providerException) {
                throw providerException;
            }
            throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                    "AI provider request failed.");
        } catch (Exception exception) {
            if (exception instanceof AiProviderException providerException) {
                throw providerException;
            }
            throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                    "AI provider request failed.");
        }
    }

    private CircuitBreakerConfig circuitBreakerConfig(AiRecommendationProperties configuration) {
        int failureThreshold = configuration.getCircuitFailureThreshold();
        return CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(failureThreshold)
                .minimumNumberOfCalls(failureThreshold)
                .failureRateThreshold(100.0f)
                .waitDurationInOpenState(Duration.ofMillis(configuration.getCircuitOpenMs()))
                .recordException(throwable -> throwable instanceof AiProviderException providerException
                        && providerException.isRetryable())
                .build();
    }
}
