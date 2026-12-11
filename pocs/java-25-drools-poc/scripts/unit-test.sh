#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

require mvn
require bun

log "backend unit tests"
mvn -q -B test
backend=$(cat "$ROOT"/target/surefire-reports/TEST-*.xml | grep -o '<testsuite [^>]*tests="[0-9]*"' | grep -o 'tests="[0-9]*"' | grep -o '[0-9]*' | awk '{s+=$1} END {print s+0}')

log "frontend unit tests"
frontend_out="$(cd "$ROOT/frontend" && bun test src 2>&1)" || { printf "%s\n" "$frontend_out" >&2; fail "frontend unit tests failed"; }
printf "%s\n" "$frontend_out" | tail -4
frontend=$(printf "%s\n" "$frontend_out" | grep -o '^ *[0-9]* pass' | grep -o '[0-9]*' | head -1)
frontend=${frontend:-0}

log "backend tests: $backend, frontend tests: $frontend"
[ "$backend" -gt 0 ] || fail "no backend tests ran"
[ "$frontend" -gt 0 ] || fail "no frontend tests ran"
