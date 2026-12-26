#!/bin/bash
# Compares the simulation with Blackout's own program, whole: every legacy file but two, the real LWJGL and Slick, a window with OpenGL.
# Arguments: traces made by pc.Trace. Needs Xvfb with software OpenGL.
# JAVA_OPTIONS="-Dlight=1 -Dshots=100,200 -DshotsTo=/some/folder" also saves pictures, with one of the game's light settings.
set -euo pipefail
cd "$(dirname "$0")/.."
here=$PWD
legacy=$here/../legacy
out=${OUT:-$here/target/original}
jars=$legacy/libs/lwjgl.jar:$legacy/libs/lwjgl_util.jar:$legacy/libs/slick.jar:$legacy/libs/jinput.jar
rm -rf "$out"
mkdir -p "$out"
# Loader.java and nothing else is replaced: loadSongWAV does not compile as decompiled. From the simulation: the seeds, the clock, the hash.
javac -nowarn --release 17 -encoding UTF-8 -cp "$jars" -d "$out" \
  $(find ../legacy -name '*.java' ! -path ../legacy/Game/Loader.java) $(find test/original -name '*.java') \
  game/Entity/{Random,System}.java sim/pc/Clock.java sim/Entity/{Peek,MoreShips,Ahead}.java 2> >(grep -v '^Note:' >&2)
failed=0
pids=()
for trace in "$@"; do
  run=$(mktemp -d "$out/run.XXXX")
  (
    cd "$run" # the program writes its high score file where it runs
    # -displayfd lets the server pick a free number itself.
    Xvfb -displayfd 3 -screen 0 1920x1080x24 +extension GLX +extension RANDR 3> display 2> xvfb.log &
    screen=$!
    until [ -s display ]; do sleep 0.1; done
    result=0
    LP_NUM_THREADS=2 vblank_mode=0 DISPLAY=:$(cat display) timeout -s KILL "${LIMIT:-90}" java ${JAVA_OPTIONS:-} -Djava.library.path="$legacy/libs/linux" -cp "$out:$jars:$legacy" \
      ref.Original "$here/$trace" > log 2>&1 || result=$?
    kill $screen
    tail -${LINES_SHOWN:-3} log
    exit $result
  ) &
  pids+=($!)
done
for pid in "${pids[@]}"; do wait "$pid" || failed=1; done
exit $failed
