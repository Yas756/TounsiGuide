# Defense: likely teacher questions, answers, and point-losing mistakes

## A. Architecture

**Q1. Describe the architecture of your app.**
MVVM with 2 layers, as in Unit 5. The **UI layer** has Compose screens and ViewModels that hold a UiState. The **data layer** has repositories that hide the data sources: Retrofit for the network, DataStore for local storage. An `AppContainer` creates the dependencies once (manual dependency injection) and `AppViewModelProvider` passes them to the ViewModels. The data flow is unidirectional: state goes down, events go up.

**Q2. Why a Repository? The ViewModel could call Retrofit directly.**
Separation of concerns. The ViewModel doesn't know where data comes from. If tomorrow we add a cache, only the repository changes. The ViewModel depends on an **interface** (`PostsRepository`), so for a unit test we can pass a fake repository with fixed data, without network.

**Q3. What is the AppContainer? Why not Hilt?**
It's manual dependency injection, the way the course teaches it. One class builds Retrofit, the services and repositories, and the Application owns it (`TounsiGuideApplication.container`). Hilt automates the same idea with annotations, but it isn't part of the course, and for 4 repositories manual DI is simple and fully visible.

**Q4. How does a ViewModel get its repository if its constructor needs parameters?**
Android creates ViewModels through a factory. `AppViewModelProvider.Factory` uses `viewModelFactory { initializer { FeedViewModel(application.container.postsRepository) } }`. The screen calls `viewModel(factory = AppViewModelProvider.Factory)`.

**Q5. Why a ViewModel at all?**
It survives configuration changes (rotation), so data isn't reloaded and typed text isn't lost. It also owns `viewModelScope`, whose coroutines are cancelled when the screen is gone for good, which prevents leaks.

## B. Compose and state

**Q6. How does the screen update when data arrives?**
`uiState` is a `mutableStateOf`. Compose observes it. When the ViewModel assigns `Success(posts)`, every composable that reads it is **recomposed** automatically.

**Q7. Why `private set` on uiState?**
Only the ViewModel can change the state. The UI can only read it and call functions (UDF). That makes changes traceable.

**Q8. What is state hoisting? Where do you use it?**
Moving state up to the caller so a composable is stateless. `LoginContent(uiState, onEmailChange, …)` receives the state and lambdas. `ProfileScreen(isDarkMode, onDarkModeChange)` receives the dark mode from `AppViewModel`. Stateless composables are reusable and can be previewed.

**Q9. `remember` vs ViewModel?**
`remember` keeps a value across recompositions but loses it on rotation. We use it only for pure UI state, such as whether the dropdown menu is open. Business and screen data live in the ViewModel.

**Q10. Why a sealed interface for UiState?**
A screen can be in exactly one state: Loading, Success or Error. With `sealed`, the `when` in the screen must handle all cases (the compiler checks it). `Success` carries the data.

## C. Lists

**Q11. Why LazyColumn rather than Column + forEach?**
`LazyColumn` composes only the visible items and reuses them while scrolling. A `Column` would compose all items at once, which is slow and memory-hungry for long lists.

**Q12. What does `key = { it.id }` do?**
It gives each item a stable identity. When the list changes (load more, new comment), Compose knows which item is which, keeps their state and avoids recomposing everything.

**Q13. How does pagination work?**
The backend returns `PageResponse { content, page, size, totalElements, totalPages }`. We request `page=0&size=10`. "Charger plus" requests `page+1` and appends with `posts + nextPage.content`. When `page + 1 >= totalPages`, the button hides.

## D. Retrofit / network

**Q14. Explain one Retrofit call from start to end.**
`TounsiGuideApiService.getPosts` is a `suspend fun` annotated `@GET("api/v1/posts")` with `@Query` params. Retrofit generates the implementation (`retrofit.create(...)`). The ViewModel launches a coroutine in `viewModelScope`, then calls repository → service. OkHttp sends the HTTP request on a background thread, and the response JSON is converted by the kotlinx.serialization converter into `PageResponse<Post>`. The coroutine resumes and the state becomes `Success`.

