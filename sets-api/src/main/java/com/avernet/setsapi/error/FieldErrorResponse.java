package com.avernet.setsapi.error;

public record FieldErrorResponse(
    String field,
    String message
) {
}
