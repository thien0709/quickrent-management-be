package com.bxt.quickrent_management_be.configs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
public class FlywayConfig {

    private static final String CREATE_HISTORY_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS `flyway_schema_history` (
                `installed_rank` INT NOT NULL,
                `version` VARCHAR(50),
                `description` VARCHAR(200) NOT NULL,
                `type` VARCHAR(20) NOT NULL,
                `script` VARCHAR(1000) NOT NULL,
                `checksum` INT,
                `installed_by` VARCHAR(100) NOT NULL,
                `installed_on` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                `execution_time` INT NOT NULL,
                `success` BOOL NOT NULL,
                PRIMARY KEY (`installed_rank`),
                INDEX `flyway_schema_history_s_idx` (`success`)
            ) ENGINE=InnoDB
            """;

    private static final String INSERT_BASELINE_ROW_SQL = """
            INSERT INTO `flyway_schema_history`
                (`installed_rank`, `version`, `description`, `type`, `script`, `checksum`, `installed_by`, `execution_time`, `success`)
            VALUES
                (1, ?, '<< Flyway Baseline >>', 'BASELINE', '<< Flyway Baseline >>', NULL, ?, 0, 1)
            """;

    @Bean
    public FlywayMigrationStrategy tidbCompatibleFlywayMigrationStrategy(DataSource dataSource) {
        return flyway -> {
            ensureHistoryTableForTiDb(dataSource, flyway);
            flyway.migrate();
        };
    }

    private void ensureHistoryTableForTiDb(DataSource dataSource, org.flywaydb.core.Flyway flyway) {
        try (Connection conn = dataSource.getConnection()) {
            String schema = conn.getCatalog();
            boolean historyExists = tableExists(conn, schema, "flyway_schema_history");
            if (!historyExists) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(CREATE_HISTORY_TABLE_SQL);
                }
                log.info("[Flyway] Created flyway_schema_history table using TiDB-compatible DDL");
            }

            if (isHistoryTableEmpty(conn) && tableExists(conn, schema, "users")) {
                String baselineVersion = flyway.getConfiguration().getBaselineVersion().getVersion();
                String installedBy = conn.getMetaData().getUserName();
                if (installedBy == null || installedBy.isBlank()) {
                    installedBy = "flyway";
                }
                try (PreparedStatement ps = conn.prepareStatement(INSERT_BASELINE_ROW_SQL)) {
                    ps.setString(1, baselineVersion);
                    ps.setString(2, installedBy);
                    ps.executeUpdate();
                }
                log.info("[Flyway] Existing tables detected in schema '{}'; recorded baseline version {}", schema, baselineVersion);
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to initialize Flyway schema history table", ex);
        }
    }

    private boolean tableExists(Connection conn, String schema, String tableName) throws Exception {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ? AND table_name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schema);
            ps.setString(2, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean isHistoryTableEmpty(Connection conn) throws Exception {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM `flyway_schema_history`")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }
}
