#!/bin/sh
set -e
cd "$(dirname "$0")"
SDK=${ANDROID_HOME:-$HOME/Android/Sdk}
BT=$SDK/build-tools/35.0.0
JAR=$SDK/platforms/android-35/android.jar
KS=${KEYSTORE:-$HOME/.android/debug.keystore}
OUT=$(mktemp -d) # cartella pulita a ogni build, niente classi vecchie
mkdir -p build "$OUT/gen" "$OUT/classes" "$OUT/dex"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey -keyalg RSA -validity 10000 -dname "CN=Android Debug"
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" --manifest AndroidManifest.xml -I "$JAR" --java "$OUT/gen" "$OUT/res.zip"
javac --release 17 -cp "$JAR" -d "$OUT/classes" src/it/ale/felice2027/*.java "$OUT/gen/it/ale/felice2027/R.java"
"$BT/d8" --min-api 26 --lib "$JAR" --output "$OUT/dex" "$OUT"/classes/it/ale/felice2027/*.class
(cd "$OUT/dex" && zip -q ../base.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/base.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --out build/felice2027.apk "$OUT/aligned.apk"
echo "APK: build/felice2027.apk"
