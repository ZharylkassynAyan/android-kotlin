#🎮 GameVault

GameVault is an Android app where users can browse games, search for their favourite games, and save them to their personal list.

The app also shows Steam Workshop mods based on the user's location and supports push notifications.

Built with **Kotlin, Jetpack Compose, Koin, Firebase, and Retrofit**.

---

## Features

- **Authentication:** Users can create an account, sign in, and sign out. Firebase Auth keeps the user logged in after closing the app.
- **Game Library:** Browse games, search by name, and filter by genre. Game data comes from a REST API and is saved locally in Room for offline access.
- **Favourites:** Save favourite games to Firestore. Each user has their own list. Users can also mark games as played.
- **Workshop Mods:** The app gets the user's approximate location and shows Steam Workshop mods for their city.
- **Push Notifications:** Firebase Cloud Messaging is used to receive notifications when the app is open or running in the background.
- **Analytics:** Tracks screen views and actions such as adding a favourite or marking a game as played.

---

## Architecture & Code Structure

The project uses Clean Architecture and MVVM. The code is divided into separate layers to make it easier to manage and update.

Koin is used to create and provide dependencies between classes.

```mermaid
graph TD
    UI[Presentation: Compose + ViewModels] --> Domain[Domain: UseCases + Interfaces + Models]
    Domain --> Data[Data: Repositories + Retrofit + Room + Firestore]
    DI[Koin Modules] --> UI
    DI --> Domain
    DI --> Data
```

### Main Folders

- `presentation/` — ViewModels and UI states, for example `LoginViewModel`, `FavouritesViewModel`, `GameViewModel`, and `LocationViewModel`.
- `domain/` — Main app models, repository interfaces, and Use Cases such as `GetGamesUseCase` and `ToggleFavouriteUseCase`.
- `data/` — Repository implementations, Retrofit API, Room database (`AppDatabase`, `GameDao`), and Firestore data classes.
- `di/` — Koin configuration in `AppModules.kt`.
- `ui/` — Compose screens, reusable UI components, and Material 3 theme.

---

## Technologies Used

- **Kotlin** `2.2.10`
- **Jetpack Compose** (BOM `2026.02.01`)
- **Koin** `4.0.2`
- **Firebase BOM** `33.10.0` (Auth, Firestore, Analytics, Messaging)
- **Retrofit** `2.11.0` + Gson
- **Room Database** `2.6.1`
- **Coroutines** `1.10.1`

---

## Setup Instructions

### 1. Requirements

To run the project, you need:

- Android Studio Jellyfish, Ladybug, Meerkat, or newer.
- JDK 17 or 21.
- Android SDK 34 or 37.

