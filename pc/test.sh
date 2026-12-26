#!/bin/bash
# Builds the PC game without a window and tests it. "./test.sh all" also builds the browser version and runs the comparison with the
# original program in a window.
#
# Needs JDK 17. "all" also needs Maven, Node, Chromium (see browser/test/same.mjs) and Xvfb with software OpenGL.
set -euo pipefail
cd "$(dirname "$0")"
./build.sh
mkdir -p target/test
javac -nowarn --release 17 -d target/test -cp target/classes $(find test/java -name '*.java')
java="java -XX:+UseSerialGC -cp target/classes:target/test"
pids=()
$java Entity.RulesTest & pids+=($!)
for seed in 11 12 13; do $java Entity.RulesTest $seed & pids+=($!); done
for pid in "${pids[@]}"; do wait "$pid"; done
if [ "${1:-}" = all ]; then
  $java pc.Trace 1 5000 target/a.txt
  $java pc.Trace 5 6000 target/b.txt helped
  $java pc.Trace 7 6000 target/c.txt helped
  $java pc.Trace 7 30000 target/long.txt helped
  mvn -q -B -f browser/pom.xml process-classes
  node browser/test/same.mjs target/long.txt target/a.txt
  LIMIT=600 test/original.sh target/a.txt target/b.txt target/c.txt # some minutes
fi
echo "All passed"
