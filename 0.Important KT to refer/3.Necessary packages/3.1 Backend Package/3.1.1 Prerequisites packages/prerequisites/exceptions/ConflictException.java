package kw.kng.prerequisites.exceptions;

/** Duplicate value or state conflict (for example an existing assignment) → HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Thrown when a request conflicts with the current data: a duplicate code or name, an assignment that
 *   already exists, or an action that is not allowed in the current state (for example deleting a
 *   built-in record). GlobalExceptionHandler answers HTTP 409 Conflict with the message as "detail".
 *
 * HOW TO USE
 *       if (repo.existsByAppCodeIgnoreCase(code)) {
 *           throw new ConflictException("An application with code '" + code + "' already exists");
 *       }
 *
 * WHY 409 AND NOT 400
 *   400 means "your request is malformed / invalid on its own". 409 means "the request is fine, but it
 *   clashes with something already stored". The frontend can show a different message for each.
 *
 * NOTE
 *   Database unique-key violations that slip past such checks arrive as
 *   DataIntegrityViolationException; GlobalExceptionHandler maps those to 409 as well.
 */
