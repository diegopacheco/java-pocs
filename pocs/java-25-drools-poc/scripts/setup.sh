#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

require java
require mvn
require bun
require podman
require podman-compose

log "installing backend dependencies"
mvn -q -B -DskipTests dependency:resolve

log "installing frontend dependencies"
( cd "$ROOT/frontend" && bun install )

log "pulling postgres image"
compose pull

log "setup done"
