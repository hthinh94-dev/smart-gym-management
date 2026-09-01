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
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
            ObjectNode body = buildRequestBody(properties, request, prompt);

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(buildRequestUri(properties))
                    .timeout(Duration.ofMillis(properties.getAttemptTimeoutMs()))
                    .header("Content-Type", "application/json");
            if ("gemini".equals(properties.getProvider())) {
                requestBuilder.header("x-goog-api-key", properties.getApiKey());
            } else {
                requestBuilder.header("Authorization", "Bearer " + properties.getApiKey());
            }
            HttpRequest httpRequest = requestBuilder
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 429) {
                log.warn("AI provider rate limited the recommendation request (HTTP 429).");
                throw new AiProviderException(AiProviderException.Failure.RATE_LIMITED,
                        "AI provider rate limit reached.");
            }
            if (response.statusCode() >= 500) {
                log.warn("AI provider failed the recommendation request with HTTP {}.", response.statusCode());
                throw new AiProviderException(AiProviderException.Failure.SERVER_ERROR,
                        "AI provider server error.");
            }
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                log.warn("AI provider rejected recommendation authentication with HTTP {}.",
                        response.statusCode());
                throw new AiProviderException(AiProviderException.Failure.AUTHENTICATION,
                        "AI provider authentication failed.");
            }
            if (response.statusCode() >= 400) {
                log.warn("AI provider rejected the recommendation request with HTTP {}.",
                        response.statusCode());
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
        String normalizedBody = unwrapMarkdownFence(body);
        JsonNode root = objectMapper.readTree(normalizedBody);
        JsonNode content = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (content.isMissingNode()) {
            content = root.path("choices").path(0).path("message").path("content");
        }
        JsonNode payload = content.isTextual()
                ? objectMapper.readTree(unwrapMarkdownFence(content.asText()))
                : root;
        Set<ValidationMessage> violations = outputSchema.validate(payload);
        if (!violations.isEmpty()) {
            log.warn("AI recommendation response failed JSON schema validation with {} violation(s).",
                    violations.size());
            throw new AiProviderException(AiProviderException.Failure.INVALID_RESPONSE,
                    "AI provider response does not match the required schema.");
        }
        return strictResponseReader.readValue(payload);
    }

    ObjectNode buildRequestBody(
            AiRecommendationProperties properties,
            AiRecommendationRequest request,
            String prompt
    ) {
        if ("gemini".equals(properties.getProvider())) {
            ObjectNode body = objectMapper.createObjectNode();
            body.putArray("contents")
                    .addObject()
                    .put("role", "user")
                    .putArray("parts")
                    .addObject()
                    .put("text", prompt);
            body.set("generationConfig", objectMapper.createObjectNode()
                    .put("responseMimeType", "application/json")
                    .set("responseJsonSchema", loadGeminiResponseJsonSchema(request)));
            return body;
        }
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", properties.getModel());
        body.put("prompt", prompt);
        body.set("response_format", objectMapper.createObjectNode()
                .put("type", "json_schema")
                .set("schema", loadOutputSchema()));
        return body;
    }

    URI buildRequestUri(AiRecommendationProperties properties) {
        if (!"gemini".equals(properties.getProvider())) {
            return URI.create(properties.getBaseUrl());
        }
        String baseUrl = properties.getBaseUrl().replaceAll("/+$", "");
        String endpoint = baseUrl.contains(":generateContent")
                ? baseUrl
                : baseUrl.endsWith("/models")
                ? baseUrl + "/" + properties.getModel() + ":generateContent"
                : baseUrl + "/" + properties.getModel() + ":generateContent";
        return URI.create(endpoint);
    }

    private String unwrapMarkdownFence(String content) {
        String trimmed = content.trim();
        if (!trimmed.startsWith("```") || !trimmed.endsWith("```")) {
            return trimmed;
        }
        int firstLineBreak = trimmed.indexOf('\n');
        if (firstLineBreak < 0) {
            return trimmed;
        }
        return trimmed.substring(firstLineBreak + 1, trimmed.length() - 3).trim();
    }

    private JsonNode loadGeminiResponseJsonSchema(AiRecommendationRequest request) {
        ObjectNode schema = (ObjectNode) toGeminiJsonSchema(loadOutputSchema());
        ObjectNode properties = (ObjectNode) schema.path("properties");

        ObjectNode workoutSchedule = (ObjectNode) properties.path("workoutSchedule");
        workoutSchedule.put("minItems", request.workoutDaysPerWeek());
        workoutSchedule.put("maxItems", request.workoutDaysPerWeek());
        workoutSchedule.put("description", "Exactly " + request.workoutDaysPerWeek()
                + " ordered workout days, numbered consecutively from 1.");

        ObjectNode workoutExercise = (ObjectNode) workoutSchedule.path("items")
                .path("properties").path("exercises").path("items");
        ObjectNode exerciseId = (ObjectNode) workoutExercise.path("properties").path("exerciseId");
        exerciseId.putArray("enum").addAll(request.exerciseWhitelist().stream()
                .map(exercise -> objectMapper.getNodeFactory().numberNode(exercise.id()))
                .toList());
        exerciseId.put("description", "Use only an exerciseId from this enum.");

        ObjectNode mealStructure = (ObjectNode) properties.path("nutritionPlan")
                .path("properties").path("mealStructure");
        mealStructure.put("minItems", request.mealsPerDay());
        mealStructure.put("maxItems", request.mealsPerDay());
        mealStructure.put("description", "Exactly " + request.mealsPerDay()
                + " meals compatible with dietaryPreference, foodAllergies and excludedFoods.");
        ObjectNode timeSuggest = (ObjectNode) mealStructure.path("items")
                .path("properties").path("timeSuggest");
        timeSuggest.put("description", "Time in strict 24-hour HH:mm format, for example 07:30.");
        return schema;
    }

    private JsonNode toGeminiJsonSchema(JsonNode source) {
        if (source == null || !source.isObject()) {
            return objectMapper.createObjectNode();
        }
        ObjectNode target = objectMapper.createObjectNode();
        JsonNode type = source.get("type");
        if (type != null) {
            target.set("type", type.deepCopy());
        }
        copySchemaField(source, target, "enum");
        copySchemaField(source, target, "required");
        copySchemaField(source, target, "minimum");
        copySchemaField(source, target, "maximum");
        copySchemaField(source, target, "additionalProperties");
        copySchemaField(source, target, "description");
        JsonNode properties = source.get("properties");
        if (properties != null && properties.isObject()) {
            ObjectNode mappedProperties = target.putObject("properties");
            properties.fields().forEachRemaining(entry ->
                    mappedProperties.set(entry.getKey(), toGeminiJsonSchema(entry.getValue())));
        }
        JsonNode items = source.get("items");
        if (items != null) {
            target.set("items", toGeminiJsonSchema(items));
        }
        copySchemaField(source, target, "minItems");
        copySchemaField(source, target, "maxItems");
        return target;
    }

    private void copySchemaField(JsonNode source, ObjectNode target, String field) {
        JsonNode value = source.get(field);
        if (value != null) {
            target.set(field, value.deepCopy());
        }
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
