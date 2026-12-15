package kw.kng.security.lrmApiSecurity.config;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Connection settings for the LRM source REST API (for example LRM_ITEHS), bound from {@code kng.lrm.api.*}.
 *
 * <pre>
 * Primary route : API gateway  -> {gateway.url}/{gateway.route}{endpoint}
 * Fallback route: direct server -> {server.prime | server.fallbacks[i]}/{war}{endpoint}
 * </pre>
 *
 * {@code gateway.route} is the path prefix the gateway uses for the source application (for example
 * {@code itehs} for a gateway route {@code /itehs/**}). When it is empty, {@code war} is used, which matches
 * the behaviour of the earlier MEDAS package. {@code war} is the context path on a direct server; leave it
 * empty for a Spring Boot jar served at the root.
 *
 * Plain getters and setters (no Lombok) so the package compiles in any project.
 */
@Component
@ConfigurationProperties(prefix = "kng.lrm.api")
public class LrmApiProperties {

    private Server server = new Server();
    private Gateway gateway = new Gateway();

    /** Context path on a direct server (empty for a Spring Boot jar). */
    private String war;
    /** Token endpoint on the source application, normally {@code /api/auth/token}. */
    private String authUrl = "/api/auth/token";

    /** Client identity registered on the source application. */
    private String appName;
    private String username;
    /** RAW client password. Never the BCrypt hash: the hash is stored on the source application only. */
    private String password;

    /** HTTP timeouts in milliseconds. */
    private int connectTimeout = 5000;
    private int readTimeout = 15000;

    // ------------------------------------------------------------------------------------- derived URLs

    /** Base URL through the gateway, or {@code null} when the gateway is disabled or not configured. */
    public String getGatewayBaseUrl() {
        if (gateway == null || !gateway.isEnabled() || isBlank(gateway.getUrl())) {
            return null;
        }
        String prefix = !isBlank(gateway.getRoute()) ? gateway.getRoute() : war;
        return appendPath(normalizeBaseUrl(gateway.getUrl()), prefix);
    }

    /** Direct server base URLs in priority order (prime first, then fallbacks), without duplicates. */
    public List<String> getCandidateBaseUrls() {
        Set<String> urls = new LinkedHashSet<>();
        if (server != null) {
            addServerUrl(urls, server.getPrime());
            if (server.getFallbacks() != null) {
                for (String fallback : server.getFallbacks()) {
                    addServerUrl(urls, fallback);
                }
            }
        }
        return new ArrayList<>(urls);
    }

    public String buildTokenUrl(String baseUrl) {
        return normalizeBaseUrl(baseUrl) + normalizePath(authUrl);
    }

    private void addServerUrl(Set<String> urls, String serverUrl) {
        if (!isBlank(serverUrl)) {
            urls.add(appendPath(normalizeBaseUrl(serverUrl), war));
        }
    }

    private static String appendPath(String baseUrl, String path) {
        if (isBlank(path)) {
            return baseUrl;
        }
        return baseUrl + "/" + trimSlashes(path);
    }

    private static String normalizeBaseUrl(String value) {
        if (value == null) {
            return "";
        }
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String normalizePath(String value) {
        if (isBlank(value)) {
            return "";
        }
        String path = value.trim();
        return path.startsWith("/") ? path : "/" + path;
    }

    private static String trimSlashes(String value) {
        String result = value.trim();
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // ------------------------------------------------------------------------------------- nested settings

    public static class Gateway {
        /** Primary route on/off. */
        private boolean enabled = true;
        /** Gateway base URL, for example http://10.201.49.120:8888 */
        private String url;
        /** Gateway path prefix of the source application, for example itehs. Empty: use war. */
        private String route;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getRoute() { return route; }
        public void setRoute(String route) { this.route = route; }
    }

    public static class Server {
        /** Preferred direct server. */
        private String prime;
        /** Further direct servers, in priority order. */
        private List<String> fallbacks = new ArrayList<>();

        public String getPrime() { return prime; }
        public void setPrime(String prime) { this.prime = prime; }
        public List<String> getFallbacks() { return fallbacks; }
        public void setFallbacks(List<String> fallbacks) { this.fallbacks = fallbacks; }
    }

    // ------------------------------------------------------------------------------------- getters / setters

    public Server getServer() { return server; }
    public void setServer(Server server) { this.server = server; }
    public Gateway getGateway() { return gateway; }
    public void setGateway(Gateway gateway) { this.gateway = gateway; }
    public String getWar() { return war; }
    public void setWar(String war) { this.war = war; }
    public String getAuthUrl() { return authUrl; }
    public void setAuthUrl(String authUrl) { this.authUrl = authUrl; }
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(int connectTimeout) { this.connectTimeout = connectTimeout; }
    public int getReadTimeout() { return readTimeout; }
    public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }

    /** Never prints the password. */
    @Override
    public String toString() {
        return "LrmApiProperties[gateway=" + getGatewayBaseUrl() + ", servers=" + getCandidateBaseUrls()
                + ", appName=" + appName + ", username=" + username + "]";
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Holds every setting of this package, read from application.properties under the prefix
 *   kng.lrm.api, and builds the base URLs for the gateway and the direct servers.
 *
 * HOW THE BINDING WORKS
 *   @ConfigurationProperties(prefix = "kng.lrm.api") makes Spring copy matching properties into this
 *   object through its setters. Property names are "relaxed": kng.lrm.api.connect-timeout fills the
 *   field connectTimeout. Nested classes map nested names: kng.lrm.api.gateway.url -> gateway.url,
 *   kng.lrm.api.server.fallbacks[0] -> server.fallbacks list element 0.
 *   @Component registers it as a bean so other classes can inject it.
 *
 * PROPERTIES (see "DESTI properties added.txt" for a full example)
 *   kng.lrm.api.app-name / username   client identity registered on LRM_ITEHS
 *   kng.lrm.api.password              RAW client password (use the LRM_API_PASSWORD environment variable)
 *   kng.lrm.api.auth-url              token endpoint, default /api/auth/token
 *   kng.lrm.api.gateway.enabled       true / false (default true)
 *   kng.lrm.api.gateway.url           e.g. http://10.201.49.120:8888
 *   kng.lrm.api.gateway.route         gateway path prefix of LRM_ITEHS, e.g. itehs
 *   kng.lrm.api.server.prime          preferred direct server, e.g. http://10.201.49.120:9094
 *   kng.lrm.api.server.fallbacks[n]   further direct servers in priority order
 *   kng.lrm.api.war                   context path on a direct server (empty for a Spring Boot jar)
 *   kng.lrm.api.connect-timeout / read-timeout   milliseconds (defaults 5000 / 15000)
 *
 * HOW THE URLS ARE BUILT
 *   Gateway : gateway.url + "/" + (gateway.route, or war when route is empty)
 *             http://10.201.49.120:8888 + itehs        -> http://10.201.49.120:8888/itehs
 *   Direct  : server url + "/" + war (nothing appended when war is empty)
 *             http://10.201.49.120:9094 + (empty war)  -> http://10.201.49.120:9094
 *   Token   : base URL + auth-url                      -> http://10.201.49.120:8888/itehs/api/auth/token
 *   Extra or missing slashes in the properties are corrected by the normalize / trim helpers.
 *   getGatewayBaseUrl() returns null when the gateway is disabled or has no URL; callers treat null as
 *   "skip the gateway". getCandidateBaseUrls() uses a LinkedHashSet: keeps the configured order and
 *   removes duplicates (for example the prime server repeated as a fallback).
 *
 * NOTES FOR DEVELOPERS
 *   - Plain getters / setters instead of Lombok, so the package compiles in projects without Lombok.
 *   - toString() is overridden to NEVER print the password (logging this object is safe).
 *   - The host application must scan this package, for example:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.bds", "kw.kng.security.lrmApiSecurity"})
 *   - The password is the RAW value. The BCrypt HASH of it belongs only on LRM_ITEHS
 *     (itehs.security.api.clients.<name>.password-hash); a hash here always fails with 401.
 */
