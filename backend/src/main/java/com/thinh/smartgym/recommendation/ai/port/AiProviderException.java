package com.thinh.smartgym.recommendation.ai.port;

public class AiProviderException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Failure {
        TIMEOUT,
        RATE_LIMITED,
        SERVER_ERROR,
        AUTHENTICATION,
        CLIENT_ERROR,
        INVALID_RESPONSE
    }

    private final Failure failure;

    public AiProviderException(Failure failure, String message) {
        super(message);
        this.failure = failure;
    }

    public Failure getFailure() {
        return failure;
    }

    public boolean isRetryable() {
        return failure == Failure.TIMEOUT
                || failure == Failure.RATE_LIMITED
                || failure == Failure.SERVER_ERROR
                || failure == Failure.INVALID_RESPONSE;
    }
}
