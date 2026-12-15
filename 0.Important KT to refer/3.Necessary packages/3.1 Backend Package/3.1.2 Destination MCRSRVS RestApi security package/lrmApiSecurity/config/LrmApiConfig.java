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
