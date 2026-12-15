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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for remembering the "active" direct server: the last direct LRM_ITEHS server that answered
 *   successfully. Later calls try that server first instead of starting with server.prime each time,
 *   which avoids waiting for a connect timeout on a server already known to be down.
 *
 * METHODS
 *   getCandidateBaseUrls()  direct servers to try, active one first, then the configured order
 *   getActiveBaseUrl()      the active server, or null when none is known yet
 *   markActive(url)         remember url as the server that works
 *   invalidate(url)         forget url, but only if it is the active one (it just failed)
 *   invalidate()            forget the active server, whatever it is
 *
 * NOTE
 *   Only the DIRECT route uses this. The API gateway does its own load balancing between instances.
 */
