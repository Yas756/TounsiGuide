# TounsiGuide Mobile: Architecture and Code Guide

Project folder: `Projet d'integration\TounsiGuide-SOA+Mobile\mobile-app`
Kotlin source root: `app/src/main/java/com/tounsiguide/mobile/` (written `…/mobile/` below)

## 1. What the app does

TounsiGuide is a community app for recommending places in Tunisia. The mobile app is a **client** of the existing backend. It lets a member:

1. Log in (JWT token issued by Keycloak).
2. Browse the feed of posts (paged list).
3. Open a post: full text, photo, place, comments. Add a comment.
4. Search places by name or city, then open a place and see its confirmed posts.
5. Publish a new post.
6. See their profile, switch dark mode (saved), and log out from the overflow menu.

## 2. Architecture in one picture

The app follows the architecture taught in **Android Basics with Compose, Unit 5** (Mars Photos / Amphibians) and Unit 6 (Inventory, Dessert Release):

```
 ┌──────────────────────────── UI LAYER ─────────────────────────────┐
 │  Composable screens (ui/screens/*/XxxScreen.kt)                    │
 │        ▲ reads UiState            │ calls functions (events)       │
 │        │                          ▼                                │
 │  ViewModels (ui/screens/*/XxxViewModel.kt, ui/AppViewModel.kt)     │
 └────────────────────────────────┬──────────────────────────────────┘
                                  │ suspend calls
 ┌──────────────────────────── DATA LAYER ───────────────────────────┐
 │  Repositories (data/*Repository.kt)                                │
 │     │ network                                 │ local              │
 │     ▼                                         ▼                    │
 │  Retrofit services (network/*.kt)     UserPreferencesRepository    │
 │                                        (Preferences DataStore)     │
 └─────┬───────────────────────────────────────────────────────────── ┘
       │ HTTP + JSON
       ▼
 Keycloak :8180 (login → JWT)      API Gateway :8080 → microservices
```

`AppContainer` (manual dependency injection) builds every repository and Retrofit service **once**. `AppViewModelProvider` gives them to the ViewModels.

**Unidirectional data flow (UDF):** state goes **down** (ViewModel → Screen), events go **up** (Screen → ViewModel through lambdas). A screen never changes data itself.

## 3. Layers

### 3.1 UI layer (Compose)
- Each screen is a `@Composable` function that receives its ViewModel with `viewModel(factory = AppViewModelProvider.Factory)`.
- The screen draws from the UiState with a `when`: `Loading → LoadingScreen`, `Error → ErrorScreen (Retry button)`, `Success → content`.
- Lists use `LazyColumn` with `items(items, key = { it.id })`.
- Theme: Material 3 (`ui/theme/`), light and dark color schemes.
- **State hoisting:** for example, `LoginContent` is stateless. It receives `uiState` and lambdas (`onEmailChange`, `onLoginClick`), so it can be previewed (`@Preview`).

### 3.2 ViewModel layer
- Keeps the screen state across configuration changes (rotation).
- Exposes state with `var uiState by mutableStateOf(...)` plus `private set`, exactly like `MarsViewModel`. Only the ViewModel can change it.
- Network screens use a **sealed interface** with `Loading`, `Success(data)` and `Error`.
- It starts coroutines with `viewModelScope.launch { }`. They are cancelled automatically when the ViewModel is destroyed.
- It catches `IOException` (no network) and `HttpException` (HTTP error code) so the app never crashes on a network problem.
- Detail ViewModels read the navigation argument from `SavedStateHandle` (the Inventory `ItemDetailsViewModel` pattern).

### 3.3 Data layer
- **Repository** = the single source of data for ViewModels. ViewModels depend on the **interface** (`PostsRepository`), never on Retrofit. This makes it testable (a fake repository can replace it) and keeps the separation of concerns.
- **Retrofit services** = interfaces with `suspend` functions annotated `@GET`, `@POST`, `@Path`, `@Query`, `@Body`, `@Header`, `@FormUrlEncoded`/`@Field`.
- **kotlinx.serialization** converts JSON ↔ Kotlin `@Serializable data class`. `ignoreUnknownKeys = true`: the backend sends more fields than we display.
- **DataStore (Preferences)** stores key-value pairs on the phone: token, token expiry, display name, dark mode.

