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
