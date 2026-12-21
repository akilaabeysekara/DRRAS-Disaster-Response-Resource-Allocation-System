package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ProductionProfilePropertiesTest {

    @Test
    void productionProfileRequiresItsOwnDatabaseAndHidesSqlAndSecrets() throws Exception {
        String production = Files.readString(Path.of("src/main/resources/application-prod.properties"));
        String base = Files.readString(Path.of("src/main/resources/application.properties"));
        String development = Files.readString(Path.of("src/main/resources/application-dev.properties"));

        assertThat(production).contains("spring.datasource.url=${DB_URL}");
        assertThat(production).contains("spring.datasource.username=${DB_USERNAME}");
        assertThat(production).contains("spring.datasource.password=${DB_PASSWORD}");
        assertThat(production).contains("jwt.secretKey=${JWT_SECRET}");
        assertThat(production).contains("drras.cors.allowed-origins=${CORS_ALLOWED_ORIGINS}");
        assertThat(production).doesNotContain("jdbc:mysql://localhost");
        assertThat(production).doesNotContain("${DB_URL:");
        assertThat(production).doesNotContain("${DB_USERNAME:");
        assertThat(production).doesNotContain("createDatabaseIfNotExist=true");
        assertThat(production).contains("spring.jpa.show-sql=false");
        assertThat(production).contains("spring.jpa.properties.hibernate.show_sql=false");
        assertThat(production).contains("spring.jpa.properties.hibernate.format_sql=false");
        assertThat(production).contains("logging.level.org.hibernate.SQL=OFF");
        assertThat(production).contains("logging.level.org.hibernate.orm.jdbc.bind=OFF");
        assertThat(production).contains("logging.level.org.springframework.security=WARN");
        assertThat(production).contains("server.forward-headers-strategy=none");
        assertThat(production).contains("server.error.include-stacktrace=never");
        assertThat(production).contains("management.endpoints.enabled-by-default=false");
        assertThat(production).contains("management.endpoint.health.enabled=true");
        assertThat(production).contains("management.endpoints.web.exposure.include=health");
        assertThat(production).contains("management.endpoint.health.show-details=never");
        assertThat(production).contains("management.endpoint.health.show-components=never");
        assertThat(production).contains("management.endpoint.health.probes.enabled=true");
        assertThat(production).contains("management.endpoint.health.group.liveness.include=livenessState");
        assertThat(production).contains("management.endpoint.health.group.readiness.include=readinessState,db");
        assertThat(production).doesNotContain("management.endpoint.health.group.liveness.include=livenessState,db");
        assertThat(production).contains("management.endpoint.env.enabled=false");
        assertThat(production).contains("management.endpoint.heapdump.enabled=false");
        assertThat(production).doesNotContain("flyway.migrate");
        assertThat(production).contains("server.shutdown=graceful");
        assertThat(production).contains("server.max-http-request-header-size=8KB");
        assertThat(production).contains("spring.jpa.open-in-view=false");
        assertThat(production).doesNotContain("server.max-http-request-header-size=16KB");
        assertThat(production).contains("server.tomcat.max-http-form-post-size=2MB");
        assertThat(production).contains("spring.datasource.hikari.maximum-pool-size=10");
        assertThat(production).contains("spring.datasource.hikari.connection-timeout=30000");

        assertThat(base).doesNotContain("spring.jpa.open-in-view");

        assertThat(base).contains(
                "spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/drras_db?createDatabaseIfNotExist=true}");
        assertThat(base).contains("spring.datasource.username=${DB_USERNAME:root}");
        assertThat(base).contains("spring.profiles.default=dev");
        assertThat(base).contains("app.frontend.url=${FRONTEND_BASE_URL:http://localhost:5173}");
        assertThat(base).doesNotContain("drras.frontend.base-url");
        assertThat(production).contains("app.frontend.url=${FRONTEND_BASE_URL:}");
        assertThat(production).doesNotContain("http://localhost:5173");
        assertThat(development).contains("spring.jpa.show-sql=true");
        assertThat(development).contains(
                "drras.cors.allowed-origins=http://localhost:5173,http://127.0.0.1:5173,http://localhost:4173,http://127.0.0.1:4173");
    }
}
