package kw.kng.prerequisites.exceptions;

/** Duplicate value or state conflict (for example an existing assignment) → HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
