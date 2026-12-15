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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   A tiny helper that answers two questions about an HTTP error:
 *     isAvailabilityError    502, 503 or 504: the gateway / server is DOWN or overloaded. The request
 *                            itself may be fine, so trying another route makes sense (for reads).
 *     isCredentialRejection  401 or 403: our credentials or token were refused. Another server will
 *                            refuse them too, so do not try elsewhere.
 *
 * WHY NUMBERS AND NOT HttpStatus CONSTANTS
 *   Since Spring 6, getStatusCode() returns the HttpStatusCode INTERFACE, not the HttpStatus enum.
 *   Writing  ex.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE  compares object references and can be
 *   false even for a 503. Comparing getStatusCode().value() (an int) is always correct.
 *
 * JAVA DETAILS
 *   - "final class" with a private constructor: a utility class that cannot be instantiated or extended.
 *   - No "public" keyword: the class is package-private, visible only inside the client package.
 *     It is an internal detail of LrmApiClient and LrmAuthClient, not part of the package's API.
 */
