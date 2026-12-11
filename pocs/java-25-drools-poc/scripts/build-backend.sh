#!/usr/bin/env bash
set -euo pipefail
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/common.sh"

require mvn
log "building backend"
mvn -q -B -DskipTests package
log "backend built: $(backend_jar)"
