#!/bin/sh
# Build and run the terrain editor (Java 8 or newer, Linux or macOS).
# Dependencies are downloaded once from Maven Central into lib/ and verified by checksum:
# LWJGL 2.9.3 (BSD-3-Clause) and slick2d-core 1.0.2 (BSD-3-Clause, texture loading).
#
#   ./run.sh                   free editing
#   ./run.sh --demo            scripted session: sculpts a mountain range
#   ./run.sh --demo --capture=N  render N frames at a fixed 30 fps into capture/
set -e
cd "$(dirname "$0")"

MAVEN=https://repo1.maven.org/maven2
fetch() { # path-in-maven sha1
    jar="lib/$(basename "$1")"
    if [ ! -f "$jar" ]; then
        mkdir -p lib
        curl -sSfL -o "$jar" "$MAVEN/$1"
    fi
    echo "$2  $jar" | sha1sum -c --quiet
}

LWJGL=org/lwjgl/lwjgl
fetch $LWJGL/lwjgl/2.9.3/lwjgl-2.9.3.jar                3df168ac74e4a8c96562cdff24ad352e255bf89c
fetch $LWJGL/lwjgl_util/2.9.3/lwjgl_util-2.9.3.jar      751f06b62424da056954c67288fd5c494431e350
fetch org/slick2d/slick2d-core/1.0.2/slick2d-core-1.0.2.jar 54cb2b405b62aa4bebbfb7b61a830ee1c9852798

case "$(uname -s)" in
    Darwin) natives=natives-osx;   sha=6686cf6ddaa20b4290aa6599a09bc0d17369be05 ;;
    *)      natives=natives-linux; sha=b1eafe80093381c56415731e1d64279e6140bcd0 ;;
esac
fetch $LWJGL/lwjgl-platform/2.9.3/lwjgl-platform-2.9.3-$natives.jar $sha
if [ ! -d lib/natives ]; then
    mkdir -p lib/natives
    (cd lib/natives && unzip -q -o "../lwjgl-platform-2.9.3-$natives.jar" -x 'META-INF/*')
fi

rm -rf build
mkdir -p build
javac -encoding Cp1252 -nowarn -d build -cp 'lib/*' $(find src -name '*.java')
# Shaders (in src/) and models and textures (in res/) are loaded from the class path.
exec java -Djava.library.path=lib/natives -cp 'build:src:.:lib/*' main.MainLoop "$@"
