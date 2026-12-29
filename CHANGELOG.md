# Changelog

Major updates and major bug fixes, newest first. The full day-by-day build history (in Romanized Bangla) is in [HISTORY.md](HISTORY.md), and the build script for every version is in `build/versions/`.

## v36 — 27 Nov 2026
- **Bug fix (white screen after Home):** pressing Home and returning from Recents left a white screen. Fixed on both sides — the page now re-renders and repaints on resume (`visibilitychange` / `pageshow` / `focus`, with a watchdog), and the native shell pauses/resumes the WebView properly (`onPause` / `onResume` / `onWindowFocusChanged`, surface toggle + invalidate, reload only as a last resort if the page DOM is gone). The 5-minute auto-logout still applies cleanly on return.

## v35 — 27 Nov 2026
- Invoice footer cleaned up: Invoice No and Serial Number removed from the bottom (already shown at the top); only the thank-you note stays at the very bottom, in both the preview and the downloaded invoice.
- Invoice page colour changed to light green (paper `#EAF7EE`, green border/header, green Product Price bar, light green Due box); invoice buttons stay amber.

## v34 — 27 Nov 2026
- Invoice and invoice buttons recoloured amber/yellow (invoice paper `#FFF6DE`, amber border/header; table-row and modal Share buttons amber). Superseded by the light-green invoice page in v35.

## v33 — 27 Nov 2026
- **Bug fix (language regression):** Banglish text had crept back in with the new fields; all in-app text re-translated to standard English (70 replacements, e.g. "Due (Baki)" → "Due").
- Lag/crash work: splash watchdog, render only the visible layout, per-row error guards, lazy thumbnails, smaller photo compression (720px).

## v32 — 27 Nov 2026
- New entry fields: **Down Payment**, **Discount**, and **Installments** — a (+) button adds another installment field each time a payment is taken, each installment has its own date shown below it in small red text. Due = Product Price − Down Payment − Discount − all installments.

## v31 — 26 Nov 2026
- **Multiple product photos:** one or many photos per entry, add/remove thumbnails, "N photos" badge, viewer gallery, all photos on the invoice and in backups. Old single-photo entries stay compatible.

## v30 — 26 Nov 2026
- Full audit build (backup, restore, invoice, install) at the user's request; invoice download path hardened, BOM-tolerant backup import, session/lock cleanup on import.

## v28 — 26 Nov 2026
- **Bug fix (backup invisible on Android 8):** the backup file was written but never registered with the media scanner, so it did not appear in Downloads. The native writer now verifies the file on disk and calls `MediaScannerConnection.scanFile()` before showing success. Confirmed working on the user's phone (1.10 MB backup with photos).
- Bottom Backup & Restore card: Save Backup and Import Backup side by side, info text below.

## v27 — 26 Nov 2026
- **Bug fix (backup download blocked):** download links were intercepted and a hidden anchor was programmatically clicked, which phone browsers block. Links now intercept only when the native bridge exists; otherwise the user's real tap downloads natively, with a fallback that clicks the real link.

## v26 — 26 Nov 2026
- Profile-menu hover colour changed (green highlight).

## v25 — 26 Nov 2026
- Top-left arrow button removed; newest entries shown first; invoice thank-you note back at the very bottom.

## v24 — 26 Nov 2026
- All in-app text in standard English (web UI, native toasts, file-chooser titles); "Jamindar" → "Guarantor", "Pic" → "Photo".

## v23 — 26 Nov 2026
- Card Invoice button moved to the right, bigger, amber. Activity Log removed from the menu bar (still reachable from the profile menu and each entry's History button; the log itself is unchanged and undeletable).
- Splash screen: 2.5s logo + shop name, then animated login.

## v22 — 26 Nov 2026
- Splash screen added (see v23 note; shipped across v22–v23).

## v21 — 26 Nov 2026
- Serial Number shown once (yellow badge) and typed by the user in the entry form — whatever is typed is stored and shown as-is; empty/duplicate serials are rejected instead of silently renumbering.

## v20 — 26 Nov 2026
- **Bug fix (backup .txt not selectable):** the import file chooser only surfaced `.json`. Chooser rewritten — only explicit image inputs get the photo chooser; everything else opens a document picker accepting JSON/text/octet-stream.

## v19 — 26 Nov 2026
- **Bug fix (backup import unselectable):** the file chooser was hardcoded to `image/*` (written for photo inputs), so backup files could not be selected. The chooser now reads the input's accept types.

## v18 — 26 Nov 2026
- Controlled experiment after the v17 install failure: only `minSdkVersion` changed (23 → 24). Fresh install confirmed working.

## v17 — 26 Nov 2026
- Serial Number column, proper Back-button behaviour (close modal → back to list → double-press to exit), lag fixes, Android 6 support attempt (`minSdkVersion` 23). This build failed to install as an update on the user's Android 8 phone ("App not installed") although the file verified clean — cause was phone-side; see v18.

## v16 — 26 Nov 2026
- Installable on Android 7 and above (API audit; `minSdkVersion` 24, target SDK 34).

## v15 — 26 Nov 2026
- Backup Share button always visible; per-entry **Invoice** (card + table row) with download and share; native share bridge (Android share sheet for WhatsApp/Drive/Gmail).

## v14 — 26 Nov 2026
- **Bug fix (install failure):** earlier builds had no `versionCode`/`versionName` and targeted SDK 36, so installs failed with "App not installed". Added versionCode/versionName, lowered target SDK to 34, enabled v1+v2+v3 signing with the same key.

## v13 — 26 Nov 2026
- **Bug fix (backup download did nothing):** the page never called the native bridge, and WebView download listeners do not fire for `blob:` URLs. Download buttons now call the Android bridge directly, which writes the file to Downloads.

## v11–v12 — 25 Nov 2026
- Backup Ready / Backup File Ready modal with user-tapped .TXT and .JSON download buttons; "Joma" renamed to "Product Price"; photo picker simplified to a single "Select Photo" button (Camera/File chooser reverted at the user's request).

## v8–v10 — 25 Nov 2026
- Delivery Date column; menu reduced to a single **Furniture** list (old Electronics/Mobile data kept in a read-only Archive); Setup-screen transfer guide for moving to another phone via backup import.

## v6–v7 — 25 Nov 2026
- **No default accounts:** seeded admin/employee logins removed — first launch creates two admins chosen by the user. Menu reduced to Wooden/Steel Furniture (merged into one Furniture list in v8).

## v4–v5 — 25 Nov 2026
- Append-only **Activity Log** (add/edit/delete, user and password changes; no delete option, not even for admins; password changes log who/when only).
- Security hardening: hashed passwords (salted SHA-256), 5-attempt/5-minute lockout, 5-minute auto-logout, no data visible without login.

## v1–v3 — 25 Nov 2026
- First version from the user's hand-drawn sketch: login, two admins + employees, entry table with customer/product photos, menu pages, user management.
- Table order fixed (Serial → Customer Photo → Name → Number → Guarantor → Price → Product Photo).
- Full backup/restore with photos (IndexedDB persistence; export/import restores everything).