### 3.4 Navigation
- One activity (`MainActivity`) plus `NavHost` (Navigation Compose).
- Routes are strings in `ui/navigation/TounsiGuideDestinations.kt`: `login`, `feed`, `search`, `create_post`, `profile`, `post/{postId}`, `place/{locationId}`.
- **Parameter passing:** `navController.navigate("post/12")`. The destination declares `navArgument("postId") { type = NavType.LongType }`. The ViewModel reads `savedStateHandle["postId"]`.
- The bottom bar uses `launchSingleTop = true` and `popUpTo(feed)`, so tapping the tabs doesn't pile screens on the back stack.
- Login → feed uses `popUpTo(login) { inclusive = true }`, so Back does not return to the login screen.

## 4. File map (role of every important file)

| File (under `…/mobile/` unless shown) | Role |
|---|---|
| `app/build.gradle.kts` | Module config: SDK levels (min 24, target 35), Compose on, dependencies (each one commented with the course unit). |
| `gradle/libs.versions.toml` | Version catalog: all library versions in one place. |
| `app/src/main/AndroidManifest.xml` | `INTERNET` permission, `android:name=".TounsiGuideApplication"`, network security config, launcher activity. |
| `app/src/main/res/xml/network_security_config.xml` | Allows plain HTTP **only** for `10.0.2.2` (emulator → PC) and the PC's LAN IP. Every other host must use HTTPS. |
| `app/src/main/res/values/strings.xml` | All UI texts (French), used through `stringResource`. |
| `TounsiGuideApplication.kt` | Creates the DataStore (`preferencesDataStore`) and the `AppContainer` at app start. |
| `MainActivity.kt` | The single activity. `setContent { TounsiGuideApp() }`. |
| `network/ApiConfig.kt` | **The only place with the server address.** `USE_EMULATOR` flag, gateway URL (8080), Keycloak URL (8180), realm and client id. |
| `network/TounsiGuideApiService.kt` | Retrofit interface for the gateway: posts, comments, places, users/me. |
| `network/KeycloakApiService.kt` | Retrofit interface for the login (form-encoded OAuth2 password grant). |
| `model/*.kt` | `@Serializable` data classes: `Post`, `Media`, `Comment`, `Location`, `User`, `TokenResponse`, `PageResponse<T>`, request bodies. |
| `data/AppContainer.kt` | Manual DI: builds the 2 Retrofit instances, services and repositories (`by lazy`). |
| `data/UserPreferencesRepository.kt` | DataStore: `Flow<UserPreferences>`, `saveSession`, `clearSession`, `saveDarkMode`, `authorizationHeader()`. |
| `data/AuthRepository.kt` | Login (Keycloak → save token → read name), `getMe`, logout. |
| `data/PostsRepository.kt` | Feed, post, comments, place posts (2 chained calls), create post, create comment. |
| `data/LocationsRepository.kt` | Place search and place details. |
| `ui/AppViewModelProvider.kt` | `viewModelFactory { initializer { … } }`: creates every ViewModel with its repositories and `createSavedStateHandle()`. |
| `ui/AppViewModel.kt` | App-wide state from DataStore (`StateFlow` via `stateIn`): logged in, dark mode, name. Logout and dark-mode actions. |
| `ui/TounsiGuideApp.kt` | Root composable: theme, `Scaffold`, `TopAppBar` with the overflow `DropdownMenu`, bottom `NavigationBar`, `NavHost` with every route. |
| `ui/navigation/TounsiGuideDestinations.kt` | Route constants and helpers `postDetailRoute(id)`, `placePostsRoute(id)`. |
| `ui/components/PostCard.kt` | Reusable card for a post (author, date, text, first photo loaded with Coil `AsyncImage`). |
| `ui/components/CommonScreens.kt` | `LoadingScreen`, `ErrorScreen` (with Retry), `EmptyScreen`. |
| `ui/components/Format.kt` | Date formatting `2026-09-05T08:00:00Z → 05/09/2026 08:00`. |
| `ui/screens/login/` | Login form, validation, error messages. |
| `ui/screens/feed/` | Paged feed: `LazyColumn` with an "Actualiser" button on top and "Charger plus" at the bottom. |
| `ui/screens/detail/` | Post detail, place chip, comment list, comment input. |
| `ui/screens/search/` | Place search field (keyboard Search action) plus result list. |
| `ui/screens/place/` | Place header plus its confirmed posts. |
| `ui/screens/create/` | New post form (2000-char limit, counter). |
| `ui/screens/profile/` | Account (`GET /users/me`) plus dark-mode `Switch`. |
| `ui/theme/` | Material 3 colors, theme, typography. |

