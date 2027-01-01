#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export LC_ALL=C.UTF-8
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
tools="${BUILD_TOOLS:-$sdk/build-tools/35.0.0}"
android="${ANDROID_JAR:-$sdk/platforms/android-35/android.jar}"
test -f "$android" || { echo "Set ANDROID_HOME and install platform android-35"; exit 1; }
mkdir -p build
rm -rf build/classes build/dex build/libs
mkdir -p build/{classes,dex,libs}
python3 dependencies.py
java -jar build/cache/ecj.jar -encoding UTF-8 -proc:none -1.8 -classpath "$android:$(echo build/libs/*.jar | tr ' ' ':')" -d build/classes src/*.java
"$tools/d8" --min-api 26 --lib "$android" --output build/dex build/classes/app/focus/bsearch/*.class build/libs/*.jar
"$tools/aapt" package -f -M src/AndroidManifest.xml -S src/res -A src/assets -I "$android" -F build/raw.apk
zip -j build/raw.apk build/dex/classes*.dex
"$tools/zipalign" -f 4 build/raw.apk build/ZhiSou-1.4-unsigned.apk
