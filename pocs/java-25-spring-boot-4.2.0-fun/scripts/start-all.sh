#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

port="$(service_port app)"
if port_up "$port"; then
  log "app already running on $(service_url app)"
  exit 0
fi

log "building frontend"
build_frontend
log "building backend"
build_backend

jar="$(app_jar)"
[ -n "$jar" ] || fail "no application jar found in target/"

start_bg app "$ROOT" env SERVER_PORT="$port" RENTAL_DB="$DB_FILE" java --enable-native-access=ALL-UNNAMED -jar "$jar"
wait_port_up "$port" 60 || fail "app did not open port $port, see $LOGS/app.log"

"$SCRIPTS/status.sh"

log "links"
printf "%-10s %s\n" ui "$(service_url app)"
printf "%-10s %s\n" api "$(service_url app /api/cars)"
printf "%-10s %s\n" database "sqlite:$DB_FILE"
