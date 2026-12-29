# Bhai Bon Electronics And Furniture App — Pura History

Ei document e app ta bananor shuru theke shesh porjonto sob kotha ache: spec, prottek version e ki bodleche, kon bug chilo ar kivabe thik holo, ar ekhon ki obostha. Purono chat er message gulo sorasori ei notun chat e ana jay na, tai pura history ekhane sajano holo, jate sob ek jaygay dekhte paro.

---

## Shuru

- **25 Nov 2026, 16:15 Dhaka** — User jiggasha korlo: "tui ki amr jonno mobile offline apps baniye dite parbi??"
- **25 Nov 2026, 16:17 Dhaka** — User haate aka sketch pathalo (shop er naam "Bhai Bon Electronics And Furniture", menu: Electronics, Furniture, Mobile; table columns: Serial Num, Pie/Pieces, Name Number, Jamindar details, Joma, Product Pic) ar pura spec dilo Romanized Bangla te:
  - Offline mobile app, login page (username + password)
  - 2 jon admin, baki ra employee; admin access dite parbe ar user remove korte parbe
  - Sketch er moto table, pic column e chobi input nibe, save hobe, list e dekhte parbe
  - Baki column gulo te shudhu text/number/symbol
  - Uporer bam dike menu bar, 3 ta option, prottek ta alada page, eki layout
  - Uporer dan dike user-management option, logout, ar admin der jonno user management

## Mul Spec (ja ekhono thik ache)

- **Offline/local-only app** — kono server/cloud sync nai. Prottek phone er nijer IndexedDB te data thake.
- **Kono default username/password nai, kono pre-created employee nai.** Prothom bar khulle user nije 2 ta admin banabe (username + password), tarpor ekjon diye login korbe, tarpor chaile employee add korbe.
- **Password hashed thake** (salted SHA-256). Admin kono employee er purono password dekhte parbe na, shudhu change korte parbe. Password change er log e shudhu ke kokhon change korlo dekhabe, ki password dilo seta dekhabe na.
- **Activity Log delete kora jay na**, admin o parbe na. Add/edit/delete, user add/remove, password change — sob log hoy, ke korlo, kokhon, ki bodlalo (old → new).
- **Menu te shudhu ekta option: Furniture.** Wooden ar Steel ek Furniture list e merge. Purono Electronics/Mobile data read-only Archive e thake, muche jay na.
- **Table columns:** Serial Number, Customer Photo, Name, Number, Guarantor Details, Product Price, Product Photo, Delivery Date, Down Payment, Discount, Installment, Due.
- **Backup:** .txt/.json file download kore onno phone e import kora jay (backup e user, entry, chobi, Activity Log — sob thake). Phone gulo live-sync hoy na, notun backup transfer korte hoy.
- **Security:** login chara kono data dekha jay na; 5 bar bhul password dile oi account 5 minute lock; 5 minute kichu na korle auto-logout; admin password kompokkhe 6 character.
- **App er vitore sob text standard English** (Banglish na). Invoice er niche shudhu thank-you note thakbe, Invoice No/Serial uporei ekbar dekhabe. Invoice page halka green, invoice button gulo amber.

---

## Web App Version History

Web app ta ekta web artifact, slug: `bhai-bon-electronics-and-furniture`. Web app ar APK er data alada alada thake (ekta te import korle arekta te ashe na).

