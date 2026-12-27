# CatatBon — Aplikasi Android Manajemen Daftar Penghutang & Cicilan Pribadi

CatatBon merupakan aplikasi Android berbasis **Kotlin Jetpack Compose (MVVM)** yang membantu pengguna mencatat daftar penghutang pribadi, memantau sisa hutang & cicilan (`Hutang Dibayar`), mendeteksi keterlambatan jatuh tempo (`lewat dari batas`), serta mengekspor dan membagikan laporan CSV. **Admin** memiliki akses khusus untuk memverifikasi akun baru (`PENDING` → `ACTIVE`), membekukan (`FROZEN`), mengaktifkan kembali, menambah, dan menghapus akun pengguna.

## Teknologi & Arsitektur
- **UI:** Kotlin, Jetpack Compose (Material 3 + DatePicker + LinearProgressIndicator), Navigation Compose
- **Arsitektur:** MVVM (`StateFlow` + `ViewModel` + `ViewModelProvider.Factory` + `Repository`)
- **Networking:** Retrofit 2, OkHttp 4 (`AuthInterceptor` + `TokenAuthenticator` auto-refresh JWT), Gson, Coroutines
- **Sesi Lokal:** `SharedPreferences` (`TokenManager` — tanpa Room Database sesuai ketentuan PAM 2026)
- **Backend Live (Vercel + Supabase):**
  - Repository Backend: [`0261_CatatBon_PWS`](https://github.com/AkhmadRezkyUtama261/0261_CatatBon_PWS)
  - Base URL API: `https://0261-catat-bon-pws.vercel.app/api/`
  - Dokumentasi Swagger: `https://0261-catat-bon-pws.vercel.app/api-docs`

## Fitur Utama
- **Autentikasi & Otorisasi:** Login, Register (default `PENDING`), toggle tampilkan password, validasi email, JWT Access + Auto Refresh Token dengan notifikasi sesi berakhir, pemisahan halaman Role `USER` dan `ADMIN`.
- **Dashboard:** Ringkasan jumlah penghutang aktif, total sisa hutang, total piutang tercatat, dan grafik status (`Belum Lunas`, `Lewat dari Batas`, `Lunas`).
- **Manajemen Kontak Penghutang (CRUDS):** Tambah, lihat, cari, edit, dan hapus kontak (nama, alamat, nomor telepon).
- **Tambah & Daftar Penghutang (CRUDS):** Pilih kontak dengan pencarian, input nominal dengan pratinjau Rupiah & DatePicker tanggal pelunasan, filter status, edit nominal/jatuh tempo, dan peringatan `"<Nama> lewat dari batas"`.
- **Detail Penghutang & Cicilan (`Hutang Dibayar`):** Progress bar pelunasan, catat pembayaran cicilan/pelunasan manual otomatis mengurangi sisa hutang hingga `LUNAS`, edit riwayat cicilan, dan hapus hutang/cicilan.
- **Export & Bagikan Laporan CSV:** Ekspor daftar penghutang ke file `.csv` lokal & bagikan melalui `FileProvider`.
- **Panel Admin:** Cari & filter pengguna (`PENDING`, `ACTIVE`, `FROZEN`), tambah akun pengguna, verifikasi akun, bekukan/aktifkan kembali, dan hapus akun.

## Update Progress (Week 9 - 16)

| Week | Update Progress |
| :--- | :--- |
| **Week 9** | Bikin github `0261_CatatBon` |
| **Week 10** | First commit dan kelola DB |
| **Week 11** | Bikin SRS dan revisi |
| **Week 12** | Buat database di Postgres |
| **Week 13** | Implementasi struktur MVVM Jetpack Compose lengkap (Auth + Auto-Refresh JWT, Dashboard, Kontak CRUDS, Daftar/Tambah/Edit Hutang + DatePicker, Detail + Hutang Dibayar + Edit Cicilan, Export CSV, Panel Admin, Navigasi Compose) |
| **Week 14** | Hubungkan `BASE_URL` ke backend produksi Vercel (`0261-catat-bon-pws.vercel.app`), tambah toggle password, progress bar pelunasan, pratinjau Rupiah, `FileProvider` share CSV, dan unit test `FormatUtilsTest` |
| **Week 15** | |
| **Week 16** | |