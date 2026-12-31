# Sourced by build.sh and test.sh: finds Java and the Android SDK
# Sets JAVA_HOME, ANDROID_SDK and PLATFORM. Your own JAVA_HOME and ANDROID_HOME are tried first

first_with() { # first_with <file> <folder>...: prints the first folder that has the file
  local file="$1" d
  shift
  for d in "$@"; do
    if [ -n "$d" ] && [ -e "$d/$file" ]; then
      echo "$d"
      return 0
    fi
  done
  return 1
}

JAVA_HOME="$(first_with bin/javac "${JAVA_HOME:-}" \
  /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  "$(/usr/libexec/java_home -v 17 2>/dev/null || true)" \
  /usr/lib/jvm/java-17-openjdk* /usr/lib/jvm/java-17-*)" \
  || { echo "missing: a Java 17 JDK. Install one or set JAVA_HOME" >&2; exit 1; }

ANDROID_SDK="$(first_with platforms/android-28/android.jar "${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" \
  /opt/homebrew/share/android-commandlinetools /usr/local/share/android-commandlinetools \
  "$HOME/Library/Android/sdk" "$HOME/Android/Sdk")" \
  || { echo "missing: an Android SDK with platforms;android-28. Install it or set ANDROID_HOME" >&2; exit 1; }

PLATFORM="$ANDROID_SDK/platforms/android-28/android.jar"
export JAVA_HOME ANDROID_SDK
export PATH="$JAVA_HOME/bin:$PATH"
