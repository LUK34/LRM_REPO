package kw.kng.security.lrmApiSecurity.client;

import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import kw.kng.security.lrmApiSecurity.config.LrmApiConfig;
import kw.kng.security.lrmApiSecurity.config.LrmApiProperties;
import kw.kng.security.lrmApiSecurity.endpoint.LrmEndpointResolver;
import kw.kng.security.lrmApiSecurity.token.LrmTokenService;

/**
 * Calls the LRM source REST API with a cached JWT.
 *
 * <ul>
 *   <li><b>GET</b> (safe to repeat): API gateway first; if the gateway is unavailable, the direct servers
 *       in priority order.</li>
 *   <li><b>POST / PUT / DELETE</b> (not safe to repeat): sent once, through the gateway when it is enabled,
 *       otherwise to one direct server. If the route fails part-way, the request is <b>not</b> replayed
 *       elsewhere, to avoid duplicate or inconsistent data; an {@link IllegalStateException} is thrown.</li>
 *   <li>A 401 drops the cached token and retries the same call once with a new token.</li>
 *   <li>Other 4xx errors ({@link HttpClientErrorException}) and other 5xx errors are passed to the caller.</li>
 * </ul>
 *
 * Usage:
 * <pre>
 * PageDto page = lrmApiClient.get("/itehs_app_setup_rest/page?page=0&amp;size=10", PageDto.class);
 * List&lt;AppDto&gt; apps = lrmApiClient.get("/itehs_app_setup_rest/list", new ParameterizedTypeReference&lt;&gt;() {});
 * </pre>
 * LRM_ITEHS client tokens are read-only: its write endpoints answer 403.
 */
@Component
public class LrmApiClient {

    private static final Logger log = LoggerFactory.getLogger(LrmApiClient.class);

    private final RestClient restClient;
    private final LrmTokenService tokenService;
    private final LrmEndpointResolver endpointResolver;
    private final LrmApiProperties properties;

    public LrmApiClient(@Qualifier(LrmApiConfig.REST_CLIENT) RestClient restClient,
                        LrmTokenService tokenService,
                        LrmEndpointResolver endpointResolver,
                        LrmApiProperties properties) {
        this.restClient = restClient;
        this.tokenService = tokenService;
        this.endpointResolver = endpointResolver;
        this.properties = properties;
    }

    // ------------------------------------------------------------------------------------- public API

    public <T> T get(String endpoint, Class<T> responseType) {
        return get(endpoint, ParameterizedTypeReference.forType(responseType));
    }

    /** For generic responses, for example {@code new ParameterizedTypeReference<List<AppDto>>() {}}. */
    public <T> T get(String endpoint, ParameterizedTypeReference<T> responseType) {
        return read(endpoint, url -> exchange(HttpMethod.GET, url, null, responseType));
    }

    public <T, R> R post(String endpoint, T requestBody, Class<R> responseType) {
        return post(endpoint, requestBody, ParameterizedTypeReference.forType(responseType));
    }

    public <T, R> R post(String endpoint, T requestBody, ParameterizedTypeReference<R> responseType) {
        return write("POST", endpoint, url -> exchange(HttpMethod.POST, url, requestBody, responseType));
    }

    public <T, R> R put(String endpoint, T requestBody, Class<R> responseType) {
        return put(endpoint, requestBody, ParameterizedTypeReference.forType(responseType));
    }

    public <T, R> R put(String endpoint, T requestBody, ParameterizedTypeReference<R> responseType) {
        return write("PUT", endpoint, url -> exchange(HttpMethod.PUT, url, requestBody, responseType));
    }

    public void delete(String endpoint) {
        write("DELETE", endpoint, url -> {
            exchange(HttpMethod.DELETE, url, null, null);
            return null;
        });
    }

    // ------------------------------------------------------------------------------------- reads: failover

