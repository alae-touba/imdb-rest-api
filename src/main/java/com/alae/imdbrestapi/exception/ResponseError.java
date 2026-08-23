package com.alae.imdbrestapi.exception;

import java.time.Instant;
import java.util.Map;

public record ResponseError(int statusCode, Map<String, String> errors, Instant timestamp) {

    public ResponseError(int statusCode, Map<String, String> errors) {
        this(statusCode, errors, Instant.now());
    }
}
