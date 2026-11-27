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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Proves V9 keeps an existing exact pin and enforces actor nullability.
 * Hibernate validation of the migrated schema is covered by {@link FlywayMigrationIT}.
 * The development database is not used.
 */
@Testcontainers
class GeographicalMigrationIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    private static final String ROOT = "root";

    @BeforeAll
    static void rejectDevelopmentDatabase() {
        assertThat(MYSQL.getJdbcUrl()).doesNotContain("drras_db");
    }

    @Test
    void existingExactPinSurvivesAndActorRulesAreEnforced() throws Exception {
        String database = "geo_v9_existing";
        createDatabase(database);
        flyway(database, "8").migrate();

        UUID locationId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1");
        UUID eventId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1");
        UUID zoneId = UUID.fromString("cccccccc-cccc-4ccc-8ccc-ccccccccccc1");
        UUID requestId = UUID.fromString("dddddddd-dddd-4ddd-8ddd-ddddddddddd1");
        UUID officerId = UUID.fromString("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeee1");
        insertLocation(database, locationId);
        insertDisaster(database, eventId, locationId);
        insertZone(database, zoneId, eventId, locationId);
        insertRequest(database, requestId, eventId, locationId);

        flyway(database, "9").migrate();

        try (Connection connection = connection(database)) {
            assertThat(connection.getMetaData().getURL()).doesNotContain("drras_db");
            assertThat(queryString(connection,
                    "SELECT BIN_TO_UUID(location_id) FROM victim_request WHERE id = UUID_TO_BIN(?)",
                    requestId)).isEqualTo(locationId.toString());
            assertThat(queryNullableString(connection,
                    "SELECT capture_source FROM victim_request WHERE id = UUID_TO_BIN(?)",
                    requestId)).isNull();
            assertThat(queryNullableString(connection,
                    "SELECT boundary_geojson FROM disaster_zone WHERE id = UUID_TO_BIN(?)",
                    zoneId)).isNull();
            assertThat(nullable(connection, "victim_request_event", "actor_id")).isEqualTo("YES");
            assertThat(nullable(connection, "geo_location_event", "actor_id")).isEqualTo("NO");
            assertThat(referencedTable(connection, "victim_request_event", "actor_id")).isEqualTo("users");
            assertThat(referencedTable(connection, "geo_location_event", "actor_id")).isEqualTo("users");
        }

        insertUser(database, officerId);
        insertInitialCapture(database, requestId);
        assertThatThrownBy(() -> insertStaffCorrection(database, requestId, null))
                .isInstanceOf(SQLException.class);
        insertStaffCorrection(database, requestId, officerId);
        assertThatThrownBy(() -> insertCatalogueEvent(database, locationId, null))
                .isInstanceOf(SQLException.class);
        insertCatalogueEvent(database, locationId, officerId);

        try (Connection connection = connection(database)) {
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM victim_request_event "
                            + "WHERE change_kind = 'INITIAL_CAPTURE' AND actor_id IS NULL")).isEqualTo(1);
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM victim_request_event "
                            + "WHERE change_kind = 'STAFF_CORRECTION' AND actor_id = UUID_TO_BIN(?)",
                    officerId)).isEqualTo(1);
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM geo_location_event WHERE actor_id = UUID_TO_BIN(?)",
                    officerId)).isEqualTo(1);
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

    private static void insertDisaster(String database, UUID eventId, UUID locationId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement event = connection.prepareStatement(
                     "INSERT INTO disaster_event (id, created_at, updated_at, description, disaster_type, start_time, "
                             + "location_id, status) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 'Flood', 'FLOOD', "
                             + "'2026-01-01 06:00:00.000000', UUID_TO_BIN(?), 'ACTIVE')")) {
            event.setString(1, eventId.toString());
            event.setString(2, locationId.toString());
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

    private static void insertRequest(String database, UUID requestId, UUID eventId, UUID locationId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement request = connection.prepareStatement(
                     "INSERT INTO victim_request (id, created_at, updated_at, assistance_type, victim_condition, "
                             + "contact_name, contact_number, description, emergency_type, number_of_people, "
                             + "priority_level, status, disaster_event_id, location_id, location_accuracy) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 'RESCUE', 'STABLE', 'Nimal', '0712345678', "
                             + "'Existing request', 'FLOOD', 2, 'HIGH', 'PENDING', UUID_TO_BIN(?), UUID_TO_BIN(?), 'EXACT')")) {
            request.setString(1, requestId.toString());
            request.setString(2, eventId.toString());
            request.setString(3, locationId.toString());
            request.executeUpdate();
        }
    }

    private static void insertUser(String database, UUID officerId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement user = connection.prepareStatement(
                     "INSERT INTO users (id, created_at, updated_at, active, email, password, phone, role, username) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 1, 'officer@drras.test', 'hash', "
                             + "'0710000001', 'OFFICER', 'geo_officer')")) {
            user.setString(1, officerId.toString());
            user.executeUpdate();
        }
    }

    private static void insertInitialCapture(String database, UUID requestId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement event = connection.prepareStatement(
                     "INSERT INTO victim_request_event (id, created_at, updated_at, event_type, message, "
                             + "victim_request_id, actor_id, change_kind, new_latitude, new_longitude, "
                             + "new_accuracy, capture_source) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 'CREATED', 'Victim request registered.', "
                             + "UUID_TO_BIN(?), NULL, 'INITIAL_CAPTURE', 6.9, 79.8, 'EXACT', 'DEVICE_GPS')")) {
            event.setString(1, UUID.randomUUID().toString());
            event.setString(2, requestId.toString());
            event.executeUpdate();
        }
    }

    private static void insertStaffCorrection(String database, UUID requestId, UUID officerId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement event = connection.prepareStatement(
                     "INSERT INTO victim_request_event (id, created_at, updated_at, event_type, message, "
                             + "victim_request_id, actor_id, change_kind, previous_accuracy, new_latitude, "
                             + "new_longitude, new_accuracy, capture_source, reason) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 'LOCATION_CHANGED', 'Location updated to EXACT.', "
                             + "UUID_TO_BIN(?), "
                             + (officerId == null ? "NULL" : "UUID_TO_BIN(?)")
                             + ", 'STAFF_CORRECTION', 'DISASTER_AREA', 6.95, 79.95, 'EXACT', 'MANUAL_MAP', "
                             + "'Officer corrected the pin')")) {
            event.setString(1, UUID.randomUUID().toString());
            event.setString(2, requestId.toString());
            if (officerId != null) {
                event.setString(3, officerId.toString());
            }
            event.executeUpdate();
        }
    }

    private static void insertCatalogueEvent(String database, UUID locationId, UUID officerId) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement event = connection.prepareStatement(
                     "INSERT INTO geo_location_event (id, created_at, updated_at, previous_latitude, previous_longitude, "
                             + "previous_address, previous_district, previous_province, new_latitude, new_longitude, "
                             + "new_address, new_district, new_province, reason, geo_location_id, actor_id) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 6.9, 79.8, 'Harbor road', 'Colombo', 'Western', "
                             + "7.0, 79.9, 'Harbor road', 'Colombo', 'Western', 'Moved the marker', UUID_TO_BIN(?), "
                             + (officerId == null ? "NULL" : "UUID_TO_BIN(?)")
                             + ")")) {
            event.setString(1, UUID.randomUUID().toString());
            event.setString(2, locationId.toString());
            if (officerId != null) {
                event.setString(3, officerId.toString());
            }
            event.executeUpdate();
        }
    }

    private static String nullable(Connection connection, String table, String column) throws SQLException {
        return queryString(connection,
                "SELECT IS_NULLABLE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table
                        + "' AND COLUMN_NAME = '" + column + "'");
    }

    private static String referencedTable(Connection connection, String table, String column) throws SQLException {
        return queryString(connection,
                "SELECT REFERENCED_TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table
                        + "' AND COLUMN_NAME = '" + column + "' AND REFERENCED_TABLE_NAME IS NOT NULL");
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

    private static String queryString(Connection connection, String sql, UUID... ids) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < ids.length; i++) {
                statement.setString(i + 1, ids[i].toString());
            }
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getString(1);
            }
        }
    }

    private static String queryNullableString(Connection connection, String sql, UUID id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getString(1);
            }
        }
    }
}
