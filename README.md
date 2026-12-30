# Klinik iOS

**Aplikasi Pengaduan Kerusakan dan Estimasi Biaya Servis iPhone dan iPad**

| Informasi | Keterangan |
|---|---|
| Mata kuliah | Pengembangan Aplikasi Mobile (Project Akhir 2026) |
| Pembuat | Meilan Ulfia Nurfari'ah (20240140129) |
| Platform | Android 7.0 (API 24) ke atas, Kotlin, Jetpack Compose |
| Tema | UMKM |
| Repo backend (API) | [0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS) |
| Status | Seluruh fitur aplikasi selesai dan diuji di emulator |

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
| Otorisasi berbasis peran | Menu per peran, backend menolak akses tanpa hak | Selesai (navigasi bawah Admin: Pengaduan, Data Master, Invoice, Profil; Pelanggan: Pengaduan Saya, Invoice Tersimpan, Profil; backend menolak akses tanpa hak dengan kode 403) |
| Navigasi multi-halaman | Navigation Compose | Selesai (autentikasi, Data Master, pengaduan, analisis, invoice, dan Invoice Tersimpan) |
| State management MVVM | ViewModel + Repository | Selesai (ViewModel dan Repository untuk seluruh fitur) |
| Minimal 4 entitas terhubung | 6 entitas (lihat bagian 8) | Selesai (pengguna, perangkat, layanan, sparepart, pengaduan, dan invoice terhubung ke aplikasi) |
| Minimal 5 fitur CRUDS | Perangkat, Layanan, Sparepart, Pengaduan, Invoice | Selesai (kelima fitur sesuai matriks pada bagian 7) |
| REST API dan JSON | Retrofit + kotlinx.serialization | Selesai (seluruh endpoint terhubung, termasuk unggah foto multipart) |
| Database | MySQL | Selesai |
| File storage lokal | Invoice Tersimpan | Selesai (invoice disimpan sebagai file JSON di penyimpanan internal aplikasi dan dapat dibuka tanpa internet) |
| UI Jetpack Compose | Seluruh halaman | Selesai |
| SRS | Bab 1–6, Appendix A, dan diagram | Selesai |
| README | Dokumen ini | Selesai |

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

### 🗓️ Minggu 8 (28 Desember 2026 – 3 Januari 2027)

