package lk.ijse.drras.db;

import lk.ijse.drras.support.MySqlIntegrationTest;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The private container is migrated before startup. The Spring context then validates that
 * completed history and Hibernate accepts the schema. A pending or failed migration, or a
 * schema mismatch, fails context startup before these assertions.
 */
class FlywayMigrationIT extends MySqlIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Test
    void baselineMigrationIsAppliedBeforeHibernateValidation() throws Exception {
        assertThat(environment.getActiveProfiles()).containsExactly("test");
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");

        MigrationInfo current = flyway.info().current();
        assertThat(current).isNotNull();
        assertThat(current.getVersion().getVersion()).isEqualTo("16");
        assertThat(current.getDescription()).isEqualTo("donation receipt email");
        assertThat(current.getState()).isEqualTo(MigrationState.SUCCESS);
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(flyway.info().applied())
                .extracting(MigrationInfo::getState)
                .containsOnly(MigrationState.SUCCESS);

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getCatalog()).isEqualTo(mysql().getDatabaseName());
            String url = connection.getMetaData().getURL();
            assertThat(url).doesNotContain("drras_db");
            assertThat(url).contains(":" + mysql().getMappedPort(3306));

            assertThat(count(connection,
                    "SELECT COUNT(*) FROM information_schema.tables "
                            + "WHERE table_schema = ? AND table_name <> 'flyway_schema_history'",
                    connection.getCatalog())).isEqualTo(44);
            assertThat(nullable(connection, "victim_request_event", "actor_id")).isEqualTo("YES");
            assertThat(nullable(connection, "geo_location_event", "actor_id")).isEqualTo("NO");
            assertThat(nullable(connection, "zone_risk_event", "actor_id")).isEqualTo("NO");
            assertThat(nullable(connection, "resource_movement", "actor_id")).isEqualTo("YES");
            assertThat(nullable(connection, "resource_movement", "reason")).isEqualTo("YES");
            assertThat(nullable(connection, "resource_movement", "transfer_id")).isEqualTo("YES");
            assertThat(nullable(connection, "password_reset_token", "token_hash")).isEqualTo("NO");
            assertThat(nullable(connection, "password_reset_token", "expires_at")).isEqualTo("NO");
            assertThat(nullable(connection, "password_reset_token", "used_at")).isEqualTo("YES");
            assertThat(nullable(connection, "donation_payment", "receipt_email_status")).isEqualTo("YES");
            assertThat(nullable(connection, "donation_payment", "receipt_email_sent_at")).isEqualTo("YES");
            assertThat(count(connection, "SELECT COUNT(*) FROM users")).isZero();
        }
    }

    private static String nullable(Connection connection, String table, String column) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT IS_NULLABLE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?")) {
            statement.setString(1, connection.getCatalog());
            statement.setString(2, table);
            statement.setString(3, column);
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getString(1);
            }
        }
    }

    private static int count(Connection connection, String sql, String... params) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setString(i + 1, params[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getInt(1);
            }
        }
    }
}