    private <R> R read(String endpoint, Function<String, R> call) {
        String gatewayBaseUrl = properties.getGatewayBaseUrl();
        if (gatewayBaseUrl != null) {
            try {
                log.debug("LRM API GET through API gateway. Endpoint: {}", endpoint);
                return withUnauthorizedRetry(buildUrl(gatewayBaseUrl, endpoint), call);
            } catch (HttpServerErrorException ex) {
                if (!LrmHttpErrors.isAvailabilityError(ex)) {
                    throw ex;
                }
                log.warn("LRM API gateway returned infrastructure error {} for GET {}. Switching to direct failover.",
                        ex.getStatusCode(), endpoint);
            } catch (ResourceAccessException ex) {
                log.warn("LRM API gateway is unavailable for GET {}. Switching to direct failover. Cause: {}",
                        endpoint, ex.getMessage());
            }
        } else {
            log.debug("LRM API gateway is disabled or not configured. GET through direct failover. Endpoint: {}",
                    endpoint);
        }
        return readWithDirectFailover(endpoint, call);
    }

    private <R> R readWithDirectFailover(String endpoint, Function<String, R> call) {
        List<String> candidateUrls = endpointResolver.getCandidateBaseUrls();
        if (candidateUrls.isEmpty()) {
            throw new IllegalStateException("No direct LRM REST API server is configured (kng.lrm.api.server.*).");
        }
        Exception lastException = null;
        for (String baseUrl : candidateUrls) {
            try {
                log.debug("Attempting direct LRM API GET through server: {}", baseUrl);
                R result = withUnauthorizedRetry(buildUrl(baseUrl, endpoint), call);
                endpointResolver.markActive(baseUrl);
                return result;
            } catch (HttpServerErrorException ex) {
                if (!LrmHttpErrors.isAvailabilityError(ex)) {
                    throw ex;
                }
                log.warn("Direct LRM API server {} returned infrastructure error {} for GET {}. Trying next server.",
                        baseUrl, ex.getStatusCode(), endpoint);
                endpointResolver.invalidate(baseUrl);
                lastException = ex;
            } catch (ResourceAccessException ex) {
                log.warn("Unable to reach direct LRM API server {} for GET {}. Trying next server. Cause: {}",
                        baseUrl, endpoint, ex.getMessage());
                endpointResolver.invalidate(baseUrl);
                lastException = ex;
            }
        }
        log.error("No direct LRM REST API server was available for GET endpoint: {}", endpoint);
        throw new IllegalStateException("No direct LRM REST API server was available for GET endpoint: " + endpoint,
                lastException);
    }

    // ------------------------------------------------------------------------------------- writes: no replay

    private <R> R write(String httpMethod, String endpoint, Function<String, R> call) {
        String gatewayBaseUrl = properties.getGatewayBaseUrl();
        if (gatewayBaseUrl != null) {
            log.debug("LRM API {} through API gateway. Endpoint: {}", httpMethod, endpoint);
            try {
                return withUnauthorizedRetry(buildUrl(gatewayBaseUrl, endpoint), call);
            } catch (HttpServerErrorException ex) {
                if (LrmHttpErrors.isAvailabilityError(ex)) {
                    throw unsafeFailure(httpMethod, endpoint, "API gateway", ex);
                }
                throw ex;
            } catch (ResourceAccessException ex) {
                throw unsafeFailure(httpMethod, endpoint, "API gateway", ex);
            }
        }
        log.debug("LRM API gateway is disabled or not configured. {} directly. Endpoint: {}", httpMethod, endpoint);
        String baseUrl = resolveDirectBaseUrl();
        try {
            R result = withUnauthorizedRetry(buildUrl(baseUrl, endpoint), call);
            endpointResolver.markActive(baseUrl);
            return result;
        } catch (HttpServerErrorException ex) {
            if (LrmHttpErrors.isAvailabilityError(ex)) {
                endpointResolver.invalidate(baseUrl);
                throw unsafeFailure(httpMethod, endpoint, "server " + baseUrl, ex);
            }
            throw ex;
        } catch (ResourceAccessException ex) {
            endpointResolver.invalidate(baseUrl);
            throw unsafeFailure(httpMethod, endpoint, "server " + baseUrl, ex);
        }
    }