**Q15. Why `suspend`? Does it block the main thread?**
No. A suspend function pauses the coroutine without blocking the thread. Retrofit performs the request off the main thread and resumes the coroutine with the result. That way the UI never freezes (no ANR).

**Q16. Why two Retrofit instances?**
Two servers with different base URLs: Keycloak (login, port 8180) and the API Gateway (data, port 8080). Each Retrofit has one base URL, so each has its own instance and interface.

**Q17. Why `ignoreUnknownKeys = true`?**
The backend returns more fields than we display (`publicationStatus`, `moduleSlug`…). Without it, kotlinx.serialization would throw on unknown fields. Our models only declare what the UI needs.

**Q18. What happens with no network or a server error?**
`IOException` (no connection, timeout) and `HttpException` (4xx/5xx) are caught in the ViewModel. The state becomes `Error`, and the screen shows a message and a Retry button. The app never crashes.

**Q19. What are `@Path`, `@Query`, `@Body`, `@Header`, `@Field`?**
`@Path` replaces `{postId}` in the URL. `@Query` adds `?page=0`. `@Body` sends an object as JSON (create post). `@Header` adds an HTTP header (the token). `@FormUrlEncoded` + `@Field` send a form (`application/x-www-form-urlencoded`), which is what the OAuth2 token endpoint requires.

**Q20. Why 10.0.2.2?**
In the emulator, `localhost` is the emulator itself. `10.0.2.2` is a special alias for the host PC's loopback. On a real phone we use the PC's LAN IP.

## E. Navigation

**Q21. How do you pass a parameter between screens?**
The route contains a placeholder: `post/{postId}`, declared with `navArgument("postId") { type = NavType.LongType }`. We navigate with `navController.navigate("post/12")`. Navigation stores the argument in the destination's `SavedStateHandle`, and `PostDetailViewModel` reads `savedStateHandle["postId"]`.

**Q22. Why pass only the id and not the whole Post object?**
Routes are strings (like URLs). The recommended practice is to pass the minimal data (the id) and let the destination load fresh data from its source. That also survives process death.

**Q23. What do `popUpTo` and `launchSingleTop` do?**
After login, `popUpTo(login) { inclusive = true }` removes the login screen from the back stack, so Back doesn't return to it. For the bottom bar, `launchSingleTop` avoids stacking the same screen twice, and `popUpTo(feed)` keeps the stack short.

**Q24. How do you go back to login when the user logs out?**
Logout clears the token in DataStore. The DataStore Flow emits `isLoggedIn = false` → `AppViewModel` → `TounsiGuideApp`, where a `LaunchedEffect(isLoggedIn)` navigates to login and clears the whole back stack.

## F. Menus

**Q25. Which menus does the app have?**
(1) An overflow menu (⋮) in the `TopAppBar`, made with `DropdownMenu` + `DropdownMenuItem`: Mon profil, Mode sombre, Déconnexion. Its open/closed state is a `remember { mutableStateOf(false) }`. (2) A bottom `NavigationBar` with 3 `NavigationBarItem`s: Fil, Recherche, Publier.

## G. DataStore

**Q26. What do you store and why DataStore rather than SharedPreferences or Room?**
Token, token expiry, display name, dark mode: small key-value data, so **Preferences DataStore** fits (Room is for structured relational data). DataStore is the modern replacement for SharedPreferences: it's asynchronous (coroutines/Flow, never blocks the UI thread), transactional (`edit`), and handles read errors.

**Q27. How do you read and write?**
Write: `dataStore.edit { it[IS_DARK_MODE] = true }` in a coroutine. Read: `dataStore.data.map { it[IS_DARK_MODE] ?: false }` returns a `Flow`. `AppViewModel` converts it to a `StateFlow` with `stateIn`, and the UI collects it with `collectAsState()`. Each change emits again, so the theme switches immediately.

