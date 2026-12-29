#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
find src tests -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out
java -Dfile.encoding=UTF-8 -cp out DataStructureTests
java -Djava.awt.headless=true -Dpacman.noSound=true -Dfile.encoding=UTF-8 -cp out GameSmokeTest
printf 'All tests passed.\n'
