package lk.ijse.drras.db;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Map;

/**
 * Explicit production schema command. {@link lk.ijse.drras.DrrasApplication} does not call it,
 * and it does not call the local V2 rehearsal runner. Pending migrations run only when
 * {@code DRRAS_APPLY_MIGRATIONS=true}. A loopback URL is refused so this process cannot open
 * the local development server.
 */
public final class DrrasSchemaMigrate {

    static final String APPLY_FLAG = "DRRAS_APPLY_MIGRATIONS";

    private DrrasSchemaMigrate() {
    }

    public static void main(String[] args) {
        int status = run(args, System.getenv(), System.out, System.err, DrrasSchemaMigrate::openFlyway);
        if (status != 0) {
            System.exit(status);
        }
    }

    static int run(String[] args, Map<String, String> environment, PrintStream out, PrintStream err, FlywayFactory factory) {
        try {
            execute(args, environment, out, factory);
            return 0;
        } catch (SchemaMigrationRefusal refusal) {
            err.println(refusal.getMessage());
            return refusal.status;
        } catch (RuntimeException ex) {
            err.println("Schema migration failed (" + ex.getClass().getSimpleName()
                    + "). The database URL and password are not written here.");
            return 1;
        }
    }

    static void execute(String[] args, Map<String, String> environment, PrintStream out, FlywayFactory factory) {
        if (args != null && args.length != 0) {
            throw new SchemaMigrationRefusal(2, "This command does not accept arguments.");
        }
        if (environment == null || !"true".equals(environment.get(APPLY_FLAG))) {
            throw new SchemaMigrationRefusal(
                    "Refusing to migrate. Set DRRAS_APPLY_MIGRATIONS=true to authorize "
                            + "lk.ijse.drras.db.DrrasSchemaMigrate. Application startup does not apply migrations. "
                            + "This command does not use DrrasDatabaseMigrate.");
        }

        String url = required(environment, "DB_URL");
        String username = required(environment, "DB_USERNAME");
        String password = required(environment, "DB_PASSWORD");
        refuseUnsafeTarget(url);

        Flyway flyway = factory.open(url, username, password);
        MigrationInfoService info = flyway.info();
        if (hasFailed(info.applied())) {
            throw new SchemaMigrationRefusal(
                    "Flyway history contains a failed migration. Restore the production backup. Do not repair or retry.");
        }
        MigrationInfo[] pending = info.pending() == null ? new MigrationInfo[0] : info.pending();
        if (pending.length == 0) {
            flyway.validate();
            out.println("SCHEMA_CURRENT=true");
            return;
        }
        flyway.migrate();
        out.println("SCHEMA_MIGRATED=" + describe(pending));
    }

    static Flyway openFlyway(String url, String username, String password) {
        return Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .baselineOnMigrate(false)
                .cleanDisabled(true)
                .load();
    }

    public static void refuseUnsafeTarget(String url) {
        if (url == null || url.isBlank()) {
            throw new SchemaMigrationRefusal("DB_URL must be set.");
        }
        if (url.contains("@") || hasPasswordParameter(url)) {
            throw new SchemaMigrationRefusal(
                    "Refusing a database URL that embeds credentials. Set DB_USERNAME and DB_PASSWORD separately.");
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains("drras_db_restore_rehearsal")) {
            throw new SchemaMigrationRefusal(
                    "Refusing the local restore-rehearsal database. This command does not use DrrasDatabaseMigrate.");
        }
        if (lower.contains("createdatabaseifnotexist=true")) {
            throw new SchemaMigrationRefusal(
                    "Refusing a URL that can create a database. Use createDatabaseIfNotExist=false.");
        }
        if (isLoopback(hostOf(url))) {
            throw new SchemaMigrationRefusal(
                    "Refusing a loopback database URL. This command does not migrate the local development database "
                            + "and does not use DrrasDatabaseMigrate.");
        }
        String database = databaseNameOf(url).toLowerCase(Locale.ROOT);
        if (database.equals("drras_db") || database.startsWith("drras_db_")) {
            throw new SchemaMigrationRefusal(
                    "Refusing the local development database name. This command does not migrate that database.");
        }
    }

