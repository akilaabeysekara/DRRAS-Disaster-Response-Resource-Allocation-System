package lk.ijse.drras.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;

/**
 * Startup gate for every Flyway version, including V2 and any later migration.
 * Spring Boot calls this instead of {@code Flyway.migrate()}. Pending and failed
 * migrations stop the application before Hibernate validation. Pending work stays
 * with {@code lk.ijse.drras.db.DrrasSchemaMigrate}. {@code DrrasDatabaseMigrate} is the
 * local V2 rehearsal tool and must not be used against the production database.
 */
public final class GuardedFlywayMigrationStrategy implements FlywayMigrationStrategy {

    static final String PENDING_MESSAGE =
            "A pending Flyway migration is waiting. Application startup does not apply migrations. "
                    + "Pending migrations require an explicitly reviewed and controlled migration process. "
                    + "The production command is lk.ijse.drras.db.DrrasSchemaMigrate, and it runs only when "
                    + "DRRAS_APPLY_MIGRATIONS=true. Do not use lk.ijse.drras.db.DrrasDatabaseMigrate for this "
                    + "database: it is the local V2 rehearsal tool and it is locked to the "
                    + "local development database. Pending: ";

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
