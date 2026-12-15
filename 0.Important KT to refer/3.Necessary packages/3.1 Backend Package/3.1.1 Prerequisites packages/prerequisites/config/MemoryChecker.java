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
                "memory.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class MemoryChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(MemoryChecker.class);

    @PostConstruct
    public void checkMemory() {

        Runtime runtime =
                Runtime.getRuntime();

        long mb = 1024L * 1024L;

        long maxMemory =
                runtime.maxMemory() / mb;

        long totalMemory =
                runtime.totalMemory() / mb;

        long freeMemory =
                runtime.freeMemory() / mb;

        long usedMemory =
                totalMemory - freeMemory;

        logger.info("#############################################################################################");
        logger.info("---------------------------------- MEMORY CHECKER -------------------------------------------");
        logger.info("#############################################################################################");

        logger.info(
                ">>> Max JVM Memory   : {} MB",
                maxMemory);

        logger.info(
                ">>> Total Memory     : {} MB",
                totalMemory);

        logger.info(
                ">>> Used Memory      : {} MB",
                usedMemory);

        logger.info(
                ">>> Free Memory      : {} MB",
                freeMemory);

        logger.info(
                ">>> CPU Processors   : {}",
                runtime.availableProcessors());

        logger.info("#############################################################################################");
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Logs the JVM heap sizes and the number of CPU cores at startup, to confirm that memory settings
 *   such as -Xmx were applied and to spot a server that is too small.
 *
 * WHAT THE NUMBERS MEAN (all in MB)
 *   Max JVM Memory : the most heap the JVM may ever use (-Xmx). Exceeding it = OutOfMemoryError.
 *   Total Memory   : heap currently reserved from the operating system (grows up to Max).
 *   Used Memory    : Total - Free = heap occupied by objects right now.
 *   Free Memory    : reserved but currently unused part of Total.
 *   CPU Processors : cores available to the JVM (container limits are respected).
 *
 * HOW IT WORKS
 *   Runtime.getRuntime() is the JVM's own view of itself. Values are bytes, divided by 1024 * 1024
 *   to get megabytes (integer division, so they are rounded down).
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
 *   kng.prerequisites.memory.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
