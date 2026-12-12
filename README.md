# ThaiLatin Keyboard (tahap 1)
IME Thai (Kedmanee) dengan label Latin. Lisensi: Apache-2.0. Kode ditulis sendiri, tanpa aset Gboard.
Dependensi: Android Gradle Plugin & Kotlin (Apache-2.0), JUnit 4 (EPL-1.0, hanya tes). Tanpa izin jaringan.

## Build
- Android Studio (JDK 17), atau `gradle testDebugUnitTest assembleDebug` (Gradle 8.7).
- Dari HP (Termux): `pkg install git gh unzip`, `gh auth login`, ekstrak zip, lalu di folder ThaiLatin:
  `git init -b main && git add -A && git commit -m v0.1 && gh repo create thailatin --public --source=. --push`
  APK ada di tab Actions > artifact `thailatin-debug`.

## Belum ada
Prediksi, auto-correct, diakritik, emoji, clipboard, tema, layout Latin.
Romanisasi masih aturan dasar: banyak kata tidak beraturan akan salah.
