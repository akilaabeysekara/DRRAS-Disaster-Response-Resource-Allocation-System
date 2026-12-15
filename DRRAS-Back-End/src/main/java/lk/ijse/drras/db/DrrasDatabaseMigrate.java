package lk.ijse.drras.db;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import lk.ijse.drras.entity.distribution.AidDistribution;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.distribution.AidPackageItem;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.entity.disaster.DamageReport;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationItem;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.RescueUpdate;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterResident;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.entity.WeatherData;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.hibernate.SessionFactory;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.slf4j.LoggerFactory;
import org.springframework.boot.orm.jpa.hibernate.SpringImplicitNamingStrategy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Manual Flyway entry point for the rehearsed V2 migration of {@code drras_db}.
 * This is not a Spring component. {@code DrrasApplication} does not call it.
 *
 * <p>Three users and two locations describe the current development database.
 * They are not rules of the migration. The runner fingerprints row counts,
 * non-key columns, and foreign-key relationships before {@code migrate()} and
 * requires the same fingerprint afterwards. Primary-key values change; the
 * fingerprinted values must not.
 */
public final class DrrasDatabaseMigrate {

    static final String DATABASE = "drras_db";
    static final String FORBIDDEN_DATABASE = "drras_db_restore_rehearsal";
    static final String URL =
            "jdbc:mysql://127.0.0.1:3306/" + DATABASE + "?createDatabaseIfNotExist=false";
    static final String V2_SHA256 =
            "ddd53b903b41de4f5b0080c631868bd82dc3aa9163284ec301a8bc6539806f85";
    static final String BACKUP_PATH = "/home/akila/drras-backups/drras_db-pre-v2-20261124.sql";
    static final String BACKUP_SHA256 =
            "9f7037afda551e3ec96d2b4bebf5765108a9cbe5314354a604d1738348537d52";
    static final String RECOVERY = "Restore " + BACKUP_PATH
            + " (SHA-256 " + BACKUP_SHA256 + ") "
            + "with mysql --protocol=TCP -h 127.0.0.1 -u root -p. "
            + "Do not run this migration again. Do not repair, clean, or retry it.";

    private static final String V2_FILE = "V2__uuid_primary_keys.sql";

    private static final String[] TABLES = {
            "geo_location", "users", "donor", "resource", "aid_package", "rescue_team",
            "disaster_event", "disaster_zone", "alert", "damage_report", "victim_request",
            "weather_data", "shelter", "shelter_resident", "inventory", "aid_package_item",
            "aid_distribution", "donation", "donation_item", "donation_payment",
            "rescue_mission", "rescue_update"
    };

    private static final String[] FOREIGN_KEYS = {
            "aid_distribution|aid_package_id|aid_package|id|FK7jkxnm0uk9i1pr7d6c72xhfyn",
            "aid_distribution|victim_request_id|victim_request|id|FK3688mon8qdp9nig6cxqlpprcy",
            "aid_package_item|aid_package_id|aid_package|id|FKc3ovxkmuakdao2twtofr9r8qb",
            "aid_package_item|resource_id|resource|id|FKjsyofrtoitjkxpgmwt5pnpane",
            "alert|disaster_event_id|disaster_event|id|FKjv4y48rybhds6d1m1ncckmoic",
            "damage_report|disaster_event_id|disaster_event|id|FK4tnpc42daq82voj6l5eg9a65b",
            "disaster_event|location_id|geo_location|id|FKc2oykiflv6spcdje7ajybcyd9",
            "disaster_zone|disaster_event_id|disaster_event|id|FKl78amtl7fcfykqiddj4qko3xs",
            "disaster_zone|location_id|geo_location|id|FKn7wdd97nlsrrxkpl9b4jsw57b",
            "donation|donor_id|donor|id|FK21pq3ymhhlhelfmnqjc51cliy",
            "donation_item|donation_id|donation|id|FKti4tkiguss34unchrotuobftr",
            "donation_item|resource_id|resource|id|FKprbe4am5ncyis2v75gt19s7wg",
            "donation_payment|donation_id|donation|id|FK6gaei3dkje7bgfi7v3ef3wodw",
            "inventory|resource_id|resource|id|FKq4whh9p8wu4vo5a86elifumjp",
            "rescue_mission|rescue_team_id|rescue_team|id|FKctw2o971xamunhm1kaukqfo4s",
            "rescue_mission|victim_request_id|victim_request|id|FKdfv8t0uah1nnoioyajew5thtn",
            "rescue_update|rescue_mission_id|rescue_mission|id|FKspl07wklqs4i2cmqr3bu1an84",
            "shelter|location_id|geo_location|id|FKox38x2owafqb2trdg9v9cmf45",
            "shelter_resident|shelter_id|shelter|id|FKar4xxye7o8hnmop48jpst673s",
            "victim_request|disaster_event_id|disaster_event|id|FKbur707obgyeh2wxdpsxnt83h7",
            "victim_request|location_id|geo_location|id|FKckun92bg65sep3ettl01ogi0a",
            "weather_data|location_id|geo_location|id|FKii4ug1esty7suqfq5b9vxdfno"
    };

