#!/usr/bin/env bash
#
# Writes a Compose database backup outside this project directory.
# DRRAS_BACKUP_OFFHOST_DIR must be storage that is not the Docker volume and not this repository.
# No cloud account is used. Point the variable at a mounted disk, NFS share, or other directory
# the operator already provides.
#
# Usage (from DRRAS-Back-End):
#   DRRAS_BACKUP_OFFHOST_DIR=/mnt/drras-backups ./scripts/backup-offhost.sh
#
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="${DRRAS_BACKUP_OFFHOST_DIR:-}"

if [[ -z "$DEST" ]]; then
  echo "Set DRRAS_BACKUP_OFFHOST_DIR to a directory outside this repository and the Compose volume." >&2
  exit 2
fi
if [[ "$DEST" == *drras_db* || "${DRRAS_ENV_FILE:-}" == *drras_db* ]]; then
  echo "Refusing a path that names drras_db." >&2
  exit 1
fi

DEST="$(cd "$DEST" 2>/dev/null && pwd || true)"
if [[ -z "$DEST" || ! -d "$DEST" ]]; then
  echo "DRRAS_BACKUP_OFFHOST_DIR must be an existing directory." >&2
  exit 1
fi
case "$DEST" in
  "$ROOT"|"$ROOT"/*)
    echo "DRRAS_BACKUP_OFFHOST_DIR must be outside the backend project directory." >&2
    exit 1
    ;;
esac

STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
TARGET="$DEST/drras-${STAMP}.sql"
"$ROOT/scripts/backup-compose-db.sh" "$TARGET"
echo "Off-host backup is $TARGET"
