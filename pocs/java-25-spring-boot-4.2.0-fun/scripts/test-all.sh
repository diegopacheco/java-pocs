#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

log "tests started"

require npm
( cd "$ROOT/frontend" && npm test ) || fail "frontend tests failed"

build_frontend
use_java
( cd "$ROOT" && ./mvnw test ) || fail "backend tests failed"

log "tests passed"
