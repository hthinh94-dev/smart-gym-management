package com.thinh.smartgym.recommendation.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationTransport;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.io.InputStream;

@Component
@ConditionalOnProperty(
        prefix = "application.recommendation.ai",
        name = "enabled",
        havingValue = "true"
)
public class HttpAiRecommendationTransport implements AiRecommendationTransport {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public HttpAiRecommendationTransport(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public AiRecommendationResponse request(
            AiRecommendationRequest request,
            AiRecommendationProperties properties,
            String prompt
    ) {
        try {
            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", properties.getModel());
            body.put("prompt", prompt);
            body.set("response_format", objectMapper.createObjectNode()
                    .put("type", "json_schema")
                    .set("schema", loadOutputSchema()));

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(properties.getBaseUrl()))
                    .timeout(Duration.ofMillis(properties.getTimeoutMs()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 429) {
                throw new AiProviderException(AiProviderException.Failure.RATE_LIMITED,
                        "AI provider rate limit reached.");
            }
            if (response.statusCode() >= 500) {
                throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                        "AI provider server error.");
            }
            if (response.statusCode() >= 400) {
                throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                        "AI provider rejected the request.");
            }
            return parseResponse(response.body());
        } catch (AiProviderException exception) {
            throw exception;
        } catch (java.net.http.HttpTimeoutException exception) {
            throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                    "AI provider request timed out.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AiProviderException(AiProviderException.Failure.TIMEOUT,
                    "AI provider request was interrupted.");
        } catch (Exception exception) {
            throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                    "AI provider response could not be processed.");
        }
    }

    private AiRecommendationResponse parseResponse(String body) throws Exception {
        try {
            return objectMapper.readValue(body, AiRecommendationResponse.class);
        } catch (Exception directParseFailure) {
            JsonNode root = objectMapper.readTree(body);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isTextual()) {
                return objectMapper.readValue(content.asText(), AiRecommendationResponse.class);
            }
            throw directParseFailure;
        }
    }

    private JsonNode loadOutputSchema() throws Exception {
        try (InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("ai/recommendation-output-schema.json")) {
            if (stream == null) {
                throw new IllegalStateException("Recommendation output schema is unavailable.");
            }
            return objectMapper.readTree(stream);
        }
    }
}
