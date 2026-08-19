package com.thinh.smartgym.recommendation.ai.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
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
import java.util.Set;

@Component
@ConditionalOnProperty(
        prefix = "application.recommendation.ai",
        name = "enabled",
        havingValue = "true"
)
public class HttpAiRecommendationTransport implements AiRecommendationTransport {

    private final ObjectMapper objectMapper;
    private final ObjectReader strictResponseReader;
    private final JsonSchema outputSchema;
    private final HttpClient httpClient;

    public HttpAiRecommendationTransport(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.strictResponseReader = objectMapper.readerFor(AiRecommendationResponse.class)
                .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        this.outputSchema = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012)
                .getSchema(loadOutputSchema());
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
                    .timeout(Duration.ofMillis(properties.getAttemptTimeoutMs()))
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
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                throw new AiProviderException(AiProviderException.Failure.AUTHENTICATION,
                        "AI provider authentication failed.");
            }
            if (response.statusCode() >= 400) {
                throw new AiProviderException(AiProviderException.Failure.CLIENT_ERROR,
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

    AiRecommendationResponse parseResponse(String body) throws Exception {
        JsonNode root = objectMapper.readTree(body);
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        JsonNode payload = content.isTextual() ? objectMapper.readTree(content.asText()) : root;
        Set<ValidationMessage> violations = outputSchema.validate(payload);
        if (!violations.isEmpty()) {
            throw new AiProviderException(AiProviderException.Failure.INVALID_RESPONSE,
                    "AI provider response does not match the required schema.");
        }
        return strictResponseReader.readValue(payload);
    }

    private JsonNode loadOutputSchema() {
        try (InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("ai/recommendation-output-schema.json")) {
            if (stream == null) {
                throw new IllegalStateException("Recommendation output schema is unavailable.");
            }
            return objectMapper.readTree(stream);
        } catch (Exception exception) {
            throw new IllegalStateException("Recommendation output schema could not be loaded.", exception);
        }
    }
}
