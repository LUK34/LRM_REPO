package kw.kng.prerequisites.config;

import java.util.Arrays;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@ConditionalOnProperty(
        prefix = "kng.prerequisites",
        name = {
                "startup.enabled",
                "application.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class ApplicationChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(ApplicationChecker.class);

    private final Environment environment;

    @Value("${spring.application.name:UNKNOWN}")
    private String applicationName;

    public ApplicationChecker(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void checkApplication() {

        logger.info("#############################################################################################");
        logger.info("-------------------------------- APPLICATION CHECKER ----------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> Application Name : {}",
                applicationName);

        String[] profiles =
                environment.getActiveProfiles();

        if (profiles != null && profiles.length > 0) {

            logger.info(
                    ">>> Active Profiles  : {}",
                    Arrays.toString(profiles));

        } else {

            logger.info(
                    ">>> Active Profiles  : DEFAULT");
        }

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs, at startup, the application's name and its active Spring profiles (dev, prod, test ...).
 *   Useful to confirm in the log that the right application started with the right configuration.
 *
 * WHAT IT PRINTS
 *   >>> Application Name : lrm-itehs-4xx-rest-v1        (from spring.application.name)
 *   >>> Active Profiles  : [dev]                         (or DEFAULT when no profile is active)
 *
 * HOW THE VALUES ARE READ
 *   - @Value("${spring.application.name:UNKNOWN}") injects a property into the field. The text after
 *     the colon is the default used when the property is missing, so startup never fails here.
 *   - Environment is Spring's view of all configuration (properties files, environment variables,
 *     command-line arguments). getActiveProfiles() returns the profiles chosen with
 *     spring.profiles.active or SPRING_PROFILES_ACTIVE.
 *
 * HOW ALL STARTUP CHECKERS WORK (same pattern in every *Checker class of this package)
 *   1. The class is a Spring @Configuration, so Spring creates exactly one instance at startup.
 *   2. @ConditionalOnProperty decides whether Spring creates it at all. Every property listed in
 *      "name" must have the value "true"; matchIfMissing = false means "if the property is not in
 *      application.properties, do NOT create the bean". So a checker runs only when BOTH the master
 *      switch kng.prerequisites.startup.enabled=true AND its own switch are true.
 *   3. The method annotated with @PostConstruct runs once, right after Spring has created the bean and
 *      injected its dependencies, and before the application starts accepting HTTP requests.
 *   4. The method only WRITES LOG LINES. It never stops the application; a checker is a diagnostic
 *      aid, not a health check.
 *
 * HOW TO SWITCH IT ON / OFF (application.properties)
 *   kng.prerequisites.startup.enabled=true     master switch for every checker
 *   kng.prerequisites.application.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
