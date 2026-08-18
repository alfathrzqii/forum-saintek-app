# 🏛️ Forum SAINTEK — Android Application

Aplikasi Android native modern untuk platform komunitas mahasiswa **Fakultas Sains & Teknologi (SAINTEK)**. Dibangun menggunakan **Kotlin & Jetpack Compose (Material 3 Expressive)**, mendukung offline caching dengan Room Database, sinkronisasi REST API real-time (`https://api.forumsaintek.my.id/api`), manajemen sesi JWT otomatis dengan token auto-refresh, serta integrasi CI/CD GitHub Actions.

---

## 🌟 Fitur Utama

- 🏠 **Beranda & Feed Diskusi**: Telusuri postingan terkini dan terpopuler dengan filter subforum, pencarian cerdas, dan pull-to-refresh.
- 📂 **Subforum / Jurusan**: Eksplorasi thread berdasarkan bidang keilmuan (Sains Data, Informatika, Sistem Informasi, Teknik Elektro, Biologi, Kimia, Fisika, Matematika, Arsitektur).
- 🎭 **Saintekfess (Anonim)**: Ruang curhat, opini, dan informasi kampus dengan identitas yang disamarkan.
- 💬 **Komentar Bersarang (Nested Reddit-Style)**: Diskusi interaktif dengan pohon komentar bertingkat (*parent-child replies*).
- 🔼 **Sistem Voting (Upvote/Downvote)**: Berikan dukungan pada konten dan komentar yang berkualitas.
- ✍️ **Buat Thread Baru**: Publikasi topik baru lengkap dengan teks, gambar, pemilihan subforum, dan opsi anonim.
- 🔐 **Autentikasi & Auto Token Refresh**: Sesi login aman dengan JWT + OkHttp Authenticator yang memperbarui Access Token secara otomatis saat kadaluarsa.
- 💾 **Offline-First Room Caching**: Tetap bisa membaca feed dan thread yang tersimpan saat koneksi internet lambat/offline.
- ⚙️ **Pengaturan Server Fleksibel**: Dukungan pengalihan Base URL API untuk pengujian server lokal vs cloud production.

---

## 🛠️ Arsitektur & Teknologi

| Layer | Teknologi |
|---|---|
| **Bahasa & UI** | Kotlin 1.9.23 + Jetpack Compose (Material 3 Expressive) |
| **Arsitektur** | MVVM + Clean Architecture + StateFlow & Coroutines |
| **Networking** | Retrofit 2 + OkHttp 4 + Gson Converter |
| **Local Cache** | Room Database (SQLite) + Jetpack DataStore Preferences |
| **Image Loading** | Coil Compose |
| **CI/CD** | GitHub Actions Cloud Build & Automatic Release Publisher |

---

## 🚀 Alur Rilis & GitHub Actions CI/CD

> [!NOTE]
> Seluruh proses build dijalankan di GitHub Actions cloud untuk menjaga performa perangkat lokal.

### 1. Build APK Debug
Setiap commit atau PR ke branch `main` akan memicu workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) yang mengompilasi APK dan mengunggah artifact untuk pengujian dev.

### 2. Publikasi Rilis Signed APK
Untuk merilis versi resmi:
```bash
git tag v1.0.0
git push origin v1.0.0
```
GitHub Actions [`.github/workflows/release.yml`](.github/workflows/release.yml) akan men-decode keystore rahasia, membuat signed production APK (`Forum-SAINTEK-v1.0.0.apk`), dan mempublikasikan rilis GitHub otomatis.

---

## 📄 Lisensi
Hak Cipta © 2026 Tim Pengembang Forum SAINTEK.
