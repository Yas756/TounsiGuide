# Testing guide and usage scenarios

Run these the evening before and again 30 minutes before the evaluation. Tick each line.

## 1. Pre-flight
- [ ] `docker compose ps`: gateway, keycloak, community, location, identity, mysql (service names in docker-compose.yml) are `running`/`healthy`.
- [ ] PC browser: `http://localhost:8080/api/v1/posts?page=0&size=1` returns JSON.
- [ ] Emulator Chrome: `http://10.0.2.2:8080/api/v1/posts?page=0&size=1` returns JSON.
- [ ] App installed from Android Studio (Run ▶), no red error in **Build** output.

## 2. Functional tests

| # | Test | Steps | Expected |
|---|---|---|---|
| T1 | Empty fields | Tap Se connecter with empty fields | "Veuillez remplir tous les champs", no network call |
| T2 | Wrong password | amira@tounsiguide.test / wrong | "E-mail ou mot de passe incorrect" |
| T3 | Login | amira@tounsiguide.test / Test1234! | Feed opens. Back closes the app (login removed from back stack). |
| T4 | Feed list | Scroll | Cards with author, date, text, photo when there is one |
| T5 | Pagination | Scroll to the bottom → Charger plus | 10 more posts appended, button hides on the last page |
| T6 | Detail (param) | Tap a post | Title "Publication", full text, comments, place chip if any |
| T7 | Place (param) | Tap the place chip | Place header + its confirmed posts. Tap a post opens its detail. |
| T8 | Back | Back arrow twice | Returns to place, then to detail, then feed |
| T9 | Comment | Write a comment → Send | Appears at the end of the list, field cleared |
| T10 | Search | Recherche tab → "Tunis" → keyboard Search | List of places |
| T11 | Empty search | "zzzzqqq" | "Aucun élément à afficher" |
| T12 | Create post | Publier tab → type text → Publier | Detail of the new post opens. Back goes to the feed, tap "Actualiser": the new post is at the top. |
| T13 | Validation | Publier with empty text | "Le texte ne peut pas être vide" |
| T14 | Menu: profile | ⋮ → Mon profil | Name, e-mail, roles (MEMBER), member since |
| T15 | Dark mode (DataStore) | ⋮ → Mode sombre | Theme turns dark. Close the app from recents and reopen: still dark. |
| T16 | Session kept (DataStore) | Close/reopen app | Opens directly on the feed (token still valid) |
| T17 | Logout | ⋮ → Déconnexion | Login screen. Back doesn't reopen the feed. Reopening the app shows login. |
| T18 | Network error | `docker compose stop gateway` → tap "Actualiser" on the feed (or open a post) | Error screen "Impossible de joindre le serveur" + Réessayer, no crash. `docker compose start gateway` → Réessayer works. |
| T19 | Rotation | Rotate the emulator on the feed | Same list, no reload (ViewModel survives) |

## 3. Usage scenarios for the demo (about 5 minutes)

**Scenario 1: Discovery (visitor becomes member)**
1. Launch: login screen (no saved session). Explain: "the app checks the token stored in DataStore".
2. Log in as Amira. Explain the Keycloak call and that the token is stored and sent in the header.
3. Scroll the feed (LazyColumn), tap "Charger plus" (pagination with `page`/`size` query parameters).

**Scenario 2: Finding a place**
1. Recherche tab, search "Sidi Bou Said" or "Tunis".
2. Tap a place: route `place/{locationId}`. Explain the 2 chained calls (ids then batch).
3. Tap a post: route `post/{postId}`. Explain `navArgument` + `SavedStateHandle`.

**Scenario 3: Contributing**
1. Add a comment on the post (POST with token).
2. Publier tab: write a recommendation, publish. The new post detail opens (navigation with the new id).

**Scenario 4: Preferences and security**
1. ⋮ → Mode sombre. Kill the app and reopen it: dark mode and session are kept (DataStore).
2. ⋮ → Mon profil (`/users/me` with the token).
3. ⋮ → Déconnexion: session cleared, back to login.

**Scenario 5 (if asked): robustness**
Stop the gateway container, show the error screen + Retry, restart it.
