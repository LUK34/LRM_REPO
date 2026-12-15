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
                "environment.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class EnvironmentChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(EnvironmentChecker.class);

    @PostConstruct
    public void checkEnvironment() {

        logger.info("#############################################################################################");
        logger.info("------------------------------- ENVIRONMENT CHECKER -----------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> File Encoding    : {}",
                System.getProperty("file.encoding"));

        logger.info(
                ">>> File Separator   : {}",
                System.getProperty("file.separator"));

        logger.info(
                ">>> Path Separator   : {}",
                System.getProperty("path.separator"));

        logger.info(
                ">>> Line Separator   : {}",
                escapeLineSeparator(
                        System.getProperty("line.separator")));

        logger.info(
                ">>> Temp Directory   : {}",
                System.getProperty("java.io.tmpdir"));

        logger.info("#############################################################################################");
    }

    private String escapeLineSeparator(String value) {

        if ("\r\n".equals(value)) {
            return "\\r\\n (Windows)";
        }

        if ("\n".equals(value)) {
            return "\\n (Unix/Linux)";
        }

        if ("\r".equals(value)) {
            return "\\r";
        }

        return "UNKNOWN";
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs low-level JVM environment values that often explain "works on my machine" problems:
 *   file encoding (Arabic text!), file/path/line separators and the temporary directory.
 *
 * WHAT IT PRINTS
 *   >>> File Encoding  : UTF-8           (should be UTF-8; anything else can corrupt Arabic text in files)
 *   >>> File Separator : the folder separator (backslash on Windows, / on Linux)
 *   >>> Path Separator : ; on Windows, : on Linux
 *   >>> Line Separator : Windows (CR LF) or Unix/Linux (LF), shown as readable text
 *   >>> Temp Directory : where the JVM writes temporary files
 *
 * HOW IT WORKS
 *   System.getProperty(...) reads standard JVM system properties. escapeLineSeparator() converts the
 *   invisible line-break characters into readable text, because printing them raw would just produce
 *   an empty line in the log.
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
 *   kng.prerequisites.environment.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
