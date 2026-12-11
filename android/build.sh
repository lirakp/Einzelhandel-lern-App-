#!/bin/bash
# Baut die Android-App ohne Gradle: aapt -> javac -> dx -> zipalign -> apksigner
#
# Voraussetzungen (Ubuntu/Debian):
#   sudo apt-get install android-sdk-platform-23 aapt zipalign apksigner dalvik-exchange default-jdk python3
#
# Signieren: Lege deinen Schlüssel als android/gilde.keystore ab (wird nie committet)
# oder setze KEYSTORE, KS_PASS und KS_ALIAS. Ohne Schlüssel wird ein neuer erzeugt;
# Updates über eine mit anderem Schlüssel signierte App sind dann nicht möglich.
set -e
cd "$(dirname "$0")"
SDKJAR=${SDKJAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
KEYSTORE=${KEYSTORE:-gilde.keystore}
KS_PASS=${KS_PASS:-gilde123}
KS_ALIAS=${KS_ALIAS:-gilde}
OUT=${OUT:-../apk/Gilde-der-Haendler.apk}

python3 patch.py
OBJ=$(mktemp -d)
mkdir -p gen bin
aapt package -f -m -J gen -M AndroidManifest.xml -S res -I "$SDKJAR"
javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$SDKJAR" -d "$OBJ" src/de/gilde/haendler/*.java gen/de/gilde/haendler/R.java
dalvik-exchange --dex --output=bin/classes.dex "$OBJ"
aapt package -f -0 arsc -M AndroidManifest.xml -S res -A assets -I "$SDKJAR" -F bin/unsigned.apk
cd bin
aapt add unsigned.apk classes.dex
cd ..
zipalign -p -f 4 bin/unsigned.apk bin/aligned.apk
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -alias "$KS_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -dname "CN=Gilde der Haendler"
fi
apksigner sign --ks "$KEYSTORE" --ks-key-alias "$KS_ALIAS" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --out "$OUT" bin/aligned.apk
apksigner verify "$OUT"
aapt dump badging "$OUT" | head -1
ls -la "$OUT"