**Q28. Why `.catch { IOException → emptyPreferences() }`?**
If the file can't be read, we start from default values instead of crashing (course pattern).

## H. Security

**Q29. How is authentication done?**
OAuth2 password grant against Keycloak, the identity provider of our backend. The app sends e-mail and password once (form POST), and Keycloak returns a signed JWT access token valid 15 minutes. We store **only the token**, never the password. Every protected call sends `Authorization: Bearer <token>`, and the API Gateway verifies the signature and expiry before forwarding the request.

**Q30. What other security measures are there?**
- The password field is masked (`PasswordVisualTransformation`) and cleared after login.
- Token expiry is stored. At start-up an expired token means login again. A 401 response logs out automatically.
- Logout deletes the token from DataStore.
- The network security config allows cleartext HTTP **only** for the development hosts (10.0.2.2 and the PC's IP). Every other domain must be HTTPS.
- `allowBackup="false"`: the token isn't copied into cloud backups.
- The public client has no secret embedded in the app.

**Q31. HTTP isn't encrypted. Is that a problem?**
For the local demo the backend runs on our PC without a certificate, so we allowed cleartext only for that address. In production, the gateway would be behind HTTPS and we'd remove the domain-config: one XML file and one constant to change.

**Q32. Is DataStore encrypted?**
No. It's in the app's private storage, which other apps can't read on a non-rooted phone. For production we'd encrypt the token (Android Keystore), but that's outside the course scope. We limit the risk with short-lived tokens and no stored password.

## I. Possible "trap" questions

- **"Why is there a StateFlow in AppViewModel and mutableStateOf elsewhere?"** DataStore gives a Flow, and the course converts a Flow to a StateFlow with `stateIn` (Inventory/Dessert Release). For one-shot network calls, the course (Mars Photos) uses `mutableStateOf`. Both are course patterns, each where it fits.
- **"What is `by lazy` in AppContainer?"** The object is created at first use, not at app start, so the startup is faster.
- **"Where does the coroutine run?"** It's launched in `viewModelScope` (Main dispatcher). Retrofit's suspend functions move the network work off the main thread themselves.
- **"Why `init { getPosts() }`?"** It loads the data when the ViewModel is created, not on every recomposition (calling it from the composable would repeat the request).
- **"What's in the Application class?"** It's created before any activity. It creates the DataStore and the container so they live as long as the app.
- **"What does `enableEdgeToEdge` do?"** The app draws behind the status and navigation bars. The `Scaffold` gives `innerPadding` so content isn't hidden.

## J. Mistakes that lose points (and how to avoid them)

| Mistake | How to avoid it |
|---|---|
| Backend not running or wrong IP at the demo start | Start Docker 15 min before and run the pre-flight checklist (testing guide §1). |
| Saying "I don't know" about a file | Read the file map (guide §4). Every file has a header comment explaining it. |
| Calling Retrofit from a composable or without a coroutine | We never do. Point to `viewModelScope.launch` in each ViewModel. |
| Using `Column` for a long list | We use `LazyColumn` everywhere for lists. |
| Passing whole objects in routes | We pass ids only (`post/{postId}`). |
| Hard-coding the IP everywhere | One constant: `ApiConfig`. |
| App crash when the server is down | Show T18: error screen + Retry. |
| Storing the password | We store only the token, and can show `saveSession`. |
| Claiming features that are not in the code | Stick to the matrix mapping table. |
| Using concepts outside the course and not being able to explain them | No Hilt, Room, interceptors or Flow operators beyond `map`/`catch`/`stateIn`. Everything is in Units 1–6. |
| Long token expiry in the middle of the demo (15 min) | If "Session expirée" appears, say it's the security feature and log in again. |
| Android Studio wants to upgrade AGP/Gradle the night before | Refuse. Don't touch versions after a working build. |
