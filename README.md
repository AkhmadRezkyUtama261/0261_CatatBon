# CatatBon — Aplikasi Android Manajemen Daftar Penghutang & Cicilan Pribadi

CatatBon merupakan aplikasi Android berbasis **Kotlin Jetpack Compose (MVVM)** yang membantu pengguna mencatat daftar penghutang pribadi, memantau sisa hutang & cicilan (`Hutang Dibayar`), mendeteksi keterlambatan jatuh tempo (`lewat dari batas`), serta mengelola arsip laporan CSV lokal. **Admin** memiliki akses khusus untuk memverifikasi akun baru (`PENDING` → `ACTIVE`), membekukan (`FROZEN`), mengaktifkan kembali, menambah, mengedit, dan menghapus akun pengguna.

## Teknologi & Arsitektur
- **UI:** Kotlin, Jetpack Compose (Material 3 + Canvas Donut Chart + DatePicker + LinearProgressIndicator), Navigation Compose
- **Arsitektur:** MVVM (`StateFlow` + `ViewModel` + `ViewModelProvider.Factory` + `Repository`)
- **Networking:** Retrofit 2, OkHttp 4 (`AuthInterceptor` + `TokenAuthenticator` auto-refresh JWT), Gson, Coroutines
- **Sesi & File Lokal:** `SharedPreferences` (`TokenManager` — tanpa Room Database sesuai ketentuan PAM 2026) & internal storage `context.filesDir` untuk arsip CSV (`CsvExporter` + `FileProvider`)
- **Backend Live (Vercel + Supabase):**
  - Repository Backend: [`0261_CatatBon_PWS`](https://github.com/AkhmadRezkyUtama261/0261_CatatBon_PWS)
  - Base URL API: `https://0261-catat-bon-pws.vercel.app/api/`
  - Dokumentasi Swagger: `https://0261-catat-bon-pws.vercel.app/api-docs`

## Fitur Utama (Selaras dengan SRS)
- **Autentikasi & Otorisasi:** Login, Register (`PENDING` + redirect hijau ke Login), toggle tampilkan password, validasi email, JWT Access + Auto Refresh Token dengan notifikasi sesi berakhir, pemisahan halaman Role `USER` dan `ADMIN`.
- **Dashboard:** Jumlah orang ngutang aktif, total sisa hutang, total piutang tercatat, **grafik Canvas Donut** + legend status (`Belum Lunas`, `Lewat dari Batas`, `Lunas`), Empty State, menu cepat (`Tambah Penghutang`, `Daftar Penghutang`, `Tambah & Kelola Kontak`, `Laporan CSV`), ikon `Profil`, dan dialog konfirmasi Logout.
- **CRUDS 1 — Manajemen Kontak Penghutang:** Tambah, lihat, cari real-time, edit (dengan validasi inline merah), dan hapus kontak (konfirmasi AlertDialog + proteksi HTTP 409 jika masih punya hutang).
- **CRUDS 2 — Tambah & Daftar Penghutang:** Pilih kontak berbasis Search, nominal dengan pratinjau Rupiah & DatePicker tanggal pelunasan (`Submit` / `Batal`), filter status, menu titik tiga (`⋮`) untuk Edit & Hapus langsung di kartu, dan peringatan `"<Nama> lewat dari batas"`.
- **CRUDS 3 — Detail Penghutang & Cicilan (`Hutang Dibayar`):** Progress bar pelunasan, pencatatan cicilan manual (tanpa payment gateway) yang otomatis mengurangi sisa hutang hingga `LUNAS`, **pencarian/filter riwayat cicilan**, edit cicilan, dan hapus cicilan dengan dialog konfirmasi.
- **CRUDS 4 — Arsip Laporan CSV Lokal (`CsvReportScreen`):** Ekspor `.csv` ke `context.filesDir`, baca/pratinjau isi tabel CSV (`FileInputStream`/`BufferedReader`), ubah nama file (`File.renameTo()` dengan validasi), cari nama berkas, bagikan via `FileProvider`, dan hapus file dengan dialog konfirmasi.
- **CRUDS 5 — Panel Admin:** Cari & filter pengguna (`PENDING`, `ACTIVE`, `FROZEN`), tambah akun, menu titik tiga (`⋮`) untuk **Edit Akun** (`PUT /api/admin/users/:id`) & Hapus Akun, Verifikasi, **Bekukan (dengan AlertDialog konfirmasi)**, Aktifkan Kembali, serta proteksi anti bekukan/hapus diri sendiri.
- **Profil & Logout (`ProfileScreen`):** Menampilkan data akun lengkap (`GET /api/auth/me`) dan tombol **Keluar / Logout** dengan AlertDialog konfirmasi (`Ya`/`Tidak`) yang menghapus token lokal dan backstack.

## Update Progress (Week 9 - 16)

| Week | Update Progress |
| :--- | :--- |
| **Week 9** | Bikin github `0261_CatatBon` |
| **Week 10** | First commit dan kelola DB |
| **Week 11** | Bikin SRS dan revisi |
| **Week 12** | Buat database di Postgres |
| **Week 13** | Implementasi struktur MVVM Jetpack Compose lengkap (Auth + Auto-Refresh JWT, Dashboard, Kontak CRUDS, Daftar/Tambah/Edit Hutang + DatePicker, Detail + Hutang Dibayar + Edit Cicilan, Export CSV, Panel Admin, Navigasi Compose) |
| **Week 14** | Hubungkan `BASE_URL` ke backend produksi Vercel (`0261-catat-bon-pws.vercel.app`), tambah toggle password, progress bar pelunasan, pratinjau Rupiah, `FileProvider` share CSV, dan unit test `FormatUtilsTest` |
| **Week 15** | Audit penuh keselarasan SRS: tambah `CsvReportScreen` (CRUDS file lokal lengkap), `ProfileScreen`, grafik Canvas Donut Dashboard, konfirmasi Logout/Bekukan, Edit Akun Admin (`PUT`), pencarian riwayat cicilan, menu titik tiga (`⋮`) hutang & admin, serta unit test `CsvExporterValidationTest` |
| **Week 16** | Verifikasi akhir Gradle (`testDebugUnitTest` & `assembleDebug`) serta persiapan demo aplikasi terhubung Vercel + Supabase |