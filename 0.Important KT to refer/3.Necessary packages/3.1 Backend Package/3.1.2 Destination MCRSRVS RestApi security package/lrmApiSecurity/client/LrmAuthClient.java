package kw.kng.security.lrmApiSecurity.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import kw.kng.security.lrmApiSecurity.config.LrmApiConfig;
import kw.kng.security.lrmApiSecurity.config.LrmApiProperties;
import kw.kng.security.lrmApiSecurity.dto.LrmAuthRequestDto;
import kw.kng.security.lrmApiSecurity.dto.LrmAuthResponseDto;
import kw.kng.security.lrmApiSecurity.endpoint.LrmEndpointResolver;

/**
 * Obtains a JWT from the LRM source application: first through the API gateway, then, if the gateway is
 * unavailable (connection error, 502, 503, 504) or disabled, from the direct servers in priority order.
 * Rejected credentials (401 / 403) are never retried elsewhere.
 */
@Component
public class LrmAuthClient {

    private static final Logger log = LoggerFactory.getLogger(LrmAuthClient.class);

    private final RestClient restClient;
    private final LrmApiProperties properties;
    private final LrmEndpointResolver endpointResolver;

    public LrmAuthClient(@Qualifier(LrmApiConfig.REST_CLIENT) RestClient restClient,
                         LrmApiProperties properties,
                         LrmEndpointResolver endpointResolver) {
        this.restClient = restClient;
        this.properties = properties;
        this.endpointResolver = endpointResolver;
    }

    public LrmAuthResponseDto authenticate() {
        LrmAuthRequestDto request = new LrmAuthRequestDto(properties.getAppName(), properties.getUsername(),
                properties.getPassword());

        String gatewayBaseUrl = properties.getGatewayBaseUrl();
        if (gatewayBaseUrl != null) {
            try {
                log.info("Attempting LRM API authentication through API gateway: {}", gatewayBaseUrl);
                LrmAuthResponseDto body = requestToken(properties.buildTokenUrl(gatewayBaseUrl), request);
                if (body != null) {
                    log.info("LRM API authentication through API gateway succeeded.");
                    return body;
                }
                log.error("API gateway returned a successful response without a valid LRM API token.");
                throw new IllegalStateException("LRM API authentication returned an invalid response.");
            } catch (HttpClientErrorException ex) {
                log.warn("LRM API authentication rejected through API gateway. HTTP status: {}", ex.getStatusCode());
                throw ex;
            } catch (HttpServerErrorException ex) {
                if (!LrmHttpErrors.isAvailabilityError(ex)) {
                    log.error("LRM API gateway returned server error: {}", ex.getStatusCode());
                    throw ex;
                }
                log.warn("LRM API gateway returned infrastructure error {}. Switching to direct failover.",
                        ex.getStatusCode());
            } catch (ResourceAccessException ex) {
                log.warn("LRM API gateway is unavailable. Switching to direct failover. Cause: {}", ex.getMessage());
            }
        } else {
            log.warn("LRM API gateway is disabled or not configured. Using direct failover.");
        }
        return authenticateUsingDirectFailover(request);
    }

    private LrmAuthResponseDto authenticateUsingDirectFailover(LrmAuthRequestDto request) {
        Exception lastException = null;
        List<String> candidateUrls = endpointResolver.getCandidateBaseUrls();
        if (candidateUrls.isEmpty()) {
            throw new IllegalStateException("No direct LRM REST API server is configured (kng.lrm.api.server.*).");
        }
        for (String baseUrl : candidateUrls) {
            try {
                log.info("Attempting direct LRM API authentication through server: {}", baseUrl);
                LrmAuthResponseDto body = requestToken(properties.buildTokenUrl(baseUrl), request);
                if (body != null) {
                    endpointResolver.markActive(baseUrl);
                    log.info("Direct LRM API authentication succeeded through server: {}", baseUrl);
                    return body;
                }
                log.warn("Direct LRM API server {} returned an invalid authentication response.", baseUrl);
            } catch (HttpClientErrorException ex) {
                if (LrmHttpErrors.isCredentialRejection(ex)) {
                    log.warn("Direct LRM API authentication rejected by server {}. HTTP status: {}",
                            baseUrl, ex.getStatusCode());
                    throw ex;
                }
                log.warn("Direct LRM API server {} returned HTTP {}. Trying next configured server.",
                        baseUrl, ex.getStatusCode());
                lastException = ex;
            } catch (HttpServerErrorException ex) {
                log.warn("Direct LRM API server {} returned HTTP {}. Trying next configured server.",
                        baseUrl, ex.getStatusCode());
                lastException = ex;
            } catch (ResourceAccessException ex) {
                log.warn("Unable to reach direct LRM API server {}. Trying next configured server. Cause: {}",
                        baseUrl, ex.getMessage());
                lastException = ex;
            }
        }
        log.error("No available LRM REST API server was found through the API gateway or direct failover.");
        throw new IllegalStateException("No available LRM REST API server was found.", lastException);
    }

    /** The response body when it carries a token, otherwise {@code null}. */
    private LrmAuthResponseDto requestToken(String tokenUrl, LrmAuthRequestDto request) {
        ResponseEntity<LrmAuthResponseDto> response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toEntity(LrmAuthResponseDto.class);
        LrmAuthResponseDto body = response.getBody();
        boolean valid = response.getStatusCode().is2xxSuccessful()
                && body != null && body.token() != null && !body.token().isBlank();
        return valid ? body : null;
    }
}
