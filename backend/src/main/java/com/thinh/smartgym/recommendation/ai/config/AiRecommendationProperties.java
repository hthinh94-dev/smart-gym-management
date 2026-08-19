package com.thinh.smartgym.recommendation.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@ConfigurationProperties(prefix = "application.recommendation.ai")
public class AiRecommendationProperties {

    private boolean enabled;
    private String provider = "disabled";
    private String baseUrl = "";
    private String model = "";
    private long timeoutMs = 25000;
    private int maxAttempts = 2;
    private int circuitFailureThreshold = 3;
    private long circuitOpenMs = 30000;
    private String apiKey = "";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = normalizeProvider(provider);
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model == null ? "" : model.trim();
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey;
    }

    public boolean isConfigured() {
        return enabled && !provider.equals("disabled") && !apiKey.isBlank()
                && !baseUrl.isBlank() && !model.isBlank();
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs < 1 ? 25000 : Math.min(timeoutMs, 25000);
    }

    public long getAttemptTimeoutMs() {
        return Math.max(1, timeoutMs / maxAttempts);
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts <= 1 ? 1 : 2;
    }

    public int getCircuitFailureThreshold() {
        return circuitFailureThreshold;
    }

    public void setCircuitFailureThreshold(int circuitFailureThreshold) {
        this.circuitFailureThreshold = circuitFailureThreshold < 1 ? 3 : Math.min(circuitFailureThreshold, 10);
    }

    public long getCircuitOpenMs() {
        return circuitOpenMs;
    }

    public void setCircuitOpenMs(long circuitOpenMs) {
        this.circuitOpenMs = circuitOpenMs < 1000 ? 30000 : Math.min(circuitOpenMs, 300000);
    }

    private String normalizeProvider(String value) {
        if (value == null || value.isBlank()) {
            return "disabled";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
