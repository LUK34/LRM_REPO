package kw.kng.security.lrmApiSecurity.dto;

/**
 * Body sent to the source application's token endpoint: {@code {"appName","username","password"}}.
 */
public record LrmAuthRequestDto(String appName, String username, String password) {

    /** Never prints the password (the earlier Lombok @Data version did). */
    @Override
    public String toString() {
        return "LrmAuthRequestDto[appName=" + appName + ", username=" + username + "]";
    }
}
