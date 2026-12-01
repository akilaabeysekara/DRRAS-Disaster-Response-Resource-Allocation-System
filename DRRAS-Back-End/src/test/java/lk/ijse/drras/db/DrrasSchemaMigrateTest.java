package lk.ijse.drras.db;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DrrasSchemaMigrateTest {

    private static final String PASSWORD = "schema-command-password";
    private static final String SAFE_URL = "jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false";

    @Test
    void authorizationIsRequiredBeforeAnyConnection() throws Exception {
        RecordingFactory factory = new RecordingFactory(flyway(new MigrationInfo[0], new MigrationInfo[0]));

        Result result = run(new String[0], Map.of(
                "DB_URL", SAFE_URL,
                "DB_USERNAME", "drras_app",
                "DB_PASSWORD", PASSWORD), factory);

        assertThat(result.status).isEqualTo(1);
        assertThat(result.out).isEmpty();
        assertThat(result.err).contains("DRRAS_APPLY_MIGRATIONS=true").contains("does not apply migrations");
        assertThat(result.err).doesNotContain(PASSWORD).doesNotContain(SAFE_URL);
        assertThat(factory.opened).isFalse();
        assertThat(Files.readString(Path.of("src/main/java/lk/ijse/drras/DrrasApplication.java")))
                .doesNotContain("DrrasSchemaMigrate");
    }

    @Test
    void onlyTheExactAuthorizationFlagIsAccepted() {
        for (String flag : new String[]{null, "", "false", "TRUE", "True", " true", "true "}) {
            RecordingFactory factory = new RecordingFactory(mock(Flyway.class));
            Map<String, String> environment = new HashMap<>();
            environment.put("DB_URL", SAFE_URL);
            environment.put("DB_USERNAME", "drras_app");
            environment.put("DB_PASSWORD", PASSWORD);
            if (flag != null) {
                environment.put(DrrasSchemaMigrate.APPLY_FLAG, flag);
            }

            Result result = run(new String[0], environment, factory);

            assertThat(result.status).as("flag %s", flag).isEqualTo(1);
            assertThat(factory.opened).as("flag %s", flag).isFalse();
            assertThat(result.err).doesNotContain(PASSWORD);
        }
    }

    @Test
    void localDevelopmentDatabaseAndRehearsalWorkflowAreRefused() throws Exception {
        String embedded = "jdbc:mysql://app:" + PASSWORD + "@127.0.0.1:3306/drras_db?createDatabaseIfNotExist=false";
        for (String url : new String[]{
                DrrasDatabaseMigrate.URL,
                "jdbc:mysql://localhost:3306/drras?createDatabaseIfNotExist=false",
                "jdbc:mysql://127.0.0.1:3306/other?createDatabaseIfNotExist=false",
                "jdbc:mysql://[::1]:3306/drras?createDatabaseIfNotExist=false",
                embedded,
                "jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=true",
                "jdbc:mysql://mysql:3306/drras_db?createDatabaseIfNotExist=false",
                "jdbc:mysql://mysql:3306/drras_db_restore_rehearsal?createDatabaseIfNotExist=false"
        }) {
            RecordingFactory factory = new RecordingFactory(mock(Flyway.class));
            Result result = run(new String[0], authorized(url), factory);

            assertThat(result.status).as(url).isEqualTo(1);
            assertThat(factory.opened).as(url).isFalse();
            assertThat(result.err).doesNotContain(PASSWORD);
            assertThat(result.err).doesNotContain(DrrasDatabaseMigrate.BACKUP_PATH);
            assertThat(result.err).doesNotContain(DrrasDatabaseMigrate.BACKUP_SHA256);
        }

        String querySecret = "query-parameter-secret";
        for (String url : new String[]{
                "jdbc:mysql://mysql:3306/drras?password=" + querySecret,
                "jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false&Password=" + querySecret
        }) {
            assertThatThrownBy(() -> DrrasSchemaMigrate.refuseUnsafeTarget(url))
                    .isInstanceOf(DrrasSchemaMigrate.SchemaMigrationRefusal.class)
                    .hasMessageContaining("embeds credentials")
                    .hasMessageNotContaining(querySecret);
        }
        DrrasSchemaMigrate.refuseUnsafeTarget(SAFE_URL);

        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/db/DrrasSchemaMigrate.java"));
        assertThat(source).doesNotContain("DrrasDatabaseMigrate.main");
        assertThat(source).doesNotContain("DrrasDatabaseMigrate.URL");
        assertThat(source).doesNotContain("BACKUP_PATH");
        assertThat(source).doesNotContain(".clean()");
        assertThat(source).doesNotContain(".repair()");
        assertThat(source).contains("classpath:db/migration");
        assertThat(source).contains("baselineOnMigrate(false)");
        assertThat(source).contains("cleanDisabled(true)");
        assertThat(Files.readString(Path.of("src/main/java/lk/ijse/drras/db/DrrasDatabaseMigrate.java")))
                .doesNotContain("DrrasSchemaMigrate");
        assertThat(Files.readString(Path.of("src/main/java/lk/ijse/drras/config/GuardedFlywayMigrationStrategy.java")))
                .contains("DrrasSchemaMigrate")
                .contains("Do not use lk.ijse.drras.db.DrrasDatabaseMigrate")
                .doesNotContain("DrrasSchemaMigrate.main")
                .doesNotContain("V2 runner")
                .doesNotContain("flyway.migrate()")
                .contains("flyway.validate()");
    }

    @Test
    void pendingMigrationsRunOnlyWhenAuthorized() {
        Flyway flyway = flyway(new MigrationInfo[0], new MigrationInfo[]{
                migration("10", MigrationState.PENDING, "stock accountability")
        });
        RecordingFactory factory = new RecordingFactory(flyway);

        Result result = run(new String[0], authorized(SAFE_URL), factory);

        assertThat(result.status).isZero();
        assertThat(result.out).contains("SCHEMA_MIGRATED=10 stock accountability");
        assertThat(result.err).isEmpty();
        assertThat(factory.url).isEqualTo(SAFE_URL);
        assertThat(factory.password).isEqualTo(PASSWORD);
        verify(flyway).migrate();
        verify(flyway, never()).validate();
        verifyNotRepaired(flyway);
    }

    @Test
    void currentSchemaIsValidatedAndNotMigrated() {
        Flyway flyway = flyway(new MigrationInfo[]{
                migration("10", MigrationState.SUCCESS, "stock accountability")
        }, new MigrationInfo[0]);

        Result result = run(new String[0], authorized(SAFE_URL), new RecordingFactory(flyway));

        assertThat(result.status).isZero();
        assertThat(result.out).contains("SCHEMA_CURRENT=true");
        verify(flyway).validate();
        verify(flyway, never()).migrate();
        verifyNotRepaired(flyway);
    }

    @Test
    void failedHistoryStopsTheCommand() {
        Flyway flyway = flyway(new MigrationInfo[]{
                migration("10", MigrationState.FAILED, "stock accountability")
        }, new MigrationInfo[0]);

        Result result = run(new String[0], authorized(SAFE_URL), new RecordingFactory(flyway));

        assertThat(result.status).isEqualTo(1);
        assertThat(result.err).contains("failed migration").contains("Do not repair");
        assertThat(result.out).isEmpty();
        verify(flyway, never()).migrate();
        verify(flyway, never()).validate();
        verifyNotRepaired(flyway);
    }

    @Test
    void connectionFailureDoesNotPrintThePassword() {
        Flyway flyway = mock(Flyway.class);
        when(flyway.info()).thenThrow(new IllegalStateException("jdbc password " + PASSWORD));

        Result result = run(new String[0], authorized(SAFE_URL), new RecordingFactory(flyway));

        assertThat(result.status).isEqualTo(1);
        assertThat(result.err).contains("IllegalStateException").doesNotContain(PASSWORD);
        assertThat(result.out).doesNotContain(PASSWORD);
    }

    @Test
    void argumentsAreRejected() {
        RecordingFactory factory = new RecordingFactory(mock(Flyway.class));

        Result result = run(new String[]{"--force"}, authorized(SAFE_URL), factory);

        assertThat(result.status).isEqualTo(2);
        assertThat(result.err).contains("does not accept arguments");
        assertThat(factory.opened).isFalse();
    }

    @Test
    void missingPasswordIsRejectedWithoutOpeningAConnection() {
        Map<String, String> environment = new HashMap<>();
        environment.put(DrrasSchemaMigrate.APPLY_FLAG, "true");
        environment.put("DB_URL", SAFE_URL);
        environment.put("DB_USERNAME", "drras_app");
        RecordingFactory factory = new RecordingFactory(mock(Flyway.class));

        Result result = run(new String[0], environment, factory);

        assertThat(result.status).isEqualTo(1);
        assertThat(result.err).contains("DB_PASSWORD must be set");
        assertThat(factory.opened).isFalse();
    }

    private static Map<String, String> authorized(String url) {
        Map<String, String> environment = new HashMap<>();
        environment.put(DrrasSchemaMigrate.APPLY_FLAG, "true");
        environment.put("DB_URL", url);
        environment.put("DB_USERNAME", "drras_app");
        environment.put("DB_PASSWORD", PASSWORD);
        return environment;
    }

    private static Result run(String[] args, Map<String, String> environment, RecordingFactory factory) {
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int status = DrrasSchemaMigrate.run(
                args, environment, new PrintStream(outBuffer), new PrintStream(errBuffer), factory);
        return new Result(
                status,
                outBuffer.toString(StandardCharsets.UTF_8),
                errBuffer.toString(StandardCharsets.UTF_8));
    }

    private static Flyway flyway(MigrationInfo[] applied, MigrationInfo[] pending) {
        Flyway flyway = mock(Flyway.class);
        MigrationInfoService info = mock(MigrationInfoService.class);
        when(flyway.info()).thenReturn(info);
        when(info.applied()).thenReturn(applied);
        when(info.pending()).thenReturn(pending);
        return flyway;
    }

    private static MigrationInfo migration(String version, MigrationState state, String description) {
        MigrationInfo info = mock(MigrationInfo.class);
        when(info.getVersion()).thenReturn(MigrationVersion.fromVersion(version));
        when(info.getState()).thenReturn(state);
        when(info.getDescription()).thenReturn(description);
        return info;
    }

    private static void verifyNotRepaired(Flyway flyway) {
        verify(flyway, never()).clean();
        verify(flyway, never()).repair();
        verify(flyway, never()).baseline();
    }

    private record Result(int status, String out, String err) {
    }

    private static final class RecordingFactory implements DrrasSchemaMigrate.FlywayFactory {
        private final Flyway flyway;
        private boolean opened;
        private String url;
        private String password;

        private RecordingFactory(Flyway flyway) {
            this.flyway = flyway;
        }

        @Override
        public Flyway open(String url, String username, String password) {
            opened = true;
            this.url = url;
            this.password = password;
            return flyway;
        }
    }
}