    private DrrasDatabaseMigrate() {
    }

    public static void main(String[] args) {
        if (args.length != 0) {
            throw halt("This migration does not accept arguments.");
        }
        requireDatabase(databaseName(URL));
        if (!URL.contains("createDatabaseIfNotExist=false") || URL.contains(FORBIDDEN_DATABASE)) {
            throw halt("Migration URL is not locked to drras_db.");
        }
        quietLibraries();
        Path migrationDir = requireRehearsedMigration();
        requireBackup();

        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw halt("DB_USERNAME and DB_PASSWORD must be set in the environment.");
        }

        boolean[] migrated = {false};
        try (Connection connection = open(URL, username, password)) {
            requireDatabase(connection.getCatalog());
            requireDatabase(one(connection, "SELECT DATABASE()", false));
            rejectMetadataUrl(connection.getMetaData().getURL());
            System.out.println("CATALOG_BEFORE=" + connection.getCatalog());

            SchemaQuery query = schemaQuery(connection, migrated);
            SchemaKind kind = classify(query);
            if (kind == SchemaKind.PARTIAL) {
                assertSafeToMigrate(kind, new MigrationInfo[0], new MigrationInfo[0]);
            }
            Flyway flyway = flyway(migrationDir, username, password);
            MigrationInfo[] applied = flyway.info().applied();
            MigrationInfo[] pending = flyway.info().pending();
            if (kind == SchemaKind.MIGRATED) {
                assertSafeToMigrate(kind, applied, pending);
            }
            assertSafeToMigrate(SchemaKind.V1, applied, pending);
            DataFingerprint before = capture(query);
            System.out.println("USERS=" + before.counts.get("users"));
            System.out.println("LOCATIONS=" + before.counts.get("geo_location"));

            try {
                flyway.migrate();
            } catch (MigrationRefusal refusal) {
                throw refusal;
            } catch (RuntimeException ex) {
                throw restore("Flyway migration failed.");
            }
            migrated[0] = true;

            requireDatabase(connection.getCatalog());
            requireDatabase(one(connection, "SELECT DATABASE()", true));
            System.out.println("CATALOG_AFTER=" + connection.getCatalog());
            requireMigratedSchema(query);
            DataFingerprint after = capture(query, true);
            requireSameFingerprint(before, after);
            System.out.println("USERS=" + after.counts.get("users"));
            System.out.println("LOCATIONS=" + after.counts.get("geo_location"));
            System.out.println("DATA_PRESERVED=true");
        } catch (MigrationRefusal refusal) {
            throw refusal;
        } catch (SQLException ex) {
            throw migrated[0]
                    ? restore("Reading the database failed after migration started.")
                    : halt("Reading the database failed. Do not run this migration while the schema cannot be read.");
        }

