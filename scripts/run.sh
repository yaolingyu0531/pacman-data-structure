#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ ! -f out/app/Game.class ]; then
  bash scripts/build.sh
fi
exec java -cp out app.Game
