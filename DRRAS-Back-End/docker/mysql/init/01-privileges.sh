#!/bin/bash
# Separates the migration account from the application account.
# The official image grants drras_app every privilege. This script keeps DDL on drras_migrator
# and leaves drras_app with data changes only. It is safe to run again.
set -euo pipefail

if [[ -z "${DRRAS_MYSQL_MIGRATOR_PASSWORD:-}" ]]; then
  echo "DRRAS_MYSQL_MIGRATOR_PASSWORD is required to separate database privileges." >&2
  exit 1
fi
if [[ "$DRRAS_MYSQL_MIGRATOR_PASSWORD" == *"'"* || "$DRRAS_MYSQL_MIGRATOR_PASSWORD" == *$'\n'* ]]; then
  echo "The migrator password must not contain a single quote or a newline." >&2
  exit 1
fi

umask 077
cnf="$(mktemp)"
cleanup() {
  rm -f "$cnf"
}
trap cleanup EXIT
# The first-start temporary server listens on the local socket only (port 0).
# A TCP connection to 127.0.0.1:3306 fails during initialization. The socket works then and later.
printf '[client]\nuser=root\nprotocol=socket\nsocket=/var/run/mysqld/mysqld.sock\npassword="%s"\n' "$MYSQL_ROOT_PASSWORD" > "$cnf"

mysql --defaults-extra-file="$cnf" <<SQL
CREATE USER IF NOT EXISTS 'drras_migrator'@'%' IDENTIFIED BY '${DRRAS_MYSQL_MIGRATOR_PASSWORD}';
ALTER USER 'drras_migrator'@'%' IDENTIFIED BY '${DRRAS_MYSQL_MIGRATOR_PASSWORD}';
GRANT ALL PRIVILEGES ON \`drras\`.* TO 'drras_migrator'@'%';
REVOKE ALL PRIVILEGES ON \`drras\`.* FROM 'drras_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON \`drras\`.* TO 'drras_app'@'%';
FLUSH PRIVILEGES;
SQL

echo "Database privileges separated: drras_migrator owns schema changes and drras_app changes data."