    private IllegalStateException unsafeFailure(String httpMethod, String endpoint, String route, Exception cause) {
        tokenService.invalidateToken();
        log.error("LRM API {} through {} failed for endpoint {}. The request was NOT replayed elsewhere.",
                httpMethod, route, endpoint);
        return new IllegalStateException("LRM API route (" + route + ") became unavailable during " + httpMethod
                + " request to endpoint: " + endpoint + ". The request was not retried elsewhere "
                + "to avoid duplicate or inconsistent data.", cause);
    }

    /** The direct server that last worked; if none, authenticating once selects one. */
    private String resolveDirectBaseUrl() {
        String activeBaseUrl = endpointResolver.getActiveBaseUrl();
        if (activeBaseUrl != null && !activeBaseUrl.isBlank()) {
            return activeBaseUrl;
        }
        tokenService.invalidateToken();
        tokenService.getValidToken();
        activeBaseUrl = endpointResolver.getActiveBaseUrl();
        if (activeBaseUrl == null || activeBaseUrl.isBlank()) {
            throw new IllegalStateException("No working direct LRM REST API server could be selected.");
        }
        return activeBaseUrl;
    }

    // ------------------------------------------------------------------------------------- HTTP

    /** Runs the call; on 401 drops the cached token and runs it once more with a new one. */
    private <R> R withUnauthorizedRetry(String url, Function<String, R> call) {
        try {
            return call.apply(url);
        } catch (HttpClientErrorException.Unauthorized ex) {
            log.info("LRM API answered 401; requesting a new token and retrying once.");
            tokenService.invalidateToken();
            return call.apply(url);
        }
    }

