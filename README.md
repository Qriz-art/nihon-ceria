# Nihongo Ceria (APK)

Aplikasi Android belajar bahasa Jepang yang ceria: Hiragana, Katakana, Kanji &
Kosakata JLPT, Buku Cerita, Flashcard interaktif, papan tulis, dan kuis seru.

- **N5 gratis** dan dibundel di dalam APK agar bisa dipakai luring.
- **N4–N1 premium** diambil dari server konten (Cloudflare Worker + Supabase)
  setelah akun aktif premium.

## Struktur

- `app/src/main/java/com/example/data/curriculum` — kurikulum N5, kana, dan
  mesin stroke kanji.
- `app/src/main/java/com/example/data/remote` — klien konten premium
  (`PremiumContentRepository`).
- `app/src/main/java/com/example/ui` — layar Compose dan ViewModel.

## Build lokal

Prasyarat: Android Studio / Android SDK, JDK 17.

1. Buka folder proyek ini di Android Studio.
2. Salin `.env.example` menjadi `.env` lalu isi `WORKER_BASE_URL` dengan URL
   Cloudflare Worker konten premium.
3. Jalankan `./gradlew :app:assembleDebug` atau klik Run di Android Studio.

## Build otomatis (GitHub Actions)

Workflow `.github/workflows/android.yml` membuat APK debug dan menjalankan unit
test untuk setiap push ke `main`, lalu mengunggah artifact `app-debug.apk`.

## Firebase

Konfigurasi Firebase ada di `app/google-services.json` dan
`app/src/main/res/values/firebase_config.xml` (id database Firestore).
Aturan Firestore: `firestore.rules` (uji dengan `firestore.test.js`).
