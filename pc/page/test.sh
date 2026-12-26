#!/bin/bash
# Tests the watch page. Build it first: mvn -f web/pom.xml package, then pc/page/build.sh. Needs Node and Chromium, see test/helper.mjs.
# The comparison with the original program in a window: README.md.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p ../target/test
javac -nowarn --release 17 -d ../target/test -cp ../target/classes $(find ../test/java -name '*.java')
# The recorded run and a live one, played by the page's game file, are the same in the simulation, frame by frame.
node tools/trace.mjs site/best-run.json ../target/best.txt
java -XX:+UseSerialGC -cp ../target/classes:../target/test pc.Replay ../target/best.txt
node --test --test-concurrency=2 test/run.test.mjs test/page.test.mjs
# The same page built without the music: no errors, and it keeps its sound effects.
silent=$(realpath -m ../target/no-music)
rm -rf "$silent"
cp -r ../../web/target/pixel-starship "$silent"
./build.sh --no-music "$silent"
SITE=$silent NO_MUSIC=1 node --test --test-name-pattern='sound|plays at once|nothing of the shader' test/page.test.mjs
echo "All passed"
