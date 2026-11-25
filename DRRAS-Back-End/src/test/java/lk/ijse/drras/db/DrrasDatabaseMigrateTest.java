package lk.ijse.drras.db;

import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DrrasDatabaseMigrateTest {

    @TempDir
    Path tempDir;

    @Test
    void rejectsRehearsalDatabaseAndAnyOtherDatabase() {
        assertThatThrownBy(() -> DrrasDatabaseMigrate.requireDatabase("drras_db_restore_rehearsal"))
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("Refusing database drras_db_restore_rehearsal")
                .hasMessageNotContaining("Restore");
        assertThatThrownBy(() -> DrrasDatabaseMigrate.requireDatabase("other_db"))
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("Refusing database other_db");
        DrrasDatabaseMigrate.requireDatabase("drras_db");
    }

    @Test
    void rejectsFlywayHistoryThatIsNotOneSuccessfulV1() {
        MigrationInfo failed = migration("2", MigrationState.FAILED, "uuid primary keys");
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.SchemaKind.V1, new MigrationInfo[]{failed}, pendingV2()));

        MigrationInfo version3 = migration("3", MigrationState.SUCCESS, "later");
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.SchemaKind.V1, new MigrationInfo[]{version3}, pendingV2()));

        MigrationInfo v1 = successfulV1();
        MigrationInfo extra = migration("2", MigrationState.PENDING, "uuid primary keys");
        assertThatThrownBy(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.SchemaKind.V1, new MigrationInfo[]{v1}, new MigrationInfo[]{extra, extra}))
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("only pending migration")
                .hasMessageNotContaining("Restore");
    }

    @Test
    void rejectsChecksumThatIsNotTheRehearsedMigration() throws Exception {
        Path file = tempDir.resolve("V2__uuid_primary_keys.sql");
        Files.writeString(file, "altered migration");
        assertThatThrownBy(() -> DrrasDatabaseMigrate.requireSha256(
                file, DrrasDatabaseMigrate.V2_SHA256, "V2 file hash does not match the rehearsed migration."))
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("does not match")
                .hasMessageNotContaining("Restore");
        assertThat(DrrasDatabaseMigrate.sha256(Path.of("src/main/resources/db/migration/V2__uuid_primary_keys.sql")))
                .isEqualTo(DrrasDatabaseMigrate.V2_SHA256);
    }

    @Test
    void stopsWhenUuidPkMapAlreadyExists() {
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.classify(schema(IdShape.VARCHAR, "1", "0")),
                new MigrationInfo[0],
                new MigrationInfo[0]));
    }

    @Test
    void stopsWhenAPrimaryKeyIsAlreadyBinary() {
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.classify(schema(IdShape.MIXED, "0", "0")),
                new MigrationInfo[0],
                new MigrationInfo[0]));
    }

    @Test
    void stopsWhenAnIdBinColumnExists() {
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.classify(schema(IdShape.VARCHAR, "0", "2")),
                new MigrationInfo[0],
                new MigrationInfo[0]));
    }

    @Test
    void doesNotMigrateAgainWhenTheSchemaIsAlreadyV2() {
        assertThatThrownBy(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.classify(schema(IdShape.BINARY, "0", "0")),
                new MigrationInfo[]{successfulV1(), migration("2", MigrationState.SUCCESS, "uuid primary keys")},
                new MigrationInfo[0]))
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("already has the V2 schema")
                .hasMessageContaining("Do not run this migration again")
                .hasMessageNotContaining("Restore");
    }

    @Test
    void convertedSchemaWithoutV2HistoryRequiresRestore() {
        assertRestore(() -> DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.classify(schema(IdShape.BINARY, "0", "0")),
                new MigrationInfo[]{successfulV1()},
                pendingV2()));
    }

    @Test
    void acceptsTheCurrentV1ShapeAndHistory() {
        assertThat(DrrasDatabaseMigrate.classify(schema(IdShape.VARCHAR, "0", "0")))
                .isEqualTo(DrrasDatabaseMigrate.SchemaKind.V1);
        DrrasDatabaseMigrate.assertSafeToMigrate(
                DrrasDatabaseMigrate.SchemaKind.V1,
                new MigrationInfo[]{successfulV1()},
                pendingV2());
    }

    @Test
    void postMigrationDataMismatchRequiresRestore() {
        Fixture before = new Fixture();
        Fixture after = new Fixture();
        after.userBusiness = "changed-email";
        assertRestore(() -> DrrasDatabaseMigrate.requireSameFingerprint(before.capture(), after.capture()));

        Fixture relationships = new Fixture();
        relationships.relationshipRow = "different-parent";
        assertRestore(() -> DrrasDatabaseMigrate.requireSameFingerprint(before.capture(), relationships.capture()));
    }

    @Test
    void postMigrationSchemaMismatchRequiresRestore() {
        assertRestore(() -> DrrasDatabaseMigrate.requireMigratedSchema(schema(IdShape.MIXED, "0", "0")));

        Fixture migrated = migratedSchema();
        migrated.nonV4 = "1";
        assertRestore(() -> DrrasDatabaseMigrate.requireMigratedSchema(migrated));

        Fixture history = migratedSchema();
        history.flywayVersion = "1";
        assertRestore(() -> DrrasDatabaseMigrate.requireMigratedSchema(history));
    }

    @Test
    void matchingFingerprintIsNotTiedToThreeUsersOrTwoLocations() {
        Fixture first = new Fixture();
        first.users = "4";
        first.locations = "1";
        Fixture second = new Fixture();
        second.users = "4";
        second.locations = "1";
        DrrasDatabaseMigrate.requireSameFingerprint(first.capture(), second.capture());
    }

    @Test
    void refusalDoesNotCarryADatabaseCauseOrPassword() {
        DrrasDatabaseMigrate.MigrationRefusal refusal = DrrasDatabaseMigrate.restore("Flyway migration failed.");
        assertThat(refusal).hasNoCause();
        assertThat(refusal.getMessage())
                .contains("Restore " + DrrasDatabaseMigrate.BACKUP_PATH)
                .contains(DrrasDatabaseMigrate.BACKUP_SHA256)
                .contains("Do not run this migration again")
                .contains("Do not repair, clean, or retry")
                .doesNotContain("secret-password")
                .doesNotContain("jdbc:mysql://127.0.0.1:3306/drras_db");
    }

    @Test
    void verifiedBackupConstantMatchesTheBackupFileWhenPresent() throws Exception {
        Path backup = Path.of(DrrasDatabaseMigrate.BACKUP_PATH);
        if (Files.isRegularFile(backup)) {
            assertThat(DrrasDatabaseMigrate.sha256(backup)).isEqualTo(DrrasDatabaseMigrate.BACKUP_SHA256);
        }
    }

    private static void assertRestore(Throwing runnable) {
        assertThatThrownBy(runnable::run)
                .isInstanceOf(DrrasDatabaseMigrate.MigrationRefusal.class)
                .hasMessageContaining("Restore " + DrrasDatabaseMigrate.BACKUP_PATH)
                .hasMessageContaining("Do not run this migration again")
                .hasMessageContaining("Do not repair, clean, or retry");
    }

    private static MigrationInfo successfulV1() {
        return migration("1", MigrationState.SUCCESS, "baseline schema");
    }

    private static MigrationInfo[] pendingV2() {
        return new MigrationInfo[]{migration("2", MigrationState.PENDING, "uuid primary keys")};
    }

    private static MigrationInfo migration(String version, MigrationState state, String description) {
        MigrationInfo info = mock(MigrationInfo.class);
        when(info.getVersion()).thenReturn(MigrationVersion.fromVersion(version));
        when(info.getState()).thenReturn(state);
        when(info.getDescription()).thenReturn(description);
        return info;
    }

    private static Fixture schema(IdShape shape, String mapCount, String binCount) {
        Fixture fixture = new Fixture();
        fixture.shape = shape;
        fixture.mapCount = mapCount;
        fixture.binCount = binCount;
        return fixture;
    }

    private static Fixture migratedSchema() {
        Fixture fixture = schema(IdShape.BINARY, "0", "0");
        fixture.answerPostChecks = true;
        return fixture;
    }

    private enum IdShape {
        VARCHAR, BINARY, MIXED
    }

    @FunctionalInterface
    private interface Throwing {
        void run();
    }

    private static final class Fixture implements DrrasDatabaseMigrate.SchemaQuery {
        private IdShape shape = IdShape.VARCHAR;
        private String mapCount = "0";
        private String binCount = "0";
        private String users = "3";
        private String locations = "2";
        private String userBusiness = "stable-user";
        private String relationshipRow = "stable-relationship";
        private String nonV4 = "0";
        private String flywayVersion = "2";
        private boolean answerPostChecks;

        private DrrasDatabaseMigrate.DataFingerprint capture() {
            return DrrasDatabaseMigrate.capture(this);
        }

        @Override
        public List<String> queryLines(String sql) {
            if (sql.contains("/*uuid-pk-map*/")) {
                return List.of(mapCount);
            }
            if (sql.contains("/*bin-columns*/")) {
                return List.of(binCount);
            }
            if (sql.contains("/*ids*/")) {
                return idRows();
            }
            if (sql.contains("/*foreign-keys*/")) {
                return new ArrayList<>(DrrasDatabaseMigrate.expectedForeignKeys());
            }
            if (sql.contains("/*business-columns*/")) {
                return List.of("created_at", "updated_at");
            }
            if (sql.contains("/*row-count:users*/")) {
                return List.of(users);
            }
            if (sql.contains("/*row-count:geo_location*/")) {
                return List.of(locations);
            }
            if (sql.contains("/*row-count:")) {
                return List.of("0");
            }
            if (sql.contains("/*business-rows:users*/")) {
                return List.of(userBusiness);
            }
            if (sql.contains("/*business-rows:")) {
                return List.of("stable");
            }
            if (sql.contains("/*fk-null:")) {
                return List.of("0");
            }
            if (sql.contains("/*fk-rows:")) {
                return relationshipRow.isEmpty() ? List.of() : List.of(relationshipRow);
            }
            if (sql.contains("/*uuid-version:")) {
                return List.of(nonV4);
            }
            if (sql.contains("/*weather*/")) {
                return List.of("binary(16)|YES");
            }
            if (sql.contains("/*unique-indexes*/")) {
                return List.of(
                        "donor|UKjk6fyhoq0e5kkhgo92prumblw|email",
                        "users|UK6dotkott2kjsp8vw4d0m25fb7|email",
                        "users|UKr43af9ap4edm43mmtq01oddj6|username");
            }
            if (sql.contains("/*role-check*/")) {
                return List.of("1");
            }
            if (sql.contains("/*flyway-version*/")) {
                return List.of(flywayVersion);
            }
            if (sql.contains("/*flyway-description*/")) {
                return List.of("uuid primary keys");
            }
            if (sql.contains("/*flyway-success*/") || sql.contains("/*flyway-v1*/")) {
                return List.of("1");
            }
            if (sql.contains("/*flyway-count*/")) {
                return List.of("2");
            }
            if (!answerPostChecks) {
                throw new IllegalStateException("Unexpected query " + sql);
            }
            throw new IllegalStateException("Unexpected query " + sql);
        }

        private List<String> idRows() {
            List<String> rows = new ArrayList<>();
            Set<String> expected = DrrasDatabaseMigrate.expectedIds(
                    shape == IdShape.BINARY ? "binary(16)" : "varchar(255)");
            int index = 0;
            for (String row : expected) {
                if (shape == IdShape.MIXED && index == 0) {
                    rows.add(row.replace("varchar(255)", "binary(16)"));
                } else {
                    rows.add(row.replace("|no|pri", "|NO|PRI").replace("varchar(255)", "varchar(255)")
                            .replace("binary(16)", "binary(16)"));
                }
                index++;
            }
            return rows;
        }
    }
}
