# Modernisasi Lapak_Digital_MobileApp (NuSify)

Catatan perubahan teknis untuk repository **Lapak_Digital_MobileApp** (branch `modernisasi`).

## Ringkasan Versi (Sebelum vs Sesudah)

| Komponen | Sebelum | Sesudah |
| --- | --- | --- |
| Gradle Wrapper | `9.5.1` | `9.6.0` |
| Android Gradle Plugin (`agp`) | `9.1.1` | `9.5.3` (`compileSdk` `37` / `minorApiLevel = 1`) |
| Kotlin Multiplatform | `2.4.20` | `2.5.0` |
| Compose Multiplatform / Material 3 | `1.12.1` / `1.12.0-alpha03` | `1.13.0` / `1.13.0` (stabil) |
| Ktor Client | `3.1.1` | `3.6.2` (+ `ktor-client-mock` di test) |
| Koin DI | `4.0.2` | `4.2.2` |
| Navigation Compose (JetBrains) | `2.8.0-alpha10` | `2.10.0` (stabil) |
| Coil 3 (`coil-compose`, `coil-network-ktor3`) | `3.1.0` | `3.7.0` |
| Kotlinx Coroutines / Serialization | `1.10.1` / `1.8.0` | `1.11.0` / `1.13.0` |
| AndroidX Credentials / GoogleId | `1.3.0` / `1.1.1` | `1.6.0` / `1.2.1` |
| Secure Token Storage (Android) | `androidx.security:security-crypto:1.1.0-alpha06` (deprecated) | `androidx.datastore:datastore-preferences:1.3.0` + `com.google.crypto.tink:tink-android:1.24.0` |
| Unit Tests (`commonTest` + `androidHostTest`) | 2 placeholder test | 11 test (`TokenManagerTest`, `CatalogLogicTest`, `AuthFlowTest` + baseline) |

## Perubahan Utama dan Alasannya

### 1. Upgrade Stack Kotlin Multiplatform & Gradle
- Memperbarui Gradle Wrapper (`9.6.0`), AGP (`9.5.3`), Kotlin (`2.5.0`), dan Compose Multiplatform (`1.13.0`), termasuk memindahkan Material3 dan Navigation dari versi `alpha` ke rilis stabil (`1.13.0` dan `2.10.0`).
- Mengkonfigurasi `compileSdk { version = release(37) { minorApiLevel = 1 } }` pada `:shared` dan `:androidApp` sesuai kebutuhan Compose `1.13.0`, mengekspos `api(libs.compose.material3)` untuk menghilangkan warning `SnackbarHostState` pada `Previews.kt`, serta mengaktifkan `-Xexpect-actual-classes`.

### 2. Migrasi `androidx.security:security-crypto` ke DataStore + Google Tink
- `EncryptedSharedPreferences` dan `MasterKey` pada `androidx.security:security-crypto` berstatus deprecated dan dihentikan pengembangannya.
- Mengekstrak interface `KeyValueStorage` di `commonMain` yang diimplementasikan oleh `SecureStorage` (dan dapat digantikan in-memory fake pada unit test).
- Mengimplementasikan ulang `SecureStorage.android.kt` menggunakan **Jetpack Preferences DataStore (`1.3.0`)** dan **Google Tink (`1.24.0` AES256-GCM)** dengan keyset yang dienkripsi Android Keystore (`android-keystore://nusify_master_key`) serta associated data per nama key.
- Memberi prefix key (`nusify_sec_`) pada `SecureStorage.ios.kt` agar pemanggilan `clear()` tidak menghapus entri `NSUserDefaults` milik sistem iOS.

### 3. Perbaikan Konfigurasi, Bug Jaringan, Thread-Safety, & Navigasi
- **Konfigurasi Eksplisit (`AppConfig`):** Menghapus `ObfuscatedSecrets.kt` (XOR masking atas URL publik & placeholder OAuth Client ID) dan menggantinya dengan `AppConfig` + file `local.properties.example`. Google Sign-In otomatis mendeteksi status placeholder sehingga fallback lokal berjalan eksplisit saat client ID belum diisi.
- **Perbaikan `AuthRemoteDataSource`:** Memperbaiki bug Ktor double-receive di `exchangeGoogleToken` (yang sebelumnya memanggil `response.body<T>()` dua kali pada satu `HttpResponse`, memicu exception yang tertelan dan selalu jatuh ke mock user bahkan ketika respons HTTP `200 OK`). Sekarang JSON dibaca sekali dengan `bodyAsText()`.
- **Thread-Safety `CatalogRepositoryImpl`:** Melindungi `inMemoryCache` dengan `Mutex` agar akses bersamaan antar-coroutine tetap aman.
- **Menyambungkan Stub Checkout:** Mengganti komentar kosong `onNavigateToCheckout` di `AppNavigation.kt` dengan rute `AppRoutes.CHECKOUT` menuju `CheckoutSummaryScreen.kt` agar user dapat melihat rincian harga paket, diskon durasi, input domain, dan konfirmasi mode demo.

### 4. Penambahan Unit Test KMP Nyata
- Menambahkan `TokenManagerTest`, `CatalogLogicTest`, dan `AuthFlowTest` menggunakan `kotlinx-coroutines-test`, Ktor `MockEngine`, dan `InMemoryKeyValueStorage` (seluruh 11 test lulus pada `:shared:testAndroidHostTest`).

## Batas Verifikasi & Hal yang Perlu Dites Manual

1. **Verifikasi iOS (`iosApp`, `:shared:iosSimulatorArm64Test`):** **Belum diverifikasi** karena proses dilakukan di lingkungan Windows (memerlukan macOS dan Xcode).
2. **Tampilan UI & Enkripsi Tink Perangkat Nyata:** Jalankan `:androidApp` pada Android Emulator atau perangkat fisik di Android Studio untuk memverifikasi alur UI (`MainScreen`, `FeaturesScreen`, `CheckoutSummaryScreen`, `LoginScreen`), Certificate Pinning ke `fakestoreapi.com`, serta operasi keyset Tink di Android Keystore.
3. **Google Sign-In Production:** Daftarkan SHA-1 aplikasi Android di Google Cloud Console dan panggil `AppConfig.configure(googleServerClientId = ...)` dari konfigurasi lokal/build saat menguji Credential Manager dengan akun Google nyata.
