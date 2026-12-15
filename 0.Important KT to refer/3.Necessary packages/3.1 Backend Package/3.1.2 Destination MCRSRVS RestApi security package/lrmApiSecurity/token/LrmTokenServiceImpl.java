package kw.kng.security.lrmApiSecurity.token;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kw.kng.security.lrmApiSecurity.client.LrmAuthClient;
import kw.kng.security.lrmApiSecurity.dto.LrmAuthResponseDto;

@Service
public class LrmTokenServiceImpl implements LrmTokenService {

    private static final Logger log = LoggerFactory.getLogger(LrmTokenServiceImpl.class);

    /** Renew this long before the token expires. */
    private static final long REFRESH_BUFFER_MS = 60_000L;

    private final LrmAuthClient authClient;

    /** Token, type and expiry are replaced together, so a reader never sees a mix of two tokens. */
    private volatile CachedToken cached;

    public LrmTokenServiceImpl(LrmAuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    public String getValidToken() {
        return currentToken().token();
    }

    @Override
    public String getAuthorizationHeaderValue() {
        CachedToken token = currentToken();
        return token.type() + " " + token.token();
    }

    @Override
    public synchronized void invalidateToken() {
        cached = null;
        log.info("Cached LRM API JWT invalidated.");
    }

    private CachedToken currentToken() {
        CachedToken token = cached;
        if (isUsable(token)) {
            return token;
        }
        synchronized (this) {
            token = cached;
            if (isUsable(token)) {
                return token;
            }
            token = refreshToken();
            cached = token;
            return token;
        }
    }

    private static boolean isUsable(CachedToken token) {
        return token != null && System.currentTimeMillis() < token.expiresAtMs() - REFRESH_BUFFER_MS;
    }

    private CachedToken refreshToken() {
        log.info("Requesting new LRM API JWT.");
        LrmAuthResponseDto response = authClient.authenticate();
        long expiresIn = response.expiresIn();
        if (expiresIn <= 0) {
            log.error("LRM API returned an invalid JWT expiration value.");
            throw new IllegalStateException("LRM API returned an invalid JWT expiration.");
        }
        String type = response.tokenType() == null || response.tokenType().isBlank() ? "Bearer" : response.tokenType();
        log.info("LRM API JWT refreshed successfully.");
        return new CachedToken(response.token(), type, System.currentTimeMillis() + expiresIn);
    }

    private record CachedToken(String token, String type, long expiresAtMs) {
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of LrmTokenService (a Spring @Service singleton shared by all threads).
 *
 * HOW IT WORKS
 *   1. A cached token is "usable" while  now < expiry - 60 seconds  (REFRESH_BUFFER_MS). The minute of
 *      margin makes sure a token does not expire while a request is on its way.
 *   2. When there is no usable token, refreshToken() calls LrmAuthClient.authenticate() and stores a new
 *      CachedToken(token, type, expiresAtMs), where expiresAtMs = now + expiresIn.
 *   3. invalidateToken() sets the cache to null; the next call fetches a new token.
 *
 * THREAD SAFETY: DOUBLE-CHECKED LOCKING (for senior developers)
 *   currentToken():
 *     - First check WITHOUT a lock: if the volatile field holds a usable token, return it (fast path,
 *       used by almost every call).
 *     - Otherwise enter synchronized(this) and CHECK AGAIN: another thread may have renewed the token
 *       while this thread was waiting for the lock. Only if it is still unusable do we log in.
 *   Result: when 50 requests arrive with an expired token, only ONE login request goes to LRM_ITEHS.
 *   Token, type and expiry live together in one immutable record, so a thread can never see the new
 *   token with the old expiry (that could happen with three separate fields).
 *
 * PITFALLS
 *   - expiresIn must be in MILLISECONDS (LRM_ITEHS sends milliseconds). A value <= 0 is rejected.
 *   - If LRM_ITEHS issues tokens that live 60 seconds or less, every call is outside the refresh margin
 *     and a new token is requested each time: keep itehs.security.api.token-expiration-ms well above
 *     60000.
 *   - The cache is per application instance and in memory only; each instance of the destination
 *     application logs in by itself, which is expected.
 */
