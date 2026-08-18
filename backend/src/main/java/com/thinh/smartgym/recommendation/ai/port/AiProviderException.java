package com.thinh.smartgym.recommendation.ai.port;

public class AiProviderException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Failure {
        TIMEOUT,
        RATE_LIMITED,
        SERVER_ERROR
    }

    private final Failure failure;

    public AiProviderException(Failure failure, String message) {
        super(message);
        this.failure = failure;
    }

    public Failure getFailure() {
        return failure;
    }
}
