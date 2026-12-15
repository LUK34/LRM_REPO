package kw.kng.prerequisites.config;

import java.util.Locale;
import java.util.TimeZone;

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
                "timezone.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class TimeZoneChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(TimeZoneChecker.class);

    @PostConstruct
    public void checkTimeZone() {

        TimeZone timeZone =
                TimeZone.getDefault();

        Locale locale =
                Locale.getDefault();

        logger.info("#############################################################################################");
        logger.info("-------------------------------- TIMEZONE CHECKER -------------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> Time Zone ID     : {}",
                timeZone.getID());

        logger.info(
                ">>> Time Zone Name   : {}",
                timeZone.getDisplayName());

        logger.info(
                ">>> Locale           : {}",
                locale.toString());

        logger.info(
                ">>> Language         : {}",
                locale.getLanguage());

        logger.info(
                ">>> Country          : {}",
                locale.getCountry());

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs the JVM's default time zone and locale. Wrong values are a classic source of bugs: dates
 *   stored one day off, times shifted by 3 hours, numbers formatted with the wrong separators.
 *
 * WHAT IT PRINTS
 *   Time Zone ID / Name (for example Asia/Kuwait), Locale (en_US, ar_KW ...), Language and Country.
 *
 * HOW IT WORKS
 *   TimeZone.getDefault() and Locale.getDefault() return the JVM-wide defaults, taken from the
 *   operating system unless overridden with -Duser.timezone=... or -Duser.language=... .
 *
 * NOTE
 *   This project stores timestamps in UTC (spring.jpa.properties.hibernate.jdbc.time_zone=UTC), so the
 *   JVM time zone matters mostly for log times and for code that calls LocalDate.now().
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
 *   kng.prerequisites.timezone.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
