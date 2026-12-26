#!/bin/bash
# Builds the PC game without a window into pc/target/classes. Needs only JDK 17.
#
# The rules are the files in ../legacy themselves, compiled as they are: nothing is copied or changed. Left out are the files that need a window,
# sound or a disk; game/ has small stand-ins for those and for the libraries (LWJGL, Slick).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf target/classes
mkdir -p target/classes
sources() {
  find ../legacy -name '*.java' ! -path ../legacy/Start.java ! -path '../legacy/Display/*' \
    ! -path ../legacy/Game/Init.java ! -path ../legacy/Game/Update.java ! -path ../legacy/Game/HighScore.java ! -path ../legacy/Game/Loader.java \
    ! -path ../legacy/Game/PlaySong.java ! -path ../legacy/Game/PlaySound.java \
    ! -path ../legacy/Graphics/Quads.java ! -path ../legacy/Graphics/LightManager.java \
    ! -path ../legacy/Graphics/Light.java ! -path ../legacy/Entity/MyButton.java
  find game sim -name '*.java'
}
javac -nowarn --release 17 -encoding UTF-8 -d target/classes $(sources) 2> >(grep -v '^Note:' >&2)
test -s target/classes/pc/ExtraGame.class
