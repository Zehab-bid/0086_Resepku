# 🍽️ ResepKu

Aplikasi Android untuk menyimpan, mengelola, mencari, dan mengeksplorasi resep masakan.  
Dibangun sebagai proyek akhir kuliah dengan arsitektur MVVM dan REST API sendiri.

---

## Tech Stack

| Lapisan | Teknologi |
|---------|-----------|
| Android | Kotlin, Jetpack Compose, Navigation Compose, ViewModel, StateFlow |
| Network | Retrofit 2, OkHttp 4, Gson |
| Storage | DataStore Preferences (token) |
| Gambar  | Coil Compose |
| Backend | Node.js, Express |
| Database | MySQL 8 |
| Auth | JWT (Access Token 15m + Refresh Token 7d), bcrypt |

---

## Cara Menjalankan Backend

### Prasyarat
- Node.js ≥ 18
- MySQL 8 berjalan di lokal

### Langkah
```bash
# 1. Masuk ke folder backend
cd backend

# 2. Salin file konfigurasi dan isi nilainya
cp .env.example .env
# Edit .env: isi DB_HOST, DB_USER, DB_PASSWORD, DB_NAME, JWT_ACCESS_SECRET, JWT_REFRESH_SECRET

# 3. Install dependency
npm install

# 4. Jalankan schema SQL di MySQL (cukup sekali)
# Buka MySQL client, lalu jalankan:
# source /path/ke/resepku/backend/schema.sql

# 5. Seed data awal (admin + 5 kategori)
npm run seed

# 6. Jalankan server
npm start
# atau npm run dev (dengan auto-reload via nodemon)
```

Server berjalan di `http://localhost:3000`. Uji dengan membuka `backend/requests.http` di VS Code (ekstensi REST Client).

---

## Cara Menjalankan Android

1. Buka **Android Studio**
2. Pilih **File → Open** → arahkan ke folder `android/`  
   *(bukan folder root `resepku/`)*
3. Tunggu **Gradle Sync** selesai
4. Pastikan emulator atau HP sudah terhubung
5. Klik **Run ▶** (Shift+F10)

> **Catatan:** Jika menggunakan HP fisik (bukan emulator), ganti `BASE_URL` di  
> [`RetrofitClient.kt`](android/app/src/main/java/com/resepku/app/data/remote/RetrofitClient.kt)  
> dari `http://10.0.2.2:3000/` ke `http://<IP-laptop>:3000/`

---

## Akun Default & Pengujian Peran

| Email | Password | Role | Keterangan |
|-------|----------|------|------------|
| admin@resepku.com | Admin123 | admin | Dapat mengelola (tambah, ubah, hapus) kategori |
| *(daftar via Register)* | *(min 8 karakter)* | user | Hanya dapat melihat dan mencari kategori |

---

## Daftar Endpoint API

### Autentikasi
- `POST /auth/register` — daftar akun user baru
- `POST /auth/login` — login, mendapat access token (15m) & refresh token (7d)
- `POST /auth/refresh` — perbarui access token
- `POST /auth/logout` — hapus refresh token
- `GET /auth/me` — profil user saat ini (butuh token)

### Kategori
- `GET /categories?q=` — daftar kategori urut A–Z beserta `recipe_count` (user & admin)
- `GET /categories/:id` — detail kategori berdasarkan ID (user & admin)
- `POST /categories` — tambah kategori baru, nama wajib maks 50 karakter & unik (khusus admin)
- `PUT /categories/:id` — ubah nama dan deskripsi kategori (khusus admin)
- `DELETE /categories/:id` — hapus kategori; ditolak `409` jika masih dipakai resep (khusus admin)

### Resep
- `GET /recipes?q=&category=&mine=` — daftar resep publik + milik sendiri (admin lihat semua), pencarian judul/bahan, filter kategori & resep saya, urut terbaru
- `GET /recipes/:id` — detail resep (resep privat milik orang lain ditolak `403`)
- `POST /recipes` — tambah resep baru dengan validasi judul, kategori, durasi, porsi, kesulitan, dan `is_public`
- `PUT /recipes/:id` — ubah resep (hanya pemilik resep)
- `DELETE /recipes/:id` — hapus resep (pemilik resep atau admin; bahan terhapus otomatis via cascade)

---

## Catatan Progres

