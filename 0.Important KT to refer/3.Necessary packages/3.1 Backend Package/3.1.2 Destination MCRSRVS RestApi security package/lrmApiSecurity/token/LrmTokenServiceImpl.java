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
