package com.proofchain.shared.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResponseError(
        String message,
        Integer statusCode,
        Long resendTime) {
    public ResponseError(String message, Integer statusCode) {
        this(message, statusCode, null);
    }
}

