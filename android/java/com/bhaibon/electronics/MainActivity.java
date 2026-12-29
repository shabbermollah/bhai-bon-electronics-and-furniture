package com.bhaibon.electronics;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final int STORAGE_PERMISSION_REQUEST = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new BlobBridge(), "AndroidBlob");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String url = uri.toString();
                // Keep the offline app inside the WebView; open outside links in a browser.
                if (url.startsWith("file:///android_asset/") || url.startsWith("about:blank")) {
                    return false;
                }
                // v13: blob: download taps are NOT handled here any more. The page's
                // Download buttons call AndroidBlob.saveBackup() directly, because
                // DownloadListener never fires for blob: URLs and shouldOverrideUrlLoading
                // does not reliably fire for <a download href="blob:..."> taps either.
                if (url.startsWith("data:")) {
                    saveDataUrl(url);
                    return true;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(intent);
                return true;
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Android 6 (API 23) calls this deprecated overload instead of the
                // WebResourceRequest one (API 24+). Same behaviour as above, so the
                // app keeps working on Android 6: asset pages stay inside the
                // WebView, data: URLs are saved, other links open outside.
                if (url == null) {
                    return false;
                }
                if (url.startsWith("file:///android_asset/") || url.startsWith("about:blank")) {
                    return false;
                }
                if (url.startsWith("data:")) {
                    saveDataUrl(url);
                    return true;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
                return true;
            }
        });

        // Android WebView does NOT download <a download href="blob:..."> links by itself,
        // and DownloadListener never fires for blob: URLs — so blob: is not handled here.
        // The page's Download buttons call AndroidBlob.saveBackup() directly instead.
        // Hand http(s) downloads to DownloadManager; data: URLs are saved directly.
        webView.setDownloadListener(new android.webkit.DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent,
                                        String contentDisposition, String mimetype,
                                        long contentLength) {
                if (url != null && url.startsWith("data:")) {
                    saveDataUrl(url);
                } else if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                    String filename = URLUtil.guessFileName(url, contentDisposition, mimetype);
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                    request.setMimeType(mimetype);
                    request.addRequestHeader("User-Agent", userAgent);
                    request.setTitle(filename);
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename);
                    DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    dm.enqueue(request);
                    showToast("Download started - check the Downloads folder");
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                // v20: rewrite — only an input that EXPLICITLY asks for images gets
                // the image/* chooser. Every other case (json/txt/text/plain/
                // application/json, extension strings, "*/*", or NO accept types
                // at all) gets the backup-file chooser. This matters because the
                // web fix removed the accept attribute from the backup import input
                // entirely, so getAcceptTypes() now returns an empty array for it —
                // the v19 logic fell through to image/* and no backup file showed.
                // ACTION_OPEN_DOCUMENT is used for backup files (better MIME
                // handling than ACTION_GET_CONTENT on Android 8), with
                // application/octet-stream included so file managers that map
                // .txt to an unknown MIME type still show the file. No path here
                // ever falls back to image/* unless the input asked for images.
                String[] acceptTypes = (params != null) ? params.getAcceptTypes() : null;
                boolean wantImage = false;
                if (acceptTypes != null) {
                    for (String t : acceptTypes) {
                        if (t == null) continue;
                        String low = t.toLowerCase().trim();
                        if (low.startsWith("image/") || low.equals("image/*")) {
                            wantImage = true;
                        }
                    }
                }
                String title;
                Intent intent;
                if (wantImage) {
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("image/*");
                    title = "Choose a photo";
                } else {
                    intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.putExtra(Intent.EXTRA_MIME_TYPES,
                            new String[]{"application/json", "text/plain",
                                    "application/octet-stream"});
                    title = "Choose a backup file";
                }
                if (params != null && params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE) {
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                }
                Intent chooser = Intent.createChooser(intent, title);
                startActivityForResult(chooser, FILE_CHOOSER_REQUEST);
                return true;
            }
        });

        // On Android 6-9 (API < 29) writing to the public Downloads folder needs
        // WRITE_EXTERNAL_STORAGE at runtime. On API 29+ MediaStore needs no permission.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        STORAGE_PERMISSION_REQUEST);
            }
        }

        if (savedInstanceState == null) {
            webView.loadUrl("file:///android_asset/index.html");
        }
    }

    /** Save a data: URL (data:application/json;base64,...) straight to Downloads. */
    private void saveDataUrl(String url) {
        try {
            int comma = url.indexOf(',');
            if (comma < 0) {
                showToast("Download failed - please use Share or Copy");
                return;
            }
            String header = url.substring(0, comma);
            String dataPart = url.substring(comma + 1);
            byte[] bytes;
            if (header.contains(";base64")) {
                bytes = Base64.decode(dataPart, Base64.DEFAULT);
            } else {
                bytes = Uri.decode(dataPart).getBytes("UTF-8");
            }
            String mime = "application/json";
            if (header.contains("text/plain")) {
                mime = "text/plain";
            }
            String filename = mime.equals("text/plain") ? "bhai-bon-backup.txt" : "bhai-bon-backup.json";
            saveBytesToDownloads(bytes, filename, mime);
        } catch (Exception e) {
            showToast("Download failed - please use Share or Copy");
        }
    }

    /** Write bytes into the public Downloads folder and tell the user.
     *  v28: on Android 6-9 (API < 29) the file is written with a plain
     *  FileOutputStream. That puts the bytes on disk, but the Downloads /
     *  Files app reads MediaStore — and a file written this way is NOT in
     *  MediaStore until a media scan runs (e.g. after a phone restart). So
     *  the old code showed the "Backup downloaded" toast while the file was
     *  invisible in Downloads — exactly the failure the user kept reporting.
     *  Now the written file is verified on disk first, then registered with
     *  MediaScannerConnection.scanFile() so it appears in Downloads at once,
     *  and the success toast is only shown after the scan confirms it.
     *  The API 29+ MediaStore-insert branch registers the file immediately
     *  by itself, so it needs no scan. */
    private void saveBytesToDownloads(byte[] bytes, String filename, String mimeType) {
        try {
            String safeName = sanitizeFilename(filename);
            String mime = (mimeType == null || mimeType.length() == 0) ? "application/json" : mimeType;
            File writtenFile = null; // API < 29 only: the file on disk, to verify + scan
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                values.put(MediaStore.Downloads.MIME_TYPE, mime);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                ContentResolver resolver = getContentResolver();
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    throw new Exception("MediaStore insert failed");
                }
                OutputStream out = resolver.openOutputStream(uri);
                try {
                    out.write(bytes);
                } finally {
                    if (out != null) out.close();
                }
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, safeName);
                FileOutputStream out = new FileOutputStream(file);
                try {
                    out.write(bytes);
                } finally {
                    out.close();
                }
                writtenFile = file;
            }
            final String name = safeName;
            if (writtenFile != null) {
                // Confirm the file is really on disk with the expected size
                // before telling the user it downloaded.
                if (!writtenFile.exists() || writtenFile.length() != bytes.length) {
                    throw new Exception("Written file missing or wrong size");
                }
                // Register the file with the media scanner so it shows in
                // Downloads immediately; toast only once the scan confirms it.
                MediaScannerConnection.scanFile(MainActivity.this,
                        new String[]{writtenFile.getAbsolutePath()},
                        new String[]{mime},
                        new MediaScannerConnection.OnScanCompletedListener() {
                            @Override
                            public void onScanCompleted(String path, Uri uri) {
                                showDownloadSuccess(name);
                            }
                        });
            } else {
                showDownloadSuccess(name);
            }
        } catch (final Exception e) {
            showDownloadFailed();
        }
    }

    /** Success toast for a saved backup/download file. */
    private void showDownloadSuccess(final String name) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this,
                        "Backup downloaded - check the Downloads folder: " + name,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Failure toast for a saved backup/download file. */
    private void showDownloadFailed() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this,
                        "Download failed - please use Share or Copy",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /** A filename must be one plain name — strip slashes/paths so MediaStore never fails. */
    private String sanitizeFilename(String filename) {
        if (filename == null) {
            return "bhai-bon-backup.json";
        }
        String name = filename.trim();
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1).trim();
        }
        int backslash = name.lastIndexOf('\\');
        if (backslash >= 0) {
            name = name.substring(backslash + 1).trim();
        }
        if (name.length() == 0) {
            name = "bhai-bon-backup.json";
        }
        return name;
    }

    private void showToast(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Bridge called directly from the Download buttons (v13): the page encodes the
     *  backup JSON to base64 itself and calls this, so saving never depends on the
     *  WebView's blob-download handling, DownloadListener or shouldOverrideUrlLoading.
     *  Runs on a WebView background thread — file I/O is fine there, toasts go via
     *  runOnUiThread inside saveBytesToDownloads/showToast. */
    private class BlobBridge {
        @JavascriptInterface
        public void saveBackup(String filename, String base64, String mimeType) {
            try {
                if (base64 == null || base64.length() == 0) {
                    showToast("Download failed - please use Share or Copy");
                    return;
                }
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                String name = (filename == null || filename.trim().length() == 0)
                        ? "bhai-bon-backup.json" : sanitizeFilename(filename);
                saveBytesToDownloads(bytes, name, mimeType);
            } catch (Exception e) {
                showToast("Download failed - please use Share or Copy");
            }
        }

        @JavascriptInterface
        public void onBackupData(String base64, String filename, String mimeType) {
            saveBackup(filename, base64, mimeType);
        }

        @JavascriptInterface
        public void onBackupError(String msg) {
            showToast("Download failed - please use Share or Copy");
        }

        /** Native share (v15): the page's Share buttons call this first if it exists.
         *  Writes the file to Downloads, gets a content:// URI for it (MediaStore on
         *  API 29+, MediaStore.Files registration on API < 29 — file:// URIs are
         *  blocked on API 24+), then opens the Android share sheet (ACTION_SEND)
         *  so the user can send it via WhatsApp / Drive / Gmail. The file also stays
         *  in Downloads, so even if the share sheet fails the file is not lost. */
        @JavascriptInterface
        public void shareBackup(String filename, String base64, String mimeType) {
            shareFile(filename, base64, mimeType);
        }

        @JavascriptInterface
        public void shareFile(String filename, String base64, String mimeType) {
            try {
                if (base64 == null || base64.length() == 0) {
                    showToast("Sharing failed - please save the file in Downloads");
                    return;
                }
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                String name = sanitizeFilename((filename == null || filename.trim().length() == 0)
                        ? "bhai-bon-backup.txt" : filename);
                String mime = (mimeType == null || mimeType.length() == 0) ? "text/plain" : mimeType;
                Uri uri = writeShareableFile(bytes, name, mime);
                if (uri == null) {
                    showToast("Sharing failed - please save the file in Downloads");
                    return;
                }
                final Uri shareUri = uri;
                final String shareMime = mime;
                final String shareName = name;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.setType(shareMime);
                            intent.putExtra(Intent.EXTRA_STREAM, shareUri);
                            intent.putExtra(Intent.EXTRA_SUBJECT, shareName);
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(Intent.createChooser(intent, "Share"));
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this,
                                    "Could not open Share - the file is in the Downloads folder",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            } catch (Exception e) {
                showToast("Sharing failed - please save the file in Downloads");
            }
        }
    }

    /** Write bytes to Downloads and return a shareable content:// URI for the file. */
    private Uri writeShareableFile(byte[] bytes, String filename, String mimeType) throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
            values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            ContentResolver resolver = getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return null;
            OutputStream out = resolver.openOutputStream(uri);
            try {
                out.write(bytes);
            } finally {
                if (out != null) out.close();
            }
            return uri;
        } else {
            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, filename);
            FileOutputStream out = new FileOutputStream(file);
            try {
                out.write(bytes);
            } finally {
                out.close();
            }
            // v28: confirm the file is really on disk, then scan it so it
            // shows in Downloads / Files at once (same invisible-file problem
            // as the backup download on Android 6-9).
            if (!file.exists() || file.length() != bytes.length) {
                throw new Exception("Written share file missing or wrong size");
            }
            MediaScannerConnection.scanFile(this,
                    new String[]{file.getAbsolutePath()},
                    new String[]{mimeType}, null);
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DATA, file.getAbsolutePath());
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.TITLE, filename);
            return getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST) {
            if (filePathCallback == null) {
                return;
            }
            Uri[] results = null;
            if (resultCode == Activity.RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    results = new Uri[count];
                    for (int i = 0; i < count; i++) {
                        results[i] = data.getClipData().getItemAt(i).getUri();
                    }
                } else if (data.getData() != null) {
                    results = new Uri[]{data.getData()};
                }
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    /** v36 — white-screen-after-Home resume fix (user report 2026-11-27):
     *  On Android 8 the WebView's rendered surface can be dropped while the
     *  app sits in the background (Home / Recents). Coming back, the Activity
     *  resumes but the WebView sometimes never repaints, so the user sees a
     *  white screen even though the page DOM is still there.
     *  onPause() parks the WebView properly (onPause + pauseTimers) so its
     *  state is clean; onResume() restarts it (onResume + resumeTimers) and
     *  forces the surface back with a GONE->VISIBLE toggle + invalidate, then
     *  calls the page's own bbHandleResume() (re-render + repaint, with its
     *  400ms watchdog). onWindowFocusChanged() does the same repaint when
     *  the window regains focus. The page keeps its own wall-clock
     *  5-minute auto-logout, so a return after 5+ minutes still lands on
     *  the login screen instead of white.
     *  LAST RESORT only: 1.5s after resume, if the page DOM is gone
     *  (innerHTML nearly empty — the WebView lost the page entirely), the
     *  page is reloaded. Data lives in IndexedDB, so a reload restores the
     *  last saved state. A DOM that is present but not painting is NOT
     *  reloaded — the visibility toggle + invalidate + bbHandleResume()
     *  handles that case, so a normal resume never loses the user's place. */
    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
            webView.pauseTimers();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView == null) {
            return;
        }
        webView.onResume();
        webView.resumeTimers();
        // Force the dropped rendering surface back.
        webView.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        webView.invalidate();
        webView.post(new Runnable() {
            @Override
            public void run() {
                webView.evaluateJavascript(
                        "if(window.bbHandleResume){try{window.bbHandleResume();}catch(e){}}",
                        null);
            }
        });
        // Last resort: reload only if the page itself is gone.
        webView.postDelayed(new Runnable() {
            @Override
            public void run() {
                webView.evaluateJavascript(
                        "(function(){return (document.body&&document.body.innerHTML.length>100)?'ok':'lost';})()",
                        new ValueCallback<String>() {
                            @Override
                            public void onReceiveValue(String value) {
                                if (value != null && value.contains("lost")) {
                                    webView.reload();
                                }
                            }
                        });
            }
        }, 1500);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && webView != null) {
            webView.invalidate();
            webView.evaluateJavascript(
                    "if(window.bbHandleResume){try{window.bbHandleResume();}catch(e){}}",
                    null);
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
