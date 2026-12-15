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