- **v1 (25 Nov ~16:20):** Login page, 2 ta seeded admin, employee, hamburger menu (Electronics / Furniture / Mobile), table, Add Entry (Customer Pic + Product Pic), thumbnail tap korle boro chobi, top-right user menu (logout, backup, admin User Management). Phone e table card akare dekha jay.
- **v2 (25 Nov 16:26):** Table order bodle gelo: Serial Num → Customer Pic → Name → Number → Jamindar Details → Joma → Product Pic.
- **v3 (25 Nov 16:29):** Sob data IndexedDB te save hobe, backup export/import (pic soho), import korle ager moto fire ashe.
- **v4 (25 Nov ~16:45):** Append-only Activity Log — add/edit/delete er log, ke korlo kokhon, edit e old → new. Log er kono delete option nai, admin er o nai.
- **v5 (25 Nov 16:44):** Security hardening — login chara data dekha jay na, password hashed, 5 bar bhul dile 5 minute lock, 5 minute inactivity te auto-logout, default password er kotha login page theke sorano.
- **v6 (25 Nov 17:15):** Seeded account (admin1/admin2/employee1) sorano — prothom bar Setup screen e user nije 2 ta admin banabe.
- **v7 (25 Nov 17:19):** Menu shudhu Wooden Furniture ar Steel Furniture. Purono Electronics/Mobile data Archive e.
- **v8 (25 Nov ~19:36):** Delivery Date column add, menu shudhu ekta — Furniture. Backup save e file picker er chesta.
- **v9 (25 Nov ~19:43):** Setup screen e transfer guide box — onno phone e ager admin diye login korar 5 ta step.
- **v10 (25 Nov ~20:53):** Backup save fix ar Camera/File pic button.
- **v11 (25 Nov ~21:09):** Backup Ready modal, Joma → Product Price rename, pic system revert (shudhu "Chobi Select Korun" button).
- **v12 (25 Nov ~21:20):** Backup File Ready modal — .TXT ar .JSON download button, boro backup textarea sorano, import .txt o ney.
- **v13 (26 Nov ~01:13):** Download button sorasori Android bridge diye call kore (WebView blob download kaj korto na, tai).
- **v14 (26 Nov ~14:09):** Web app er live version jokhon user web app chailo.
- **Share + Invoice edit (26 Nov ~14:10):** Backup Share button sobsomoy dekha jay; prottek entry te Invoice button (card + table row), invoice modal, Invoice Download (.html) ar Share.
- **Serial/Back/Android 6/Lag edit (26 Nov ~14:34):** Serial Number column, Back button (modal age bondho, tarpor list, tarpor 2 bar chaple exit), lag komano, purono WebView er jonno polyfill.
- **Web full fix (26 Nov ~15:17):** Import file input body level e, accept filter sorano; ID normalise; import er por session thik kora; saveData error toast.
- **Web completion pass (26 Nov ~16:41, live v31):** Invoice download thik, doImport BOM strip, import e lock clear, export age saveData flush, invoiceNo sudhu numeric serial pad kore, blob URL revoke delay 10s.

---

## Cross-Device Admin Login

- **25 Nov 19:38:** User jiggasha korlo — ek phone e 2 ta admin banalo, onno phone e abar admin banate bole, eki admin diye ki login kora jay?
- Uttor: app er kono server nai, data shudhu prottek phone er local IndexedDB te thake. Tai notun phone e Setup screen asha thik ache, bug na.
- **Kivabe kaj kore:** Prothom phone theke Backup Save koro. Ditiyo phone e Setup form bhoro na — **"Ager Backup Thakle Import Korun"** e tap kore backup file ta select koro, tarpor prothom phone er admin username/password diye login koro. Eita snapshot copy, live sync na — pore kono change hole notun backup transfer korte hobe.

## Cloud Sync — khoja hoyeche, tarpor bad deya hoyeche

- **25 Nov 19:45–19:57:** User jiggasha korlo 2 phone er data direct sync kora jay kina. Firebase ar Supabase er limit check kora holo. User Supabase diye real sync chaileo (19:57), Free plan er limit shune **20:04 e bad diye dilo** ("tahole bad de online ta"). Kono Supabase project banano hoy ni, kono login deya hoy ni. App offline-only thakbe.
- **Mega/TeraBox (25 Nov 19:55):** Egulo file storage, database na — shudhu pura backup file transfer korte pare, per-entry sync pare na. User ei rasta ney ni.

---

## Backup Save Saga (koyekbar fix korte hoyeche)

