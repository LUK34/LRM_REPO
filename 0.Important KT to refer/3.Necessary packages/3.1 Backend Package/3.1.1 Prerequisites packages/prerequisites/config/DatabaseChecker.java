package kw.kng.prerequisites.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.ObjectProvider;

@Configuration
@ConditionalOnProperty(
        prefix = "kng.prerequisites",
        name = {
                "startup.enabled",
                "database.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
public class DatabaseChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseChecker.class);

    private final ObjectProvider<DataSource> dataSources;

    public DatabaseChecker(ObjectProvider<DataSource> dataSources) {
        this.dataSources = dataSources;
    }

    @PostConstruct
    public void checkDatabase() {

        logger.info("#############################################################################################");
        logger.info("-------------------------------- DATABASE CHECKER -------------------------------------------");
        logger.info("#############################################################################################");

        DataSource dataSource = dataSources.getIfUnique();
        if (dataSource == null) {
            logger.warn(">>> Check skipped: no unique DataSource (configure a primary DataSource)");
            return;
        }

        try (Connection connection =
                     dataSource.getConnection()) {

            DatabaseMetaData metaData =
                    connection.getMetaData();

            logger.info(
                    ">>> Database Product : {}",
                    metaData.getDatabaseProductName());

            logger.info(
                    ">>> Database Version : {}",
                    metaData.getDatabaseProductVersion());

            logger.info(
                    ">>> JDBC Driver      : {}",
                    metaData.getDriverName());

            logger.info(
                    ">>> Driver Version   : {}",
                    metaData.getDriverVersion());

            logger.info(
                    ">>> Database Status  : CONNECTED");

        } catch (Exception e) {

            logger.error(
                    ">>> Database Status  : CONNECTION FAILED");

            logger.error(
                    ">>> Database connectivity check failed.",
                    e);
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
 *   Opens one database connection at startup and logs which database and JDBC driver the application
 *   is really talking to. If the connection fails, the reason is logged straight away instead of on the
 *   first user request.
 *
 * WHAT IT PRINTS
 *   >>> Database Product : MySQL                 >>> Driver Version : mysql-connector-j-9.x
 *   >>> Database Version : 8.0.26                >>> Database Status : CONNECTED (or CONNECTION FAILED)
 *   >>> JDBC Driver      : MySQL Connector/J
 *
 * HOW IT WORKS
 *   - ObjectProvider<DataSource> is a "lazy, optional" injection: it does not fail when there is no
 *     DataSource or when there are several. getIfUnique() returns the DataSource only if exactly one
 *     exists (or one is marked @Primary); otherwise null, and the check is skipped with a warning.
 *   - try-with-resources (try (Connection c = ...)) always closes the connection, returning it to the
 *     Hikari pool even if an exception is thrown. Never keep a connection open longer than needed.
 *   - DatabaseMetaData describes the database server and driver without running any SQL.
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
 *   kng.prerequisites.database.enabled=true
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
