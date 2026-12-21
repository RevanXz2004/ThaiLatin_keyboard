# ThaiLatin 0.1
## Build dari HP
1. Buat repo GitHub, unggah isi folder ini (pastikan `.github` ikut; bisa lewat `git push` di Termux).
2. Tab Actions → apk → tunggu selesai → unduh artifact `ThaiLatin-apk`, ekstrak, pasang.
3. Buka app ThaiLatin → Aktifkan → Pilih. Gboard tidak diubah.

## v0.2
Icon, updater GitHub (butuh izin INTERNET, hanya dipakai updater), emoji (assets/emoji), prediksi SQLite, key preview, resize.

## Belum ada
Auto-replace (koreksi hanya berupa saran), koreksi ejaan Latin, diakritik otomatis, tombol emoji, warna/ukuran huruf,
kelola kata satu per satu, model konteks (hanya bigram dari saran yang dipilih), kamus besar.
Kamus 35 kata di `assets/words.tsv` (thai, rtgs, santai) ditulis untuk proyek ini.
Romanisasi RTGS disederhanakan; tidak menandai nada.
