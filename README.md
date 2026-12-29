
## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **MediQueue (`0057_MediQueue`)** yang direkonstruksi secara riil berdasarkan riwayat git commit (total **30 commit**):

### Minggu 10 (26 November 2026)
- **Inisialisasi & Lapisan Data Lokal** (`39c393a`, `da95040`): Initial commit repositori, pembuatan model data awal, penyimpanan token berbasis `Preferences DataStore` (`TokenStorage`), dan CRUDS tiket JSON lokal (`LocalTicketStorage`) di `Context.filesDir` tanpa Room Database.

### Minggu 11 (2 Desember 2026)
- **Definisi Endpoint REST API** (`eb1d074`, `e02cc2b`): Perancangan kontrak endpoint Retrofit (`MediQueueApiService`) untuk modul autentikasi, layanan poli, dan pendaftaran/antrean klinik.

### Minggu 12 (7 Desember 2026)
- **Konfigurasi Dependency & Model API** (`bea5e56`, `4578d76`): Penambahan dependency `material-icons-extended` untuk Jetpack Compose serta kelengkapan DTO request, response, dan wrapper `ApiResponse`.
- **Pondasi State Management & Networking JWT** (`a488348`, `d0d739c`): Pembuatan sealed class `UiState` (`Idle`, `Loading`, `Success`, `Error`) serta implementasi `RetrofitClient` (timeout 15 detik), `AuthInterceptor` (`Bearer` token), dan `TokenAuthenticator` (auto refresh token saat `401 Unauthorized`).

### Minggu 13 (17 Desember 2026)
- **Repository & ViewModel Autentikasi** (`b7f4236`, `fb61c23`): Implementasi `AuthRepository` dan `AuthViewModel` berbasis `StateFlow` untuk manajemen sesi, login, register, logout, dan profil pengguna.
- **Layar Autentikasi & Profil** (`0f7847f`, `01ba774`, `6286f9c`, `0eca6b1`): Pembuatan `SplashScreen` (pengecekan sesi & role), `LoginScreen`, `RegisterScreen` (validasi NIK, email, dan password minimal 8 karakter), serta `ProfileScreen` dengan dialog konfirmasi logout.

### Minggu 14 (29 Desember 2026)
- **Integrasi Awal & Lapisan Data Pasien** (`4a38bf4`, `f20f125`, `dfcf483`): Penghubungan `MainActivity` ke `MediQueueNavigator`, pembuatan `MediQueueRepository`, dan `PatientViewModel` untuk pengelolaan layanan poli serta antrean pasien.
- **Fitur Pasien (UI CRUDS)** (`c57cad9`, `9ca4520`, `6cdfc2e`): Pembuatan `PatientHomeScreen`, `PoliListScreen` (daftar, pencarian, dan form pendaftaran pemeriksaan), serta `MyRegistrationsScreen` (riwayat, ubah keluhan, dan batalkan antrean dengan konfirmasi).
- **ViewModel Admin & Dokumentasi** (`e68fd1c`, `2d98205`): Pembuatan `AdminViewModel` untuk manajemen antrean lintas poli dan CRUDS layanan poli, serta pembaruan `README.md`.

### Minggu 15 (29 Desember 2026)
- **Fitur Admin (Dashboard & Kelola Poli)** (`781e4cd`, `82c5307`): Pembuatan `AdminQueueDashboardScreen` (pantau, cari, ubah status, dan hapus antrean) serta `AdminPoliManagementScreen` (CRUDS layanan poli).
- **Tiket Antrean Offline (JSON)** (`737d569`, `9ecd9b9`, `5ba8b82`): Pembuatan `LocalTicketRepository`, `OfflineTicketViewModel`, dan `OfflineTicketsScreen` untuk membaca, mencari, mengubah catatan pribadi, dan menghapus tiket JSON secara luring.
- **Integrasi Navigasi & Finalisasi Repo** (`a7ae4fa`, `3518e4e`, `9363088`): Penyempurnaan `MediQueueNavigator` (Role-Based UI Pasien & Admin + Tiket Offline), kelengkapan panduan menjalankan aplikasi di `README.md`, serta perapihan `.gitignore`.
## Cara Menjalankan
1. Pastikan MySQL aktif dan jalankan `mediqueue-backend/schema.sql`.
2. Atur `.env` di `mediqueue-backend/`, lalu jalankan `npm install` dan `npm run dev`
3. Buka project di Android Studio, Sync Gradle, lalu jalankan di Android Emulator (10.0.2.2:3000).
4. Akun admin default: `admin@mediqueue.com` / `Admin12345`.
