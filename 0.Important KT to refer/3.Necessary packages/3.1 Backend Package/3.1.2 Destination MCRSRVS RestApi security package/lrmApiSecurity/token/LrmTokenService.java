package kw.kng.security.lrmApiSecurity.token;

/**
 * Caches the JWT issued by the LRM source application and renews it shortly before it expires.
 */
public interface LrmTokenService {

    /** A token valid for at least one more minute (requests a new one when needed). */
    String getValidToken();

    /** {@code "<tokenType> <token>"}, ready for the Authorization header. */
    String getAuthorizationHeaderValue();

    /** Drops the cached token (for example after a 401) so the next call requests a new one. */
    void invalidateToken();
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for managing the JWT used to call LRM_ITEHS: obtain it, keep (cache) it, renew it shortly
 *   before it expires, and drop it when the source rejects it.
 *
 * WHY CACHE THE TOKEN
 *   Logging in on every API call would double the number of requests and run a slow BCrypt password
 *   check on LRM_ITEHS each time. A token is valid for its whole lifetime (30 minutes by default), so
 *   the package logs in once and reuses it.
 *
 * METHODS
 *   getValidToken()               the JWT alone
 *   getAuthorizationHeaderValue() "Bearer eyJ..." ready for the Authorization header
 *   invalidateToken()             forget the token (after a 401, or after a failed write)
 */
