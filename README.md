# Klinik iOS

**Aplikasi Pengaduan Kerusakan dan Estimasi Biaya Servis iPhone dan iPad**

| Informasi | Keterangan |
|---|---|
| Mata kuliah | Pengembangan Aplikasi Mobile (Project Akhir 2026) |
| Pembuat | Meilan Ulfia Nurfari'ah (20240140129) |
| Platform | Android 7.0 (API 24) ke atas, Kotlin, Jetpack Compose |
| Tema | UMKM |
| Repo backend (API) | [0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS) |
| Status | Pengembangan (autentikasi selesai) |

---

## 1. Ringkasan

Pelanggan mengirim pengaduan kerusakan iPhone/iPad berisi model perangkat, keluhan, dan foto (opsional). Admin (pemilik konter) menganalisis pengaduan berdasarkan data Perangkat, Layanan, dan Sparepart. Jika sparepart tersedia, Admin menerbitkan invoice estimasi biaya (biaya jasa + harga sparepart) yang dapat dilihat dan disimpan Pelanggan.

## 2. Ruang Lingkup

**Termasuk:** registrasi, login, refresh token, logout · dua peran (Admin dan Pelanggan) · kelola Perangkat, Layanan, Sparepart · pengaduan dengan foto dari galeri · analisis dengan empat status · invoice estimasi · simpan invoice ke perangkat dan dibuka tanpa internet.

**Tidak termasuk:** pembayaran online · booking/antrean · pelacakan perbaikan · chat dan notifikasi push · perangkat selain iPhone/iPad · invoice servis tanpa sparepart.

## 3. Pengguna

| Peran | Akun | Kegunaan |
|---|---|---|
| Admin | Seed di database | Kelola data master, analisis pengaduan, kelola invoice |
| Pelanggan | Registrasi (nama, email, no HP, kata sandi) | Kelola pengaduan miliknya, lihat dan simpan invoice |

Login memakai email dan kata sandi. Menu ditampilkan sesuai peran.

## 4. Alur dan Status Pengaduan

| Status | Kondisi | Invoice |
|---|---|---|
| Diadukan | Pengaduan baru; Pelanggan masih dapat mengubah atau menghapus | — |
| Bisa Ditangani | Layanan dipilih dan sparepart tersedia | Terbit |
| Tidak Bisa Ditangani | Layanan dipilih, sparepart tidak tersedia | — |
| Perlu Cek Langsung | Kerusakan tidak dapat dipastikan atau hanya butuh jasa; perangkat dibawa ke konter | — |

Admin dapat mengubah biaya invoice dengan alasan, atau menghapus invoice sehingga status kembali Diadukan.

## 5. Teknologi

| Bagian | Teknologi |
|---|---|
| Android | Jetpack Compose (Material 3), Navigation Compose, MVVM |
| REST client | Retrofit + kotlinx.serialization + OkHttp |
| Token dan foto | DataStore, Coil |
| Backend | Node.js + Express (mysql2, jsonwebtoken, bcrypt, multer) |
| Database | MySQL 8 (Laragon) |
| Autentikasi | JWT: access token 15 menit, refresh token 7 hari |
| File lokal | Invoice Tersimpan di penyimpanan internal aplikasi |

## 6. Status Fitur terhadap Pedoman PAM 2026

| Ketentuan | Rencana | Status |
|---|---|---|
| Login, register, JWT, refresh token | Splash, Login, Registrasi, endpoint auth | Selesai (registrasi, login, login otomatis, refresh token, profil, dan keluar) |
| Otorisasi berbasis peran | Menu per peran, backend menolak akses tanpa hak | Proses (pengecekan peran di backend selesai, peran tersimpan di aplikasi) |
| Navigasi multi-halaman | Navigation Compose | Proses (Splash, Login, Registrasi, dan Profil) |
| State management MVVM | ViewModel + Repository | Proses (ViewModel dan Repository autentikasi selesai) |
| Minimal 4 entitas terhubung | 6 entitas (lihat bagian 8) | Proses (skema database selesai) |
| Minimal 5 fitur CRUDS | Perangkat, Layanan, Sparepart, Pengaduan, Invoice | Belum |
| REST API dan JSON | Retrofit + kotlinx.serialization | Proses (endpoint autentikasi terhubung ke aplikasi) |
| Database | MySQL | Selesai |
| File storage lokal | Invoice Tersimpan | Belum |
| UI Jetpack Compose | Seluruh halaman | Proses (halaman autentikasi selesai) |
| SRS | Bab 1–6, Appendix A, dan diagram | Selesai |
| README | Dokumen ini | Proses |

## 7. Matriks CRUDS

| Fitur | Admin | Pelanggan |
|---|---|---|
| Perangkat | C R U D S | R (memilih model) |
| Layanan | C R U D S | — |
| Sparepart | C R U D S | — |
| Pengaduan | R S | C R U D (miliknya, ubah/hapus saat Diadukan) |
| Invoice | C R U D S | R (miliknya) |

## 8. Entitas Basis Data

