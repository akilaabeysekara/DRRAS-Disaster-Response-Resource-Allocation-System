package lk.ijse.drras.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuardedFlywayMigrationStrategyTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(GuardedFlywayMigrationConfig.class);

    @Test
    void startupBeanIsTheGuardedStrategy() {
        runner.run(context -> assertThat(context.getBean(FlywayMigrationStrategy.class))
                .isInstanceOf(GuardedFlywayMigrationStrategy.class));
    }

    @Test
    void pendingMigrationIsRejectedAndNotApplied() {
        Flyway flyway = flyway(new MigrationInfo[0], new MigrationInfo[]{migration("2", MigrationState.PENDING, "uuid primary keys")});

        assertThatThrownBy(() -> strategy().migrate(flyway))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not apply migrations")
                .hasMessageContaining("explicitly reviewed and controlled migration process")
                .hasMessageContaining("DrrasSchemaMigrate")
                .hasMessageContaining("V2 rehearsal tool")
                .hasMessageContaining("DrrasDatabaseMigrate")
                .hasMessageNotContaining("V2 runner")
                .hasMessageContaining("2 uuid primary keys");

        verifyNotApplied(flyway);
        verify(flyway, never()).validate();
    }

    @Test
    void failedMigrationIsRejectedAndNotApplied() {
        Flyway flyway = flyway(new MigrationInfo[]{migration("2", MigrationState.FAILED, "uuid primary keys")}, new MigrationInfo[0]);

        assertThatThrownBy(() -> strategy().migrate(flyway))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("failed migration")
                .hasMessageContaining("Do not repair");

        verifyNotApplied(flyway);
        verify(flyway, never()).validate();
    }

    @Test
    void cleanHistoryIsValidatedAndNotApplied() {
        Flyway flyway = flyway(
                new MigrationInfo[]{
                        migration("1", MigrationState.SUCCESS, "baseline schema"),
                        migration("2", MigrationState.SUCCESS, "uuid primary keys")
                },
                new MigrationInfo[0]);

        strategy().migrate(flyway);

        verify(flyway).validate();
        verifyNotApplied(flyway);
    }

    @Test
    void laterPendingVersionIsAlsoRejected() {
        Flyway flyway = flyway(new MigrationInfo[0], new MigrationInfo[]{migration("3", MigrationState.PENDING, "next change")});

        assertThatThrownBy(() -> strategy().migrate(flyway))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not apply migrations")
                .hasMessageContaining("explicitly reviewed and controlled migration process")
                .hasMessageContaining("DrrasSchemaMigrate")
                .hasMessageContaining("DRRAS_APPLY_MIGRATIONS=true")
                .hasMessageNotContaining("V2 runner")
                .hasMessageContaining("3 next change");

        verifyNotApplied(flyway);
    }

    private static GuardedFlywayMigrationStrategy strategy() {
        return new GuardedFlywayMigrationStrategy();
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

    private static void verifyNotApplied(Flyway flyway) {
        verify(flyway, never()).migrate();
        verify(flyway, never()).clean();
        verify(flyway, never()).repair();
        verify(flyway, never()).baseline();
    }
}
