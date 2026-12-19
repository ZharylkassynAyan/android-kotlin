🎮 GameVault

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
# GameVault Architecture

GameVault is built using **Clean Architecture**, **MVVM (Model-View-ViewModel)** and **UDF (Unidirectional Data Flow)**. Koin is used for Dependency Injection.

The project is divided into four main layers: Presentation, Domain, Data and Dependency Injection.

## Architecture Diagram

```mermaid
graph TD
    subgraph Presentation Layer
        UI[Compose Screens and Components]
        VM[ViewModels]
    end

    subgraph Domain Layer
        UC[Use Cases]
        RI[Repository Interfaces]
        DM[Domain Models]
    end

    subgraph Data Layer
        Impl[Repository Implementations]
        Remote[Retrofit and Firebase]
        Local[Room and SharedPreferences]
    end

    subgraph Dependency Injection
        Koin[AppModules.kt]
    end

    UI --> VM
    VM --> UC
    VM --> RI
    UC --> RI
    Impl -.implements.-> RI
    Impl --> Remote
    Impl --> Local
    Koin -.provides dependencies.-> VM
    Koin -.provides dependencies.-> Impl
```

## Architecture Layers

### 1. Presentation Layer

This layer contains the user interface and ViewModels.

- **Jetpack Compose UI:** Builds application screens and reusable components. The UI displays data from `UiState` and sends user actions to ViewModels.
- **ViewModels:** Manage screen states using `StateFlow<UiState>`. They perform background operations with `viewModelScope`, handle errors and send events to Firebase Analytics.

### 2. Domain Layer

This layer contains the main application logic. It is written in pure Kotlin and does not depend on Android, Room, Retrofit or Firebase.

- **Models:** `Game`, `Favourite` and `WorkshopItem` represent the main objects used in the application.
- **Repository Interfaces:** Define what data the application needs and which operations are available. They do not depend on how the data is stored or received.
- **Use Cases:** Handle specific operations, such as getting games, changing favourites, filtering games and validating login information.

### 3. Data Layer

This layer handles receiving, storing and updating application data.

- **Repository Implementations:** Implement the interfaces from the Domain layer and connect the application logic with data sources.
- **Remote Sources:**
   - `RetrofitClient` and `GameApiService` handle requests to the REST API.
   - `FirebaseAuth` handles user authentication.
   - `FirebaseFirestore` stores and synchronizes favourite games in `users/{uid}/favourites`.
   - `FirebaseMessaging` handles push notifications.
- **Local Sources:**
   - `AppDatabase` and `GameDao` use Room to store a local cache of games.
   - `SharedPreferences` stores local application settings.

### 4. Dependency Injection

The project uses **Koin** for Dependency Injection.

`AppModules.kt` creates and connects the required objects, including databases, network clients, repositories, Use Cases and ViewModels. This helps manage dependencies between different parts of the application.

---

# Project Structure

```text
com.example.gamevault/
│
├── GameVaultApp.kt
├── MainActivity.kt
├── Notifications.kt
├── PushService.kt
│
├── di/
│   └── AppModules.kt
│
├── domain/
│   ├── model/
│   │   ├── Game.kt
│   │   ├── Favourite.kt
│   │   └── WorkshopItem.kt
│   │
│   ├── repository/
│   │   ├── AuthRepository.kt
│   │   ├── FavouritesRepository.kt
│   │   ├── GameRepository.kt
│   │   ├── SettingsRepository.kt
│   │   └── UserPreferencesRepository.kt
│   │
│   └── usecase/
│       ├── GetGamesUseCase.kt
│       ├── ToggleFavouriteUseCase.kt
│       ├── FilterGamesUseCase.kt
│       └── ValidateCredentialsUseCase.kt
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── GameDao.kt
│   │   └── GameEntity.kt
│   │
│   ├── remote/
│   │   ├── GameApiService.kt
│   │   ├── GameDto.kt
│   │   ├── FavouriteDto.kt
│   │   └── RetrofitClient.kt
│   │
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── FavouritesRepositoryImpl.kt
│       ├── GameRepositoryImpl.kt
│       ├── SettingsRepositoryImpl.kt
│       └── UserPreferencesRepositoryImpl.kt
│
├── presentation/
│   ├── FavouritesViewModel.kt
│   ├── FavouritesUiState.kt
│   ├── GameViewModel.kt
│   ├── GameUiState.kt
│   ├── LocationViewModel.kt
│   ├── LocationUiState.kt
│   ├── Login

```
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

## Screenshots

---

<img width="440" height="972" alt="image" src="https://github.com/user-attachments/assets/fd66b68d-9d76-43e0-9573-770e467dcdf4" />
<img width="427" height="967" alt="image" src="https://github.com/user-attachments/assets/d3b36f19-3bb3-4adb-aac6-a85175d1b5f3" />
<img width="437" height="976" alt="image" src="https://github.com/user-attachments/assets/5829176c-adde-4713-8cbf-2d1b42920c1a" />

<img width="442" height="973" alt="image" src="https://github.com/user-attachments/assets/31f36b2e-f960-4bd3-8205-d0072168b4ea" />
<img width="440" height="972" alt="image" src="https://github.com/user-attachments/assets/4d2aedaa-d5b1-4c0e-bedc-884e4f4c23ed" />
<img width="445" height="977" alt="image" src="https://github.com/user-attachments/assets/7d71ea2d-ab43-4798-ba7f-9975279c8182" />

---

## Demo Video

---

https://github.com/user-attachments/assets/b82837fb-49be-423c-8a0f-991ef4582369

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


### 3. Download and Build the Project

Open a terminal and run:

```bash
git clone https://github.com/ZharylkassynAyan/android-kotlin.git
cd android-kotlin
./gradlew assembleDebug
```

---

## Building the APK and GitHub Release

---

https://github.com/ZharylkassynAyan/android-kotlin/releases/tag/v1.0.0-debug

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
