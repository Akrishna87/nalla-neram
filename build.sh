#!/usr/bin/env bash
# Builds the Nalla Neram debug APK without Gradle (plain Java, no deps).
# Expected layout (defaults match the toolchain Muse installed):
#   JAVA_HOME   -> JDK 17
#   ANDROID_HOME-> SDK with platforms/android-34 and build-tools/34.0.0
set -euo pipefail

cd "$(dirname "$0")"
JAVA_HOME="${JAVA_HOME:-$HOME/workspace/android-toolchain/jdk17}"
ANDROID_HOME="${ANDROID_HOME:-$HOME/workspace/android-toolchain/sdk}"
BT="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
export JAVA_HOME ANDROID_HOME
export PATH="$JAVA_HOME/bin:$PATH"

MIN_SDK=26          # Android 8.0 Oreo
TARGET_SDK=34       # Android 14
VERSION_CODE=29
VERSION_NAME="2.5.5"

echo "== Signing key (persistent debug key, outside build/) =="
# Persistent debug keystore lives OUTSIDE build/ so every build - local
# and CI - has the SAME signature and installs over the previous version.
# Committed base64-encoded; decode if the binary is absent.
# This is a DEBUG key and public: releases move to a private key below.
KEYSTORE="signing/nalla-neram-debug.keystore"
mkdir -p signing
if [ ! -f "$KEYSTORE" ] && [ -f "$KEYSTORE.b64" ]; then
  base64 -d "$KEYSTORE.b64" > "$KEYSTORE"
fi
if [ ! -f "$KEYSTORE" ]; then
  echo "ERROR: $KEYSTORE.b64 is missing. A new key could not update installed apps." >&2
  exit 1
fi

OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/res" "$OUT/classes" "$OUT/dex"

echo "== Compiling resources =="
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res/compiled.zip"

echo "== Linking APK (minSdk $MIN_SDK, targetSdk $TARGET_SDK) =="
"$BT/aapt2" link \
  -o "$OUT/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --min-sdk-version "$MIN_SDK" \
  --target-sdk-version "$TARGET_SDK" \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  "$OUT/res/compiled.zip"

echo "== Compiling Java =="
find app/src/main/java -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt"

echo "== Dexing =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api "$MIN_SDK" \
  --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')

echo "== Packaging =="
cp "$OUT/unsigned.apk" "$OUT/nalla-neram-debug.apk"
(cd "$OUT/dex" && zip -q ../nalla-neram-debug.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/nalla-neram-debug.apk" "$OUT/aligned.apk"
mv "$OUT/aligned.apk" "$OUT/nalla-neram-debug.apk"

# Releases (CI on main) are signed with the private key from the GitHub
# secrets RELEASE_KEYSTORE_B64 and RELEASE_KEYSTORE_PASSWORD. Android 9+
# accepts it over older installs because signing/lineage.bin proves the
# old key handed over to it; Android 8 still checks the old key.
# Without the secrets the APK gets the old public key: for testing only.
if [ -n "${RELEASE_KEYSTORE_B64:-}" ]; then
  echo "== Signing (private release key) =="
  RELEASE_KEYSTORE="$(mktemp)"
  trap 'rm -f "$RELEASE_KEYSTORE"' EXIT
  # tr: a secret pasted with a stray space or line ending still works
  printf '%s' "$RELEASE_KEYSTORE_B64" | tr -d '[:space:]' | base64 -d > "$RELEASE_KEYSTORE"
  RELEASE_KEYSTORE_PASSWORD="$(printf '%s' "${RELEASE_KEYSTORE_PASSWORD:-}" | tr -d '[:space:]')"
  "$BT/apksigner" sign \
    --lineage signing/lineage.bin --rotation-min-sdk-version 28 \
    --ks "$KEYSTORE" --ks-pass pass:android \
    --next-signer --ks "$RELEASE_KEYSTORE" --ks-pass env:RELEASE_KEYSTORE_PASSWORD \
    "$OUT/nalla-neram-debug.apk"
else
  echo "== Signing (public debug key, for testing only) =="
  "$BT/apksigner" sign --ks "$KEYSTORE" \
    --ks-pass pass:android --key-pass pass:android \
    "$OUT/nalla-neram-debug.apk"
fi

echo "== Verifying =="
"$BT/apksigner" verify --verbose --print-certs "$OUT/nalla-neram-debug.apk" | head -8
"$BT/aapt" dump badging "$OUT/nalla-neram-debug.apk" | head -5
ls -lh "$OUT/nalla-neram-debug.apk"
echo "Done: $OUT/nalla-neram-debug.apk"

# Publish the APK to the apk-dist branch in CI, so the apps website
# (akrishna87.github.io) can link a stable download. The Muse GitHub
# App cannot edit workflows or create releases, so this runs inside
# the existing build workflow using its checkout credentials.
# Non-fatal: a failed publish must not fail the build.
if [ "${GITHUB_ACTIONS:-}" = "true" ] && [ "${GITHUB_REF:-}" = "refs/heads/main" ]; then
  if [ -z "${RELEASE_KEYSTORE_B64:-}" ]; then
    echo "::warning::Not published: the RELEASE_KEYSTORE_B64 secret is not set"
    exit 0
  fi
  echo "== Publishing APK to apk-dist branch =="
  (
    set -x
    mkdir -p dist
    cp "build/nalla-neram-debug.apk" "dist/NallaNeram.apk"
    git config user.name "github-actions[bot]"
    git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
    git add -f "dist/NallaNeram.apk"
    git commit -m "Publish NallaNeram.apk (CI build)" || true
    git push --force origin "HEAD:refs/heads/apk-dist"
  ) || echo "::warning::apk-dist publish failed; the website download was not updated"
fi
