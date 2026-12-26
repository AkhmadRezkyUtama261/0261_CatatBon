# CatatBon — Aplikasi Android Manajemen Daftar Penghutang & Cicilan Pribadi

CatatBon merupakan aplikasi Android berbasis **Kotlin Jetpack Compose (MVVM)** yang membantu pengguna mencatat daftar penghutang pribadi, memantau sisa hutang & cicilan (`Hutang Dibayar`), mendeteksi keterlambatan jatuh tempo (`lewat dari batas`), serta mengekspor laporan CSV. **Admin** memiliki akses khusus untuk memverifikasi akun baru (`PENDING` → `ACTIVE`), membekukan (`FROZEN`), mengaktifkan kembali, dan menghapus akun pengguna.

## Teknologi & Arsitektur
- **UI:** Kotlin, Jetpack Compose (Material 3), Navigation Compose
- **Arsitektur:** MVVM (`StateFlow` + `ViewModel` + `Repository`)
- **Networking:** Retrofit 2, OkHttp 4 (`AuthInterceptor` Bearer JWT), Gson, Coroutines
- **Sesi Lokal:** `SharedPreferences` (`TokenManager` — tanpa Room Database sesuai ketentuan PAM 2026)
- **Backend API:** Terhubung ke repo [`0261_CatatBon_PWS`](https://github.com/AkhmadRezkyUtama261/0261_CatatBon_PWS) (Node.js, Express, Sequelize, PostgreSQL Supabase)

## Fitur Utama
- **Autentikasi & Otorisasi:** Login, Register (default `PENDING`), JWT Bearer Token, pemisahan halaman Role `USER` dan `ADMIN`.
- **Dashboard:** Ringkasan jumlah penghutang aktif, total sisa hutang, total terkumpul, dan grafik status (`Belum Lunas`, `Lewat dari Batas`, `Lunas`).
- **Manajemen Kontak Penghutang (CRUDS):** Tambah, lihat, cari, edit, dan hapus kontak (nama, alamat, nomor telepon).
- **Tambah & Daftar Penghutang (CRUDS):** Pilih kontak dengan pencarian, input nominal & tanggal pelunasan, filter status, dan peringatan `"<Nama> lewat dari batas"`.
- **Detail Penghutang & Cicilan (`Hutang Dibayar`):** Catat pembayaran cicilan/pelunasan otomatis mengurangi sisa hutang hingga `LUNAS`, riwayat cicilan, dan hapus hutang/cicilan.
- **Export Laporan CSV:** Ekspor daftar penghutang ke file `.csv` lokal.
- **Panel Admin:** Cari & filter pengguna (`PENDING`, `ACTIVE`, `FROZEN`), verifikasi akun, bekukan/aktifkan kembali, dan hapus akun.

## Update Progress (Week 9 - 16)

| Week | Update Progress |
| :--- | :--- |
| **Week 9** | Bikin github `0261_CatatBon` |
| **Week 10** | First commit dan kelola DB |
| **Week 11** | Bikin SRS dan revisi |
| **Week 12** | Buat database di Postgres |
| **Week 13** | Implementasi struktur MVVM Jetpack Compose: konfigurasi Retrofit/OkHttp/JWT, model data, repository, halaman Login & Register, Dashboard + grafik, Kontak (CRUDS), Daftar & Tambah Penghutang, Detail + fitur Hutang Dibayar, Export CSV, Panel Admin, dan Navigasi utama |
| **Week 14** | |
| **Week 15** | |
| **Week 16** | |