### Minggu 2 — Manajemen Kategori & Otorisasi UI
- **CRUDS Kategori Backend** (`08c8405`, `a0bcb2e`, `58c00e0`, `f784e86`): Penambahan migrasi unik nama kategori (`002_categories_unique.sql`), endpoint daftar/pencarian kategori dengan `recipe_count` lewat `LEFT JOIN`, validasi input serta proteksi endpoint tambah/ubah/hapus khusus `admin`, penolakan `409` jika kategori masih dipakai resep, dan pembaruan `requests.http`.
- **Fitur Kategori Android (MVVM)** (`feabfdf`, `3e72470`, `3a9bd90`, `4068578`): Penambahan `CategoryDto`, endpoint kategori pada `ApiService`, `CategoryRepository` dengan parser error respons, `CategoryViewModel` (`StateFlow` + pencarian debounce 400 ms), `CategoryListScreen` dengan kontrol dinamis sesuai peran, `CategoryFormScreen` dengan validasi per field di `Validator`, serta dialog konfirmasi hapus dan Snackbar feedback.
- **Navigasi Utama & Otorisasi UI** (`a426beb`, `33a3515`): Penggantian placeholder dengan kerangka `Scaffold` + `NavigationBar` (Beranda, Kategori, Profil), penyimpanan `userId` & `email` serta pengecekan `isAdmin` terpusat di `TokenManager`/`AuthViewModel`, `ProfileScreen` dengan tombol Logout, dan pengalihan otomatis ke Login saat refresh token gagal dari layar mana pun.

### Minggu 3 — Manajemen Resep (CRUDS) & Eksplorasi
- **CRUDS Resep Backend & Seeder** (`9df2ee6`, `0ec2064`, `70f9716`, `367c2e3`): Implementasi endpoint `GET /recipes` (pencarian judul atau nama bahan via subquery `EXISTS`, filter kategori & `mine=true`, kontrol visibilitas publik/privat), `GET /recipes/:id`, `POST /recipes` dengan validasi lengkap, `PUT /recipes/:id` khusus pemilik, `DELETE /recipes/:id` untuk pemilik/admin, serta penambahan 3 contoh resep publik di `seed.js` dan contoh request di `requests.http`.
- **Eksplorasi, Detail & Form Resep Android** (`fcf2702`, `c202e2d`, `bffe60e`, `25682c4`, `fa65615`): Pembuatan `RecipeDto`, `RecipeRepository`, dan `RecipeViewModel` (debounce 400 ms & filter chip), penggantian Beranda menjadi `RecipeListScreen` dengan chip filter (`Semua`, `Resep Saya`, dan daftar kategori), `RecipeDetailScreen` dengan kontrol ubah/hapus sesuai kepemilikan/peran serta placeholder bahan, `RecipeFormScreen` dengan validasi per field di `Validator`, dan dialog konfirmasi hapus resep.

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek ResepKu yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 🗓️ Minggu 1 (24 November 2026)

- **Inisialisasi & Setup Lingkungan** ( `52b4dab` , `17a151f` , `3dc9d5e` ): Inisialisasi struktur direktori proyek, konfigurasi `.gitignore`, inisialisasi backend Express.js, konfigurasi koneksi pool MySQL 2, integrasi version catalog Android (`libs.versions.toml`), dan perizinan akses jaringan (`INTERNET` serta `usesCleartextTraffic`).
- **Perancangan Basis Data & Seeder** ( `e6bb9ea` , `faa8b8b` ): Desain skema basis data menyeluruh (`schema.sql`) mencakup relasi tabel `users`, `categories`, `recipes`, `ingredients`, `collections`, `collection_recipes`, dan `refresh_tokens`, implementasi script seeder (`seed.js`) akun admin dan 5 kategori default, serta penyusunan berkas uji coba request HTTP (`requests.http`).
- **Layanan Autentikasi & Otorisasi Backend** ( `f8f02b0` , `0d86191` , `8f84e11` ): Implementasi endpoint registrasi pengguna dengan enkripsi password `bcrypt`, endpoint login dengan penerbitan token ganda (Access Token JWT 15 menit & Refresh Token 7 hari), endpoint refresh token, pembatalan sesi via endpoint logout, endpoint proteksi profil pengguna (`/auth/me`), serta middleware verifikasi JWT (`verifyToken`) dan proteksi hak akses (`requireRole('admin')`).
- **Lapisan Jaringan & Penyimpanan Sesi Android** ( `99c19fd` , `3919641` ): Integrasi `RetrofitClient` berbasis OkHttp dan Gson Converter, perancangan DTO request/response, pengelolaan token persisten dengan `DataStore Preferences` (`TokenManager`), serta pembuatan `AuthInterceptor` (injeksi otomatis header Bearer) dan `TokenAuthenticator` (penanganan error 401 dan auto-refresh token tanpa memutus alur pengguna).
- **Antarmuka & Pengelolaan State Autentikasi** ( `52b004b` , `a8a905d` , `865297b` , `650ad0d` ): Penerapan tema Material 3 warna oranye-krem bertema kuliner, pemisahan logika validasi input formulir pada utility `Validator`, perancangan arsitektur MVVM dengan `AuthViewModel` berbasis `StateFlow` dan `AuthUiState`, pembuatan antarmuka `LoginScreen` dengan toggle visibilitas password, antarmuka `RegisterScreen` dengan pesan error real-time per field, serta penyesuaian konfigurasi workspace IDE.
- **Navigasi & Dasbor Placeholder** ( `c14983f` , `39922fd` ): Implementasi navigasi deklaratif menggunakan Navigation Compose (`AppNavGraph`) dengan penentuan rute awal dinamis berdasarkan ketersediaan token aktif, pembuatan antarmuka `HomeScreen` placeholder berfitur informasi sapaan nama pengguna, badge peran akun, tombol aksi logout, dan pembaruan dokumentasi linimasa proyek.

