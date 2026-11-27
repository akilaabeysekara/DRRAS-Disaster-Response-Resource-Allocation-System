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
        assertThat(current.getVersion().getVersion()).isEqualTo("8");
        assertThat(current.getDescription()).isEqualTo("progressive registration and aid handover");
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
                    connection.getCatalog())).isEqualTo(40);
            assertThat(count(connection, "SELECT COUNT(*) FROM users")).isZero();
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
