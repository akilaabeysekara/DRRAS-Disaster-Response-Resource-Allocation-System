package lk.ijse.drras.db;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Applies the full V1–V7 chain, including a database that already has V6 rows.
 * The development database is not used.
 */
@Testcontainers
class DisasterMigrationIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    private static final String ROOT = "root";

    @BeforeAll
    static void rejectDevelopmentDatabase() {
        assertThat(MYSQL.getJdbcUrl()).doesNotContain("drras_db");
    }

    @Test
    void fullChainOnAnEmptyDatabaseReachesV7() throws Exception {
        String database = "disaster_v7_empty";
        createDatabase(database);

        flyway(database, "7").migrate();

        try (Connection connection = connection(database)) {
            assertThat(connection.getMetaData().getURL()).doesNotContain("drras_db");
            assertThat(columnCount(connection, "disaster_event", "active")).isZero();
            assertThat(columnCount(connection, "disaster_event", "status")).isEqualTo(1);
            assertThat(columnCount(connection, "disaster_zone", "affected_population")).isEqualTo(1);
            assertThat(tableCount(connection, "disaster_event_history")).isEqualTo(1);
            assertThat(tableCount(connection, "victim_request_event")).isEqualTo(1);
            assertThat(queryInt(connection, "SELECT COUNT(*) FROM disaster_event")).isZero();
        }
    }

    @Test
    void existingActiveFlagBecomesStatusWithoutInventingScores() throws Exception {
        String database = "disaster_v7_existing";
        createDatabase(database);
        flyway(database, "6").migrate();

        UUID locationId = UUID.randomUUID();
        UUID activeId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        UUID resolvedId = UUID.fromString("22222222-2222-4222-8222-222222222222");
        UUID zoneId = UUID.randomUUID();
        insertLocation(database, locationId);
        insertEvent(database, activeId, locationId, true, "2026-01-02 03:04:05.123456");
        insertEvent(database, resolvedId, locationId, false, "2026-01-03 04:05:06.654321");
        insertZone(database, zoneId, activeId, locationId);

        flyway(database, "7").migrate();

        try (Connection connection = connection(database)) {
            assertThat(connection.getMetaData().getURL()).doesNotContain("drras_db");
            assertThat(columnCount(connection, "disaster_event", "active")).isZero();
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM disaster_event WHERE id = UUID_TO_BIN(?) "
                            + "AND status = 'ACTIVE' AND end_time IS NULL AND severity IS NULL",
                    activeId)).isEqualTo(1);
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM disaster_event WHERE id = UUID_TO_BIN(?) "
                            + "AND status = 'RESOLVED' AND end_time = updated_at AND severity IS NULL",
                    resolvedId)).isEqualTo(1);
            assertThat(queryString(connection,
                    "SELECT message FROM disaster_event_history WHERE disaster_event_id = UUID_TO_BIN(?) "
                            + "AND event_type = 'MIGRATED' AND actor_id IS NULL",
                    activeId)).isEqualTo("Migrated. Previous active flag was 1.");
            assertThat(queryString(connection,
                    "SELECT message FROM disaster_event_history WHERE disaster_event_id = UUID_TO_BIN(?) "
                            + "AND event_type = 'MIGRATED' AND actor_id IS NULL",
                    resolvedId)).isEqualTo("Migrated. Previous active flag was 0.");
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM disaster_zone WHERE id = UUID_TO_BIN(?) "
                            + "AND affected_population IS NULL AND vulnerability_level IS NULL",
                    zoneId)).isEqualTo(1);
            assertThat(queryInt(connection, "SELECT COUNT(*) FROM victim_request_event")).isZero();
        }
    }

    private static void insertLocation(String database, UUID locationId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement location = connection.prepareStatement(
                     "INSERT INTO geo_location (id, created_at, updated_at, latitude, longitude, address, district, province) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 6.9, 79.8, 'Harbor road', 'Colombo', 'Western')")) {
            location.setString(1, locationId.toString());
            location.executeUpdate();
        }
    }

    private static void insertEvent(String database, UUID eventId, UUID locationId, boolean active, String updatedAt)
            throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement event = connection.prepareStatement(
                     "INSERT INTO disaster_event (id, created_at, updated_at, active, description, disaster_type, start_time, location_id) "
                             + "VALUES (UUID_TO_BIN(?), ?, ?, ?, 'Flood', 'FLOOD', '2026-01-01 06:00:00.000000', UUID_TO_BIN(?))")) {
            event.setString(1, eventId.toString());
            event.setString(2, updatedAt);
            event.setString(3, updatedAt);
            event.setBoolean(4, active);
            event.setString(5, locationId.toString());
            event.executeUpdate();
        }
    }

    private static void insertZone(String database, UUID zoneId, UUID eventId, UUID locationId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement zone = connection.prepareStatement(
                     "INSERT INTO disaster_zone (id, created_at, updated_at, zone_name, disaster_event_id, location_id) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 'North bank', UUID_TO_BIN(?), UUID_TO_BIN(?))")) {
            zone.setString(1, zoneId.toString());
            zone.setString(2, eventId.toString());
            zone.setString(3, locationId.toString());
            zone.executeUpdate();
        }
    }

    private static int columnCount(Connection connection, String table, String column) throws SQLException {
        return queryInt(connection,
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table + "' AND COLUMN_NAME = '" + column + "'");
    }

    private static int tableCount(Connection connection, String table) throws SQLException {
        return queryInt(connection,
                "SELECT COUNT(*) FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table + "'");
    }

    private static void createDatabase(String database) throws SQLException {
        try (Connection connection = DriverManager.getConnection(MYSQL.getJdbcUrl(), ROOT, MYSQL.getPassword());
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE `" + database + "`");
        }
    }

    private static Flyway flyway(String database, String target) {
        return Flyway.configure()
                .dataSource(url(database), ROOT, MYSQL.getPassword())
                .locations("classpath:db/migration")
                .baselineOnMigrate(false)
                .cleanDisabled(true)
                .target(target)
                .load();
    }

    private static Connection connection(String database) throws SQLException {
        return DriverManager.getConnection(url(database), ROOT, MYSQL.getPassword());
    }

    private static String url(String database) {
        String jdbc = MYSQL.getJdbcUrl();
        int slash = jdbc.lastIndexOf('/');
        int query = jdbc.indexOf('?', slash);
        String suffix = query < 0 ? "" : jdbc.substring(query);
        return jdbc.substring(0, slash + 1) + database + suffix;
    }

    private static int queryInt(Connection connection, String sql, UUID... ids) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < ids.length; i++) {
                statement.setString(i + 1, ids[i].toString());
            }
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getInt(1);
            }
        }
    }

    private static String queryString(Connection connection, String sql, UUID id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getString(1);
            }
        }
    }
}
