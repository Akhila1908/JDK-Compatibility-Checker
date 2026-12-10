#!/usr/bin/env bash
# Runs the API change checker on two real, public library versions (Gson 2.8.9 and 2.10.1 from
# Maven Central) and on a small sample application compiled against the old one.
# Downloads go to ./work (gitignored); reports go to ./work/reports.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

OLD_V=2.8.9
NEW_V=2.10.1
BASE=https://repo1.maven.org/maven2/com/google/code/gson/gson
WORK=work
OLD_JAR="$WORK/gson-$OLD_V.jar"
NEW_JAR="$WORK/gson-$NEW_V.jar"
TOOL=apidiff/target/api-change-checker.jar

if [ -n "${JAVA_HOME:-}" ]; then
  BIN="$JAVA_HOME/bin/"
else
  BIN=""
fi

mkdir -p "$WORK/reports"

fetch() {
  local version="$1" target="$2"
  if [ ! -s "$target" ]; then
    echo "Downloading gson-$version.jar"
    curl -fsSL -o "$target" "$BASE/$version/gson-$version.jar"
  fi
  if [ ! -s "$target" ]; then
    echo "download failed or empty: $target" >&2
    exit 1
  fi
}
fetch "$OLD_V" "$OLD_JAR"
fetch "$NEW_V" "$NEW_JAR"

if [ ! -f "$TOOL" ]; then
  echo "Building the tool"
  ./mvnw -B -q -pl apidiff -am -DskipTests package
fi

echo
echo "=== diff: Gson $OLD_V -> $NEW_V ==="
"${BIN}java" -jar "$TOOL" diff --old "$OLD_JAR" --new "$NEW_JAR" --out "$WORK/reports"

echo
echo "=== compile the sample application against Gson $OLD_V ==="
rm -rf "$WORK/gson-app-classes"
mkdir -p "$WORK/gson-app-classes"
"${BIN}javac" --release 11 -Xlint:-options -nowarn -cp "$OLD_JAR" -d "$WORK/gson-app-classes" \
  apidiff/samples/gson-app/sample/Main.java
"${BIN}jar" --create --file "$WORK/gson-app.jar" -C "$WORK/gson-app-classes" .

echo
echo "=== usage: which of those changes does the sample application use? ==="
"${BIN}java" -jar "$TOOL" usage --old "$OLD_JAR" --new "$NEW_JAR" --app "$WORK/gson-app.jar" \
  --out "$WORK/reports"

echo
echo "=== run the sample against the old and the new Gson ==="
echo "--- Gson $OLD_V"
"${BIN}java" -cp "$WORK/gson-app.jar:$OLD_JAR" sample.Main
echo "--- Gson $NEW_V"
"${BIN}java" -cp "$WORK/gson-app.jar:$NEW_JAR" sample.Main

echo
echo "Reports written to $WORK/reports:"
ls "$WORK/reports"
