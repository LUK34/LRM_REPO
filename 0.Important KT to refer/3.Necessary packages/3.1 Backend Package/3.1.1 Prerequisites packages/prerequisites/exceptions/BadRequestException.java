package kw.kng.prerequisites.exceptions;

import java.util.Map;

/** Business validation failure on otherwise well-formed input → HTTP 400. */
public class BadRequestException extends RuntimeException {

    private final transient Map<String, String> fieldErrors;

    public BadRequestException(String message) {
        this(message, Map.of());
    }

    public BadRequestException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }

    public static BadRequestException field(String field, String message) {
        return new BadRequestException(message, Map.of(field, message));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Thrown by service code when input is well-formed JSON but breaks a business rule
 *   (for example "end date before start date"). GlobalExceptionHandler turns it into HTTP 400 with a
 *   ProblemDetail body; when fieldErrors are given they are added to the response so the frontend can
 *   show the message next to the right form field.
 *
 * HOW TO USE
 *       throw new BadRequestException("The request is not valid");
 *       throw BadRequestException.field("endDate", "End date must be after start date");
 *       throw new BadRequestException("Invalid dates", Map.of("startDate", "...", "endDate", "..."));
 *
 * RESPONSE EXAMPLE
 *   { "status": 400, "title": "Bad Request", "detail": "End date must be after start date",
 *     "fieldErrors": { "endDate": "End date must be after start date" } }
 *
 * NOTES FOR DEVELOPERS
 *   - Map.copyOf(...) makes an immutable copy, so nobody can change the errors after the exception
 *     is created (defensive copy).
 *   - "transient" tells Java serialization to skip the field; exceptions are Serializable and a Map
 *     is not guaranteed to be, so this avoids a compiler/linter warning.
 *   - Annotation-based validation (@NotBlank, @Size on DTOs) is handled separately by
 *     handleMethodArgumentNotValid in GlobalExceptionHandler, with the same response format.
 */
