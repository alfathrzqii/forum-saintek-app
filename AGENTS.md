# 🤖 AGENTS.md — Development Guidelines & Architecture Reference

Dokumen ini berisi panduan teknis, aturan operasional, dan arsitektur aplikasi **Forum SAINTEK** untuk setiap AI Agent yang bekerja di repositori ini.

---

## ⚠️ ATURAN UTAMA & WAJIB DIPATUHI (CRITICAL RULE)

> [!CAUTION]
> **DILARANG MENJALANKAN GRADLE BUILD SECARA LOKAL**
> - Laptop/sistem pengguna memiliki spesifikasi terbatas (CPU/RAM rendah).
> - **JANGAN PERNAH** menjalankan `./gradlew build`, `./gradlew assemble`, `gradle`, atau perintah kompilasi Gradle lokal lainnya di terminal pengguna.
> - **SEMUA PROSES BUILD & PACKAGING DIJALANKAN DI GITHUB ACTIONS CLOUD CI/CD**.
> - Tugas AI: Menulis kode yang benar, menjaga arsitektur, melakukan commit ke Git, dan meminta pengguna untuk melakukan `git push` atau `git tag`.

---

## 📱 Ringkasan Proyek

- **Nama Aplikasi**: Forum SAINTEK
- **Application ID / Namespace**: `dev.imka.forumsaintek`
- **Tujuan**: Platform forum diskusi dan jejaring mahasiswa Fakultas Sains & Teknologi (SAINTEK) untuk berbagi info perkuliahan, beasiswa, organisasi, diskusi per subforum/jurusan, dan ruang curhat anonim (Saintekfess).
- **Backend API**: `https://api.forumsaintek.my.id/api`
- **Bahasa & Framework**: Kotlin + Jetpack Compose (Material 3 Expressive)
- **Komponen Utama**:
  - Networking: `Retrofit 2` + `OkHttp 3/4` + `Gson`
  - Token Management: `DataStore Preferences` + `OkHttp Authenticator` (Auto Refresh Token on 401)
  - Offline Cache: `Room Database` (Offline Threads & Subforums)
  - Image Loading: `Coil Compose`
  - UI & Desain: Material 3 Expressive + Dynamic Color (Android 12+) + Material Icons Extended

---

## 🏛️ Arsitektur & Aturan Komponen Penting

### 1. Arsitektur MVVM & Clean Architecture
- **Data Layer (`data/`)**:
  - `api/`: Retrofit service interface, DTOs, Auth Interceptor (Bearer Token), dan Token Authenticator (Refresh JWT).
  - `local/`: Room Database (`ForumDatabase`), DAOs, Entities, dan DataStore (`UserSessionManager`).
  - `repository/`: Single source of truth yang mengorkestrasi cache Room + remote API via Kotlin Flow.
- **Domain Layer (`domain/`)**:
  - Model murni tanpa dependensi framework Android/DB.
- **UI Layer (`ui/`)**:
  - Jetpack Compose dengan `ViewModel` berbasis `StateFlow`.
  - Material 3 Expressive: Dynamic Color, surface containers (`surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`), kontur melengkung asimetris/ekspresif.

### 2. Manajemen Sesi JWT & Auto-Refresh
- Access Token disimpan di DataStore.
- Saat request menghasilkan HTTP `401 Unauthorized`, `TokenAuthenticator` mencegat dan memanggil `PUT /authentications` dengan `refreshToken` untuk mendapatkan token baru secara otomatis, lalu mengulang request asal secara transparan.
- Jika refresh token juga gagal/expired, sesi dihapus dan pengguna diarahkan kembali ke layar Login.

### 3. Struktur Fitur & Navigasi
1. **Feed / Beranda**: Daftar thread global (terbaru/populer), pull-to-refresh, offline caching via Room, filter chips jurusan.
2. **Subforum / Jurusan**: Direktori semua subforum (Sains Data, Informatika, Matematika, Fisika, Kimia, Biologi, dll) dengan filter thread spesifik.
3. **Saintekfess (Anonim)**: Tab khusus thread yang diposting secara anonim dengan avatar identitas tersembunyi.
4. **Detail Thread & Komentar Bersarang (Nested Reddit-Style)**: Komentar berjenjang (*parent-child replies*), form balasan cepat, dan tombol Upvote/Downvote interaktif.
5. **Buat Thread Baru (FAB)**: Pemilihan subforum, judul, konten markdown/teks, gambar, dan toggle posting anonim.
6. **Profil Pengguna**: Informasi akun, prodi/jurusan, riwayat thread pengguna, dan opsi Logout.

---

## 🚀 CI/CD & Alur Rilis GitHub Actions

| File Workflow | Trigger | Tanggung Jawab |
|---|---|---|
| [`.github/workflows/build-apk.yml`](file:///.github/workflows/build-apk.yml) | Push ke branch apa pun, PR | Memvalidasi kompilasi debug & release dan meng-upload artifact APK untuk pengujian. |
| [`.github/workflows/release.yml`](file:///.github/workflows/release.yml) | Push tag `v*` (contoh: `v1.0.0`) atau `workflow_dispatch` | Men-decode keystore rahasia dari `KEYSTORE_BASE64`, membuat signed production APK (`Forum-Saintek-v1.0.0.apk`), dan mempublikasikan **GitHub Release resmi**. |

---

## 🔒 Folder `temp/` & Pengelolaan Keystore
- Folder `temp/` **wajib 100% di-ignore** di [`.gitignore`](file:///.gitignore) dan tidak boleh ter-push ke GitHub.
- Folder ini digunakan secara lokal untuk:
  - `temp/release.jks` (Production signing keystore).
  - `temp/keystore_base64.txt` (Base64 string untuk secret GitHub `KEYSTORE_BASE64`).
  - `temp/release_notes.md` (Draft catatan rilis markdown).

---

## 📜 Checklist Saat Menambah Fitur / Memperbaiki Bug

1. **Edit/Tambah Kode**: Pastikan kode mematuhi arsitektur MVVM, Coroutines, StateFlow, dan Jetpack Compose M3.
2. **Cek Dependensi**: Pastikan dependensi terdaftar di `gradle/libs.versions.toml` dan `app/build.gradle.kts`.
3. **Commit ke Git**: Buat commit pesan yang jelas mengikuti Conventional Commits (`feat: ...`, `fix: ...`, `refactor: ...`).
4. **Push ke GitHub**: Minta user menjalankan `git push` (atau `git tag vX.X.X && git push origin vX.X.X` jika rilis) agar build berjalan di GitHub Actions cloud.
