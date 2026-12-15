package kw.kng.prerequisites.exceptions;

/** The caller is known but not allowed to do this (e.g. an account without any ITEHS privilege) → HTTP 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Thrown when the caller is authenticated (we know who they are) but is not allowed to perform the
 *   action, for example a user without the needed privilege, or a read-only client trying to write.
 *   GlobalExceptionHandler answers HTTP 403 Forbidden with the message as "detail".
 *
 * 401 VERSUS 403 (common confusion)
 *   401 Unauthorized = "we do not know who you are" (no token, wrong password, expired token).
 *   403 Forbidden    = "we know who you are, and you may not do this".
 *
 * HOW TO USE
 *       if (!accessRepo.hasModule(userId, moduleCode)) {
 *           throw new ForbiddenException("This screen is not assigned to your account");
 *       }
 *
 * NOTE
 *   Spring Security's own AccessDeniedException (from @PreAuthorize and URL rules) is handled by the
 *   project's security handler, not here, so this package does not depend on Spring Security.
 */
