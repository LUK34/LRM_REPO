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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Prints a final "Application Ready" banner with the application name, Java version, host name and
 *   host IP once the application has COMPLETELY started.
 *
 * DIFFERENCE FROM THE CHECKERS
 *   The checkers use @PostConstruct (they run while Spring is still starting). This class uses
 *     @EventListener(ApplicationReadyEvent.class)
 *   which Spring calls after everything is started, including the web server. So this banner is the
 *   last thing printed and means "the application is ready to receive requests".
 *
 * WHEN IT RUNS
 *   Only kng.prerequisites.startup.enabled=true is needed (the master switch); it has no own switch.
 *
 * HOW IT WORKS
 *   InetAddress.getLocalHost() asks the operating system for this machine's name and IP. On some
 *   servers name resolution fails; that is caught and logged as a warning so startup is never broken.
 *   The banner says "startup diagnostics are not health guarantees": the application started, but that
 *   does not prove every dependency (database, other services) will keep working.
 */
