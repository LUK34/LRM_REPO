package kw.kng.prerequisites.config;

import java.net.InetAddress;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        prefix = "kng.prerequisites",
        name = "startup.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class StartupLogger {

    private static final Logger logger =
            LoggerFactory.getLogger(StartupLogger.class);

    @Value("${spring.application.name:UNKNOWN}")
    private String applicationName;

    @EventListener(ApplicationReadyEvent.class)
    public void logStartup() {

        logger.info("#############################################################################################");
        logger.info("---------------------------------- STARTUP LOGGER -------------------------------------------");
        logger.info("#############################################################################################");

        logger.info(">>> Application       : {}", applicationName);

        logger.info(
                ">>> Java Version      : {}",
                System.getProperty("java.version"));

        try {

            InetAddress host =
                    InetAddress.getLocalHost();

            logger.info(
                    ">>> Host Name         : {}",
                    host.getHostName());

            logger.info(
                    ">>> Host IP           : {}",
                    host.getHostAddress());

        } catch (Exception e) {

            logger.warn(
                    ">>> Host Information  : UNAVAILABLE",
                    e);
        }

        logger.info(">>> Application Ready (startup diagnostics are not health guarantees)");

        logger.info("#############################################################################################");
    }
}