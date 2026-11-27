package lk.ijse.drras.db;

import lk.ijse.drras.DrrasApplication;
import lk.ijse.drras.config.GuardedFlywayMigrationStrategy;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.orm.jpa.AbstractEntityManagerFactoryBean;
import org.testcontainers.containers.MySQLContainer;

import javax.sql.DataSource;
import jakarta.persistence.EntityManagerFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Each scenario starts Spring Boot against a private MySQL container. Spring and Flyway
 * are both pinned to that container, including {@code spring.flyway.url}, so a separate
 * Flyway URL cannot select {@code drras_db}. The scenario closes its context and its
 * container. No scenario reuses another scenario's database.
 */
class GuardedFlywayStartupIT {

    private static final String TEST_JWT_SECRET = "integration-test-jwt-secret-32b-min!!";

    @Test
    void cleanHistoryAllowsStartup() {
        try (MySQLContainer<?> mysql = newContainer()) {
            migrate(mysql, null);
            StartupProbe probe = new StartupProbe(mysql);
            ConfigurableApplicationContext context = start(mysql, probe);
            try {
                assertThat(probe.hibernateInitialized()).isTrue();
                assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("test");
                assertThat(context.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
                assertThat(context.getBean(FlywayMigrationStrategy.class)).isInstanceOf(GuardedFlywayMigrationStrategy.class);
                assertThat(context.getBean(EntityManagerFactory.class)).isNotNull();

                Flyway flyway = context.getBean(Flyway.class);
                MigrationInfo current = flyway.info().current();
                assertThat(current.getVersion().getVersion()).isEqualTo("8");
                assertThat(current.getDescription()).isEqualTo("progressive registration and aid handover");
                assertThat(current.getState()).isEqualTo(MigrationState.SUCCESS);
                assertThat(flyway.info().pending()).isEmpty();
                assertContainerDatasource(context.getBean(DataSource.class), mysql);
                assertContainerDatasource(flyway.getConfiguration().getDataSource(), mysql);
            } finally {
                context.close();
            }
        }
    }

    @Test
    void pendingMigrationPreventsStartup() {
        try (MySQLContainer<?> mysql = newContainer()) {
            StartupProbe probe = new StartupProbe(mysql);
            Throwable thrown = catchThrowable(() -> start(mysql, probe));

            assertRejected(thrown, "explicitly reviewed and controlled migration process");
            assertThat(messages(thrown)).anyMatch(message -> message.contains("1 baseline schema"));
            assertThat(messages(thrown)).anyMatch(message -> message.contains("2 uuid primary keys"));
            assertThat(probe.hibernateInitialized()).isFalse();
            assertThat(count(mysql, "SELECT COUNT(*) FROM information_schema.tables "
                    + "WHERE table_schema = DATABASE() AND table_name IN ('flyway_schema_history', 'users')")).isZero();
        }
    }

    @Test
    void failedMigrationPreventsStartup() {
        try (MySQLContainer<?> mysql = newContainer()) {
            migrate(mysql, "1");
            markBaselineFailed(mysql);
            StartupProbe probe = new StartupProbe(mysql);
            Throwable thrown = catchThrowable(() -> start(mysql, probe));

            assertRejected(thrown, "failed migration");
            assertThat(messages(thrown)).anyMatch(message -> message.contains("Do not repair"));
            assertThat(probe.hibernateInitialized()).isFalse();
            assertThat(count(mysql, "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '2'")).isZero();
            assertThat(count(mysql, "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '1' AND success = 0")).isEqualTo(1);
            assertThat(query(mysql, "SELECT DATA_TYPE FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'id'"))
                    .isEqualToIgnoringCase("varchar");
        }
    }

    private static MySQLContainer<?> newContainer() {
        MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");
        mysql.start();
        assertThat(mysql.getJdbcUrl()).doesNotContain("drras_db");
        assertThat(mysql.getDatabaseName()).isEqualTo("test");
        return mysql;
    }

    private static void migrate(MySQLContainer<?> mysql, String target) {
        assertThat(mysql.getJdbcUrl()).doesNotContain("drras_db");
        FluentConfiguration configuration = Flyway.configure()
                .dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                .locations("classpath:db/migration")
                .baselineOnMigrate(false)
                .cleanDisabled(true);
        if (target != null) {
            configuration.target(target);
        }
        configuration.load().migrate();
    }

    private static void markBaselineFailed(MySQLContainer<?> mysql) {
        try (Connection connection = connect(mysql);
             Statement statement = connection.createStatement()) {
            int updated = statement.executeUpdate(
                    "UPDATE flyway_schema_history SET success = 0 WHERE version = '1'");
            assertThat(updated).isEqualTo(1);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not prepare the failed-history fixture.", ex);
        }
    }

    private static ConfigurableApplicationContext start(MySQLContainer<?> mysql, StartupProbe probe) {
        SpringApplication application = new SpringApplicationBuilder(DrrasApplication.class)
                .registerShutdownHook(false)
                .initializers(probe)
                .build();
        return application.run(
                "--spring.datasource.url=" + mysql.getJdbcUrl(),
                "--spring.datasource.username=" + mysql.getUsername(),
                "--spring.datasource.password=" + mysql.getPassword(),
                "--spring.flyway.url=" + mysql.getJdbcUrl(),
                "--spring.flyway.user=" + mysql.getUsername(),
                "--spring.flyway.password=" + mysql.getPassword(),
                "--spring.flyway.locations=classpath:db/migration",
                "--spring.profiles.active=test",
                "--spring.main.web-application-type=none",
                "--jwt.secretKey=" + TEST_JWT_SECRET);
    }

    private static void assertRejected(Throwable thrown, String messagePart) {
        assertThat(thrown).isNotNull();
        assertThat(messages(thrown)).anyMatch(message -> message.contains("flywayInitializer"));
        assertThat(messages(thrown)).anyMatch(message -> message.contains(messagePart));
    }

    private static List<String> messages(Throwable thrown) {
        List<String> messages = new ArrayList<>();
        Throwable current = thrown;
        while (current != null) {
            if (current.getMessage() != null) {
                messages.add(current.getMessage());
            }
            current = current.getCause();
        }
        return messages;
    }

    private static void assertContainerDatasource(DataSource dataSource, MySQLContainer<?> mysql) {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getCatalog()).isEqualTo(mysql.getDatabaseName());
            String url = connection.getMetaData().getURL();
            assertThat(url).doesNotContain("drras_db");
            assertThat(url).contains(":" + mysql.getMappedPort(3306));
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read the application datasource.", ex);
        }
    }

    private static int count(MySQLContainer<?> mysql, String sql) {
        try (Connection connection = connect(mysql);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            assertThat(result.next()).isTrue();
            return result.getInt(1);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read the Testcontainers database.", ex);
        }
    }

    private static String query(MySQLContainer<?> mysql, String sql) {
        try (Connection connection = connect(mysql);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            assertThat(result.next()).isTrue();
            return result.getString(1);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not read the Testcontainers database.", ex);
        }
    }

    private static Connection connect(MySQLContainer<?> mysql) throws SQLException {
        assertThat(mysql.getJdbcUrl()).doesNotContain("drras_db");
        Connection connection = DriverManager.getConnection(
                mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
        assertThat(connection.getCatalog()).isEqualTo(mysql.getDatabaseName());
        return connection;
    }

    private static final class StartupProbe implements ApplicationContextInitializer<ConfigurableApplicationContext>,
            BeanPostProcessor {

        private final MySQLContainer<?> mysql;
        private boolean hibernateInitialized;

        private StartupProbe(MySQLContainer<?> mysql) {
            this.mysql = mysql;
        }

        @Override
        public void initialize(ConfigurableApplicationContext context) {
            requireContainerDatasource(context.getEnvironment());
            context.getBeanFactory().addBeanPostProcessor(this);
        }

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
            if (bean instanceof AbstractEntityManagerFactoryBean || bean instanceof EntityManagerFactory) {
                hibernateInitialized = true;
            }
            return bean;
        }

        private boolean hibernateInitialized() {
            return hibernateInitialized;
        }

        private void requireContainerDatasource(ConfigurableEnvironment environment) {
            String datasourceUrl = environment.getProperty("spring.datasource.url");
            String flywayUrl = environment.getProperty("spring.flyway.url");
            String datasourceUser = environment.getProperty("spring.datasource.username");
            String flywayUser = environment.getProperty("spring.flyway.user");
            boolean passwordsMatch = mysql.getPassword().equals(environment.getProperty("spring.datasource.password"))
                    && mysql.getPassword().equals(environment.getProperty("spring.flyway.password"));
            boolean isolated = passwordsMatch
                    && mysql.getJdbcUrl().equals(datasourceUrl)
                    && mysql.getJdbcUrl().equals(flywayUrl)
                    && mysql.getUsername().equals(datasourceUser)
                    && mysql.getUsername().equals(flywayUser)
                    && datasourceUrl != null
                    && !datasourceUrl.contains("drras_db")
                    && !flywayUrl.contains("drras_db");
            if (!isolated) {
                throw new IllegalStateException(
                        "Refusing startup because the datasource is not this scenario's Testcontainers database.");
            }
        }
    }
}
