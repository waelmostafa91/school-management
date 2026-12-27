package com.schoolmanagement.common.exception;

/**
 * Thrown when a request conflicts with an existing resource or business rule.
 * Mapped to HTTP 409.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
