package lk.ijse.drras.support;

import org.flywaydb.core.Flyway;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base for database integration tests ({@code *IT}, run by Failsafe during {@code mvn verify}).
 * <p>
 * One MySQL 8.0 container is shared by every subclass. It is a private database named
 * {@code test}, reached on a random host port. It is never the development {@code drras_db}.
 * The {@code test} profile is active, so {@code DevDataSeeder} does not run.
 * This harness migrates the private container before the Spring context starts.
 * Application startup then only validates Flyway history and refuses pending work.
 * Hibernate validates ({@code ddl-auto=validate}) after that check.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
public abstract class MySqlIntegrationTest {

    // Test-only secret. Tests must not depend on the gitignored .env file.
    static final String TEST_JWT_SECRET = "integration-test-jwt-secret-32b-min!!";

    @Container
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    @DynamicPropertySource
    static void testProperties(DynamicPropertyRegistry registry) {
        // Set explicitly so the test database is used even if @ServiceConnection is not
        // discovered on this superclass, and so a local .env cannot point the test at drras_db.
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("jwt.secretKey", () -> TEST_JWT_SECRET);
        // The guarded startup strategy does not apply migrations. Prepare this private
        // container here so the context can validate a completed history.
        Flyway.configure()
                .dataSource(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword())
                .locations("classpath:db/migration")
                .baselineOnMigrate(false)
                .cleanDisabled(true)
                .load()
                .migrate();
    }

    protected static MySQLContainer<?> mysql() {
        return MYSQL;
    }
}
