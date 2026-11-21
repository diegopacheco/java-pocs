#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

log "setup started"

use_java
require npm
( cd "$ROOT/frontend" && npm install --silent ) || fail "npm install failed"
build_frontend
build_backend

for entry in ".run/" "data/" "frontend/node_modules/" "src/main/resources/static/"; do
  grep -qxF "$entry" "$ROOT/.gitignore" || printf "%s\n" "$entry" >>"$ROOT/.gitignore"
done

log "setup done"
