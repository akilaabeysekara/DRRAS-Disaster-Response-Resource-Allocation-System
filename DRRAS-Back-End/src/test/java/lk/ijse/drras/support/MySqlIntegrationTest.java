package lk.ijse.drras.support;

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
 * Flyway migrates the empty database during context startup; Hibernate then validates
 * ({@code ddl-auto=validate}) and refuses to start if the schema does not match the entities.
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
    }

    protected static MySQLContainer<?> mysql() {
        return MYSQL;
    }
}
