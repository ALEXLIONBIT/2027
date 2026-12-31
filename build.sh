#!/bin/sh
set -e
cd "$(dirname "$0")"
SDK=${ANDROID_HOME:-$HOME/Android/Sdk}
BT=$SDK/build-tools/35.0.0
JAR=$SDK/platforms/android-35/android.jar
KS=${KEYSTORE:-$HOME/.android/debug.keystore}
mkdir -p build/classes build/dex
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey -keyalg RSA -validity 10000 -dname "CN=Android Debug"
"$BT/aapt2" link -o build/base.apk --manifest AndroidManifest.xml -I "$JAR"
javac --release 17 -cp "$JAR" -d build/classes src/it/ale/felice2027/*.java
"$BT/d8" --min-api 24 --lib "$JAR" --output build/dex build/classes/it/ale/felice2027/*.class
(cd build/dex && zip -q ../base.apk classes.dex)
"$BT/zipalign" -f 4 build/base.apk build/aligned.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --out build/felice2027.apk build/aligned.apk
echo "APK: build/felice2027.apk"
