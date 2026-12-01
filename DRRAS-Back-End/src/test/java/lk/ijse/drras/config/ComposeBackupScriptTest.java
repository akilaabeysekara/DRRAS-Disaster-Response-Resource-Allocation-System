package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ComposeBackupScriptTest {

    private static final String QUOTED_PASSWORD = "p@ss\"w'ord$";

    @TempDir
    Path tempDir;

    @Test
    void successfulBackupAndRestorePreserveAQuotedPassword() throws Exception {
        Path bin = fakeDocker(tempDir);
        Path seenPassword = tempDir.resolve("seen-password");
        Path seenSql = tempDir.resolve("seen-sql");
        Path envFile = tempDir.resolve("compose.env");
        Path backup = tempDir.resolve("backups").resolve("drras-backup.sql");
        Files.writeString(envFile, "DRRAS_MYSQL_PASSWORD=" + QUOTED_PASSWORD + "\n");

        Command backupCommand = run(bin, seenPassword, seenSql, "ok", envFile,
                "scripts/backup-compose-db.sh", backup.toString());

        assertThat(backupCommand.exitCode).isZero();
        assertThat(Files.readString(backup)).isEqualTo("-- Dump completed\n");
        assertThat(Files.readString(seenPassword)).isEqualTo(QUOTED_PASSWORD);
        assertThat(partials(backup)).isEmpty();

        Command restoreCommand = run(bin, seenPassword, seenSql, "ok", envFile,
                "scripts/restore-compose-db.sh", "--yes", backup.toString());

        assertThat(restoreCommand.exitCode).isZero();
        assertThat(Files.readString(seenPassword)).isEqualTo(QUOTED_PASSWORD);
        assertThat(Files.readString(seenSql)).isEqualTo("-- Dump completed\n");
        assertThat(Files.readString(backup)).isEqualTo("-- Dump completed\n");
    }

    @Test
    void failedDumpRemovesThePartialFileAndLeavesNoBackup() throws Exception {
        Path bin = fakeDocker(tempDir);
        Path seenPassword = tempDir.resolve("seen-password");
        Path seenSql = tempDir.resolve("seen-sql");
        Path envFile = tempDir.resolve("compose.env");
        Path backup = tempDir.resolve("backups").resolve("drras-backup.sql");
        Files.writeString(envFile, "DRRAS_MYSQL_PASSWORD=ordinary-password\n");

        Command command = run(bin, seenPassword, seenSql, "fail", envFile,
                "scripts/backup-compose-db.sh", backup.toString());

        assertThat(command.exitCode).isNotZero();
        assertThat(Files.exists(backup)).isFalse();
        assertThat(partials(backup)).isEmpty();
        assertThat(command.error).contains("No backup file was written");
    }

    @Test
    void pathContainingTheDevelopmentDatabaseNameIsRefused() throws Exception {
        Path envFile = tempDir.resolve("compose.env");
        Path backup = tempDir.resolve("drras_db.sql");
        Files.writeString(envFile, "DRRAS_MYSQL_PASSWORD=ordinary-password\n");

        Command command = run(tempDir, tempDir.resolve("unused"), tempDir.resolve("unused-sql"), "ok", envFile,
                "scripts/backup-compose-db.sh", backup.toString());

        assertThat(command.exitCode).isNotZero();
        assertThat(command.error).contains("drras_db");
        assertThat(Files.exists(backup)).isFalse();
    }

    private static Command run(Path bin, Path seenPassword, Path seenSql, String mode, Path envFile, String... command)
            throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.environment().put("PATH", bin + java.io.File.pathSeparator + System.getenv().getOrDefault("PATH", ""));
        builder.environment().put("DRRAS_ENV_FILE", envFile.toString());
        builder.environment().put("DRRAS_TEST_DUMP_MODE", mode);
        builder.environment().put("DRRAS_TEST_SEEN_PASSWORD", seenPassword.toString());
        builder.environment().put("DRRAS_TEST_SEEN_SQL", seenSql.toString());
        builder.redirectErrorStream(false);
        Process process = builder.start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String error = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        return new Command(exitCode, output, error);
    }

    private static List<Path> partials(Path backup) throws IOException {
        Path directory = backup.getParent();
        if (directory == null || !Files.exists(directory)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(directory)) {
            return files
                    .filter(path -> !path.equals(backup))
                    .filter(path -> path.getFileName().toString().startsWith("drras-backup."))
                    .toList();
        }
    }

    private static Path fakeDocker(Path directory) throws IOException {
        Path bin = directory.resolve("bin");
        Files.createDirectories(bin);
        writeExecutable(bin.resolve("docker"), """
                #!/bin/bash
                env_file=""
                script=""
                while [[ $# -gt 0 ]]; do
                  case "$1" in
                    --env-file) env_file="$2"; shift 2 ;;
                    -c) script="$2"; shift 2 ;;
                    *) shift ;;
                  esac
                done
                if [[ -n "$env_file" ]]; then
                  MYSQL_PASSWORD="$(sed -n 's/^DRRAS_MYSQL_PASSWORD=//p' "$env_file" | head -n 1)"
                  export MYSQL_PASSWORD
                  export MYSQL_USER=drras_app
                  export MYSQL_DATABASE=drras
                fi
                exec sh -c "$script"
                """);
        writeExecutable(bin.resolve("mysqldump"), """
                #!/bin/bash
                printf '%s' "$MYSQL_PWD" > "$DRRAS_TEST_SEEN_PASSWORD"
                if [[ "${DRRAS_TEST_DUMP_MODE:-ok}" == "fail" ]]; then
                  printf 'PARTIAL DUMP'
                  exit 1
                fi
                printf '%s\\n' '-- Dump completed'
                exit 0
                """);
        writeExecutable(bin.resolve("mysql"), """
                #!/bin/bash
                printf '%s' "$MYSQL_PWD" > "$DRRAS_TEST_SEEN_PASSWORD"
                cat > "$DRRAS_TEST_SEEN_SQL"
                if [[ "${DRRAS_TEST_DUMP_MODE:-ok}" == "fail" ]]; then
                  exit 1
                fi
                exit 0
                """);
        return bin;
    }

    private static void writeExecutable(Path path, String contents) throws IOException {
        Files.writeString(path, contents);
        Files.setPosixFilePermissions(path, Set.of(
                PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE,
                PosixFilePermission.OWNER_EXECUTE));
    }

    private record Command(int exitCode, String output, String error) {
    }
}
