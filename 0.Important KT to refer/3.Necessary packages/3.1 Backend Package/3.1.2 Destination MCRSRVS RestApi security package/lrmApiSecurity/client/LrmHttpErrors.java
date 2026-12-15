package kw.kng.security.lrmApiSecurity.client;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Classifies HTTP errors. Compares numeric status codes: in Spring 6/7 {@code getStatusCode()} returns
 * {@code HttpStatusCode}, so comparing it with {@code HttpStatus} constants using {@code ==} is unreliable.
 */
final class LrmHttpErrors {

    private LrmHttpErrors() {
    }

    /** 502, 503 or 504: the route (gateway or server) is unavailable, not the request itself. */
    static boolean isAvailabilityError(HttpServerErrorException ex) {
        int status = ex.getStatusCode().value();
        return status == 502 || status == 503 || status == 504;
    }

    /** 401 or 403: the credentials or token were refused. */
    static boolean isCredentialRejection(HttpClientErrorException ex) {
        int status = ex.getStatusCode().value();
        return status == 401 || status == 403;
    }
}
