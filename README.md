# TernakKU

Aplikasi manajemen katalog hewan ternak Android yang dibangun dengan Kotlin, Jetpack Compose, Material 3, dan arsitektur MVVM. Aplikasi terhubung ke RESTful API backend Node.js/Express/MySQL dengan autentikasi JWT.

## Fitur

- Login dan logout dengan JWT.
- Dashboard ringkasan katalog (total, tersedia, terjual).
- Daftar katalog hewan dengan loading, empty state, dan error state.
- Detail hewan.
- Tambah dan edit data hewan.
- Hapus hewan dengan konfirmasi.
- Refresh data saat kembali ke halaman katalog.
- Penyimpanan token JWT di DataStore.

## Tech Stack

- Kotlin, Jetpack Compose, Material 3
- MVVM, ViewModel, StateFlow, Repository Pattern
- Retrofit + OkHttp
- DataStore Preferences
- Navigation Compose
- Backend: Node.js, Express.js, MySQL, Sequelize, JWT

## Struktur Project

```
app/src/main/java/com/example/ternakku/
├── MainActivity.kt
├── TernakKUApplication.kt
├── data/
│   ├── local/          # AuthDataStore
│   ├── remote/         # Retrofit, API interface, interceptor
│   └── repository/     # Implementasi repository
├── domain/
│   ├── model/          # Hewan, UserSession
│   └── repository/     # Interface repository
├── di/                 # Wiring manual dependensi
├── presentation/
│   ├── auth/           # Login
│   ├── dashboard/      # Dashboard
│   ├── katalog/        # Daftar katalog
│   ├── detail/         # Detail hewan
│   ├── form/           # Tambah/edit katalog
│   ├── profile/        # Profil dan logout
│   ├── components/     # Komponen bersama
│   └── navigation/     # Navigasi Compose
├── ui/                 # Theme dan provider aplikasi
└── util/               # Error mapping, formatter, session manager
```

## Konfigurasi API

Base URL default di debug: `http://10.0.2.2:3000/api/v1` (emulator Android mengarah ke localhost host).

Untuk perangkat fisik, gunakan IP LAN komputer atau jalankan:

```bash
adb reverse tcp:3000 tcp:3000
```

Base URL dapat diubah di `local.properties`:

```properties
API_BASE_URL=http://10.0.2.2:3000/api/v1
```

Endpoint yang digunakan:

- `POST /auth/login`
- `GET /hewan`
- `GET /hewan/:id`
- `POST /hewan`
- `PUT /hewan/:id`
- `DELETE /hewan/:id`

Semua endpoint hewan memerlukan header:

```
Authorization: Bearer <token>
```

Token disimpan di DataStore dan otomatis ditambahkan oleh `AuthInterceptor`. Jika server merespons `401` atau `403`, aplikasi menghapus sesi dan mengarahkan pengguna ke halaman login.

## Menjalankan

1. Jalankan backend di port 3000 dan pastikan MySQL aktif.
2. Buka project di Android Studio atau build dari terminal:

```bash
./gradlew assembleDebug
```

3. Jalankan APK di emulator atau perangkat.

Output APK:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Pengujian Manual

1. Login dengan email dan password yang terdaftar.
2. Periksa dashboard menampilkan ringkasan katalog.
3. Buka katalog, tambah hewan dengan nama, jenis, harga, dan tanggal lahir.
4. Periksa data muncul di daftar dan detail.
5. Edit data hewan, periksa perubahan tersimpan.
6. Hapus hewan, konfirmasi, periksa data hilang dari daftar.
7. Uji katalog kosong dengan akun tanpa data.
8. Uji logout dan buka kembali aplikasi: pengguna harus diminta login.
9. Uji error dengan server mati: aplikasi menampilkan pesan dan tidak crash.

Catatan: build debug mengaktifkan `usesCleartextTraffic` karena backend menggunakan HTTP. Untuk production, gunakan HTTPS dan hapus konfigurasi cleartext.

## Repository

- Branch `main`: source code aplikasi Android.
- Branch `backend`: source code backend RESTful.
- Repository harus public dan memiliki minimal 15 commit pada `main` serta minimal 1 commit pada `backend`.
