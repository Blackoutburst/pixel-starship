#!/bin/bash
# Builds the page where a bot plays Extra: the folder pc-bot/, next to bot/ in the site that web/pom.xml builds (that one first).
#   build.sh [--no-music] [the site's folder, web/target/pixel-starship when left out]
# --no-music leaves out song/extra.mp3; the sound effects stay. Needs JDK 17 and Maven, as the rest.
set -euo pipefail
music=yes
if [ "${1:-}" = --no-music ]; then music=no; shift; fi
case "${1:-}" in -*) echo "Unknown option $1" >&2; exit 1;; esac
[ -z "${1:-}" ] || set -- "$(realpath -m "$1")"
cd "$(dirname "$0")"
site=$(realpath -m "${1:-../../web/target/pixel-starship}")
out=../target/page
# The pictures Extra shows. The rest of legacy/res belongs to the menu, the computer player and the other light settings.
pictures="background backship backshipCursor backshipLazer asteroid power goldPower ultimatePower powerDown shieldItem goldShield ultimateShield point xPoint
  machinegun shotgun sniper player shield lazer projectile particle warning"
if grep -q "int LIGHT = MEDIUM;" java/pc/page/Main.java; then pictures="$pictures light2"; else pictures="$pictures light"; fi
# The page uses the timer, the numbers and the style sheet of the existing bot page.
for shared in js/ticks.js bot/style.css bot/js/panel.js bot/js/directions.js; do
  [ -s "$site/$shared" ] || { echo "Build the site first: mvn -f web/pom.xml package ($site/$shared is missing)" >&2; exit 1; }
done
../build.sh
rm -rf "$out"
mkdir -p "$out/classes"
# The rules are the very classes of the simulation. On top come a few stand-ins that draw and make sound instead of doing nothing, and the
# legacy Quads.java, as it is, and the trained bot's own files (../rl).
cp -r ../target/classes/. "$out/classes/"
version=$(sed -n 's:.*<teavm.version>\(.*\)</teavm.version>.*:\1:p' pom.xml)
mvn -q -B -f pom.xml dependency:copy-dependencies -DincludeScope=provided -DoutputDirectory="$PWD/$out/lib"
javac -nowarn --release 17 -encoding UTF-8 -cp "$out/classes:$out/lib/teavm-jso-$version.jar" -d "$out/classes" \
  ../../legacy/Graphics/Quads.java $(find ../rl/bot ../rl/game java -name '*.java')
mvn -q -B -f pom.xml process-classes
page=$site/pc-bot
rm -rf "$page"
mkdir -p "$page/res"
cp -r site/. "$page/"
if [ $music = no ]; then
  rm "$page/song/extra.mp3"
  sed -i "s/^export const MUSIC = .*/export const MUSIC = null;/" "$page/js/music.js"
fi
cp "$out/wasm/game.wasm" "$out/wasm/wasm-gc-module-runtime.min.js" "$page/js/"
java build/FontPicture.java ../../legacy/res/font.ttf "$page/res/font.png" "$page/res/font.json"
for picture in $pictures; do cp "../../legacy/res/$picture.png" "$page/res/"; done
echo "$page"
