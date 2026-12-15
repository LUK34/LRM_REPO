package kw.kng.security.lrmApiSecurity.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * HTTP client used to call the LRM source REST API.
 * <p>
 * Spring Boot 4 / Spring Framework 7: uses {@link RestClient} (the successor of RestTemplate) on the JDK
 * {@link HttpClient}. Both are part of spring-web and the JDK, so no extra dependency is needed. When the
 * project includes spring-boot-starter-restclient, Boot's pre-configured {@link RestClient.Builder} (with the
 * application's JSON settings) is used; otherwise a default builder is created.
 */
@Configuration
public class LrmApiConfig {

    public static final String REST_CLIENT = "lrmApiRestClient";

    @Bean(name = REST_CLIENT)
    public RestClient lrmApiRestClient(ObjectProvider<RestClient.Builder> builders, LrmApiProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.getConnectTimeout()))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(properties.getReadTimeout()));

        RestClient.Builder builder = builders.getIfAvailable(RestClient::builder);
        return builder.requestFactory(requestFactory).build();
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Creates the HTTP client (a Spring RestClient bean named "lrmApiRestClient") that this package uses to
 *   call LRM_ITEHS, with the connect and read timeouts from the properties.
 *
 * WHY RestClient (and not RestTemplate)
 *   RestClient is the modern, fluent HTTP client of Spring Framework 6.1+ and the recommended successor of
 *   RestTemplate. In Spring Boot 4 the auto-configured RestTemplateBuilder moved to an optional module,
 *   so the earlier MEDAS package (built on RestTemplate) no longer worked out of the box.
 *
 * HOW IT WORKS
 *   1. java.net.http.HttpClient (built into the JDK since Java 11) does the networking.
 *        connectTimeout  = kng.lrm.api.connect-timeout  (time allowed to OPEN the connection)
 *        followRedirects = NEVER (a redirect from an API usually means a misconfiguration; never follow it
 *                          silently, especially not with an Authorization header attached)
 *   2. JdkClientHttpRequestFactory connects Spring to that JDK client and sets the READ timeout
 *      (kng.lrm.api.read-timeout = time allowed to wait for the response).
 *   3. ObjectProvider<RestClient.Builder>.getIfAvailable(RestClient::builder):
 *        - if Spring Boot provides a pre-configured builder (spring-boot-starter-restclient), use it, so
 *          the application's Jackson settings apply;
 *        - otherwise create a plain builder. "RestClient::builder" is a method reference used as the
 *          fallback supplier.
 *
 * TIMEOUT ADVICE
 *   Without timeouts, a hung server can block your request threads forever. Connect timeout: a few
 *   seconds. Read timeout: longer than the slowest normal source endpoint. A timeout raises
 *   ResourceAccessException, which LrmApiClient treats as "route unavailable".
 *
 * NOTE
 *   The bean has a NAME (REST_CLIENT constant) and is injected with @Qualifier, so it never conflicts with
 *   other RestClient beans in the host project.
 */
