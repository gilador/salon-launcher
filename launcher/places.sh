#!/bin/bash
# Checks the drawings in docs/places as the TV will, and writes the list it reads. Run after every change there
set -euo pipefail
cd "$(dirname "$0")"

source ./env.sh
OUT=build/places

rm -rf "$OUT"
mkdir -p "$OUT"
S=src/il/home/salon
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:all,-options -cp "$PLATFORM" -d "$OUT" \
  "$S"/{M,Words,Rules,World,Light,Json,Cities,Tour,Atlas,Op,Machine,Sheet,Shelf}.java test/il/home/salon/Publish.java
"$JAVA_HOME/bin/java" -cp "$OUT:$PLATFORM" il.home.salon.Publish ../docs/places