### 2. Firebase Setup

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with the package name `com.example.gamevault`.
3. Download `google-services.json` and put it inside the `app/` folder.
4. Enable **Authentication** and select Email/Password.
5. Enable **Cloud Firestore** and add these security rules:

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null
                         && request.auth.uid == userId;
    }
  }
}
```

### 3. Download and Build the Project

Open a terminal and run:

```bash
git clone https://github.com/ZharylkassynAyan/android-kotlin.git
cd android-kotlin
./gradlew assembleDebug
```

---

## Building the APK and GitHub Release

To create the debug APK:

1. Open the project terminal.
2. Run:

```bash
./gradlew assembleDebug
```

3. The APK will be created here:

`app/build/outputs/apk/debug/app-debug.apk`

4. Open the GitHub repository.
5. Go to **Releases → Draft a new release**.
6. Create a tag, for example `v1.0.0-debug`.
7. Upload `app-debug.apk` and publish the release.

---

## Skills & Requirements Checklist

The table below shows the main project requirements and where they can be found in the code.

| ID | Description | Status | File Location |
| :---: | :--- | :---: | :--- |
| **AR-1** | Separate architecture layers | ✅ | `com.example.gamevault.*` |
| **AR-2** | Domain layer without Android or framework dependencies | ✅ | `domain/model/`, `domain/repository/` |
| **AR-3** | Repository interfaces and implementations | ✅ | `domain/repository/AuthRepository.kt`, `data/repository/AuthRepositoryImpl.kt` |
| **AR-4** | Use Cases for business logic | ✅ | `domain/usecase/GetGamesUseCase.kt`, `ToggleFavouriteUseCase.kt` |
| **AR-5** | ViewModels with `StateFlow<UiState>` | ✅ | `LoginViewModel.kt`, `FavouritesViewModel.kt`, `GameViewModel.kt` |
| **AR-6** | UI receives state and sends events | ✅ | `LibraryScreen.kt`, `LoginScreen.kt`, `FavouritesScreen.kt` |
| **AR-7** | Dependency injection with Koin | ✅ | `di/AppModules.kt`, `GameVaultApp.kt` |
| **AR-8** | Mapping DTOs and Entities to Domain Models | ✅ | `data/remote/FavouriteDto.kt`, `data/repository/GameRepositoryImpl.kt` |
| **AR-9** | Single Activity with NavHost | ✅ | `MainActivity.kt` |
| **AR-10** | Service registered in Manifest | ✅ | `PushService.kt`, `AndroidManifest.xml` |
| **FN-1** | APK builds and runs | ✅ | `app/build.gradle.kts` |
| **FN-2** | Create, Read, Update, Delete operations | ✅ | `FavouritesRepositoryImpl.kt` |
| **FN-3** | 4+ screens with navigation and arguments | ✅ | `AppNavigation.kt` |
| **FN-4** | REST API with Retrofit and Gson | ✅ | `data/remote/RetrofitClient.kt`, `GameApiService.kt` |
| **FN-5** | Loading, Empty, Error and Retry states | ✅ | `EmptyState.kt`, `LibraryScreen.kt` |
| **FN-6** | Room database with Flow DAO | ✅ | `data/local/AppDatabase.kt`, `GameDao.kt` |
| **FN-7** | User settings saved locally | ✅ | `UserPreferencesRepositoryImpl.kt`, `SettingsRepositoryImpl.kt` |
| **FN-8** | Offline data caching with Room | ✅ | `data/repository/GameRepositoryImpl.kt` |
| **FN-9** | State saved during screen rotation | ✅ | `FavouritesViewModel.kt`, `GameViewModel.kt` |
| **FN-10** | Coroutines with `viewModelScope` and `Dispatchers.IO` | ✅ | `GameViewModel.kt`, `LocationViewModel.kt` |
| **FN-11** | Flow converted to StateFlow with error handling | ✅ | `FavouritesViewModel.kt` |
| **FN-12** | Device features with runtime permissions | ✅ | `RegionalWorkshopSection.kt`, `LoginScreen.kt` |
| **FN-13** | Firebase Auth with saved user session | ✅ | `AuthRepositoryImpl.kt`, `LoginViewModel.kt` |
| **FN-14** | Firestore data and user security rules | ✅ | `FavouritesRepositoryImpl.kt`, `firestore.rules` |
| **UI-1** | UI built with Jetpack Compose | ✅ | `ui/screens/`, `ui/components/` |
| **UI-2** | LazyColumn/Row, Scaffold and TopAppBar | ✅ | `LibraryScreen.kt`, `FavouritesScreen.kt` |
| **UI-3** | Custom Material 3 theme | ✅ | `ui/theme/Theme.kt`, `ui/theme/Color.kt` |
| **UI-4** | Consistent design and reusable components | ✅ | `Spacing.kt`, `ic_launcher_foreground.xml` |
| **UI-5** | Dark theme support | ✅ | `ui/theme/Theme.kt` |
| **UI-6** | Portrait and Landscape support | ✅ | `LibraryScreen.kt` |
| **UI-7** | Accessibility support | ✅ | `GameCard.kt` |
| **UI-8** | Form validation and Empty States | ✅ | `LoginScreen.kt`, `EmptyState.kt` |
| **UI-9** | UI animations | ✅ | `GameCard.kt`, `RegionalWorkshopSection.kt` |
| **UI-10** | Correct Compose state handling | ✅ | `LibraryScreen.kt`, `LoginScreen.kt` |
| **CQ-1** | Kotlin features such as data classes and sealed interfaces | ✅ | `LoginUiState.kt`, `FavouritesUiState.kt` |
| **CQ-2** | No `!!` operator | ✅ | Checked: 0 occurrences |
| **CQ-3** | Clear class names and SOLID principles | ✅ | `di/AppModules.kt` |
| **CQ-4** | Clean code and string resources | ✅ | `res/values/strings.xml` |