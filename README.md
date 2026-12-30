# CleanKicks
Aplikasi pemesanan dan tracking cuci sepatu. Android (Jetpack Compose + MVVM + Navigation Compose) dengan backend REST API Node.js/Express dan database MySQL.

## Fitur dan Status
| Fitur | REQ | Status |
|---|---|---|
| Autentikasi & Profil (register, login JWT + refresh token, ubah profil) | 01-02 | ✅ Selesai |
| Katalog Layanan (CRUDS, Admin) + cari (Customer) | 04-06 | ✅ Selesai |
| Pemesanan (buat + foto, lihat, ubah catatan, batalkan) | 07-09 | ✅ Selesai |
| Antrean Pesanan Admin (lihat, cari/filter, ubah status berurutan) | 10-12 | ✅ Selesai |
| Tracking & Foto Before-After | 13-15 | ✅ Selesai |

## Teknologi
Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM (ViewModel + StateFlow), Retrofit/OkHttp, Coil, Node.js, Express, MySQL 8, JWT (access + refresh token), bcrypt, multer (foto disimpan lokal).

## Cara Menjalankan
1. Import `database/schema.sql` ke MySQL.
2. `cd backend`, salin `.env.example` menjadi `.env` lalu isi, kemudian `npm i && npm run dev`.
3. Buka folder project di Android Studio, lalu Run di emulator.
   Untuk HP asli, ubah `SERVER_URL` di `RetrofitClient.kt` ke IP laptop.
4. Jadikan satu akun Admin: `UPDATE users SET role='ADMIN' WHERE email='...';`

## Struktur
- `app/` aplikasi Android
- `backend/` REST API
- `database/` skema MySQL

## Log Progres
- Minggu 1: setup repo, skema MySQL, kerangka backend, setup Android
- Minggu 2: backend REST API lengkap, autentikasi dan profil di Android
- Minggu 3: fitur Customer (katalog, pesan, tracking)
- Minggu 4: fitur Admin (layanan, antrean, tracking) dan finalisasi