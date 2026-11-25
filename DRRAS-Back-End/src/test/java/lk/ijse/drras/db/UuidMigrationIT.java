package lk.ijse.drras.db;

import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import org.flywaydb.core.Flyway;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Migrates an isolated MySQL 8.0 container to V1, inserts legacy varchar keys, then applies V2.
 * This does not use the development database.
 */
@Testcontainers
class UuidMigrationIT {

    private static final Set<String> EXPECTED_FOREIGN_KEYS = Set.of(
            "FK7jkxnm0uk9i1pr7d6c72xhfyn",
            "FK3688mon8qdp9nig6cxqlpprcy",
            "FKc3ovxkmuakdao2twtofr9r8qb",
            "FKjsyofrtoitjkxpgmwt5pnpane",
            "FKjv4y48rybhds6d1m1ncckmoic",
            "FK4tnpc42daq82voj6l5eg9a65b",
            "FKc2oykiflv6spcdje7ajybcyd9",
            "FKl78amtl7fcfykqiddj4qko3xs",
            "FKn7wdd97nlsrrxkpl9b4jsw57b",
            "FK21pq3ymhhlhelfmnqjc51cliy",
            "FKti4tkiguss34unchrotuobftr",
            "FKprbe4am5ncyis2v75gt19s7wg",
            "FK6gaei3dkje7bgfi7v3ef3wodw",
            "FKq4whh9p8wu4vo5a86elifumjp",
            "FKctw2o971xamunhm1kaukqfo4s",
            "FKdfv8t0uah1nnoioyajew5thtn",
            "FKspl07wklqs4i2cmqr3bu1an84",
            "FKox38x2owafqb2trdg9v9cmf45",
            "FKar4xxye7o8hnmop48jpst673s",
            "FKbur707obgyeh2wxdpsxnt83h7",
            "FKckun92bg65sep3ettl01ogi0a",
            "FKii4ug1esty7suqfq5b9vxdfno"
    );

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    @BeforeAll
    static void migrateLegacyRows() throws Exception {
        assertThat(MYSQL.getJdbcUrl()).doesNotContain("drras_db");
        flyway("1").migrate();
        insertLegacyRows();
        flyway("2").migrate();
    }

    @Test
    void migratedRowsKeepRelationshipsAndUuidVersion4() throws Exception {
        try (Connection connection = connection()) {
            assertThat(flywayVersion(connection)).isEqualTo("2");
            assertThat(count(connection, "SELECT COUNT(*) FROM users WHERE email = 'migrate-parent@drras.test'")).isEqualTo(1);
            assertThat(count(connection, "SELECT COUNT(*) FROM geo_location WHERE address = 'Harbor road'")).isEqualTo(1);
            assertThat(count(connection, "SELECT COUNT(*) FROM disaster_event WHERE description = 'flood'")).isEqualTo(1);
            assertThat(count(connection, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'uuid_pk_map'")).isZero();

            assertUuidColumn(connection, "users");
            assertUuidColumn(connection, "geo_location");
            assertUuidColumn(connection, "disaster_event");

            String parentId = queryString(connection, "SELECT BIN_TO_UUID(id) FROM geo_location");
            String childFk = queryString(connection, "SELECT BIN_TO_UUID(location_id) FROM disaster_event");
            assertThat(childFk).isEqualTo(parentId);

            try (SessionFactory factory = sessionFactory();
                 Session session = factory.openSession()) {
                DisasterEvent event = session.createQuery(
                        "from DisasterEvent where description = 'flood'", DisasterEvent.class).getSingleResult();
                assertThat(event.getId()).isNotNull();
                assertThat(event.getLocation().getId().toString()).isEqualTo(parentId);
                assertThat(event.getLocation().getAddress()).isEqualTo("Harbor road");
            }
        }
    }

    @Test
    void foreignKeysUniqueIndexesAndNullabilitySurvive() throws Exception {
        try (Connection connection = connection()) {
            Map<String, String[]> rules = foreignKeyRules(connection);
            assertThat(rules.keySet()).containsExactlyInAnyOrderElementsOf(EXPECTED_FOREIGN_KEYS);
            for (String[] rule : rules.values()) {
                assertThat(rule[0]).isEqualTo("NO ACTION");
                assertThat(rule[1]).isEqualTo("NO ACTION");
            }

            assertThat(uniqueIndexNames(connection)).contains(
                    "UKjk6fyhoq0e5kkhgo92prumblw",
                    "UK6dotkott2kjsp8vw4d0m25fb7",
                    "UKr43af9ap4edm43mmtq01oddj6");

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT COLUMN_TYPE, IS_NULLABLE FROM information_schema.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'weather_data' AND COLUMN_NAME = 'location_id'")) {
                try (ResultSet result = statement.executeQuery()) {
                    assertThat(result.next()).isTrue();
                    assertThat(result.getString(1)).isEqualToIgnoringCase("binary(16)");
                    assertThat(result.getString(2)).isEqualTo("YES");
                }
            }
        }
    }

    @Test
    void invalidForeignKeyIsRejected() {
        assertThatThrownBy(() -> {
            try (Connection connection = connection();
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO disaster_event "
                                + "(id, created_at, updated_at, active, description, disaster_type, start_time, location_id) "
                                + "VALUES (UNHEX(REPEAT('ab', 16)), NOW(6), NOW(6), 1, 'orphan', 'FLOOD', NOW(6), UNHEX(REPEAT('cd', 16)))");
            }
        }).isInstanceOf(SQLException.class);
    }

