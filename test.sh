#!/bin/bash
# Builds the browser version and runs its tests. Exits non-zero when the build or a test fails.
#
# Needs JDK 17, Maven, Node 20 or newer, and playwright-core with Chromium. Those last two are looked for in
# /var/lib/cchan-agents/browser; set BROWSER_DIR (the folder with node_modules) and CHROMIUM (the program) otherwise.
set -euo pipefail
cd "$(dirname "$0")"

echo "== Tests that need no build"
node --test web/test/unit.test.mjs web/test/bot.unit.test.mjs &
unit=$!

echo "== Build"
rm -rf web/target
mvn -q -B -f web/pom.xml package
test -s web/target/pixel-starship/js/game.js
test -s web/target/pixel-starship/index.html
test -s web/target/pixel-starship/bot/js/game.js

wait "$unit"

echo "== The recorded run of the bot page, whole, in Node"
node --test web/test/bot-replay.test.mjs &
replay=$!

echo "== Tests in Chromium"
# At most three browsers at once: each draws in software and the real-time test needs room.
node --test --test-concurrency=3 web/test/{play,keyboard,speed,shop,looks,site,bot,bot-runs,bot-start,bot-layout}.test.mjs
wait "$replay"

echo "== All passed"