| Tabel | Isi utama | Relasi |
|---|---|---|
| `pengguna` | nama, email, no HP, kata sandi, peran | 1 : N `pengaduan` |
| `perangkat` | kategori, nama model | 1 : N `sparepart`, `pengaduan` |
| `layanan` | nama layanan, biaya jasa | 1 : N `sparepart`, `pengaduan` |
| `sparepart` | nama, harga | milik 1 `perangkat` + 1 `layanan` |
| `pengaduan` | keluhan, foto, status, catatan Admin | milik 1 `pengguna` |
| `invoice` | nomor, salinan nama dan harga, total | 1 : 1 `pengaduan` |

Invoice menyimpan salinan harga, sehingga perubahan data master tidak mengubah invoice lama.

## 9. Cara Menjalankan

**Kebutuhan:** Android Studio, emulator Android 7.0 ke atas (diuji di Pixel 3a XL API 30), Node.js 24, dan MySQL 8 (Laragon).

1. Jalankan backend dari repo [0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS) sesuai README-nya (import database, isi `.env`, `npm install`, `npm run seed:admin`, `npm run dev`).
2. Buka project ini di Android Studio, lalu tunggu Sync Gradle selesai.
3. Jalankan aplikasi di emulator. Aplikasi mengakses backend di `http://10.0.2.2:3000/api/v1/` (diatur di `app/build.gradle.kts`).

**Akun Admin demo:**

| Email | Kata Sandi |
|---|---|
| admin@klinikios.com | Admin12345 |

## 10. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi mobile Klinik iOS berdasarkan riwayat pengerjaan dan git commit:

### 🗓️ Minggu 1 (9 – 15 November 2026)

- **Tema dan Judul**: Tema UMKM, judul Klinik iOS, disetujui asisten (11 Nov).
- **Konsep Awal**: Entitas, relasi, peran, dan alur aplikasi (11–12 Nov).

### 🗓️ Minggu 2 (16 – 22 November 2026)

- **SRS Bab 1 dan 2** (v0.1): Introduction dan Overall Description.

### 🗓️ Minggu 3 (23 – 28 November 2026)

- **Repository dan README** (`57c5307`, `37a981c`): Pembuatan repository dan README awal.
- **Finalisasi Rancangan**: 6 entitas beserta tipe data, 4 status pengaduan, aturan invoice, endpoint REST API, dan teknologi.
- **SRS Bab 3–6** (v0.2): 8 fitur dengan 40 REQ, antarmuka, kebutuhan nonfungsional, relasi tabel, dan kamus data.
- **Revisi SRS** (v1.0): Peringkasan, revisi Bab 4–5, kamus data, dan glosarium.
- **Sinkronisasi README** (`e0aa111`): README disesuaikan dengan SRS.

### 🗓️ Minggu 4 (29 November – 6 Desember 2026)

- **Diagram SRS**: Use case dengan include dan extend ke Login, 34 activity diagram per operasi CRUDS, dan ERD notasi Chen.
- **Finalisasi SRS** (v1.2): Penyesuaian Stimulus/Response per diagram dan pengumpulan SRS akhir.

### 🗓️ Minggu 5 (7 – 13 Desember 2026)

- **Setup Project Android** (`c95b3fe`): Project Jetpack Compose Klinik iOS (minSdk 24) beserta dependensi Navigation, ViewModel, Retrofit, kotlinx.serialization, OkHttp, DataStore, dan Coil sesuai SRS 4.3.

### 🗓️ Minggu 6 (14 – 20 Desember 2026)

- **Backend REST API** ([0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS)): Skema database MySQL, setup Express, dan endpoint autentikasi (registrasi, login, refresh token, logout, profil).
- **Konfigurasi Backend** (`60020a4`): Alamat backend sebagai `BASE_URL` di `build.gradle.kts`.
- **Lapisan Data Autentikasi** (`098b6e4`, `3de27b4`, `b35669a`, `8122b80`, `53816ca`): DataPengguna, ServiceApiAuth, SesiLogin dengan DataStore, RepositoryAuth, dan ContainerApp dengan pembaruan token otomatis.
- **Resource dan Komponen Bersama** (`06e4e73`, `f24df65`, `4d91073`, `941f1c1`): String dan dimen halaman autentikasi, pembaca pesan error dari backend, destinasi halaman, KlinikTopAppBar, serta tampilan loading dan error.
- **ViewModel Autentikasi** (`95e249b`, `fbc74f4`, `71f3d81`, `c1ba1d7`, `bc61d1f`): LoginViewModel, RegistrasiViewModel dengan validasi input (nama hanya huruf dan spasi, format email, nomor HP, kata sandi, konfirmasi), SplashViewModel, ProfilViewModel, dan PenyediaViewModel.
- **Halaman Autentikasi** (`1486293`, `a7a161e`, `b163d22`, `39ecb6d`): Halaman Login, Registrasi, Splash, dan Profil.
- **Validasi Backend** ([0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS)): Aturan nama dan email registrasi disamakan dengan aplikasi.

### 🗓️ Minggu 7 (21 – 27 Desember 2026)

- **Navigasi Autentikasi** (`7a50aa9`): PetaNavigasi untuk Splash, Login, Registrasi, dan Profil, lalu dihubungkan ke MainActivity.
- **Pengujian di Emulator**: Validasi registrasi, registrasi dan login, login otomatis lewat Splash, keluar, serta tampilan saat server tidak terhubung.
