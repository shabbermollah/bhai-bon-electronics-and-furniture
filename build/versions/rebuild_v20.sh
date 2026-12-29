#!/bin/bash
# v20: chooser rewrite - only explicit image/* inputs get image/* chooser; every other case (incl. empty accept types from the web fix that removed the import input accept filter) gets ACTION_OPEN_DOCUMENT with type */* + EXTRA_MIME_TYPES [application/json, text/plain, application/octet-stream] so BOTH .txt and .json backup files show; pic inputs still image/*. Version 20/1.20, minSdk 24 (proven to install on this phone), target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML (import input at body level, no accept filter, Serial Number, back handling, Backup Share, Invoice).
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
"$BT/aapt2" link -o app-unsigned.apk -I "$AJ" --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 34 --version-code 20 --version-name 1.20 --auto-add-overlay --java gen -R compiled.zip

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