## 5. How the components communicate (data flows)

### 5.1 Login
1. `LoginScreen`: the user types, and each keystroke calls `viewModel.onEmailChange` (the event goes up).
2. Tapping **Se connecter** calls `LoginViewModel.login(onSuccess)`. It validates the fields, sets `isLoading = true`, then `viewModelScope.launch`.
3. `AuthRepository.login` calls `KeycloakApiService.login(...)`, which sends `POST http://10.0.2.2:8180/realms/tounsiguide/protocol/openid-connect/token` with `client_id=tounsiguide-mobile`, `grant_type=password`, `username`, `password`.
4. Keycloak answers `{ access_token, expires_in }`. The repository calls `UserPreferencesRepository.saveSession(token, expiresIn, email)`, which writes to **DataStore**.
5. Then `GET /api/v1/users/me` with `Authorization: Bearer <token>` returns the display name, which is saved too.
6. `onSuccess()` navigates to `feed` and removes `login` from the back stack.
7. Errors: `HttpException` (401) shows "E-mail ou mot de passe incorrect". `IOException` shows "Impossible de joindre le serveur".

### 5.2 Feed
`FeedViewModel.init` calls `getPosts()`. The state becomes `Loading`, then `PostsRepository.getPosts(0, 10)` sends `GET /api/v1/posts?page=0&size=10`. The JSON `PageResponse<Post>` is decoded and the state becomes `Success(posts, currentPage, isLastPage)`. Compose recomposes and the `LazyColumn` shows the cards. "Charger plus" calls `loadMore()`, which fetches the next page and **appends** it.

### 5.3 Post detail (navigation with parameter)
Tapping a card calls `onPostClick(post.id)` up to `TounsiGuideApp`, which runs `navController.navigate("post/12")`. `PostDetailViewModel` reads `postId = 12` from `SavedStateHandle`. It calls `GET /posts/12`, `GET /posts/12/comments`, and, if the post has a `locationId`, `GET /locations/{id}`. Sending a comment calls `POST /posts/12/comments` with the token. The new comment is added to the list without reloading.

### 5.4 Search → place → posts
`GET /api/v1/locations?query=sidi` shows the list. Tapping a place navigates to `place/{locationId}`. `PlacePostsViewModel` calls `GET /locations/{id}` (header), then `GET /locations/{id}/posts`, which returns post **ids**, then `GET /posts/batch?ids=3,7,9`, which returns the posts. This chain is done in the repository, so the ViewModel just receives a `List<Post>`.

