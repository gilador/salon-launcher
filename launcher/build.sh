#!/bin/bash
# Builds build/salon.apk, or with "debug" build/salon-debug.apk (test extras and statistics)
# Uses the bare SDK tools; no Gradle, nothing downloaded
set -euo pipefail
cd "$(dirname "$0")"

case "${1:-}" in
  "") DEBUG=false; APK=build/salon.apk ;;
  debug) DEBUG=true; APK=build/salon-debug.apk ;;
  *) echo "usage: $0 [debug]" >&2; exit 2 ;;
esac

export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export ANDROID_SDK=/opt/homebrew/share/android-commandlinetools
export PATH="$JAVA_HOME/bin:$PATH"
TOOLS="$ANDROID_SDK/build-tools/34.0.0"
PLATFORM="$ANDROID_SDK/platforms/android-28/android.jar"

for f in "$JAVA_HOME/bin/javac" "$PLATFORM" "$TOOLS/aapt2" "$TOOLS/d8" "$TOOLS/zipalign" "$TOOLS/apksigner"; do
  [ -e "$f" ] || { echo "missing: $f" >&2; exit 1; }
done

WORK=build/work
rm -rf "$WORK" "$APK" "$APK.idsig"
mkdir -p "$WORK/classes" "$WORK/dex" "$WORK/gen"

# a constant, so the compiler drops the debug code from the ordinary build
cat > "$WORK/gen/Flags.java" <<EOF
package il.home.salon;

final class Flags {
    static final boolean DEBUG = $DEBUG;

    private Flags() {}
}
EOF

"$TOOLS/aapt2" compile --dir res -o "$WORK/res.zip"
"$TOOLS/aapt2" link -I "$PLATFORM" --manifest AndroidManifest.xml \
  --min-sdk-version 28 --target-sdk-version 28 -o "$WORK/raw.apk" "$WORK/res.zip"

javac -encoding UTF-8 -source 8 -target 8 -Xlint:all,-options \
  -bootclasspath "$PLATFORM" -d "$WORK/classes" src/il/home/salon/*.java "$WORK/gen/Flags.java"
jar cf "$WORK/classes.jar" -C "$WORK/classes" .
"$TOOLS/d8" --release --min-api 28 --lib "$PLATFORM" --output "$WORK/dex" "$WORK/classes.jar"

(cd "$WORK/dex" && zip -q ../raw.apk classes.dex)
"$TOOLS/zipalign" -f -p 4 "$WORK/raw.apk" "$APK"

if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias debug \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Debug" 2>/dev/null
fi
"$TOOLS/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias debug --v2-signing-enabled true "$APK"
"$TOOLS/apksigner" verify --verbose "$APK" | head -4
"$TOOLS/zipalign" -c -p 4 "$APK"
ls -l "$APK"
