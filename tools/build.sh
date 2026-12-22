#!/bin/bash
# Copies the sources to the build server and builds there. Usage: tools/build.sh [gradle arguments]
set -euo pipefail
cd "$(dirname "$0")/.."
HOST="${YOLO_BUILD_HOST:?set YOLO_BUILD_HOST, e.g. root@server}"
DIR="${YOLO_BUILD_DIR:-/opt/yolomail-build}"
rsync -az --delete --exclude .git --exclude build --exclude .gradle --exclude .kotlin --exclude dist \
  --exclude local.properties --exclude .signing ./ "$HOST:$DIR/src/"
ssh "$HOST" "$DIR/build.sh ${*:-:app-thunderbird:assembleFossRelease}"
mkdir -p dist
rsync -az "$HOST:$DIR/src/app-thunderbird/build/outputs/apk/foss/" dist/
