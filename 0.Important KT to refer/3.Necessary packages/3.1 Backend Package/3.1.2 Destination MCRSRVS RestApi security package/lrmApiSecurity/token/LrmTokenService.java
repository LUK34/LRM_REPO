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