    /** {@code responseType == null}: no response body expected. */
    private <R> R exchange(HttpMethod method, String url, Object body, ParameterizedTypeReference<R> responseType) {
        RestClient.RequestBodySpec request = restClient.method(method)
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, tokenService.getAuthorizationHeaderValue());
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        RestClient.ResponseSpec response = request.retrieve();
        if (responseType == null) {
            response.toBodilessEntity();
            return null;
        }
        return response.body(responseType);
    }

    private static String buildUrl(String baseUrl, String endpoint) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("LRM API base URL is not available.");
        }
        String normalizedBaseUrl = baseUrl.trim();
        while (normalizedBaseUrl.endsWith("/")) {
            normalizedBaseUrl = normalizedBaseUrl.substring(0, normalizedBaseUrl.length() - 1);
        }
        if (endpoint == null || endpoint.isBlank()) {
            return normalizedBaseUrl;
        }
        String normalizedEndpoint = endpoint.trim();
        return normalizedBaseUrl + (normalizedEndpoint.startsWith("/") ? normalizedEndpoint : "/" + normalizedEndpoint);
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   The ONLY class your own code needs to call. It sends HTTP requests to the LRM source REST API
 *   (LRM_ITEHS) with a valid JWT attached, chooses the route (API gateway or a direct server), and
 *   handles expired tokens and unavailable servers for you.
 *
 * THE PACKAGE IN ONE PICTURE (how the classes work together)
 *   Your service code
 *       -> LrmApiClient.get / post / put / delete("/itehs_app_setup_rest/list", ...)
 *            -> LrmTokenService.getAuthorizationHeaderValue()   "Bearer eyJ..." (cached JWT)
 *                 -> LrmAuthClient.authenticate()               only when no valid token is cached
 *                      POST {route}/api/auth/token  {appName, username, password}
 *            -> RestClient (LrmApiConfig)                       the actual HTTP call
 *            -> LrmEndpointResolver                             remembers the direct server that worked
 *   Route order: 1) API gateway (kng.lrm.api.gateway.*)  2) direct servers (kng.lrm.api.server.*)
 *   All settings come from LrmApiProperties (prefix kng.lrm.api).
 *
 * HOW TO USE
 *   Inject it like any Spring bean (constructor injection):
 *       private final LrmApiClient lrmApi;
 *
 *       AppDto app            = lrmApi.get("/itehs_app_setup_rest/details/7", AppDto.class);
 *       List<AppDto> apps     = lrmApi.get("/itehs_app_setup_rest/list",
 *                                          new ParameterizedTypeReference<List<AppDto>>() {});
 *       SavedDto saved        = lrmApi.post("/some_rest/save", requestDto, SavedDto.class);
 *       lrmApi.delete("/some_rest/delete/7");
 *   The endpoint is the path AFTER the base URL; a missing leading "/" is added for you.
 *
 *   Why ParameterizedTypeReference? Java erases generic types at runtime, so List<AppDto>.class does
 *   not exist. The anonymous subclass "new ParameterizedTypeReference<List<AppDto>>() {}" keeps the full
 *   type so Jackson can build a List of AppDto instead of a List of Maps.
 *
 * ROUTING RULES (the most important part of this class)
 *   GET (read, safe to repeat):
 *     1. Try the API gateway (when kng.lrm.api.gateway.enabled=true and a URL is set).
 *     2. If the gateway cannot be reached, or answers 502 / 503 / 504, try the direct servers one by one
 *        (last working server first, then server.prime, then server.fallbacks in order).
 *     3. If every route fails: IllegalStateException("No direct LRM REST API server was available ...").
 *   POST / PUT / DELETE (write, NOT safe to repeat):
 *     - Sent ONCE: through the gateway when it is enabled, otherwise to one direct server.
 *     - If that route fails, the request is NOT sent to another server. A timeout does not tell us
 *       whether the source already saved the data; sending it again could create a duplicate record.
 *       The caller receives an IllegalStateException and decides what to do (show an error, retry later).
 *   401 Unauthorized (any method):
 *     The cached token is dropped and the SAME call is repeated once with a new token. This is safe even
 *     for writes, because a 401 means the source rejected the request before processing it.
 *   Other errors are passed to the caller unchanged:
 *     HttpClientErrorException (400, 403, 404, 409 ...) and HttpServerErrorException (500 ...).
 *     A 500 is NOT failed over: it is an application error that another server would repeat.
 *
 * HOW IT WORKS (code walk-through)
 *   - read(...) / write(...) receive the actual HTTP call as a Function<String, R> (a lambda that takes
 *     the full URL). This lets the same routing logic serve GET, POST, PUT and DELETE.
 *   - withUnauthorizedRetry(...) wraps every call with the one-time 401 retry.
 *   - exchange(...) builds the request with RestClient: Accept JSON, Authorization header, JSON body
 *     when there is one. responseType == null means "no body expected" (used by delete).
 *   - buildUrl(...) joins base URL and endpoint with exactly one "/" between them.
 *   - resolveDirectBaseUrl(): for a direct write with no known working server yet, it requests a token
 *     once; authentication tries the servers in order and marks the first working one as active.
 *
 * ERRORS YOUR CODE SHOULD EXPECT
 *   IllegalStateException       no route available / write failed part-way / nothing configured
 *   HttpClientErrorException    4xx from the source, e.g. Forbidden (403) when a read-only client writes
 *   HttpServerErrorException    5xx from the source that is not an availability problem
 *
 * NOTES FOR DEVELOPERS
 *   - LRM_ITEHS issues READ-ONLY client tokens (role API_CLIENT): its write endpoints answer 403. The
 *     post / put / delete methods exist for source applications that allow client writes.
 *   - The gateway and every direct server must accept the same token, i.e. all LRM_ITEHS instances
 *     must share the same JWT signing secret.
 *   - Set logging.level.kw.kng.security.lrmApiSecurity=DEBUG to log the route taken by every call.
 *   - @Qualifier(LrmApiConfig.REST_CLIENT) picks this package's own RestClient bean, so another
 *     RestClient defined in the project is never used by mistake (and vice versa).
 */
