#!/bin/bash
set -euo pipefail
cd ~/bhai-bon-apk-build/manual
export JAVA_HOME=~/jdk17
export PATH="$JAVA_HOME/bin:$PATH"
BT=~/android-sdk/build-tools/36.0.0
AJ=~/android-sdk/platforms/android-36/android.jar
SRC=~/workspace/your_files/bhai-bon-electronics-and-furniture/bhai-bon-electronics-and-furniture.html

cp "$SRC" assets/index.html
echo "index.html bytes: $(wc -c < assets/index.html)"

rm -rf classes dex-out gen compiled.zip app-unsigned.apk app-aligned.apk Bhai-Bon-Electronics-And-Furniture.apk Bhai-Bon-Electronics-And-Furniture.apk.idsig
mkdir -p classes dex-out gen

"$BT/aapt2" compile --dir res -o compiled.zip
"$BT/aapt2" link -o app-unsigned.apk -I "$AJ" --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 36 --auto-add-overlay --java gen -R compiled.zip

javac --release 8 -cp "$AJ" -d classes java/com/bhaibon/electronics/MainActivity.java
"$BT/d8" --lib "$AJ" --output dex-out classes/com/bhaibon/electronics/MainActivity.class classes/com/bhaibon/electronics/'MainActivity$1.class' classes/com/bhaibon/electronics/'MainActivity$2.class'

python3 - <<'PY'
import zipfile
with zipfile.ZipFile('app-unsigned.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write('assets/index.html', 'assets/index.html')
    z.write('dex-out/classes.dex', 'classes.dex')
print("added assets/index.html and classes.dex")
PY

"$BT/zipalign" -f 4 app-unsigned.apk app-aligned.apk
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --ks-key-alias bhaibon --out Bhai-Bon-Electronics-And-Furniture.apk app-aligned.apk

cp Bhai-Bon-Electronics-And-Furniture.apk ~/workspace/your_files/bhai-bon-apk/Bhai-Bon-Electronics-And-Furniture.apk
echo "=== final ==="
ls -lh Bhai-Bon-Electronics-And-Furniture.apk ~/workspace/your_files/bhai-bon-apk/Bhai-Bon-Electronics-And-Furniture.apk
"$BT/aapt2" dump badging Bhai-Bon-Electronics-And-Furniture.apk | head -12
"$BT/apksigner" verify -v Bhai-Bon-Electronics-And-Furniture.apk
unzip -l Bhai-Bon-Electronics-And-Furniture.apk | grep -E "assets/index.html|classes.dex|AndroidManifest"
