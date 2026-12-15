package kw.kng.prerequisites.exceptions;

/** Requested record does not exist or is soft deleted → HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entity, Object id) {
        return new ResourceNotFoundException(entity + " with id " + id + " was not found");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Thrown when a requested record does not exist (or was soft deleted, so it must look as if it does
 *   not exist). GlobalExceptionHandler answers HTTP 404 Not Found.
 *
 * HOW TO USE
 *       AppSetup app = repo.findNonDeletedById(id)
 *               .orElseThrow(() -> ResourceNotFoundException.of("Application", id));
 *   produces the message "Application with id 7 was not found".
 *
 * NOTES FOR DEVELOPERS
 *   - of(entity, id) is a static factory method: a named, readable way to build the exception with a
 *     consistent message, instead of repeating string concatenation everywhere.
 *   - Optional.orElseThrow(...) with a lambda creates the exception only when the value is missing.
 *   - Do not put sensitive values into the message: it is returned to the client.
 */
