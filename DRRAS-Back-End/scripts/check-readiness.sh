#!/usr/bin/env bash
#
# Exits 0 when the API readiness probe succeeds and 1 when it does not.
# Schedule it with the operator's own timer. This script does not send mail or call a paging service.
#
# Usage:
#   ./scripts/check-readiness.sh
#   DRRAS_READINESS_URL=http://127.0.0.1:8080/actuator/health/readiness ./scripts/check-readiness.sh
#
set -euo pipefail

URL="${DRRAS_READINESS_URL:-http://127.0.0.1:8080/actuator/health/readiness}"

if curl -fsS "$URL" >/dev/null; then
  echo "ready ${URL}"
  exit 0
fi

echo "not-ready ${URL}" >&2
exit 1
