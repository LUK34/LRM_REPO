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
