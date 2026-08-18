package com.thinh.smartgym.recommendation.ai.adapter;

import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.prompt.RecommendationPromptBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.ObjectProvider;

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
    private final AtomicInteger consecutiveFailures = new AtomicInteger();
    private final AtomicLong circuitOpenedAt = new AtomicLong();

    public ConfiguredAiRecommendationClient(
            AiRecommendationProperties properties,
            ObjectProvider<AiRecommendationTransport> transportProvider,
            RecommendationPromptBuilder promptBuilder
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.transport = transportProvider.getIfAvailable();
        this.promptBuilder = Objects.requireNonNull(promptBuilder, "promptBuilder must not be null");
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
        if (isCircuitOpen()) {
            throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                    "AI provider circuit is open.");
        }
        String prompt = promptBuilder.build(request);
        AiProviderException lastFailure = null;
        long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(properties.getTimeoutMs());
        for (int attempt = 0; attempt < 2; attempt++) {
            long remainingNanos = deadlineNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                break;
            }
            Future<AiRecommendationResponse> providerCall =
                    CompletableFuture.supplyAsync(() -> transport.request(request, properties, prompt));
            try {
                AiRecommendationResponse response = providerCall.get(remainingNanos, TimeUnit.NANOSECONDS);
                consecutiveFailures.set(0);
                circuitOpenedAt.set(0);
                return response;
            } catch (TimeoutException exception) {
                providerCall.cancel(true);
                lastFailure = new AiProviderException(AiProviderException.Failure.TIMEOUT,
                        "AI provider request timed out.");
                recordFailure();
            } catch (InterruptedException exception) {
                providerCall.cancel(true);
                Thread.currentThread().interrupt();
                throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                        "AI provider request was interrupted.");
            } catch (ExecutionException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof AiProviderException providerException) {
                    lastFailure = providerException;
                } else {
                    lastFailure = new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                            "AI provider request failed.");
                }
                recordFailure();
            }
        }
        throw lastFailure != null ? lastFailure : new AiProviderException(
                AiProviderException.Failure.TIMEOUT, "AI provider request timed out.");
    }

    private boolean isCircuitOpen() {
        long openedAt = circuitOpenedAt.get();
        if (openedAt == 0) {
            return false;
        }
        if (System.currentTimeMillis() - openedAt >= properties.getCircuitOpenMs()) {
            circuitOpenedAt.compareAndSet(openedAt, 0);
            consecutiveFailures.set(0);
            return false;
        }
        return true;
    }

    private void recordFailure() {
        if (consecutiveFailures.incrementAndGet() >= properties.getCircuitFailureThreshold()) {
            circuitOpenedAt.compareAndSet(0, System.currentTimeMillis());
        }
    }
}
