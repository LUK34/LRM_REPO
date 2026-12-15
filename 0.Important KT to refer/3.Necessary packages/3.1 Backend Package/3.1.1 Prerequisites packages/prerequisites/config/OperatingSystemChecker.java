package kw.kng.prerequisites.config;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        prefix = "kng.prerequisites",
        name = {
                "startup.enabled",
                "operating-system.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class OperatingSystemChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(OperatingSystemChecker.class);

    @PostConstruct
    public void checkOperatingSystem() {

        logger.info("#############################################################################################");
        logger.info("----------------------------- OPERATING SYSTEM CHECKER --------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> OS Name          : {}",
                System.getProperty("os.name"));

        logger.info(
                ">>> OS Version       : {}",
                System.getProperty("os.version"));

        logger.info(
                ">>> OS Architecture  : {}",
                System.getProperty("os.arch"));

        logger.info(
                ">>> User Name        : {}",
                System.getProperty("user.name"));

        logger.info(
                ">>> User Directory   : {}",
                System.getProperty("user.dir"));

        logger.info(
                ">>> User Home        : {}",
                System.getProperty("user.home"));

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs the operating system and the account the application runs under: OS name, version and
 *   architecture, user name, working directory and home directory.
 *
 * WHY IT HELPS
 *   - Relative file paths are resolved against "User Directory" (the working directory).
 *   - Permission problems are easier to diagnose when you know which OS account runs the service.
 *
 * SECURITY NOTE
 *   The user name and folders are internal details. Logs should only be readable by the team; keep
 *   this checker switched off where logs are shared widely.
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
 *   kng.prerequisites.operating-system.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
