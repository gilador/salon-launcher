#!/bin/bash
# Runs the plain-Java tests; no device and no libraries
set -euo pipefail
cd "$(dirname "$0")"

source ./env.sh
OUT=build/test

rm -rf "$OUT"
mkdir -p "$OUT"
S=src/il/home/salon
# android.jar is only there so Weather links; its methods are empty stubs
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:all,-options -cp "$PLATFORM" -d "$OUT" \
  "$S"/{M,Words,Rules,World,Yard,Pets,Light,Json,Weather,Cities,Tour,Atlas,Op,Machine,Sheet,Shelf,Web,RowStore,Ports,Ui,Guard}.java test/il/home/salon/*.java
"$JAVA_HOME/bin/java" -cp "$OUT:$PLATFORM" il.home.salon.All
