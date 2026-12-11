#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

log "starting"

compose up -d
wait_port_up "$(service_port postgres)" 60 || fail "postgres did not open port $(service_port postgres)"
tries=30
until podman exec drools-triage-postgres pg_isready -U triage >/dev/null 2>&1; do
  tries=$((tries - 1))
  [ "$tries" -gt 0 ] || fail "postgres is not ready"
  sleep 1
done
log "postgres up on $(service_url postgres)"

[ -f "$(backend_jar)" ] || "$SCRIPTS/build-backend.sh"
start_bg backend "$ROOT" env BACKEND_PORT="$(service_port backend)" POSTGRES_PORT="$(service_port postgres)" java -jar "$(backend_jar)"
wait_port_up "$(service_port backend)" 60 || fail "backend did not open port $(service_port backend), see $LOGS/backend.log"
log "backend up on $(service_url backend)"

[ -d "$ROOT/frontend/node_modules" ] || ( cd "$ROOT/frontend" && bun install )
start_bg frontend "$ROOT/frontend" env BACKEND_PORT="$(service_port backend)" FRONTEND_PORT="$(service_port frontend)" bun run dev
wait_port_up "$(service_port frontend)" 60 || fail "frontend did not open port $(service_port frontend), see $LOGS/frontend.log"
log "frontend up on $(service_url frontend)"

"$SCRIPTS/status.sh"

log "links"
for name in $(service_names); do
  printf "%-14s %s\n" "$name" "$(service_url "$name")"
done