        try {
            validateEntities(username, password);
        } catch (MigrationRefusal refusal) {
            throw refusal;
        } catch (RuntimeException ex) {
            throw restore("Hibernate validation failed.");
        }
        System.out.println("MIGRATE_OK");
    }

    static void assertSafeToMigrate(SchemaKind kind, MigrationInfo[] applied, MigrationInfo[] pending) {
        if (kind == SchemaKind.PARTIAL) {
            throw restore("Partial migration detected. uuid_pk_map, id_bin columns, or a mixed primary-key schema is present.");
        }
        if (kind == SchemaKind.MIGRATED) {
            if (isRecordedV2(applied, pending)) {
                throw halt("The database already has the V2 schema. Do not run this migration again.");
            }
            throw restore("The tables are converted but Flyway history is not a successful V2.");
        }
        if (containsFailed(applied)) {
            throw restore("Flyway history contains a failed migration.");
        }
        if (!isSuccessfulV1(applied)) {
            throw restore("Flyway history is not one successful V1 migration.");
        }
        if (!isPendingV2(pending)) {
            throw halt("The only pending migration must be rehearsed V2. Do not run this migration.");
        }
        System.out.println("FLYWAY_BEFORE=1");
        System.out.println("PENDING=2 uuid primary keys");
    }

    static SchemaKind classify(SchemaQuery query) {
        return classify(query, false);
    }

    private static SchemaKind classify(SchemaQuery query, boolean afterMigration) {
        if (!"0".equals(one(query, "/*uuid-pk-map*/ SELECT COUNT(*) FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'uuid_pk_map'", afterMigration))) {
            return SchemaKind.PARTIAL;
        }
        if (!"0".equals(one(query, "/*bin-columns*/ SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN (" + tableList() + ") "
                + "AND (COLUMN_NAME = 'id_bin' OR RIGHT(COLUMN_NAME, 4) = '_bin')", afterMigration))) {
            return SchemaKind.PARTIAL;
        }
        Set<String> ids = lower(query.queryLines("/*ids*/ SELECT CONCAT(TABLE_NAME, '|', COLUMN_TYPE, '|', "
                + "IS_NULLABLE, '|', COLUMN_KEY) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND COLUMN_NAME = 'id' AND TABLE_NAME IN (" + tableList() + ")"));
        boolean foreignKeys = expectedForeignKeys().equals(new TreeSet<>(query.queryLines(foreignKeySql())));
        if (ids.equals(expectedIds("varchar(255)")) && foreignKeys) {
            return SchemaKind.V1;
        }
        if (ids.equals(expectedIds("binary(16)")) && foreignKeys) {
            return SchemaKind.MIGRATED;
        }
        return SchemaKind.PARTIAL;
    }

    static DataFingerprint capture(SchemaQuery query) {
        return capture(query, false);
    }

    private static DataFingerprint capture(SchemaQuery query, boolean afterMigration) {
        DataFingerprint fingerprint = new DataFingerprint();
        Map<String, List<String>> columns = new LinkedHashMap<>();
        for (String table : TABLES) {
            columns.put(table, query.queryLines(businessColumnSql(table)));
            fingerprint.counts.put(table, one(query, "/*row-count:" + table + "*/ SELECT COUNT(*) FROM " + quote(table), afterMigration));
            fingerprint.business.put(table, hashRows(query.queryLines(businessRowSql(table, columns.get(table)))));
        }
        for (String foreignKey : FOREIGN_KEYS) {
            String[] parts = foreignKey.split("\\|");
            String child = parts[0];
            String column = parts[1];
            String parent = parts[2];
            fingerprint.nullForeignKeys.put(foreignKey, one(query, nullForeignKeySql(child, column), afterMigration));
            fingerprint.relationships.put(foreignKey, hashRows(query.queryLines(
                    relationshipSql(child, column, parent, columns.get(child), columns.get(parent)))));
        }
        return fingerprint;
    }

    static void requireSameFingerprint(DataFingerprint before, DataFingerprint after) {
        if (!before.counts.equals(after.counts)) {
            throw restore("Row counts changed during migration.");
        }
        if (!before.business.equals(after.business)) {
            throw restore("Non-key values changed during migration.");
        }
        if (!before.nullForeignKeys.equals(after.nullForeignKeys)
                || !before.relationships.equals(after.relationships)) {
            throw restore("UUID relationships were not preserved.");
        }
    }

    static void requireMigratedSchema(SchemaQuery query) {
        if (classify(query, true) != SchemaKind.MIGRATED) {
            throw restore("Schema is not the completed V2 shape.");
        }
        int nonV4 = 0;
        for (String table : TABLES) {
            nonV4 += Integer.parseInt(one(query, "/*uuid-version:" + table + "*/ SELECT COUNT(*) FROM " + quote(table)
                    + " WHERE LENGTH(id) <> 16 OR SUBSTR(BIN_TO_UUID(id), 15, 1) <> '4' "
                    + "OR SUBSTR(BIN_TO_UUID(id), 20, 1) NOT IN ('8', '9', 'a', 'b')", true));
        }
        if (nonV4 != 0) {
            throw restore("Primary keys are not UUID version 4.");
        }
        String weather = one(query, "/*weather*/ SELECT CONCAT(COLUMN_TYPE, '|', IS_NULLABLE) "
                + "FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'weather_data' AND COLUMN_NAME = 'location_id'", true);
        if (!"binary(16)|yes".equals(weather.toLowerCase(Locale.ROOT))) {
            throw restore("weather_data.location_id is not nullable binary(16).");
        }
        if (!Set.of(
                "donor|UKjk6fyhoq0e5kkhgo92prumblw|email",
                "users|UK6dotkott2kjsp8vw4d0m25fb7|email",
                "users|UKr43af9ap4edm43mmtq01oddj6|username")
                .equals(new TreeSet<>(query.queryLines("/*unique-indexes*/ SELECT CONCAT(TABLE_NAME, '|', INDEX_NAME, '|', "
                        + "COLUMN_NAME) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND NON_UNIQUE = 0 AND INDEX_NAME <> 'PRIMARY'")))) {
            throw restore("Unique indexes do not match the V1 schema.");
        }
        if (!"1".equals(one(query, "/*role-check*/ SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND CONSTRAINT_NAME = 'users_chk_1'", true))) {
            throw restore("users role check is missing.");
        }
        String version = one(query, "/*flyway-version*/ SELECT version FROM flyway_schema_history "
                + "ORDER BY installed_rank DESC LIMIT 1", true);
        String description = one(query, "/*flyway-description*/ SELECT description FROM flyway_schema_history "
                + "ORDER BY installed_rank DESC LIMIT 1", true);
        String success = one(query, "/*flyway-success*/ SELECT success FROM flyway_schema_history "
                + "ORDER BY installed_rank DESC LIMIT 1", true);
        String history = one(query, "/*flyway-count*/ SELECT COUNT(*) FROM flyway_schema_history", true);
        String v1Success = one(query, "/*flyway-v1*/ SELECT success FROM flyway_schema_history WHERE version = '1'", true);
        if (!"2".equals(version) || !"uuid primary keys".equals(description)
                || !"1".equals(success) || !"2".equals(history) || !"1".equals(v1Success)) {
            throw restore("Flyway history is not version 2 success with V1 retained.");
        }
        System.out.println("FLYWAY_CURRENT=" + version + "|" + description + "|success=" + success);
        System.out.println("BINARY_PRIMARY_KEYS=22");
        System.out.println("FOREIGN_KEYS=22");
    }

    static void requireDatabase(String database) {
        if (!DATABASE.equals(database)) {
            throw halt("Refusing database " + (database == null || database.isBlank() ? "unknown" : database) + ".");
        }
    }

    static void requireSha256(Path path, String expected, String reason) {
        try {
            if (!Files.isRegularFile(path) || !expected.equals(sha256(path))) {
                throw halt(reason);
            }
        } catch (MigrationRefusal refusal) {
            throw refusal;
        } catch (Exception ex) {
            throw halt(reason);
        }
    }

    static String sha256(Path path) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path)));
    }

    static MigrationRefusal restore(String reason) {
        return new MigrationRefusal(reason + " " + RECOVERY);
    }

    static MigrationRefusal halt(String reason) {
        return new MigrationRefusal(reason);
    }

    private static Path requireRehearsedMigration() {
        Path workingDirectory = Path.of("").toAbsolutePath().normalize();
        if (!"DRRAS-Back-End".equals(String.valueOf(workingDirectory.getFileName()))) {
            throw halt("Run this migration from the DRRAS-Back-End directory.");
        }
        Path migrationDir = workingDirectory.resolve("src/main/resources/db/migration").normalize();
        Path v2 = migrationDir.resolve(V2_FILE);
        if (!v2.startsWith(workingDirectory)) {
            throw halt("Rehearsed V2 migration file was not found.");
        }
        requireSha256(v2, V2_SHA256, "V2 file hash does not match the rehearsed migration. Do not run this migration.");
        System.out.println("V2_SHA256=match");
        return migrationDir;
    }

    private static void requireBackup() {
        requireSha256(Path.of(BACKUP_PATH), BACKUP_SHA256,
                "The verified V1 backup is missing or has changed. Do not run this migration.");
        System.out.println("BACKUP_SHA256=match");
    }

    private static Connection open(String url, String username, String password) {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException ex) {
            throw halt("Could not connect to drras_db.");
        }
    }

    private static void rejectMetadataUrl(String metadataUrl) {
        if (metadataUrl == null
                || metadataUrl.contains(FORBIDDEN_DATABASE)
                || !metadataUrl.matches(".*//[^/]+/" + DATABASE + "(\\?.*)?$")) {
            throw halt("JDBC metadata URL is not drras_db.");
        }
    }

    private static Flyway flyway(Path migrationDir, String username, String password) {
        return Flyway.configure()
                .dataSource(URL, username, password)
                .locations("filesystem:" + migrationDir)
                .baselineOnMigrate(false)
                .cleanDisabled(true)
                .load();
    }

    private static void validateEntities(String username, String password) {
        Configuration configuration = new Configuration();
        configuration.setPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy());
        configuration.setImplicitNamingStrategy(new SpringImplicitNamingStrategy());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_URL, URL);
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_USER, username);
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, password);
        configuration.setProperty(AvailableSettings.DIALECT, "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty(AvailableSettings.HBM2DDL_AUTO, "validate");
        configuration.setProperty(AvailableSettings.SHOW_SQL, "false");
        configuration.setProperty(AvailableSettings.FORMAT_SQL, "false");
        for (Class<?> entity : List.of(
                AidDistribution.class, AidPackage.class, AidPackageItem.class, Alert.class,
                DamageReport.class, DisasterEvent.class, DisasterZone.class, Donation.class,
                DonationItem.class, DonationPayment.class, Donor.class, GeoLocation.class,
                Inventory.class, RescueMission.class, RescueTeam.class, RescueUpdate.class,
                Resource.class, Shelter.class, ShelterResident.class, User.class,
                VictimRequest.class, WeatherData.class)) {
            configuration.addAnnotatedClass(entity);
        }
        try (SessionFactory factory = configuration.buildSessionFactory()) {
            int entities = factory.getMetamodel().getEntities().size();
            if (entities != TABLES.length) {
                throw restore("Hibernate validated " + entities + " entities.");
            }
            System.out.println("HIBERNATE_VALIDATE_OK entities=" + entities);
        }
    }

    private static void quietLibraries() {
        if (!(LoggerFactory.getILoggerFactory() instanceof LoggerContext context)) {
            return;
        }
        context.getLogger(Logger.ROOT_LOGGER_NAME).setLevel(Level.ERROR);
        context.getLogger("org.flywaydb").setLevel(Level.ERROR);
        context.getLogger("org.hibernate").setLevel(Level.ERROR);
        context.getLogger("com.mysql").setLevel(Level.ERROR);
    }

    private static SchemaQuery schemaQuery(Connection connection, boolean[] migrated) {
        return sql -> {
            try {
                return queryLines(connection, sql);
            } catch (SQLException ex) {
                throw migrated[0]
                        ? restore("Reading the database failed after migration started.")
                        : halt("Reading the database failed. Do not run this migration while the schema cannot be read.");
            }
        };
    }

    private static boolean isRecordedV2(MigrationInfo[] applied, MigrationInfo[] pending) {
        if (containsFailed(applied) || applied == null || applied.length != 2 || pending == null || pending.length != 0) {
            return false;
        }
        boolean baseline = false;
        boolean converted = false;
        for (MigrationInfo info : applied) {
            if (info.getState() != MigrationState.SUCCESS) {
                return false;
            }
            if ("1".equals(versionOf(info))) {
                baseline = true;
            }
            if ("2".equals(versionOf(info))) {
                converted = true;
            }
        }
        return baseline && converted;
    }

    private static boolean isSuccessfulV1(MigrationInfo[] applied) {
        return applied != null
                && applied.length == 1
                && "1".equals(versionOf(applied[0]))
                && applied[0].getState() == MigrationState.SUCCESS;
    }

    private static boolean isPendingV2(MigrationInfo[] pending) {
        return pending != null
                && pending.length == 1
                && "2".equals(versionOf(pending[0]))
                && "uuid primary keys".equals(pending[0].getDescription());
    }

    private static boolean containsFailed(MigrationInfo[] applied) {
        if (applied == null) {
            return false;
        }
        for (MigrationInfo info : applied) {
            if (info.getState() != null && info.getState().isFailed()) {
                return true;
            }
        }
        return false;
    }

    private static String versionOf(MigrationInfo info) {
        if (info == null || info.getVersion() == null) {
            return "";
        }
        return info.getVersion().getVersion();
    }

    static Set<String> expectedIds(String type) {
        Set<String> expected = new TreeSet<>();
        for (String table : TABLES) {
            expected.add(table + "|" + type + "|no|pri");
        }
        return expected;
    }

    static Set<String> expectedForeignKeys() {
        Set<String> expected = new TreeSet<>();
        for (String foreignKey : FOREIGN_KEYS) {
            expected.add(foreignKey + "|NO ACTION|NO ACTION");
        }
        return expected;
    }

    private static String foreignKeySql() {
        return "/*foreign-keys*/ SELECT CONCAT(k.TABLE_NAME, '|', k.COLUMN_NAME, '|', k.REFERENCED_TABLE_NAME, '|', "
                + "k.REFERENCED_COLUMN_NAME, '|', k.CONSTRAINT_NAME, '|', r.DELETE_RULE, '|', r.UPDATE_RULE) "
                + "FROM information_schema.KEY_COLUMN_USAGE k "
                + "JOIN information_schema.REFERENTIAL_CONSTRAINTS r "
                + "ON r.CONSTRAINT_SCHEMA = k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME = k.CONSTRAINT_NAME "
                + "AND r.TABLE_NAME = k.TABLE_NAME "
                + "WHERE k.TABLE_SCHEMA = DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL";
    }

    private static String businessColumnSql(String table) {
        return "/*business-columns*/ SELECT COLUMN_NAME FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table(table) + "' "
                + "AND COLUMN_NAME NOT IN (" + excluded(table) + ") ORDER BY ORDINAL_POSITION";
    }

    private static String excluded(String table) {
        List<String> names = new ArrayList<>();
        names.add("'id'");
        for (String foreignKey : FOREIGN_KEYS) {
            String[] parts = foreignKey.split("\\|");
            if (parts[0].equals(table)) {
                names.add("'" + table(parts[1]) + "'");
            }
        }
        return String.join(", ", names);
    }

    private static String businessRowSql(String table, List<String> columns) {
        String select = columns.isEmpty() ? "1" : projected("", columns);
        String filter = columns.isEmpty() ? " WHERE 1 = 0" : "";
        return "/*business-rows:" + table + "*/ SELECT " + select
                + " FROM " + quote(table) + filter + " ORDER BY 1";
    }

    private static String nullForeignKeySql(String child, String column) {
        return "/*fk-null:" + child + "." + column + "*/ SELECT COUNT(*) FROM " + quote(child)
                + " WHERE " + quote(column) + " IS NULL";
    }

    private static String relationshipSql(String child, String column, String parent,
                                           List<String> childColumns, List<String> parentColumns) {
        String projected = projected("p.", parentColumns);
        String childProjected = projected("c.", childColumns);
        String select = "1";
        if (!parentColumns.isEmpty() && !childColumns.isEmpty()) {
            select = "CONCAT_WS(CHAR(31), " + projected + ", " + childProjected + ")";
        } else if (!parentColumns.isEmpty()) {
            select = "CONCAT_WS(CHAR(31), " + projected + ")";
        } else if (!childColumns.isEmpty()) {
            select = "CONCAT_WS(CHAR(31), " + childProjected + ")";
        }
        return "/*fk-rows:" + child + "." + column + "*/ SELECT " + select
                + " FROM " + quote(child) + " c INNER JOIN " + quote(parent) + " p ON c."
                + quote(column) + " = p." + quote("id") + " ORDER BY 1";
    }

    private static String projected(String alias, List<String> columns) {
        List<String> parts = new ArrayList<>();
        for (String column : columns) {
            String expression = alias + quote(column);
            parts.add("IF(" + expression + " IS NULL, '1', CONCAT('0', CAST(" + expression + " AS CHAR)))");
        }
        return String.join(", ", parts);
    }

    private static String hashRows(List<String> rows) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String row : rows) {
                digest.update(row.getBytes(StandardCharsets.UTF_8));
                digest.update((byte) '\n');
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception ex) {
            throw halt("Could not fingerprint table data.");
        }
    }

    private static String one(SchemaQuery query, String sql, boolean afterMigration) {
        List<String> lines = query.queryLines(sql);
        if (lines.size() != 1 || lines.get(0) == null || lines.get(0).isBlank()) {
            throw afterMigration
                    ? restore("Schema query failed.")
                    : halt("Schema query failed. Do not run this migration.");
        }
        return lines.get(0);
    }

    private static String one(Connection connection, String sql, boolean afterMigration) throws SQLException {
        List<String> lines = queryLines(connection, sql);
        if (lines.size() != 1 || lines.get(0) == null || lines.get(0).isBlank()) {
            throw afterMigration
                    ? restore("Schema query failed.")
                    : halt("Schema query failed. Do not run this migration.");
        }
        return lines.get(0);
    }

    private static List<String> queryLines(Connection connection, String sql) throws SQLException {
        List<String> lines = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            int columns = result.getMetaData().getColumnCount();
            while (result.next()) {
                StringBuilder row = new StringBuilder();
                for (int i = 1; i <= columns; i++) {
                    if (i > 1) {
                        row.append('|');
                    }
                    String value = result.getString(i);
                    row.append(value == null ? "<null>" : value);
                }
                lines.add(row.toString());
            }
        }
        return lines;
    }

    private static Set<String> lower(List<String> rows) {
        Set<String> values = new TreeSet<>();
        for (String row : rows) {
            values.add(row.toLowerCase(Locale.ROOT));
        }
        return values;
    }

    private static String tableList() {
        List<String> names = new ArrayList<>();
        for (String table : TABLES) {
            names.add("'" + table(table) + "'");
        }
        return String.join(", ", names);
    }

    private static String databaseName(String url) {
        String withoutQuery = url.split("\\?", 2)[0];
        return withoutQuery.substring(withoutQuery.lastIndexOf('/') + 1);
    }

    private static String table(String name) {
        if (!name.matches("[a-z_]+")) {
            throw halt("Unexpected table name.");
        }
        return name;
    }

    private static String quote(String identifier) {
        return "`" + table(identifier) + "`";
    }

    enum SchemaKind {
        V1, MIGRATED, PARTIAL
    }

    static final class DataFingerprint {
        final Map<String, String> counts = new LinkedHashMap<>();
        final Map<String, String> business = new LinkedHashMap<>();
        final Map<String, String> nullForeignKeys = new LinkedHashMap<>();
        final Map<String, String> relationships = new LinkedHashMap<>();
    }

    @FunctionalInterface
    interface SchemaQuery {
        List<String> queryLines(String sql);
    }

    static final class MigrationRefusal extends RuntimeException {
        private MigrationRefusal(String message) {
            super(message);
        }
    }
}
