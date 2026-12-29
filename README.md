# Bhai Bon Electronics And Furniture

Offline mobile app for Bhai Bon Electronics And Furniture, a furniture shop in Bangladesh. The app keeps customer entries with photos, product prices, down payments, discounts, installments and delivery dates, and prints a light-green invoice for each entry. Everything works fully offline — there is no server and no cloud sync.

Current version: **v36** (versionCode 36, versionName 1.36, min SDK 24 / Android 7.0, target SDK 34).

## How it works

The app is a single-page web app (`index.html`) wrapped in a native Android WebView shell (`android/java/com/bhaibon/electronics/MainActivity.java`). All data lives on the phone in IndexedDB. Moving to another phone means exporting a backup file (`.txt` / `.json`, including users, entries, photos and the activity log) and importing it on the new phone — phones are not live-synced.

## Features

- Login with two self-created admins (no default username/password, no pre-created employees); employees are added afterwards from User Management
- Single **Furniture** menu; old Electronics/Mobile data stays in a read-only Archive
- Entry table: Serial Number, Customer Photo, Name, Number, Guarantor Details, Product Price, Product Photos (multiple), Delivery Date, Down Payment, Discount, Installments (each with its own date shown in small red text), Due
- Per-entry invoice (light green, thank-you note at the bottom) with download and share
- Append-only Activity Log — add/edit/delete, user changes and password changes are logged (who and when; never the password set), and the log has no delete option, not even for admins
- Security: passwords stored as salted SHA-256 hashes (an admin can change an employee password but cannot retrieve the old one), 5 wrong attempts lock an account for 5 minutes, 5 minutes of inactivity auto-logs out
- Backup & Restore: save/share/import a full backup file with photos included
- All in-app text in standard English

## Repository layout

- `index.html` — the complete web app (the same file the APK bundles as `assets/index.html`)
- `android/` — native shell: `MainActivity.java`, `AndroidManifest.xml`, and XML resources (launcher icon PNGs are not included in this repo)
- `build/rebuild.sh` — the manual APK build script used for v36 (aapt2 + d8 + zipalign + apksigner; no Gradle)
- `build/versions/` — the build script for every version from v8 to v36
- `CHANGELOG.md` — major updates and major bug fixes per version
- `HISTORY.md` — full build history from v1 to v36, in Romanized Bangla

The installable APK (v36) is attached to the GitHub Release. Older version APKs were overwritten build by build, so only the latest APK is kept; every older version's build script and changes are preserved in `build/versions/` and `CHANGELOG.md`.

## Building the APK

The APK is built with the manual pipeline in `build/rebuild.sh`. It needs a JDK and the Android SDK (platform android-34, build-tools 34.0.0). The signing keystore is **not** in this repository — builds are signed with a local debug keystore, so the APK is a sideload build, not a Play Store release. Install a new APK over the old app (do not uninstall first) so the on-phone data stays.

## Notes

- Shop data never leaves the phone except inside a backup file the user exports themselves.
- The web version and the APK keep separate local data; importing into one does not affect the other.
