# NuSify (Lapak Digital MobileApp)

A Kotlin Multiplatform and Compose Multiplatform mobile application targeting Android and iOS for browsing managed website/cloud subscription plans and product catalogs. Built with Clean Architecture and MVI state management in a shared KMP module (`:shared`), Ktor networking, Koin dependency injection, and encrypted token storage on Android.

## Verified Features

- **Subscription Catalog & Tiered Pricing (`CatalogViewModel`, `MainScreen`, `CheckoutSummaryScreen`):** Interactive duration selection (`1`, `3`, `6`, `12` months) with verified discount calculation (`0%`, `5%`, `10%`, `20%`) and checkout summary navigation flow.
- **Remote Catalog Integration (`CatalogRepositoryImpl`, `CatalogRemoteDataSource`):** Ktor HTTP client fetching products and categories with `Mutex`-guarded in-memory caching and graceful sample data fallback on network errors (verified with Ktor `MockEngine` unit tests).
- **Session & Token Management (`TokenManager`, `AuthRepositoryImpl`, `AuthViewModel`):** Google Sign-In flow orchestration via Credential Manager abstraction, single-read JSON decoding (`AuthRemoteDataSource`), session persistence/restoration, and logout state cleanup (verified via `TokenManagerTest` and `AuthFlowTest`).
- **Encrypted Android Storage (`SecureStorage.android.kt`):** Uses Jetpack Preferences DataStore encrypted with Google Tink (`AES256-GCM`) backed by Android Keystore.
- **Not Yet Verified at Runtime:**
  - Live emulator/device UI screenshots and real Android Keystore hardware encryption round-trips.
  - iOS builds and `iosSimulatorArm64Test` (require macOS and Xcode; unverified on Windows).

## Tech Stack

| Layer | Technology / Library | Version |
| --- | --- | --- |
| Build & Toolchain | Gradle Wrapper / AGP / Kotlin | `9.6.0` / `9.5.3` / `2.5.0` |
| Android SDK | `compileSdk` (`37.1`) / `targetSdk` (`37`) / `minSdk` (`24`) | API `24`–`37.1` |
| Shared UI | Compose Multiplatform / Material 3 | `1.13.0` / `1.13.0` |
| Navigation & Lifecycle | `navigation-compose` / `lifecycle-viewmodel-compose` | `2.10.0` / `2.11.0` |
| Networking & Image Loading | Ktor Client (`3.6.2`) / Coil 3 (`3.7.0`) | `3.6.2` / `3.7.0` |
| Async & Serialization | `kotlinx-coroutines` / `kotlinx-serialization-json` | `1.11.0` / `1.13.0` |
| Dependency Injection | Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`) | `4.2.2` |
| Security & Auth (Android) | Jetpack DataStore (`1.3.0`), Tink (`1.24.0`), AndroidX Credentials (`1.6.0`), GoogleId (`1.2.1`) | Modern AndroidX |

## Screenshots

Manual screenshots can be captured from an Android Emulator or Preview:

- `[Placeholder: Main Subscription & Services Screen]`
- `[Placeholder: Platform Features Breakdown Screen]`
- `[Placeholder: Plan Checkout Summary & Domain Input]`
- `[Placeholder: Google Sign-In Screen]`

## Prerequisites

- JDK 17+ or 21 (Android Studio JBR recommended)
- Android Studio with Android SDK Platform `37.1` (`ANDROID_HOME` configured)
- Optional (for iOS targets): macOS with Xcode and CocoaPods / Kotlin Native toolchain

## Installation & Configuration

1. Clone the repository and open it in Android Studio or a terminal with `JAVA_HOME` and `ANDROID_HOME` configured.
2. Copy `local.properties.example` for reference if configuring local SDK paths or custom OAuth / API endpoints. By default, `AppConfig` uses:
   - Base URL: `https://fakestoreapi.com` (public catalog API)
   - Google Server Client ID: explicit placeholder (falls back to a local mock Google ID token unless configured with a real Google Cloud Console Web Client ID)
3. Build the Android debug APK:

```bash
./gradlew :androidApp:assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

4. *(macOS only, unverified on Windows)* Open `iosApp/iosApp.xcodeproj` in Xcode to build and run on the iOS simulator.

## Folder Structure

```text
Lapak_Digital_MobileApp/
├── androidApp/                   # Thin Android host application (MainActivity, Previews, manifest)
├── iosApp/                       # Thin SwiftUI host wrapper for iOS (unverified on Windows)
├── gradle/
│   ├── libs.versions.toml        # Version catalog (Kotlin 2.5.0, AGP 9.5.3, Compose 1.13.0)
│   └── wrapper/                  # Gradle 9.6.0 wrapper properties
├── shared/
│   └── src/
│       ├── commonMain/           # MVI ViewModels, UseCases, Ktor repositories, Compose UI, AppConfig
│       ├── commonTest/           # Cross-platform KMP tests (TokenManager, Catalog, Auth flows)
│       ├── androidMain/          # DataStore + Tink SecureStorage, OkHttp engine, Credential Manager
│       ├── androidHostTest/      # Android JVM host unit tests
│       └── iosMain/              # iOS NSUserDefaults placeholder, Darwin HTTP engine
└── local.properties.example      # Sample non-secret configuration variables
```

## Running Tests

Run the verified shared JVM/Android host unit test suite (`11` tests across common and Android host test sources):

```bash
./gradlew :shared:testAndroidHostTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat :shared:testAndroidHostTest
```

Run iOS simulator tests on macOS *(not verified in this Windows environment)*:

```bash
./gradlew :shared:iosSimulatorArm64Test
```
