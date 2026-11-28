package com.company.project.common.exception;

/**
 * Custom Business Validation Exception.
 * Used for defensive programming when input validation fails,
 * required fields (such as ID) are missing, or domain constraints are violated.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
