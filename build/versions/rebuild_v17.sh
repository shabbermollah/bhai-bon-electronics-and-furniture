#!/bin/bash
# v17: Android 6.0+ install support - min SDK 23, target SDK 34, versionCode 17 / versionName 1.17, v1+v2+v3 signing, same debug keystore. MainActivity adds the deprecated shouldOverrideUrlLoading(WebView, String) override so Android 6 (API 23) gets the same URL handling as API 24+; MediaStore.Downloads/RELATIVE_PATH stays behind SDK_INT >= Q with FileOutputStream fallback; share uses MediaStore.Files content URI on API < 29. Web content is the exported v17 artifact HTML (Serial Number column, back-button pushState handling, lag fixes).
# (v13 shipped with NO versionCode at all), target SDK lowered 36 -> 34, and
# v1 signing enabled alongside v2+v3 so old Android accepts the update.
# Web content is the exported v15 artifact HTML (Backup Share + Invoice);
# MainActivity.java adds the native shareBackup/shareFile bridge on top of v13/v14.
set -e
cd ~/bhai-bon-apk-build/manual
export JAVA_HOME=~/jdk17
export PATH="$JAVA_HOME/bin:$PATH"
BT=~/android-sdk/build-tools/34.0.0
AJ=~/android-sdk/platforms/android-34/android.jar
SRC=~/workspace/your_files/bhai-bon-electronics-and-furniture/bhai-bon-electronics-and-furniture.html

cp "$SRC" assets/index.html
echo "index.html bytes: $(wc -c < assets/index.html)"

rm -rf classes dex-out gen compiled.zip app-unsigned.apk app-aligned.apk Bhai-Bon-Electronics-And-Furniture.apk Bhai-Bon-Electronics-And-Furniture.apk.idsig
mkdir -p classes dex-out gen

"$BT/aapt2" compile --dir res -o compiled.zip
"$BT/aapt2" link -o app-unsigned.apk -I "$AJ" --manifest AndroidManifest.xml --min-sdk-version 23 --target-sdk-version 34 --version-code 17 --version-name 1.17 --auto-add-overlay --java gen -R compiled.zip

javac -encoding UTF-8 --release 8 -cp "$AJ" -d classes java/com/bhaibon/electronics/MainActivity.java
# d8 every compiled class (MainActivity + anonymous classes + BlobBridge nested class)
"$BT/d8" --lib "$AJ" --output dex-out $(find classes -name '*.class')

python3 - <<'PY'
import zipfile
with zipfile.ZipFile('app-unsigned.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write('assets/index.html', 'assets/index.html')
    z.write('dex-out/classes.dex', 'classes.dex')
print("added assets/index.html and classes.dex")
PY

"$BT/zipalign" -f 4 app-unsigned.apk app-aligned.apk
"$BT/apksigner" sign --v1-signing-enabled true --v2-signing-enabled true --ks debug.keystore --ks-pass pass:android --key-pass pass:android --ks-key-alias bhaibon --out Bhai-Bon-Electronics-And-Furniture.apk app-aligned.apk

cp Bhai-Bon-Electronics-And-Furniture.apk ~/workspace/your_files/bhai-bon-apk/Bhai-Bon-Electronics-And-Furniture.apk
echo "=== final ==="
ls -lh Bhai-Bon-Electronics-And-Furniture.apk ~/workspace/your_files/bhai-bon-apk/Bhai-Bon-Electronics-And-Furniture.apk
"$BT/aapt2" dump badging Bhai-Bon-Electronics-And-Furniture.apk > /tmp/badging.txt
head -n 12 /tmp/badging.txt
"$BT/apksigner" verify -v Bhai-Bon-Electronics-And-Furniture.apk
unzip -l Bhai-Bon-Electronics-And-Furniture.apk | grep -E "assets/index.html|classes.dex|AndroidManifest"
