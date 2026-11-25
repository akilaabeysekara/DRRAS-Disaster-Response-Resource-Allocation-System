package lk.ijse.drras.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;

/**
 * Startup gate for every Flyway version, including V2 and any later migration.
 * Spring Boot calls this instead of {@code Flyway.migrate()}. Pending and failed
 * migrations stop the application before Hibernate validation. Pending work stays
 * with an explicitly reviewed process. {@code DrrasDatabaseMigrate} is that process
 * for V2 only; a later version needs its own reviewed process.
 */
public final class GuardedFlywayMigrationStrategy implements FlywayMigrationStrategy {

    static final String PENDING_MESSAGE =
            "A pending Flyway migration is waiting. Application startup does not apply migrations. "
                    + "Pending migrations require an explicitly reviewed and controlled migration process. "
                    + "The reviewed process for the current V2 migration is lk.ijse.drras.db.DrrasDatabaseMigrate. "
                    + "A later version needs its own reviewed process and is not applied by that V2 runner. Pending: ";

    static final String FAILED_MESSAGE =
            "Flyway history contains a failed migration. Restore the verified backup and do not start the application. "
                    + "Do not repair or retry from startup.";

    @Override
    public void migrate(Flyway flyway) {
        MigrationInfoService info = flyway.info();
        if (hasFailed(info.applied())) {
            throw new IllegalStateException(FAILED_MESSAGE);
        }
        MigrationInfo[] pending = info.pending() == null ? new MigrationInfo[0] : info.pending();
        if (pending.length > 0) {
            throw new IllegalStateException(PENDING_MESSAGE + describe(pending));
        }
        flyway.validate();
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
                description.append(", ");
            }
            if (migration.getVersion() != null) {
                description.append(migration.getVersion().getVersion()).append(' ');
            }
            description.append(migration.getDescription() == null ? "migration" : migration.getDescription());
        }
        return description.toString();
    }
}
