set -e
export PATH="$PWD/android-15:$PATH"
mkdir -p classes dex
java -jar ecj.jar -proc:none -1.8 -classpath android-35/android.jar -d classes src/Main.java
d8 --min-api 26 --lib android-35/android.jar --output dex classes/app/focus/bsearch/*.class
aapt package -f -M src/AndroidManifest.xml -S src/res -A src/assets -I android-35/android.jar -F raw.apk
zip -j raw.apk dex/classes.dex
zipalign -f 4 raw.apk aligned.apk
apksigner sign --ks "${ANDROID_KEYSTORE:?Set ANDROID_KEYSTORE to your own local keystore}" --out ZhiSou.apk aligned.apk
apksigner verify --verbose ZhiSou.apk
aapt dump badging ZhiSou.apk | head
