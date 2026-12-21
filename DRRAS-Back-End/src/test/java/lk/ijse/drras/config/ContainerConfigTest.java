package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ContainerConfigTest {

    @Test
    void composeUsesAnIndependentVolumeAndAnExplicitMigrationCommand() throws Exception {
        String compose = Files.readString(Path.of("docker-compose.yml"));
        String mysql = section(compose, "\n  mysql:", "\n  migrate:");
        String migrate = section(compose, "\n  migrate:", "\n  app:");
        String app = section(compose, "\n  app:", "\nvolumes:");

        assertThat(compose).doesNotContain("drras_db");
        assertThat(compose).doesNotContain("DrrasDatabaseMigrate");
        assertThat(compose).doesNotContain("setup-dev-db");
        assertThat(compose).doesNotContain("3306:3306");
        assertThat(compose).contains("name: drras_mysql_data");
        assertThat(compose).contains("mysql:8.0");
        assertThat(compose).contains("utf8mb4");
        assertThat(compose).contains("drras_mysql_data:/var/lib/mysql");
        assertThat(compose).doesNotContain("./:/var/lib/mysql");
        assertThat(compose).contains("jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false");
        assertThat(compose).contains("service_healthy");
        assertThat(compose).contains("service_completed_successfully");
        assertThat(compose).contains("$$MYSQL_ROOT_PASSWORD");

        assertThat(mysql).contains("no-new-privileges:true");
        assertThat(mysql).contains("--local-infile=0");
        assertThat(mysql).contains("--skip-name-resolve");
        assertThat(mysql).doesNotContain("ports:");
        assertThat(mysql).contains("MYSQL_DATABASE: drras");
        assertThat(mysql).contains("--defaults-extra-file=/tmp/drras-mysql-health.cnf");
        assertThat(mysql).doesNotContain("-uroot -p");
        assertThat(mysql).doesNotContain("disable: true");

        assertThat(migrate).contains("DRRAS_APPLY_MIGRATIONS: \"true\"");
        assertThat(migrate).contains("lk.ijse.drras.db.DrrasSchemaMigrate");
        assertThat(migrate).contains("disable: true");
        assertThat(migrate).contains("service_healthy");
        assertThat(migrate).doesNotContain("DrrasApplication");

        assertThat(app).contains("SPRING_PROFILES_ACTIVE: prod");
        assertThat(app).contains("BREVO_SMTP_USERNAME: ${BREVO_SMTP_USERNAME:-}");
        assertThat(app).contains("BREVO_SMTP_KEY: ${BREVO_SMTP_KEY:-}");
        assertThat(app).contains("MAIL_FROM_NAME: ${DRRAS_MAIL_FROM_NAME:-DRRAS}");
        assertThat(app).doesNotContain("DRRAS_APPLY_MIGRATIONS");
        assertThat(app).contains("/actuator/health/readiness");
        assertThat(app).contains("ADMIN_BOOTSTRAP_PASSWORD: ${DRRAS_ADMIN_BOOTSTRAP_PASSWORD:-}");
        assertThat(app).contains("\"8080:8080\"");
        assertThat(app).contains("no-new-privileges:true");
        assertThat(migrate).contains("no-new-privileges:true");
    }

    @Test
    void imageBuildsAsNonRootProductionRuntime() throws Exception {
        String dockerfile = Files.readString(Path.of("Dockerfile"));
        String dockerignore = Files.readString(Path.of(".dockerignore"));

        assertThat(dockerfile).contains("eclipse-temurin:21-jdk-jammy");
        assertThat(dockerfile).contains("eclipse-temurin:21-jre-jammy");
        assertThat(dockerfile).contains("USER drras");
        assertThat(dockerfile).contains("ENV SPRING_PROFILES_ACTIVE=prod");
        assertThat(dockerfile).contains("CMD [\"lk.ijse.drras.DrrasApplication\"]");
        assertThat(dockerfile).contains("/actuator/health/readiness");
        assertThat(dockerfile).doesNotContain("COPY .env");
        assertThat(dockerfile).doesNotContain("drras_db");
        assertThat(dockerignore).contains(".env");
        assertThat(dockerignore).contains("target/");
        assertThat(dockerignore).contains("scripts/");
    }

    @Test
    void productionDocumentCoversDeploymentOperations() throws Exception {
        String document = Files.readString(Path.of("docs/PRODUCTION.md"));

        assertThat(document).contains("Environment configuration");
        assertThat(document).contains("Migrations");
        assertThat(document).contains("Backup and restore");
        assertThat(document).contains("Administrator initialization");
        assertThat(document).contains("Health checks");
        assertThat(document).contains("DRRAS_APPLY_MIGRATIONS");
        assertThat(document).contains("DrrasSchemaMigrate");
        assertThat(document).contains("DrrasDatabaseMigrate");
        assertThat(document).contains("does not apply migrations");
        assertThat(document).contains("drras_mysql_data");
        assertThat(document).contains("drras_db");
        assertThat(document).contains("/actuator/health/readiness");
        assertThat(document).contains("ADMIN_BOOTSTRAP_PASSWORD");
        assertThat(document).contains("Remove");
        assertThat(document).contains("createDatabaseIfNotExist=false");
        assertThat(document).contains("X-Forwarded-For");
        assertThat(document).contains("scripts/backup-compose-db.sh");
        assertThat(document).contains("scripts/restore-compose-db.sh");
        assertThat(document).contains("no-new-privileges");

        String backup = Files.readString(Path.of("scripts/backup-compose-db.sh"));
        String restore = Files.readString(Path.of("scripts/restore-compose-db.sh"));
        assertThat(backup).contains("MYSQL_PWD");
        assertThat(backup).contains("mktemp");
        assertThat(backup).contains("drras_db");
        assertThat(backup).doesNotContain("-p\"$MYSQL_PASSWORD\"");
        assertThat(backup).doesNotContain("--defaults-extra-file");
        assertThat(restore).contains("--yes");
        assertThat(restore).contains("MYSQL_PWD");
        assertThat(restore).doesNotContain("-p\"$MYSQL_PASSWORD\"");
        assertThat(restore).doesNotContain("--defaults-extra-file");
    }

    @Test
    void tlsProxyServesTheFrontendAndTheApiOnTheApprovedHost() throws Exception {
        String nginx = Files.readString(Path.of("deploy/nginx/nginx.conf"));
        String tls = Files.readString(Path.of("docker-compose.tls.yml"));
        String frontend = Files.readString(Path.of("../DRRAS-Front-End-React/.deploy/default.conf"));

        assertThat(nginx).contains("listen 443 ssl;");
        assertThat(nginx).contains("ssl_certificate /etc/drras/certs/fullchain.pem;");
        assertThat(nginx).contains("ssl_certificate_key /etc/drras/certs/privkey.pem;");
        assertThat(nginx).contains("ssl_protocols TLSv1.2 TLSv1.3;");
        assertThat(nginx).contains("add_header Strict-Transport-Security \"max-age=31536000; includeSubDomains\" always;");
        assertThat(nginx).contains("add_header X-Content-Type-Options \"nosniff\" always;");
        assertThat(nginx).contains("add_header X-Frame-Options \"DENY\" always;");
        assertThat(nginx).contains("add_header Referrer-Policy \"no-referrer\" always;");
        assertThat(nginx).contains("return 301 https://$host$request_uri;");
        assertThat(nginx).contains("location /api/ {");
        assertThat(nginx).contains("proxy_pass http://app:8080;");
        assertThat(nginx).contains("location / {");
        assertThat(nginx).contains("proxy_pass http://frontend:80;");
        assertThat(nginx).doesNotContain("drras.akilaabeysekara.com");
        assertThat(nginx).doesNotContain("api.drras");

        assertThat(tls).contains("./deploy/nginx/nginx.conf:/etc/nginx/nginx.conf:ro");
        assertThat(tls).contains("./deploy/certs:/etc/drras/certs:ro");
        assertThat(tls).contains("\"80:80\"");
        assertThat(tls).contains("\"443:443\"");
        assertThat(tls).contains("condition: service_healthy");
        assertThat(tls).contains("frontend:");
        assertThat(tls).contains("condition: service_started");
        assertThat(tls).doesNotContain("drras.akilaabeysekara.com");

        assertThat(frontend).contains("try_files $uri $uri/ /index.html;");
        assertThat(frontend).contains("form-action 'self' https://sandbox.payhere.lk https://www.payhere.lk");
    }

    private static String section(String compose, String start, String end) {
        int from = compose.indexOf(start);
        int to = compose.indexOf(end);
        assertThat(from).isGreaterThanOrEqualTo(0);
        assertThat(to).isGreaterThan(from);
        return compose.substring(from, to);
    }
}
