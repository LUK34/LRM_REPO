package kw.kng.security.lrmApiSecurity.dto;

/**
 * Response of the source application's token endpoint.
 *
 * @param token     signed JWT
 * @param tokenType normally {@code Bearer}
 * @param expiresIn token lifetime in milliseconds
 * @param appName   client the token was issued to
 */
public record LrmAuthResponseDto(String token, String tokenType, long expiresIn, String appName) {

    /** Never prints the token. */
    @Override
    public String toString() {
        return "LrmAuthResponseDto[tokenType=" + tokenType + ", expiresIn=" + expiresIn + ", appName=" + appName + "]";
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   The JSON answer of the LRM_ITEHS token endpoint:
 *       { "token": "eyJhbGciOi...", "tokenType": "Bearer", "expiresIn": 1800000, "appName": "bds" }
 *
 * FIELDS
 *   token      the signed JWT to send in the header  Authorization: Bearer <token>
 *   tokenType  normally "Bearer" (LrmTokenServiceImpl uses "Bearer" when it is empty)
 *   expiresIn  lifetime in MILLISECONDS (1800000 = 30 minutes), set on LRM_ITEHS by
 *              itehs.security.api.token-expiration-ms
 *   appName    the client the token was issued to
 *
 * NOTES
 *   - A record (see LrmAuthRequestDto): immutable, accessors are token(), expiresIn() ...
 *   - expiresIn is a primitive long, so a missing value becomes 0; LrmTokenServiceImpl rejects 0.
 *   - toString() leaves the token out: a JWT in a log file can be copied and used until it expires.
 */
