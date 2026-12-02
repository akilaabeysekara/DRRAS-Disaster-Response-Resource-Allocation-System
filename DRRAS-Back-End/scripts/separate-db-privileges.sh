#!/usr/bin/env bash
#
# Applies database privilege separation on a Compose database that was created before
# docker/mysql/init/01-privileges.sh existed. New volumes run that script on first start.
# This does not read or write host drras_db.
#
# Usage (from DRRAS-Back-End), after the mysql service has been recreated with the migrator password:
#   ./scripts/separate-db-privileges.sh
#
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ENV_FILE="${DRRAS_ENV_FILE:-$ROOT/.env.prod}"

if [[ "$ENV_FILE" == *drras_db* ]]; then
  echo "Refusing a path that names drras_db." >&2
  exit 1
fi
if [[ ! -f "$ENV_FILE" ]]; then
  echo "Missing env file. Create .env.prod or set DRRAS_ENV_FILE." >&2
  exit 1
fi

docker compose --env-file "$ENV_FILE" -f "$ROOT/docker-compose.yml" exec -T mysql \
  bash /docker-entrypoint-initdb.d/01-privileges.sh
