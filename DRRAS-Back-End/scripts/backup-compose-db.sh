#!/usr/bin/env bash
#
# Backs up the Compose database named by MYSQL_DATABASE (drras).
# It does not start a host MySQL client. A path whose name contains drras_db is refused.
# The script does not inspect the env file contents.
# The password is passed to mysqldump inside the container through MYSQL_PWD, not on the command line.
# A failed dump removes its temporary file and does not create the requested backup.
#
# Usage (from DRRAS-Back-End):
#   ./scripts/backup-compose-db.sh backups/drras-backup.sql
#   DRRAS_ENV_FILE=/path/to/.env.prod ./scripts/backup-compose-db.sh backups/drras-backup.sql
#
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ENV_FILE="${DRRAS_ENV_FILE:-$ROOT/.env.prod}"
OUTPUT="${1:-}"

if [[ -z "$OUTPUT" || "$OUTPUT" == "-h" || "$OUTPUT" == "--help" ]]; then
  echo "Usage: ./scripts/backup-compose-db.sh <backup-file.sql>" >&2
  exit 2
fi
if [[ "$OUTPUT" == *drras_db* || "$ENV_FILE" == *drras_db* ]]; then
  echo "Refusing a path that names drras_db." >&2
  exit 1
fi
if [[ ! -f "$ENV_FILE" ]]; then
  echo "Missing env file. Create .env.prod or set DRRAS_ENV_FILE." >&2
  exit 1
fi

OUTPUT_DIR="$(dirname "$OUTPUT")"
mkdir -p "$OUTPUT_DIR"
PARTIAL="$(mktemp "${OUTPUT_DIR}/drras-backup.XXXXXX")"
cleanup_partial() {
  rm -f "$PARTIAL"
}
trap cleanup_partial EXIT

if ! docker compose --env-file "$ENV_FILE" -f "$ROOT/docker-compose.yml" exec -T mysql \
  sh -c 'export MYSQL_PWD="$MYSQL_PASSWORD"; mysqldump -u"$MYSQL_USER" -h127.0.0.1 --protocol=TCP --single-transaction --routines --no-tablespaces "$MYSQL_DATABASE"; status=$?; unset MYSQL_PWD; exit $status' \
  > "$PARTIAL"; then
  echo "Backup failed. No backup file was written." >&2
  exit 1
fi

mv "$PARTIAL" "$OUTPUT"
trap - EXIT
echo "Wrote ${OUTPUT}."
