package kw.kng.prerequisites.config;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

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
                "jvm.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class JvmChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(JvmChecker.class);

    @PostConstruct
    public void checkJvm() {

        RuntimeMXBean runtime =
                ManagementFactory.getRuntimeMXBean();

        logger.info("#############################################################################################");
        logger.info("------------------------------------ JVM CHECKER --------------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> Java Version      : {}",
                System.getProperty("java.version"));

        logger.info(
                ">>> Java Vendor       : {}",
                System.getProperty("java.vendor"));

        logger.info(
                ">>> Java Home         : {}",
                System.getProperty("java.home"));

        logger.info(
                ">>> JVM Name          : {}",
                System.getProperty("java.vm.name"));

        logger.info(
                ">>> JVM Vendor        : {}",
                System.getProperty("java.vm.vendor"));

        logger.info(
                ">>> JVM Version       : {}",
                System.getProperty("java.vm.version"));

        logger.info(
                ">>> Runtime Name      : {}",
                runtime.getName());

        logger.info(
                ">>> JVM Uptime (ms)   : {}",
                runtime.getUptime());

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs which Java runtime is running the application: version, vendor, installation folder and VM.
 *   Confirms, for example, that the server really runs Java 25 and not an older JDK found first on PATH.
 *
 * WHAT IT PRINTS
 *   Java Version / Vendor / Home, JVM Name / Vendor / Version, the runtime name (usually
 *   "<process id>@<host name>") and the JVM uptime in milliseconds at the moment of the check.
 *
 * HOW IT WORKS
 *   - System.getProperty("java.version") etc. are standard properties every JVM provides.
 *   - ManagementFactory.getRuntimeMXBean() is part of java.lang.management (JMX), the JDK's built-in
 *     monitoring API. RuntimeMXBean gives runtime facts such as uptime without any extra library.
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
 *   kng.prerequisites.jvm.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
