# ThaiLatin Keyboard

## Tentang Project

ThaiLatin Keyboard adalah Input Method Editor (IME) Android untuk mengetik bahasa Thailand dengan pendekatan Latin-to-Thai. Proyek ini didesain untuk mendukung pembelajaran bahasa Thailand dan kemampuan mengetik yang lebih baik.

**Target Perangkat:** Poco X3 Pro (vayu), MIUI 14, Android 13 (SDK 33), KernelSU Next  
**Berdampingan:** Dengan Gboard; tanpa root  
**Updater:** Memeriksa releases/latest di GitHub; membutuhkan izin INTERNET

### Stack & Struktur

- **Bahasa:** Kotlin (Android murni, tanpa library eksternal selain junit & org.json untuk test)
- **AGP:** 8.5.2 | **Kotlin:** 1.9.24 | **Gradle:** 8.7
- **compileSdk:** 34 | **minSdk:** 26 | **targetSdk:** 33
- **Package:** `id.thailatin`

**File Utama di `app/src/main/java/id/thailatin/`:**

- `ThaiIme.kt` — InputMethodService: root LinearLayout (bar + keys) dibungkus FrameLayout + PreviewOverlay; mode emoji, papan klip, resize, QWERTY, saran, pembelajaran
- `KeyboardView.kt` — kanvas tombol, long-press, key repeat, backspace, preview
- `PreviewOverlay.kt` — gelembung key preview digambar dalam window IME (onMeasure 0 kecuali EXACTLY)
- `Layout.kt` — layout Thai Kedmanee (normal/shift), simbol, QWERTY (qNormal/qShift), baris bawah `?123 😊 📋 , 🌐 ␣ . ⏎`, peta label Latin
- `Romanizer.kt` — romanisasi RTGS berbasis aturan suku kata (regex)
- `Diacritics.kt` — variasi a e i o u
- `Predictor.kt` + `PredictionDb.kt` — prediksi (SQLite: user_words, word_sequences, learned_phrases; batas 4000 baris/tabel)
- `EmojiPanel.kt` — emoji dari `assets/emoji/*.txt`, disaring minApi.txt terhadap SDK perangkat
- `Clipboard.kt` — ClipStore (SharedPreferences JSON) + ClipboardPanel
- `Settings.kt`, `SettingsActivity.kt`
- `updater/` — GitHubReleaseChecker, VersionComparator, UpdateManager
- Tes: `EngineTest.kt` (romanisasi, prediksi, versi, parse release, next-word)

**Sumber Daya:**
- `assets/words.tsv` — 35 kata (thai, rtgs, santai)
- `assets/emoji/*.txt` — kumpulan emoji

### Fitur

**Sudah Diterapkan:**
- Ikon launcher kustom (dari gambar user)
- Updater GitHub (memeriksa releases/latest; menyimpan hidden per versi)
- Emoji (dari assets, difilter minApi)
- Prediksi offline + belajar kata/urutan/frasa (SQLite)
- Key preview (overlay, diganti dari PopupWindow di v0.2.2)
- Resize keyboard (tinggi/lebar/posisi horizontal; Reset/Move/Selesai; long-press 😊 atau tombol "Keyboard Resize")
- Layout QWERTY (tap = ganti Thai/QWERTY; long-press = pemilih keyboard; long-press a/e/i/o/u = diakritik)
- Papan klip (📋: tap tempel, long-press sematkan 📌, ✎ hapus, sakelar, kedaluwarsa 1 jam, maks 50 entry)
- Mode emoji, simbol, dan papan klip

**Dalam Perembangan / Belum Lengkap:**
- Autocorrect pengganti kata otomatis (saat ini hanya saran)
- Koreksi ejaan Latin otomatis
- Diakritik otomatis
- Kamus Thai besar (saat ini 35 kata)
- Model konteks selain bigram
- Posisi vertikal keyboard (IME menempel di bawah)

### Bug yang Telah Ditemui & Diperbaiki

1. **Tes `UpdaterTest.parse` NPE** — ditambahkan `org.json:json:20231013`
2. **Key preview tidak muncul** (PopupWindow di window IME) — diganti overlay (v0.2.2)
3. **Keyboard menempel di atas layar** (overlay match_parent membuat window setinggi layar) — perbaikan `onMeasure` overlay (v0.2.4)

### Keterbatasan & Belum Ada

- Autocorrect yang mengganti kata otomatis (hanya saran)
- Koreksi ejaan Latin otomatis
- Diakritik otomatis
- Kamus Thai besar (baru 35 kata)
- Segmentasi kata Thai
- Model konteks selain bigram
- Romanisasi RTGS dengan tanda nada
- Posisi vertikal keyboard didukung
- Tes baru terbatas (tidak ada tes DB, resize, rotasi)
- "Beberapa fitur tidak berfungsi" — perlu gejala spesifik per fitur

### Langkah Selanjutnya yang Disarankan

1. Build v0.3.0 di GitHub Actions; kirim log bila gagal
2. Uji di HP: key preview, posisi keyboard, QWERTY, papan klip, emoji, resize, updater
3. Laporkan fitur yang masih bermasalah + gejala spesifik
4. Perluas kamus Thai & jumlah tes
5. Tambahkan tes DB, rotate, dan konfigurasi vertical posisi