    private static boolean hasPasswordParameter(String url) {
        int query = url.indexOf('?');
        if (query < 0 || query == url.length() - 1) {
            return false;
        }
        String parameters = url.substring(query + 1);
        int fragment = parameters.indexOf('#');
        if (fragment >= 0) {
            parameters = parameters.substring(0, fragment);
        }
        for (String parameter : parameters.split("&", -1)) {
            int separator = parameter.indexOf('=');
            String name = separator < 0 ? parameter : parameter.substring(0, separator);
            if ("password".equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    static String hostOf(String url) {
        int scheme = url.indexOf("://");
        if (scheme < 0) {
            throw new SchemaMigrationRefusal("DB_URL must be a JDBC URL.");
        }
        String rest = url.substring(scheme + 3);
        int at = rest.lastIndexOf('@');
        if (at >= 0) {
            rest = rest.substring(at + 1);
        }
        if (rest.startsWith("[")) {
            int end = rest.indexOf(']');
            if (end < 0) {
                throw new SchemaMigrationRefusal("DB_URL host is invalid.");
            }
            return rest.substring(1, end);
        }
        int slash = rest.indexOf('/');
        if (slash < 0) {
            throw new SchemaMigrationRefusal("DB_URL must name a database.");
        }
        String hostPort = rest.substring(0, slash);
        int colon = hostPort.lastIndexOf(':');
        if (colon < 0) {
            return hostPort;
        }
        return hostPort.substring(0, colon);
    }

    static String databaseNameOf(String url) {
        int scheme = url.indexOf("://");
        if (scheme < 0) {
            throw new SchemaMigrationRefusal("DB_URL must be a JDBC URL.");
        }
        String rest = url.substring(scheme + 3);
        int at = rest.lastIndexOf('@');
        if (at >= 0) {
            rest = rest.substring(at + 1);
        }
        if (rest.startsWith("[")) {
            int end = rest.indexOf(']');
            if (end < 0) {
                throw new SchemaMigrationRefusal("DB_URL host is invalid.");
            }
            rest = rest.substring(end + 1);
        }
        int slash = rest.indexOf('/');
        if (slash < 0 || slash == rest.length() - 1) {
            throw new SchemaMigrationRefusal("DB_URL must name a database.");
        }
        String name = rest.substring(slash + 1);
        int query = name.indexOf('?');
        if (query >= 0) {
            name = name.substring(0, query);
        }
        if (name.isBlank()) {
            throw new SchemaMigrationRefusal("DB_URL must name a database.");
        }
        return name;
    }

    private static boolean isLoopback(String host) {
        String value = host.toLowerCase(Locale.ROOT);
        return value.equals("localhost")
                || value.equals("127.0.0.1")
                || value.equals("0.0.0.0")
                || value.equals("::1");
    }

    private static String required(Map<String, String> environment, String name) {
        String value = environment.get(name);
        if (value == null || value.isBlank()) {
            throw new SchemaMigrationRefusal(name + " must be set. Its value is not written here.");
        }
        return value;
    }

    private static boolean hasFailed(MigrationInfo[] applied) {
        if (applied == null) {
            return false;
        }
        for (MigrationInfo migration : applied) {
            if (migration.getState() != null && migration.getState().isFailed()) {
                return true;
            }
        }
        return false;
    }

    private static String describe(MigrationInfo[] pending) {
        StringBuilder description = new StringBuilder();
        for (MigrationInfo migration : pending) {
            if (!description.isEmpty()) {
                description.append(',');
            }
            if (migration.getVersion() != null) {
                description.append(migration.getVersion().getVersion());
            }
            if (migration.getDescription() != null) {
                description.append(' ').append(migration.getDescription());
            }
        }
        return description.toString();
    }

    @FunctionalInterface
    interface FlywayFactory {
        Flyway open(String url, String username, String password);
    }

    static final class SchemaMigrationRefusal extends RuntimeException {
        private final int status;

        private SchemaMigrationRefusal(String message) {
            this(1, message);
        }

        private SchemaMigrationRefusal(int status, String message) {
            super(message);
            this.status = status;
        }
    }
}
