package kw.kng.security.lrmApiSecurity.endpoint;

import java.util.List;

/**
 * Remembers which direct server (fallback route) last worked, so later calls try it first.
 */
public interface LrmEndpointResolver {

    /** Direct server base URLs, the active one first. */
    List<String> getCandidateBaseUrls();

    /** Direct server that last worked, or {@code null}. */
    String getActiveBaseUrl();

    void markActive(String baseUrl);

    /** Forgets {@code baseUrl} if it is the active server. */
    void invalidate(String baseUrl);

    /** Forgets the active server. */
    void invalidate();
}
