#!/usr/bin/env bash
#
# Restores a backup into the Compose database named by MYSQL_DATABASE (drras).
# It does not start a host MySQL client. A path whose name contains drras_db is refused.
# The script does not inspect the env file contents.
# The password is passed to mysql inside the container through MYSQL_PWD, not on the command line.
#
# Usage (from DRRAS-Back-End):
#   ./scripts/restore-compose-db.sh --yes backups/drras-backup.sql
#
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ENV_FILE="${DRRAS_ENV_FILE:-$ROOT/.env.prod}"
CONFIRM="${1:-}"
INPUT="${2:-}"

if [[ "$CONFIRM" != "--yes" || -z "$INPUT" ]]; then
  echo "Usage: ./scripts/restore-compose-db.sh --yes <backup-file.sql>" >&2
  echo "This replaces data in the Compose database. It does not touch host drras_db." >&2
  exit 2
fi
if [[ "$INPUT" == *drras_db* || "$ENV_FILE" == *drras_db* ]]; then
  echo "Refusing a path that names drras_db." >&2
  exit 1
fi
if [[ ! -f "$ENV_FILE" ]]; then
  echo "Missing env file. Create .env.prod or set DRRAS_ENV_FILE." >&2
  exit 1
fi
if [[ ! -f "$INPUT" ]]; then
  echo "Backup file not found." >&2
  exit 1
fi

if ! docker compose --env-file "$ENV_FILE" -f "$ROOT/docker-compose.yml" exec -T mysql \
  sh -c 'export MYSQL_PWD="$MYSQL_PASSWORD"; mysql -u"$MYSQL_USER" -h127.0.0.1 --protocol=TCP "$MYSQL_DATABASE"; status=$?; unset MYSQL_PWD; exit $status' \
  < "$INPUT"; then
  echo "Restore failed. The requested backup file was not changed." >&2
  exit 1
fi

echo "Restored ${INPUT} into the Compose database."