    private static void insertLegacyRows() throws Exception {
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "INSERT INTO geo_location (id, created_at, updated_at, address, district, latitude, longitude, province) "
                            + "VALUES ('GEO001', NOW(6), NOW(6), 'Harbor road', 'Colombo', 6.9, 79.8, 'Western')");
            statement.executeUpdate(
                    "INSERT INTO disaster_event "
                            + "(id, created_at, updated_at, active, description, disaster_type, start_time, location_id) "
                            + "VALUES ('DEV001', NOW(6), NOW(6), 1, 'flood', 'FLOOD', NOW(6), 'GEO001')");
            statement.executeUpdate(
                    "INSERT INTO users (id, created_at, updated_at, active, email, password, phone, role, username) "
                            + "VALUES ('USR001', NOW(6), NOW(6), 1, 'migrate-parent@drras.test', 'hash', '0700000099', 'PUBLIC', 'migrate_parent')");
            assertThatThrownBy(() -> statement.executeUpdate(
                    "INSERT INTO users (id, created_at, updated_at, active, email, password, phone, role, username) "
                            + "VALUES ('USR002', NOW(6), NOW(6), 1, 'migrate-parent@drras.test', 'hash', '0700000098', 'PUBLIC', 'migrate_other')"))
                    .isInstanceOf(SQLException.class);
        }
    }

    private static Flyway flyway(String target) {
        return Flyway.configure()
                .dataSource(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword())
                .locations("classpath:db/migration")
                .target(target)
                .load();
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
    }

    private static SessionFactory sessionFactory() {
        Configuration configuration = new Configuration();
        configuration.setPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_URL, MYSQL.getJdbcUrl());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_USER, MYSQL.getUsername());
        configuration.setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, MYSQL.getPassword());
        configuration.setProperty(AvailableSettings.DIALECT, "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty(AvailableSettings.HBM2DDL_AUTO, "none");
        configuration.addAnnotatedClass(GeoLocation.class);
        configuration.addAnnotatedClass(DisasterEvent.class);
        return configuration.buildSessionFactory();
    }

    private static void assertUuidColumn(Connection connection, String table) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COLUMN_TYPE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = 'id'")) {
            statement.setString(1, table);
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                assertThat(result.getString(1)).isEqualToIgnoringCase("binary(16)");
            }
        }
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT LENGTH(id), SUBSTR(BIN_TO_UUID(id), 15, 1), SUBSTR(BIN_TO_UUID(id), 20, 1) FROM `" + table + "`")) {
            assertThat(result.next()).isTrue();
            assertThat(result.getInt(1)).isEqualTo(16);
            assertThat(result.getString(2)).isEqualTo("4");
            assertThat(result.getString(3)).isIn("8", "9", "a", "b");
        }
    }

    private static Map<String, String[]> foreignKeyRules(Connection connection) throws SQLException {
        Map<String, String[]> rules = new HashMap<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT CONSTRAINT_NAME, DELETE_RULE, UPDATE_RULE "
                             + "FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()")) {
            while (result.next()) {
                rules.put(result.getString(1), new String[]{result.getString(2), result.getString(3)});
            }
        }
        return rules;
    }

    private static Set<String> uniqueIndexNames(Connection connection) throws SQLException {
        Set<String> names = new HashSet<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT DISTINCT INDEX_NAME FROM information_schema.STATISTICS "
                             + "WHERE TABLE_SCHEMA = DATABASE() AND NON_UNIQUE = 0 AND INDEX_NAME <> 'PRIMARY'")) {
            while (result.next()) {
                names.add(result.getString(1));
            }
        }
        return names;
    }

    private static String flywayVersion(Connection connection) throws SQLException {
        return queryString(connection, "SELECT version FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1");
    }

    private static int count(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            assertThat(result.next()).isTrue();
            return result.getInt(1);
        }
    }

    private static String queryString(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            assertThat(result.next()).isTrue();
            return result.getString(1);
        }
    }
}
