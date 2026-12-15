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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   The JSON body sent to the LRM_ITEHS token endpoint:
 *       { "appName": "bds", "username": "bds", "password": "..." }
 *   Built by LrmAuthClient from LrmApiProperties.
 *
 * WHAT A RECORD IS (Java 16+)
 *   "public record LrmAuthRequestDto(String appName, String username, String password)" is a short way to
 *   write an immutable data class. Java generates the private final fields, the constructor, the accessor
 *   methods appName(), username(), password() (no "get" prefix), equals() and hashCode().
 *   Jackson (Spring's JSON library) supports records directly.
 *
 * WHY toString() IS OVERRIDDEN
 *   The generated toString() would print every field, including the password, into any log line that
 *   prints the object. This override leaves the password out. The earlier MEDAS version used Lombok
 *   @Data, which printed the password.
 */
