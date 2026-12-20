package kw.kng.config;

import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

									/* CODE 12 */

@Configuration
@ConditionalOnProperty(
        prefix = "lrm.ai.session.in-memory",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class AiSessionConfig {

    @Bean
    public SessionService sessionService() {

        return DefaultSessionService.builder()
                .sessionRepository(
                        InMemorySessionRepository.builder()
                                .build()
                )
                .build();
    }
}
