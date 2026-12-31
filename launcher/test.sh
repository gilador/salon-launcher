#!/bin/bash
# Runs the plain-Java tests; no device and no libraries
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
PLATFORM=/opt/homebrew/share/android-commandlinetools/platforms/android-28/android.jar
OUT=build/test

rm -rf "$OUT"
mkdir -p "$OUT"
S=src/il/home/salon
# android.jar is only there so Weather links; its methods are empty stubs
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:all,-options -cp "$PLATFORM" -d "$OUT" \
  "$S"/{M,Rules,World,Light,Json,Weather,Cities,RowStore,Ports,Ui,Guard}.java test/il/home/salon/*.java
"$JAVA_HOME/bin/java" -cp "$OUT:$PLATFORM" il.home.salon.All
