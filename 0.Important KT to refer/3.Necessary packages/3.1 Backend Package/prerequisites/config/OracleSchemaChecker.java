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