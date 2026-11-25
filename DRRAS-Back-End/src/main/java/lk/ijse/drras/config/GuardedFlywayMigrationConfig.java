package lk.ijse.drras.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the startup gate. Flyway remains enabled, so checksum validation and
 * future migration files still participate. This bean replaces Spring Boot's default
 * call to {@code Flyway.migrate()}.
 */
@Configuration
public class GuardedFlywayMigrationConfig {

    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return new GuardedFlywayMigrationStrategy();
    }
}
