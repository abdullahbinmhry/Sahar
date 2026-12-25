#!/bin/bash
set -eu
cd "$(dirname "$0")"
B="${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
J="$ANDROID_HOME/platforms/android-35/android.jar"
O=$(mktemp -d)
trap 'rm -rf "$O"' EXIT
mkdir "$O/classes"
"$B/aapt2" compile --dir res -o "$O/r.zip"
"$B/aapt2" link -0 mp3 -A assets -I "$J" --manifest AndroidManifest.xml -o "$O/base.apk" "$O/r.zip"
java com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J:$B/core-lambda-stubs.jar" -cp lib/adhan.jar -d "$O/classes" src/*.java
"$B/d8" --min-api 26 --lib "$J" --output "$O" "$O"/classes/app/injaz/musahar/*.class lib/adhan.jar
python3 -c 'import sys,zipfile;z=zipfile.ZipFile(sys.argv[1]+"/base.apk","a");z.write(sys.argv[1]+"/classes.dex","classes.dex");z.close()' "$O"
"$B/zipalign" -f 4 "$O/base.apk" "$O/aligned.apk"
K="${DEBUG_KEY:-$HOME/.android/musahar-debug.jks}"
mkdir -p "$(dirname "$K")"
if [ ! -f "$K" ]; then keytool -genkeypair -keystore "$K" -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname "CN=Musahar Test"; fi
"$B/apksigner" sign --ks "$K" --ks-pass pass:android --out Musahar.apk "$O/aligned.apk"
"$B/apksigner" verify --verbose Musahar.apk