### 🗓️ Minggu 2–3 (3 Desember 2026)

- **Endpoint CRUDS Kategori & Migrasi Unik** ( `08c8405` , `a0bcb2e` , `58c00e0` , `f784e86` ): Pembuatan endpoint `GET`, `POST`, `PUT`, `DELETE` kategori dengan pencarian nama, hitung resep via `LEFT JOIN`, migrasi `002_categories_unique.sql`, proteksi peran admin, penolakan `409` saat kategori masih dipakai resep, dan dokumentasi `requests.http`.
- **Fitur Kategori & Navigasi Utama Android** ( `feabfdf` , `3e72470` , `3a9bd90` , `4068578` , `a426beb` , `33a3515` , `0ad473b` ): Implementasi `CategoryRepository`, `CategoryViewModel` (debounce 400 ms), `CategoryListScreen`, `CategoryFormScreen`, dialog konfirmasi hapus kategori, `Scaffold` dengan bottom navigation 3 tab, serta `ProfileScreen` dengan logout dan pengalihan otomatis saat sesi gagal refresh.
- **Endpoint CRUDS Resep & Data Contoh** ( `9df2ee6` , `0ec2064` , `70f9716` , `367c2e3` ): Pembuatan endpoint daftar, pencarian judul/bahan, filter kategori & resep saya, detail dengan cek privasi, tambah/ubah/hapus dengan otorisasi pemilik & admin, serta seeder 3 resep publik awal.
- **Eksplorasi, Detail & Form Resep Android** ( `fcf2702` , `c202e2d` , `bffe60e` , `25682c4` , `fa65615` ): Pembuatan `RecipeRepository`, `RecipeViewModel`, `RecipeListScreen` pada tab Beranda dengan chip filter, `RecipeDetailScreen`, `RecipeFormScreen` dengan validasi per field, serta dialog konfirmasi hapus resep.

---

## Status Fitur

| Fitur | Status | Minggu |
|-------|--------|--------|
| Authentication (login, register, JWT, refresh, logout) | ✅ Selesai | 1 |
| Otorisasi (role admin/user, middleware verifyToken & requireRole) | ✅ Dasar selesai | 1 |
| Otorisasi UI (perbedaan kontrol admin vs user, navigasi utama) | ✅ Selesai | 2 |
| Manajemen Kategori | ✅ Selesai | 2 |
| Manajemen Resep (CRUDS) | ✅ Selesai | 3 |
| Manajemen Bahan (ingredients) | ✅ Selesai | 4 |
| Koleksi Resep | ✅ Selesai | 5 |
| Manajemen Pengguna (panel admin) | ✅ Selesai | 5 |
| Upload foto lokal (Foto Resep) | ✅ Selesai | 4 |
| UI polish & animasi | 🔜 Belum | 6 |
| Testing (unit & UI) | 🔜 Belum | 6 |

---

## Struktur Folder

```
resepku/
├── android/                   # Project Android Studio
│   └── app/src/main/java/com/resepku/app/
│       ├── data/
│       │   ├── local/         # TokenManager (DataStore)
│       │   ├── remote/        # ApiService, RetrofitClient, Interceptor, dto/
│       │   └── repository/    # AuthRepository, CategoryRepository, RecipeRepository
│       ├── navigation/        # Routes, AppNavGraph
│       ├── ui/
│       │   ├── auth/          # LoginScreen, RegisterScreen, AuthViewModel
│       │   ├── category/      # CategoryListScreen, CategoryFormScreen, CategoryViewModel
│       │   ├── home/          # HomeScreen (NavigationBar 3 tab)
│       │   ├── profile/       # ProfileScreen
│       │   ├── recipe/        # RecipeListScreen, RecipeDetailScreen, RecipeFormScreen, RecipeViewModel
│       │   └── theme/         # Color, Theme, Type
│       └── util/              # Resource, Validator, ApiErrorParser
├── backend/
│   ├── migrations/            # 002_categories_unique.sql
│   ├── src/
│   │   ├── config/            # database.js
│   │   ├── controllers/       # authController.js, categoryController.js, recipeController.js
│   │   ├── middleware/        # auth.js (verifyToken, requireRole)
│   │   ├── routes/            # auth.js, categories.js, recipes.js
│   │   ├── utils/             # response.js
│   │   ├── app.js             # Entry point Express
│   │   └── seed.js            # Script seed data awal
│   ├── schema.sql             # Semua tabel MySQL
│   ├── requests.http          # Contoh request (VS Code REST Client)
│   └── .env.example           # Template konfigurasi environment
└── README.md
```
