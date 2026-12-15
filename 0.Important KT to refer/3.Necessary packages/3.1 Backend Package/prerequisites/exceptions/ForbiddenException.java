package kw.kng.prerequisites.exceptions;

/** The caller is known but not allowed to do this (e.g. an account without any ITEHS privilege) → HTTP 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