- **Backend Data Master** ([0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS)): Endpoint kelola dan cari perangkat, layanan, dan sparepart.
- **Tema Aplikasi** (`461e845`): Warna tema biru dengan header putih.
- **Komponen Bersama** (`6784717`, `cae3639`, `b43a70a`, `f66fdba`, `7486bd6`): Status dan fungsi bantu ViewModel, komponen daftar, form, dialog, navigasi bawah, kolom nominal rupiah, dan kolom pilihan dropdown.
- **Kelola Perangkat** (`584deca`, `855c50d`, `0d61472`, `08a404f`, `2ea26da`, `d16e685`, `2ba914e`, `3b782b9`, `dbbe682`, `b39f93f`, `386f6ec`, `51f18b0`, `77b3859`, `46cce0d`): Tambah, lihat, ubah, dan hapus perangkat, pencarian nama model, filter kategori iPhone dan iPad, halaman Data Master, serta navigasi bawah Admin.
- **Kelola Layanan** (`9b0ea22`, `6148053`, `4858d6a`, `cb89e55`, `2696b9c`, `2bef7c9`, `3a30677`, `70cc14b`, `a3ee834`, `3fba7d0`, `2e38476`, `0f76fb1`, `52f6503`): Tambah, lihat, ubah, hapus, dan cari layanan dengan biaya jasa dalam format rupiah.
- **Kelola Sparepart** (`5844491`, `1c20883`, `9e59af8`, `eac71f1`, `9793634`, `d5b3e64`, `f07d462`, `20be626`, `fdc5b85`, `abbe410`, `e199027`, `076cce6`, `c26ab57`): Tambah, lihat, ubah, hapus, dan cari sparepart dengan pilihan perangkat dan layanan, serta filter perangkat dan layanan.
- **Perbaikan Pesan Kesalahan** (`44c60c3`, `6f94888`, `a83e349`): Pesan kesalahan dari server pada form hilang setelah isian diubah.
- **Pengaduan Pelanggan** (`85d2519`, `7d3d52d`, `5d061f3`, `f6653b3`, `242ae95`, `83ac851`, `a59a988`, `30c9e90`, `cbcb887`, `d68e90e`, `b068b72`, `7871750`, `f91de83`, `1bad927`, `6e004ec`, `3a4b6f0`, `ae533d2`): Halaman Pengaduan Saya sebagai beranda Pelanggan, buat, lihat, ubah, dan hapus pengaduan saat berstatus Diadukan, pilihan model dengan pencarian, keluhan 10–1000 karakter yang wajib memuat huruf, foto JPG/PNG maksimal 4 MB dari galeri yang dapat diperbesar, label warna per status, tanggal dalam WIB, serta navigasi bawah Pelanggan.
- **Backend Pengaduan dan Invoice** ([0129_API_KlinikiOS](https://github.com/MeilanUlfia/0129_API_KlinikiOS)): Endpoint pengaduan dengan unggah foto, analisis, cek sparepart, serta terbitkan, ubah, hapus, dan cari invoice.
- **Analisis dan Invoice Admin** (`055ef60`, `89868c1`, `cfc41d3`, `364e777`, `0393a27`, `6ec4c46`, `a0b1c0d`, `5465dcd`, `d3b62e2`, `82c5a91`, `d61f019`, `d16470a`, `988883d`, `0141cfd`, `1a0b042`, `f4583db`, `9eec11a`, `93b0063`, `deaa9d6`, `8b056d5`, `3a8aa47`, `e3b47d1`, `1c0afe4`): Dashboard Pengaduan dengan pencarian dan filter status beserta jumlahnya, analisis pengaduan dengan Cek Sparepart, penetapan status Tidak Bisa Ditangani dan Perlu Cek Langsung, terbitkan invoice dengan biaya yang dapat disesuaikan, ubah invoice dengan alasan perubahan, hapus invoice yang mengembalikan status ke Diadukan, kelola dan cari invoice, serta navigasi bawah Admin lengkap.
- **Invoice Pelanggan dan Invoice Tersimpan** (`f0b7433`, `c546b40`, `2709434`, `6b2d1f7`, `8883429`, `10b5b87`, `b59f463`, `d7ec76d`, `2addeae`, `59144c2`, `009c641`, `8e358ec`): Tombol Lihat Invoice pada pengaduan Bisa Ditangani, simpan invoice ke penyimpanan internal sebagai file JSON, serta daftar dan detail Invoice Tersimpan yang dapat dibuka tanpa internet.
- **Penyesuaian dengan SRS** (`2aa61e6`, `ab1f9f2`, `9bec527`, `8bcb0c8`, `3bb06d1`, `53ae292`, `983e3b4`, `96530d0`, `03ff455`): Dialog pesan berhasil setelah menyimpan dan menghapus data master, mengirim dan menghapus pengaduan, serta menghapus invoice; halaman invoice langsung terbuka setelah invoice diterbitkan; dan tombol Terbitkan Invoice hanya tersedia untuk pengaduan berstatus Diadukan.
- **Orientasi dan Tampilan** (`598a0fc`, `0f144ef`, `7923e9a`, `a512c94`, `510847c`, `aa14968`, `e5ad02f`, `c306c8a`, `e309ed9`, `bf706de`, `ce58cc4`, `936a731`): Aplikasi dikunci dalam orientasi potret dan tema terang, tema baru bergaya Apple dengan latar abu terang dan kartu putih bersudut, tanda merek pada Splash dan Login, label status berbentuk pil, kartu Buat Pengaduan yang baru, ringkasan dashboard berupa kotak per status yang sekaligus menjadi filter, total invoice yang ditonjolkan, ikon pada kartu daftar pengaduan dan invoice serta pada tampilan data kosong, dan teks keterangan yang lebih mudah dibaca.
- **Pengujian di Emulator**: Validasi karakter, panjang, dan nominal pada data master, pengaduan, analisis, dan invoice, penolakan data duplikat dan hapus data yang masih dipakai, pencarian dan filter, alur pengaduan sampai invoice untuk keempat status, hak akses per peran, serta membuka Invoice Tersimpan saat server mati.