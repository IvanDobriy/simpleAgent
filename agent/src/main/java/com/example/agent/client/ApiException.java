package com.example.agent.client;

public final class ApiException extends RuntimeException {
    private final int statusCode;

    public ApiException(int statusCode, String body) {
        super(body);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }
}
