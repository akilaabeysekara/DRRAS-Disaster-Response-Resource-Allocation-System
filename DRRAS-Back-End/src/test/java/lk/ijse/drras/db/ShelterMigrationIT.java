package lk.ijse.drras.db;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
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
 * Applies V6 on private databases inside a MySQL container. The development database is not used.
 */
@Testcontainers
class ShelterMigrationIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    private static final String ROOT = "root";

    @BeforeAll
    static void rejectDevelopmentDatabase() {
        assertThat(MYSQL.getJdbcUrl()).doesNotContain("drras_db");
    }

    @Test
    void matchingOccupancyIsKept() throws Exception {
        String database = "shelter_v6_match";
        createDatabase(database);
        flyway(database, "5").migrate();
        UUID locationId = UUID.randomUUID();
        UUID shelterId = UUID.fromString("11111111-1111-4111-8111-111111111111");
        insertShelter(database, locationId, shelterId, "Matched hall", 4, 2);
        insertResident(database, UUID.randomUUID(), shelterId, "Person One");
        insertResident(database, UUID.randomUUID(), shelterId, "Person Two");

        flyway(database, "6").migrate();

        try (Connection connection = connection(database)) {
            assertThat(queryInt(connection, "SELECT current_occupancy FROM shelter WHERE id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo(2);
            assertThat(queryInt(connection, "SELECT capacity FROM shelter WHERE id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo(4);
            assertThat(queryString(connection, "SELECT status FROM shelter WHERE id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo("OPEN");
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM shelter_resident WHERE shelter_id = UUID_TO_BIN(?) AND people_count = 1 "
                            + "AND status = 'CHECKED_IN' AND check_out_time IS NULL AND victim_request_id IS NULL",
                    shelterId)).isEqualTo(2);
            assertThat(queryString(connection,
                    "SELECT message FROM shelter_event WHERE shelter_id = UUID_TO_BIN(?) AND event_type = 'MIGRATED'",
                    shelterId))
                    .isEqualTo("Migrated. Previous occupancy was 2. Resident records account for 2. Previous capacity was 4.");
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM shelter_event WHERE shelter_id = UUID_TO_BIN(?) AND actor_id IS NULL",
                    shelterId)).isEqualTo(1);
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS "
                            + "WHERE CONSTRAINT_SCHEMA = DATABASE() AND CONSTRAINT_NAME = 'shelter_occupancy_within_capacity'"))
                    .isEqualTo(1);
        }
    }

    @Test
    void occupancyAboveResidentRowsBlocksTheMigration() throws Exception {
        assertBlocked("shelter_v6_high", "11111111-1111-4111-8111-111111111112", 10, 5, 1);
    }

    @Test
    void residentsAboveCapacityBlockTheMigration() throws Exception {
        assertBlocked("shelter_v6_over", "11111111-1111-4111-8111-111111111113", 1, 2, 2);
    }

    private static void assertBlocked(String database, String shelterUuid, int capacity, int occupancy, int residents)
            throws Exception {
        createDatabase(database);
        flyway(database, "5").migrate();
        UUID shelterId = UUID.fromString(shelterUuid);
        insertShelter(database, UUID.randomUUID(), shelterId, database, capacity, occupancy);
        for (int i = 0; i < residents; i++) {
            insertResident(database, UUID.randomUUID(), shelterId, "Person " + i);
        }

        assertThatThrownBy(() -> flyway(database, "6").migrate())
                .isInstanceOf(FlywayException.class)
                .hasMessageContaining("V6 blocked");

        try (Connection connection = connection(database)) {
            assertThat(queryInt(connection, "SELECT current_occupancy FROM shelter WHERE id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo(occupancy);
            assertThat(queryInt(connection, "SELECT capacity FROM shelter WHERE id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo(capacity);
            assertThat(queryInt(connection, "SELECT COUNT(*) FROM shelter_resident WHERE shelter_id = UUID_TO_BIN(?)", shelterId))
                    .isEqualTo(residents);
            assertThat(queryInt(connection,
                    "SELECT COUNT(*) FROM information_schema.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shelter' AND COLUMN_NAME = 'status'"))
                    .isZero();
        }
    }

    private static void insertShelter(
            String database, UUID locationId, UUID shelterId, String name, int capacity, int occupancy) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement location = connection.prepareStatement(
                     "INSERT INTO geo_location (id, created_at, updated_at, latitude, longitude, address, district, province) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), 6.9, 79.8, 'Harbor road', 'Colombo', 'Western')");
             PreparedStatement shelter = connection.prepareStatement(
                     "INSERT INTO shelter (id, created_at, updated_at, capacity, contact_number, current_occupancy, name, location_id) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), ?, '0770000000', ?, ?, UUID_TO_BIN(?))")) {
            location.setString(1, locationId.toString());
            location.executeUpdate();
            shelter.setString(1, shelterId.toString());
            shelter.setInt(2, capacity);
            shelter.setInt(3, occupancy);
            shelter.setString(4, name);
            shelter.setString(5, locationId.toString());
            shelter.executeUpdate();
        }
    }

    private static void insertResident(String database, UUID residentId, UUID shelterId, String name) throws Exception {
        try (Connection connection = connection(database);
             PreparedStatement resident = connection.prepareStatement(
                     "INSERT INTO shelter_resident (id, created_at, updated_at, check_in_time, name, shelter_id) "
                             + "VALUES (UUID_TO_BIN(?), NOW(6), NOW(6), NOW(6), ?, UUID_TO_BIN(?))")) {
            resident.setString(1, residentId.toString());
            resident.setString(2, name);
            resident.setString(3, shelterId.toString());
            resident.executeUpdate();
        }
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
