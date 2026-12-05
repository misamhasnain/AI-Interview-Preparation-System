package com.aiinterview.backend.exception;

import org.springframework.http.HttpStatus;

public class GeminiException extends RuntimeException {

    private final HttpStatus status;

    public GeminiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}