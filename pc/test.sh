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
# Each part on its own, four at a time; the output of one part stays together.
part() {
  local name=$1 result=0
  $java Entity.$name > "target/test/$name.log" 2>&1 || result=$?
  cat "target/test/$name.log"
  [ $result = 0 ] || echo "FAILED: $name, exit code $result"
  return $result
}
export java
export -f part
printf '%s\n' RulesTest "RulesTest 11" "RulesTest 12" "RulesTest 13" GiantShipTest "GiantShipTest flying" SniperTest ItemTest |
  xargs -P 4 -I {} bash -c 'part "{}"'
if [ "${1:-}" = all ]; then
  $java pc.Trace 1 5000 target/a.txt
  $java pc.Trace 5 6000 target/b.txt helped
  $java pc.Trace 7 6000 target/c.txt helped
  $java pc.Trace 7 30000 target/long.txt helped
  $java pc.Trace 3 4400 target/d.txt still
  mvn -q -B -f browser/pom.xml process-classes
  node browser/test/same.mjs target/long.txt target/a.txt
  test/original.sh target/a.txt target/b.txt target/c.txt target/d.txt # some minutes
fi
echo "All passed"
