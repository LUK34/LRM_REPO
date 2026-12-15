package kw.kng.prerequisites.config;

import java.util.Arrays;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@ConditionalOnProperty(
        prefix = "kng.prerequisites",
        name = {
                "startup.enabled",
                "profile.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class ProfileChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(ProfileChecker.class);

    private final Environment environment;

    public ProfileChecker(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void checkProfile() {

        logger.info("#############################################################################################");
        logger.info("--------------------------------- PROFILE CHECKER -------------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> Active Profiles : {}",
                Arrays.toString(
                        environment.getActiveProfiles()));

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs the active Spring profiles, for example [prod]. A profile selects an extra properties file
 *   (application-dev.properties, application-prod.properties ...), so this line confirms which
 *   configuration is in force.
 *
 * HOW IT WORKS
 *   The Spring Environment is injected through the constructor (constructor injection: the
 *   recommended style, because the field can be final and the class is easy to test).
 *   Arrays.toString(...) prints [] when no profile is active.
 *
 * NOTE
 *   ApplicationChecker prints the same information next to the application name. Keep both if you
 *   like the separate section, or switch one off.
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
 *   kng.prerequisites.profile.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
