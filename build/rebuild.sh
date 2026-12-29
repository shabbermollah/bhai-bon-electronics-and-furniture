# v36: white-screen-after-Home resume fix - user reported Home -> Recents return leaves a white screen. Web fix (live artifact v38): RESUME FIX block bbHandleHidden/bbHandleResume/bbForceRepaint/bbVerifyVisibleScreen on visibilitychange/pagehide/pageshow/focus, 600ms debounce, wall-clock 5-min auto-logout preserved, 400ms watchdog, bb-resume-repaint CSS. Native fix in MainActivity: onPause (webView.onPause + pauseTimers), onResume (onResume + resumeTimers, GONE->VISIBLE toggle + invalidate, calls page bbHandleResume), onWindowFocusChanged repaint, plus last-resort reload only if the page DOM is gone (1500ms check, innerHTML check). Nothing else in MainActivity changed. Version 36/1.36, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v35: invoice footer fix + light-green invoice page - duplicate .inv-foot (Invoice No + Serial) removed from the bottom of the invoice (already shown at the top in .inv-meta), so only the thank-you note stays at the very bottom of the preview AND the downloaded standalone invoice .html; invoice page colour changed from amber to light green (paper #EAF7EE, green border #2E7D5B, green header, green Product Price bar with white text, light green Due box) per the user's later choice; invoice buttons stay amber. MainActivity unchanged. Version 35/1.35, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML (re-exported fresh after the light-green edit landed; first amber export was 148624 bytes md5 98be378f..., final light-green export 148615 bytes md5 0df7dd96...).
# v34: amber invoice colours - invoice paper light yellow (#FFF6DE) with amber border (#E89B1C), amber header line, amber Product Price bar, yellow Due box; downloaded standalone invoice .html uses same amber theme; desktop table-row Invoice button now amber (.row-invoice-btn, was white); modal Share button green -> amber (btn-amber), Download already amber; card Invoice button already amber (unchanged). MainActivity unchanged. Version 34/1.34, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v33: standard-English re-translation (70 Banglish replacements incl. Due (Baki) -> Due, Installment date: not set) + lag/crash fixes (splash watchdog, visible-layout-only render, try/catch row guards, lazy thumbnails, 720px pic compression). MainActivity unchanged. Version 33/1.33, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v31: Multiple Product Pic - 1 pic o add kora jabe, 1tar beshi o (multiple file input, add/remove thumbnails, N photos badge, viewer gallery, multi-pic invoice, old single productPic backward compatible via getProductPics). MainActivity unchanged (chooser already handles EXTRA_ALLOW_MULTIPLE + ClipData from v19). Version 31/1.31, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v28: REAL backup-download fix for Android 8 — saveBytesToDownloads API < 29 branch now verifies the written file on disk and registers it with MediaScannerConnection.scanFile() (success toast only after scan confirms), so the file appears in Downloads at once instead of being invisible until a restart; same scan+verify in writeShareableFile API < 29 branch. Version 28/1.28, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML (bottom Backup & Restore card: Save/Import buttons side by side, info text below).
# v27: backup download fix - backup links only intercept when AndroidBlob bridge exists, nativeBackupFallback clicks the real modal link on bridge/FileReader failure, saveFileGeneric uses off-screen anchor (not display:none). MainActivity unchanged (v20-v26 chooser kept). Version 27/1.27, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v25: topbar arrow/back button (appBackBtn) removed + new entries first (newest-first sort, unshift on save). MainActivity unchanged (v20-v24 chooser kept). Version 25/1.25, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v24: all app text in standard English (web UI + native toasts/chooser titles) and invoice thank-you moved to the start (once, after the header; footer now shows only Invoice No + Serial). MainActivity toasts translated to English; chooser/bridges/back handling unchanged. Version 24/1.24, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v23: card Invoice button boro + dan pashe amber (#E89B1C, 54px) ar menubar theke Activity Log item sorano (Log page nije thik ache, profile menu + History button diye khole). MainActivity unchanged (v20-v22 chooser kept). Version 23/1.23, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
# v23: splash screen - full-screen green overlay with big logo + shop name, 2.5s progress bar, fade/scale out to login/setup, tap-to-skip, 400ms reduced-motion. MainActivity unchanged (v20/v21 chooser kept). Version 23/1.23, minSdk 24, target SDK 34, same debug keystore, v1+v2+v3 signing. Web content is the latest exported artifact HTML.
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
"$BT/aapt2" link -o app-unsigned.apk -I "$AJ" --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 34 --version-code 36 --version-name 1.36 --auto-add-overlay --java gen -R compiled.zip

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
