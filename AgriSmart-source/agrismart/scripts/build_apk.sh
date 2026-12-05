#!/bin/bash
# Build AgriSmart APK without Gradle:
# javac -> d8 -> aapt2 -> zipalign -> apksigner
# Env requis :
#   ANDROID_BUILD_TOOLS : dossier build-tools 34+ (aapt2, d8, zipalign, apksigner)
#   ANDROID_PLATFORM_JAR : chemin vers android.jar (platform android-34)
#   JDK : JDK 17+ (javac)
set -e
: "${ANDROID_BUILD_TOOLS:?Variable ANDROID_BUILD_TOOLS manquante}"
: "${ANDROID_PLATFORM_JAR:?Variable ANDROID_PLATFORM_JAR manquante}"
: "${JDK:=}"

PROJ="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
OUT="$PROJ/dist"
mkdir -p "$OUT"

echo "== 1. javac =="
"${JDK:+$JDK/bin/}javac" --release 11 -classpath "$ANDROID_PLATFORM_JAR" \
    -d "$BUILD/classes" "$PROJ"/app-android/java/com/agrismart/app/*.java

echo "== 2. d8 =="
"$ANDROID_BUILD_TOOLS/d8" --release --min-api 24 --lib "$ANDROID_PLATFORM_JAR" \
    --output "$BUILD" $(find "$BUILD/classes" -name "*.class")

echo "== 3. aapt2 =="
"$ANDROID_BUILD_TOOLS/aapt2" compile --dir "$PROJ/app-android/res" -o "$BUILD/res.zip"
"$ANDROID_BUILD_TOOLS/aapt2" link -o "$BUILD/base.apk" \
    -I "$ANDROID_PLATFORM_JAR" \
    --manifest "$PROJ/app-android/AndroidManifest.xml" \
    -A "$PROJ/app-android/assets" --auto-add-overlay "$BUILD/res.zip"

echo "== 4. packaging =="
(cd "$BUILD" && zip -q base.apk classes.dex)
"$ANDROID_BUILD_TOOLS/zipalign" -f 4 "$BUILD/base.apk" "$BUILD/aligned.apk"

echo "== 5. signature =="
KS="${KEYSTORE:-$BUILD/agrismart.keystore}"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -alias agrismart \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "${KS_PASS:-agrismart2026}" -keypass "${KS_PASS:-agrismart2026}" \
    -dname "CN=AgriSmart, OU=Hackathon, O=Kajarnak Tech, L=Cotonou, C=BJ"
"$ANDROID_BUILD_TOOLS/apksigner" sign --ks "$KS" \
    --ks-pass "pass:${KS_PASS:-agrismart2026}" \
    --key-pass "pass:${KS_PASS:-agrismart2026}" \
    --out "$OUT/AgriSmart.apk" "$BUILD/aligned.apk"
"$ANDROID_BUILD_TOOLS/apksigner" verify "$OUT/AgriSmart.apk"
echo "OK -> $OUT/AgriSmart.apk"