### 5.5 Session, dark mode and logout (DataStore → UI)
`UserPreferencesRepository.userPreferences` is a `Flow`. `AppViewModel` turns it into a `StateFlow<AppUiState>` (`stateIn`), and `TounsiGuideApp` collects it with `collectAsState()`.
- Dark mode: the menu item or profile switch calls `appViewModel.setDarkMode(true)`, which runs `dataStore.edit`. The Flow emits again, `TounsiGuideTheme(darkTheme = true)` applies, and the choice survives an app restart.
- Logout: the menu calls `appViewModel.logout()`, which runs `clearSession()`. The Flow emits `isLoggedIn = false`, and a `LaunchedEffect` navigates to `login` and clears the back stack.
- Expired token: if a protected call returns **401**, the ViewModel calls `authRepository.logout()`, which triggers the same automatic return to login.
- At start-up: if a token is saved and not expired, the start screen is the feed. Otherwise it's the login screen.

## 6. Backend endpoints used

| Use | Method and URL (gateway `:8080` unless shown) | Token |
|---|---|---|
| Login | `POST :8180/realms/tounsiguide/protocol/openid-connect/token` (form) | no |
| Feed | `GET /api/v1/posts?page=&size=` | no |
| Post | `GET /api/v1/posts/{postId}` | no |
| Comments | `GET /api/v1/posts/{postId}/comments` | no |
| Add comment | `POST /api/v1/posts/{postId}/comments` `{content}` | **yes** |
| New post | `POST /api/v1/posts` `{content}` | **yes** |
| Place search | `GET /api/v1/locations?query=&limit=` | no |
| Place | `GET /api/v1/locations/{id}` | no |
| Place post ids | `GET /api/v1/locations/{id}/posts` | no |
| Posts by ids | `GET /api/v1/posts/batch?ids=1,2` | no |
| My account | `GET /api/v1/users/me` | **yes** |
| Photo file | `GET /api/v1/media/{id}/file` (Coil) | no |

## 7. Design choices and why

| Choice | Why (course or matrix) |
|---|---|
| Native Kotlin + Jetpack Compose | Matrix A (Compose UI) and the course language. |
| MVVM: Screen / ViewModel / Repository | Unit 5 "Architecture": separation of concerns, survives rotation, testable. |
| `mutableStateOf` + sealed `UiState` | Exactly the `MarsUiState` pattern from Unit 5. Every network screen has Loading/Success/Error. |
| `StateFlow` only in `AppViewModel` | DataStore returns a `Flow`. The course (Dessert Release / Inventory) converts it with `stateIn`. |
| Retrofit + `suspend` + kotlinx.serialization | Unit 5 Mars Photos uses exactly these libraries (Jake Wharton converter). Matrix E. |
| Two Retrofit instances | Two different servers (Keycloak 8180 and Gateway 8080) have two base URLs. Each instance has one job. |
| `@Header("Authorization")` parameter | Plain Retrofit annotation, visible in the interface (shows which calls are protected). No interceptor, because it's not in the course. |
| Repository interfaces | Unit 5 "Add repository": the ViewModel depends on an abstraction, so a fake can be injected in tests. |
| Manual DI (`AppContainer`) + `AppViewModelProvider` | Unit 5/6. No Hilt, because Hilt is not in the course. |
| Navigation Compose with string routes + `SavedStateHandle` | Unit 4 navigation and the Unit 6 Inventory details pattern. Matrix B. |
| Preferences DataStore | Unit 6 "Save preferences locally with DataStore" (Dessert Release). Matrix F. Key-value data only, so no Room needed. |
| Coil `AsyncImage` | Unit 5 Mars Photos "Load and display images from the Internet". |
| `TopAppBar` + `DropdownMenu` overflow + `NavigationBar` | Matrix C (menus): top overflow menu plus bottom navigation menu. |
| `LazyColumn` with `key` | Unit 3 lists (Affirmations / Woof). Matrix D. |
| Token in DataStore + expiry + auto logout on 401 + cleartext limited to 2 hosts + password hidden and never stored | Matrix H (data security). |
| Server address in one constant | Easy switch emulator/phone. Nothing hard-coded twice in Kotlin. |
| Keycloak login instead of a custom one | The backend already uses Keycloak (OAuth2/OIDC). The mobile client `tounsiguide-mobile` already exists. A token from an official identity provider is more secure. |
