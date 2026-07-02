# Profile Discovery — Android (Kotlin)

A Profile Discovery mobile application built for the K2L Technology Android Developer
interview assignment, using **Kotlin + Jetpack Compose**, **MVVM architecture**, **Hilt**
for dependency injection, **Room** + **DataStore** for local storage, and **Retrofit**
against the public [randomuser.me](https://randomuser.me) API for the profile feed.

## 1. Project Setup Instructions

### Prerequisites
- Android Studio (Koala/Ladybug or newer)
- JDK 17 (bundled with recent Android Studio)
- An internet connection on the device/emulator (for the Discovery feed)

### Steps
1. Open Android Studio → **Open** → select the `ProfileDiscoveryApp` folder.
2. Let Gradle sync (it will download the dependencies listed in `app/build.gradle.kts`).
3. Run on an emulator or physical device with **minSdk 24** or higher.
4. No API keys or `.env` setup are required — the app talks to the free,
   no-auth `randomuser.me` public API directly.

### Building a release APK
```
./gradlew assembleRelease
```
The unsigned APK will be generated under `app/build/outputs/apk/release/`.

## 2. Architecture Overview

The app follows **MVVM** with a repository-mediated data layer:

```
UI (Jetpack Compose) → ViewModel (StateFlow) → Repository → Room (local) / Retrofit (remote)
```

- **UI layer**: Compose screens, one per feature (auth, profile, discovery, favorites,
  settings), composed with reusable components (`AppTextField`, `AppPrimaryButton`,
  `ProfileAvatar`, `LoadingIndicator`, `ErrorMessage`). Navigation is handled by
  Navigation-Compose: an outer `NavGraph` handles Splash → Auth → Main shell, and an
  inner `NavHost` inside the bottom-navigation shell handles the four main tabs.
- **ViewModel layer**: one `@HiltViewModel` per screen, exposing a single
  `StateFlow<UiState>` that the Composable collects. ViewModels own form validation,
  loading/error state, and orchestration — they never touch Room/Retrofit directly.
- **Repository layer**: `AuthRepository`, `ProfileRepository`, and `DiscoveryRepository`
  are the single source of truth for their domain. They wrap results in a `Resource<T>`
  sealed class (`Loading` / `Success` / `Error`) so the UI layer handles all three
  states consistently for both local and network operations.
- **Data layer**:
  - **Room** stores registered users (`UserEntity`, password hashed with SHA-256),
    the signed-in user's own profile (`ProfileEntity`), saved/favorite profiles
    (`FavoriteEntity`), and an optional cache of the last successful Discovery feed
    (`CachedProfileEntity`) so Browse still has something to show if the network call
    fails.
  - **DataStore (Preferences)** stores session state (logged-in user id) and the
    Dark Mode toggle.
  - **Retrofit + Moshi** call `randomuser.me` for the Discovery feed; DTOs are mapped
    to a single domain model, `UserProfile`, shared by both the network and local
    paths so the UI never needs to know which source a profile came from.
- **Dependency Injection**: Hilt modules (`AppModule`, `DatabaseModule`,
  `NetworkModule`) provide the Room database, DAOs, Retrofit/OkHttp/Moshi instances,
  and `SessionManager` as singletons across the app.

See `docs/architecture-diagram.svg` for the visual diagram.

## 3. Libraries Used

| Purpose | Library |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation-Compose |
| DI | Hilt (`hilt-android`, `hilt-navigation-compose`) |
| Local DB | Room |
| Key-value storage | Jetpack DataStore (Preferences) |
| Networking | Retrofit2 + Moshi + OkHttp logging interceptor |
| Image loading | Coil |
| Async | Kotlin Coroutines + Flow |
| Splash screen | androidx.core `core-splashscreen` |

## 4. Assumptions and Decisions

- **API choice**: `randomuser.me` was chosen as the public API for the Discovery
  feed — it's free, requires no API key, and returns realistic name/photo/contact/
  location data well-suited to a "profile" theme. It does **not** return an
  occupation field, so occupations are deterministically assigned from a fixed list
  based on each profile's unique id (same profile always gets the same occupation
  across sessions/filters).
- **Authentication backend**: the assignment allows mock/self-created APIs for
  auth, so registration/login/session are implemented entirely against the local
  Room database rather than a real backend. Passwords are SHA-256 hashed before
  being stored — never in plain text.
- **Forgot Password flow**: since there's no email/SMS service available in this
  scope, "Forgot Password" uses a security question set at registration time to
  verify identity before allowing a password reset, rather than emailing a link.
- **Profile picture upload**: implemented via the system photo picker
  (`ActivityResultContracts.GetContent`), storing the returned content URI. There is
  no remote image upload endpoint, consistent with the local-first scope of this
  assignment.
- **Search & Filter**: search matches name, occupation, or location (case
  insensitive); filtering supports an age range and an occupation picker, both
  applied client-side over the fetched feed.
- **State management**: chosen as Kotlin `StateFlow` exposed from `ViewModel`s
  (idiomatic MVVM on Android) rather than a third-party state container, to keep
  the dependency surface minimal and Compose-idiomatic.
- **Dependency Injection**: used Hilt (preferred per the assignment) over manual DI
  or Koin, since it's the standard, Google-recommended choice for Android + Compose.

## 5. Known Limitations (acknowledged, not hidden)

- Profile picture URIs from the system picker may not survive a full app
  reinstall/clear-data, since persistable URI permissions aren't requested; for a
  production app this would be swapped for an uploaded/cached copy of the image.
- There's no real backend, so "session" simply means "a userId is stored in
  DataStore" — there's no token expiry/refresh flow to demonstrate.