- **Round 1 (25 Nov ~20:45):** Backup save korle "Backup save cancel kora hoyeche" toast ashto, kintu kono Save window ashto na. Karon: WebView te `showSaveFilePicker` sathe sathe fail korto, ar catch branch toast dekhiye fallback chalato na.
- **Round 2 (25 Nov ~20:53):** Picker thik kore bosano holo (desktop e picker, WebView te instant fail hole direct Downloads e download).
- **Round 3 (25 Nov ~21:06):** File ekhono download hocchilo na. Fix: picker ekdom sorano, "Backup Ready" modal e boro Download button.
- **Round 4 (25 Nov ~21:18):** Copy kaj korto, kintu file save hocchilo na. Fix: .TXT ar .JSON download button, boro textarea sorano.
- **APK diker karon (v11, ~21:11):** Purono APK er WebView te kono DownloadListener chilo na, tai blob link e tap korle kichu hoto na.
- **Asol karon proman (26 Nov ~01:13):** Page er JS kokhono AndroidBlob bridge ke call-oi korto na, WebView er DownloadListener blob URL er jonno fire hoy na. Fix: sorasori bridge call.
- **v27 karon (26 Nov ~16:15):** Download link e `preventDefault()` diye notun lukano anchor e programmatic click kora hoto, phone browser seta block korto. Fix: bridge thakle sudhu tokhon intercept, na hole user er asol tap e browser download korbe.
- **v28 karon (26 Nov ~16:25):** Android 8 (API 26) e file lekha hoto kintu media scanner ke janano hoto na, tai Downloads list e file dekha jeto na. Fix: file verify kore `MediaScannerConnection.scanFile()` call.
- **CONFIRMED WORKING (26 Nov ~16:33):** User er screenshot e Downloads e bhai-bon-backup-2026-11-26.json ar .txt, duitai **1.10 MB** — v28 fix kaj koreche, ar 1.10 MB size mane pic o backup e ache. Import korle sob fire ashe kina, seta ekhono user confirm kore ni.

## Pic Input Saga

- **25 Nov ~20:51:** User chailo Customer Pic / Product Pic e tap korle Camera ar File — 2 ta option ashbe. Kora hoyechilo, CAMERA permission soho.
- **25 Nov ~21:06–21:09:** User er kothay revert kora holo — ekhon proti pic e ekta **"Chobi Select Korun"** button, tap korle phone er normal photo/file chooser khole. CAMERA permission sorano hoyeche.

## Joma → Product Price Rename (25 Nov ~21:09)

User bollo table er "Joma" naam ta "Product Price" korte. Header, "Mott Product Price" stat, form label, mobile card, Archive, Activity Log — sob jaygay bodlano hoyeche. Vitorer data field er naam ekhono `joma`, tai purono data ar backup thik thake.

---

## APK Version History

File: `Bhai-Bon-Electronics-And-Furniture.apk` (prottek bar eki path overwrite hoy). Package: `com.bhaibon.electronics`. Min SDK 24, target SDK 34. **Prottek APK debug-keystore-signed sideload APK, Play Store signed release na.** Signer SHA-256 fingerprint (v18 theke eki): `96f127677e7ecb3c7388b02994356c2e6a758735a6c14001577257890480bee8`.

