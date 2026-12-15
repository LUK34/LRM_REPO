package kw.kng.prerequisites.config;

import java.sql.Connection;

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
                "schema.enabled"
        },
        havingValue = "true",
        matchIfMissing = false
)
@org.springframework.boot.autoconfigure.condition.ConditionalOnExpression("'${kng.prerequisites.schema.type:}' == 'oracle'")
public class OracleSchemaChecker {

    private static final Logger logger =
            LoggerFactory.getLogger(OracleSchemaChecker.class);

    private final ObjectProvider<DataSource> dataSources;

    public OracleSchemaChecker(ObjectProvider<DataSource> dataSources) {
        this.dataSources = dataSources;
    }

    @PostConstruct
    public void checkSchema() {

        logger.info("#############################################################################################");
        logger.info("--------------------------------- ORACLE SCHEMA CHECKER --------------------------------------------");
        logger.info("#############################################################################################");

        DataSource dataSource = dataSources.getIfUnique();
        if (dataSource == null) {
            logger.warn(">>> Check skipped: no unique DataSource (configure a primary DataSource)");
            return;
        }

        try (Connection connection = dataSource.getConnection()) {
            String user = connection.getMetaData().getUserName();
            String product = connection.getMetaData().getDatabaseProductName();
            if (!"Oracle".equalsIgnoreCase(product)) {
                logger.warn(">>> Schema Check skipped: expected Oracle, found {}", product);
                return;
            }
            String schema = connection.getSchema();
            logger.info(">>> Connected User   : {}", user);
            logger.info(">>> Connected Schema : {}", schema == null ? "UNAVAILABLE" : schema);
            logger.info(">>> Schema Check      : {}", schema == null ? "UNAVAILABLE" : "SUCCESS");

        } catch (Exception e) {

            logger.error(
                    ">>> Schema Check      : FAILED");

            logger.error(
                    ">>> Unable to determine database user/schema.",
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
 *   For Oracle databases: logs the connected database user and current schema at startup.
 *   Twin of MySqlSchemaChecker; only one of the two runs, chosen by kng.prerequisites.schema.type.
 *
 * WHEN IT RUNS
 *   kng.prerequisites.startup.enabled=true, kng.prerequisites.schema.enabled=true and
 *   kng.prerequisites.schema.type=oracle (checked with @ConditionalOnExpression).
 *
 * HOW IT WORKS
 *   - Skips itself (with a warning) when the connected database is not Oracle.
 *   - In Oracle a schema normally equals the user that owns the tables, so connection.getSchema()
 *     returns it (for example KNG_CORE). This is why Oracle uses getSchema() while MySQL uses
 *     getCatalog().
 *
 * NOTE
 *   The Oracle JDBC driver (com.oracle.database.jdbc:ojdbc11) must be on the classpath of a project
 *   that connects to Oracle; this class itself compiles without it because it only uses java.sql.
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
 *   kng.prerequisites.schema.enabled=true  +  kng.prerequisites.schema.type=oracle
 *
 * NOTES FOR DEVELOPERS
 *   - The package lives outside the application's main package, so the main class must scan it:
 *       @SpringBootApplication(scanBasePackages = {"kw.kng.itehs", "kw.kng.prerequisites"})
 *   - jakarta.annotation.PostConstruct is the Jakarta EE (Spring Boot 3/4) name; older Spring Boot 2
 *     code used javax.annotation.PostConstruct, which no longer exists.
 *   - The log level of this package is set with logging.level.kw.kng.prerequisites=INFO.
 */