- **v1 APK (25 Nov 18:48):** 355 KB. Prothom APK, icon soho, debug-signed. Phone/emulator e install test kora hoy ni.
- **v8 APK (25 Nov ~19:38):** Web v8 (Delivery Date, ekta Furniture menu).
- **v9 APK (25 Nov ~19:44):** Setup screen er transfer guide.
- **v10 APK (25 Nov ~20:54):** Backup-save fix + Camera/File pic button.
- **v11 APK (25 Nov ~21:11):** 359 KB. Backup Ready modal + WebView DownloadListener/AndroidBlob/MediaStore download path; Joma → Product Price; pic revert.
- **v12 APK (25 Nov ~21:23):** 359 KB. Backup File Ready modal (.TXT/.JSON download).
- **v13 APK (26 Nov ~01:13, deliver ~07:46):** 359 KB, md5 `5c5c1ec484b8bb9bf6fbf2a22249aff7`. Direct-bridge backup download. **Emulator test hoy ni** — 2.5 ghonta chesta koreo emulator e install kora jay ni (host e RAM kom, system_server crash). Shudhu APK install ar Setup screen dekha geche, backup download test hoy ni. User bollo v13 ekbar phone e test korbe.
- **v13 install fail (26 Nov ~07:47):** User er phone e "Something went wrong. App not installed." Karon pawa gelo: kono build e **versionCode/versionName chilo na**, target SDK 36 chilo.
- **v14 APK (26 Nov ~08:14):** 359 KB. versionCode 14, versionName 1.14, target SDK 34, v1 signing soho. User bollo v14 install hoyeche, kintu backup download ekhono kaj kore na.
- **v15 APK (26 Nov ~14:11):** 363 KB. Backup Share button sobsomoy dekha jay, per-entry Invoice, native share bridge (WhatsApp/Drive/Gmail).
- **v16 APK (26 Nov ~14:16):** 363 KB. Android 7 theke uporer sob Android e install hobe — API audit kore minSdk 24 rakha holo. User bollo "akn er ta perfect".
- **v17 APK (26 Nov ~14:35):** 367 KB. Serial Number column, Back button, lag fix, minSdk 23 (Android 6). **Install hoy ni** user er Android 8 phone e — "Something went wrong. App not installed." File thik chilo, karon phone-side mone hoy.
- **v18 APK (26 Nov ~14:42):** 367 KB. Controlled experiment — shudhu minSdk 23 → 24 bodlano holo, baki sob eki.
- **User purono app uninstall kore dilo (26 Nov ~15:07):** Phone er local data (entry, pic, user) muche gelo. Recovery shudhu Downloads er backup file (1.22 kB) diye.
- **v18 INSTALL hoyeche (26 Nov ~15:13):** "install hoise but arekta prblm backup upload hocche nh select e hocche nh" — backup file select kora jacchilo na.
- **v19 APK (26 Nov ~15:14):** 367 KB. Import bug er karon: file chooser e `image/*` hardcode chilo, tai .txt/.json select hoto na. Fix: accept type pore chooser khola.
- **v20 APK (26 Nov ~15:26):** 367 KB. User bollo "sudhu json file ta she txt ta ashe nh" — chooser rewrite (ACTION_OPEN_DOCUMENT, 3 ta MIME type). User abar uninstall kore dilo.
- **v21 APK (26 Nov ~15:32):** 367 KB. Serial Number ekhon shudhu ek jaygay — holud badge. New entry er form e Serial Number input, ja likhbe tai dekhabe, app kokhono renumber korbe na. Khali/duplicate serial reject hoy.
- **v22 APK (26 Nov ~15:36):** 367 KB. Splash screen — 2.5 second boro logo ar shop naam, tarpor animate hoye login page.
- **v23 APK (26 Nov ~15:43):** 367 KB. Card er Invoice button dan pashe, boro, amber colour. Menubar theke Activity Log sorano (log ta profile menu ar History button diye ekhono khola jay).
- **v24 APK (26 Nov ~15:59):** 367 KB. App er vitore sob text standard English ("Jamindar" → "Guarantor", "Pic" → "Photo"). Invoice er thank-you note tokhon shurute ekbar chilo (pore bodleche).
- **v25 APK (26 Nov ~16:09):** 367 KB. Uporer bam diker arrow button sorano; notun entry sobar upore ashbe (newest first); invoice er thank-you note ekdom niche, ager position e.
- **v26 APK (26 Nov ~16:11):** 367 KB. Uporer dan diker profile menu er hover colour bodlano (sobuj).
- **v27 APK (26 Nov ~16:16):** 367 KB. Backup download abar kaj korchilo na — web download fix (bridge thakle intercept, na hole asol tap).
- **v28 APK (26 Nov ~16:25):** 371 KB. Nicher Backup & Restore card e Save Backup ar Import Backup pashapashi upore, lekha niche. MediaScanner fix (Android 8 e Downloads e file dekha jay). **Ei build er backup download user confirm koreche kaj kore (16:33).**
- **v28 install fail uninstall er por (26 Nov ~16:35):** User purono version uninstall kore v28 install korte giye "The app wasn't installed." File thik chilo (md5, signing, fingerprint — sob mileche), tai phone-side karon (purono APK copy, storage, unknown-apps permission, incomplete uninstall). User ke phone-side step deya hoyeche, kintu confirm kore ni.
- **v30 APK (26 Nov ~16:42):** 371 KB. User chailo "v30 akta de sob check krbi backup restore invoice install sob vlo kore check kore last de". Pura audit pass, manifest e install block korar moto kichu nai. 29 skip kore 30 deya hoyeche. Proactive warning (18:20): v30 fresh install hobe, Setup e notun admin banio na, age backup import koro.
- **v31 APK (26 Nov ~22:05):** 375 KB. Product Pic e multiple pic add korar option — 1 ta o add kora jabe, 1 tar beshi o. Card e prothom pic + "N photos" badge, tap korle gallery, invoice e sob pic, backup e sob pic thake. Customer Photo ekhono ekta.
- **v32 APK (27 Nov ~13:59):** 375 KB. New entry te Down Payment, Discount ar Installment column. Installment er ghorer vitore (+) icon — chaple arekta Installment er ghor hoy, prottek ghorer niche tar date choto kore lal rong e dekhay. Due = Product Price − Down Payment − Discount − sob installment.
- **v33 APK (27 Nov ~14:14):** 375 KB. User bollo Banglish abar fire esheche — sob standard English kora holo (70 ta bodol, "Due (Baki)" → "Due", "Installment date: not set"). Lag ar crash fix: splash watchdog, shudhu visible layout render, kharap record skip, pic compress 720px.
- **v34 APK (27 Nov ~15:40):** 375 KB. User jiggasha korlo invoice er colour keno bodlano hoy ni — Holud/Amber beche nilo. Invoice kagoj halka holud (#FFF6DE), amber border, amber header, amber Product Price bar, holud Due box. Table row er Invoice button age sada chilo, ekhon amber; invoice modal er Share button sobuj theke amber; card er Invoice button age thekei amber.
- **v35 APK (27 Nov ~15:49):** 375 KB. Invoice er nicher Invoice No ar Serial Number sorano holo (uporei ache), niche shudhu thank-you note thakbe. Tarpor user colour bodle halka green chailo — invoice page ekhon halka green (#EAF7EE), green border/header, green Product Price bar, halka green Due box. Invoice button gulo amber-i ache.
- **v36 APK (27 Nov ~17:03):** 379 KB. **Shesh version.** User bug pelo — Home chap diye beriye Minimise theke dhukle screen sada hoye thake. Web fix: resume handler (visibilitychange/pageshow/focus, re-render, repaint, watchdog). Native fix: MainActivity te onPause/onResume (WebView pause/resume, GONE→VISIBLE toggle + invalidate, page er bbHandleResume call), shudhu last resort hisebe reload (DOM hariye gele). 5 minute er beshi baire thakle login screen ashbe.

---

## iPhone / Apple

- **26 Nov ~22:28:** User jiggasha korlo Apple e use kora jabe kina. Uttor: APK Android-only, iPhone e install hobe na. Web app iPhone e Safari/Chrome diye chole, Home Screen e add kora jay. Android er data .txt backup WhatsApp diye pathiye iPhone er web app e import kora jay. Alada native iPhone app ekhan theke banano jabe na — Xcode, Apple developer account ar App Store lagbe.

## Ekhon Ki Obostha (27 Nov 2026)

- **Shesh version: v36.** User ke phone e test korte bola hoyeche: Home chap diye beriye Minimise theke dhuke Furniture list ashe kina, ar 5 minute er beshi baire thakle login screen ashe kina. Ekhn o report ashe ni.
- **Baki check (user er kache):** install, backup download, backup import (1.10 MB file theke entry/pic/user fire ashe kina), invoice download, Backup Share, back button, Serial Number, splash, newest-first, thank-you note niche, multiple pic, Down Payment/Discount/Installment, English text, lag/crash — egulo code-verify kora, phone e test baki.
- **Install niom:** Notun APK ager tar upore install koro, **uninstall korba na** (uninstall korle local data muche jay). Fresh install hole Setup e notun admin banio na — age **"Ager Backup Thakle Import Korun"** e tap kore Downloads er `bhai-bon-backup-2026-11-26.txt` (1.10 MB) select koro, tarpor ager admin diye login koro. Purono duplicate APK copy delete korar somoy shudhu .apk file delete korba, backup .txt/.json kokhonoi na.

## Khola Sidhanto

- **Password hashing:** Admin sob employee er password dekhte parbe — ei purono request ta hashing er karone bodle geche (admin shudhu change korte pare, purono ta dekhte pare na). User ke ekbar jiggasha kora hoyeche hashing rakhbe naki sorabe, uttor ashe ni. User na bolle abar tola hobe na.
