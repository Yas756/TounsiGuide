# Frontend review — `frontend/tounsiguide-web` (2026-11-15)

Read-only inspection of the Angular 18 app as it is on 2026-11-15, after the teammates' redesign and our own
changes. Every file in `src/app`, `src/styles.css`, `src/index.html`, `angular.json` and `package.json` was read.
Screenshots of every main page (desktop 1280 px, phone 390 px) are in [`screenshots/`](screenshots/), taken in
headless Chrome against the running app (gateway 8080, `ng serve` 4200). Logged-in shots use the test admin
`smoke-admin@test.local`.

Automatic checks on all 36 screenshots: **no horizontal page overflow, no console errors**.

---

## 1. Who changed what

There is no snapshot of the folder between 2026-11-08 and today. The split below uses file modification times
(local time = UTC+1) plus my own record of every file I edited.

### (a) Teammates' redesign — 2026-11-09 18:17 UTC → 2026-11-10 15:52 UTC

Files whose last change falls in that window, and that I did not touch afterwards:

| File | What the redesign did |
|---|---|
| `app.component.html` | New top bar (brand block with tagline, nav Découvrir / Fil général / Modules / Administration), floating quick-create "+" menu, footer |
| `pages/discover/discover.page.ts` | New home page: hero, disabled global search, 3 numbered "paths", 3 numbered principles |
| `pages/account/account.page.ts` | New profile layout: profile card, shortcut cards, capabilities list, "Votre activité · Bientôt" side card |
| `pages/settings/settings.page.ts` | New settings shell: section nav (non-interactive), preview list "Bientôt" |
| `pages/create-post/create-post.page.ts` | New composer layout with a "Comment ça marche" side guide |
| `shared/post-form.component.html` | Sectioned form (01 / 02 / 03 headings, module placeholder) |
| `shared/media-gallery.component.ts` | Stage + thumbnail rail, prev/next buttons, counter, **video first** |
| `shared/media-picker.component.ts` | Video-first preview grid, single "Ajouter une photo ou une vidéo" button, format hint only on error |
| `pages/post-detail/post-detail.page.ts` | Map removed from the post (no `app-location-map` any more) |
| `pages/modules/*`, `module-detail`, `suggest-module`, `forbidden`, `not-found` | Placeholder pages ("Sous développement") |

Also changed by the redesign, but later edited by us (so their mtime is today): `styles.css` (the whole
"v0 design system" — tokens, dark palette, discover/account/settings/composer styles), `feed.page.html`
(hero, "Tout le fil / Récent / Par module · Bientôt" bar), `post-detail.page.html` (two-column layout,
"Échange" / "Contexte" headings, smaller comment box), `post-places.component.ts`.

### (b) Our changes since the redesign

| Date | Change | Files |
|---|---|---|
| 2026-11-10 | Soft delete: `publicationStatus` on posts; "Publication supprimée" badge in the review queue; admin banner on a deleted post | `core/api-post.model.ts`, `core/association.model.ts`, `pages/admin/admin-review.page.ts/.html/.spec.ts`, `pages/post-detail/post-detail.page.html`, `styles.css` |
| 2026-11-15 | Feed pagination + infinite scroll (IntersectionObserver sentinel, dedupe, retry, end marker), server order | `core/post-api.service.ts(+spec)`, `pages/feed/feed.page.ts/.html(+spec)`, `styles.css` |
| 2026-11-15 | Admin "Lieux" page (S2-US10): create, 409 in French, directory search | `pages/admin/admin-locations.page.ts(+spec)`, `admin-layout.page.ts`, `app.routes.ts`, `core/location-api.service.ts`, `core/api-location.model.ts`, `styles.css` |
| 2026-11-15 | Demo fixes: origin label (post text vs comment), French display of legacy system texts, "Contesté" state, place card layout, login prompt on one line, initials letters only | `core/association.model.ts(+spec)`, `shared/post-places.component.ts(+spec)`, `shared/format.ts(+spec)`, `pages/admin/admin-review.page.ts/.html`, `pages/post-detail/post-detail.page.html`, `styles.css` |
| 2026-11-15 | Admin decision shown instead of the score; overview ignores deleted-post items | `core/association.model.ts`, `shared/post-places.component.ts`, `pages/post-detail/post-detail.page.html`, `pages/admin/admin-overview.page.ts(+spec)`, `styles.css` |

Nothing of (b) removed or reverted anything from (a).

---

## 2. Teammates' UI change list — status

| Announced change | Status | Evidence |
|---|---|---|
| Map removed from post detail | **Present** | `post-detail.page.html` has no map. But `shared/location-map.component.ts` (and the `.location-map` CSS) is now **dead code**: nothing imports it. |
| Compact Google Maps location tag | **Present, conditional** | `location-tag.component.ts` links to `google.com/maps/search/?api=1&query=lat,lng` only when the Location has coordinates; otherwise a plain tag. Opens in a new tab (said only in `title`). |
| Media prev/next | **Present** | `media-gallery`: ‹ › buttons, counter "1 / 4", thumbnail rail. |
| Video-first ordering | **Present (display only)** | Gallery and picker sort videos first. `mediaIds` is still sent in pick order, so the stored order (contract: "ordered as sent") is not what people see. |
| Smaller comment box | **Present** | Comment `textarea rows="2"`. The comment form still opens a media picker and a full map place picker. |
| Profile / settings layout | **Present (placeholders)** | Account and Settings redesigned. Settings nav items are plain `<span>`s; every control says "Bientôt". |
| Numbered form steps removed | **Missing** | `post-form.component.html` still renders `<span class="step-index">01/02/03</span>`, visible in red (screenshot `12-create-post-desktop.png`). The composer guide (`.guide-steps`, CSS counter 01–03) and Discover (`path-number` 01–03, principles 01–03) are also numbered. |
| Idle media format guidance hidden | **Present** | The "Formats acceptés…" hint shows only together with an error message. |

---

## 3. Page by page

API paths are on the Gateway (`http://localhost:8080`). "Shape" is what the UI expects.

### `/` Découvrir (`discover.page.ts`)
- **Purpose:** landing page. **Shows:** hero, global search, 3 path cards, 3 principles.
- **API calls:** none.
- **Placeholders:** the search input is `disabled` with "Bientôt"; "Explorer les modules" card says "Sous développement".
- **Issues:** numbered 01/02/03 twice; the "Gérer votre compte" card points to `/account`, which redirects an anonymous visitor to login.

### `/feed` Fil général (`feed.page.ts`, ours since 2026-11-15)
- **Shows:** hero + "Nouvelle publication" (or login/register), context bar, post cards (author, relative date, text, gallery, place status), infinite scroll.
- **API calls:**
  - `GET /api/v1/posts?page=N&size=20` → `{content: ApiPost[], page, size, totalElements, totalPages}` (mapped by `toPage`).
  - `GET /api/v1/locations?ids=…` → `ApiLocation[]` (new posts only).
  - `GET /api/v1/associations/summary?postIds=…` → `{ [postId]: {confirmed: {associationId, locationId, score} | null, openProposals} }`.
- **Placeholders:** "Récent" is the only working filter; "Par module · Bientôt" links to the modules placeholder.
- **Issues:** the floating "+" covers the right edge of cards on phone (hides the "Confirmé" pill in `10-feed-logged-in-phone.png`). The feed summary has no admin/forced info, so an admin-validated place shows only "Confirmé" there.

### `/posts/:id` Publication (`post-detail.page.ts/.html`)
- **Shows:** post (author, date, text, gallery, location tag, Modifier/Supprimer for the author), discussion (comments with media and mentioned places, comment form with media + place picker), side panel "Lieu et vérification" (`app-post-places`).
- **API calls:**
  - `GET /api/v1/posts/{id}` → `ApiPost` (`publicationStatus` optional).
  - `GET /api/v1/locations?ids={locationId}`.
  - `GET /api/v1/posts/{id}/comments` → `ApiComment[]`.
  - `GET /api/v1/posts/{id}/associations` → `Association[]` (with evidence; reloaded 1.5 s after changes).
  - Writes: `PUT /posts/{id}`, `DELETE /posts/{id}`, `POST/PUT/DELETE /posts/{id}/comments[/{cid}]`, `POST /posts/{id}/associations` (suggest from a comment), confirm/reject/clarify/dispute in the panel.
- **Issues:**
  - **Conflicts with soft delete (ours):** the delete confirmation still says « Supprimer cette publication et tous ses commentaires ? Cette action est définitive. » Deletion is now soft and keeps the comments.
  - An admin viewing a deleted post still sees the comment form, but commenting answers 404.
  - The hidden `<h1>` is "Publication de {author}" (sr-only). Fine, but the visible page has no heading for the post.

### `/create-post` (`create-post.page.ts` + `post-form`)
- **Shows:** composer card (text, media, place picker, module placeholder), side guide.
- **API calls:** `POST /api/v1/media` (multipart, progress) → `ApiMedia`; `POST /api/v1/posts` `{content, locationId, mediaIds?}` → `ApiPost`; place picker: `GET /locations/search`, `GET /locations/reverse`, `POST /locations/resolve`, map tiles from `tiles.openfreemap.org`.
- **Placeholders:** "Module thématique · Sous développement" (inside the form) and "Les modules thématiques arrivent bientôt" (side).
- **Issues:**
  - Numbered steps still shown (see §2).
  - The hint "Les champs marqués sont facultatifs sauf le contenu" is confusing: no field is marked.
  - The floating "+" (quick create) appears on this page too and overlaps the side card on desktop (`12-create-post-desktop.png`).

### `/account` Mon compte (`account.page.ts`)
- **API calls:** `GET /api/v1/users/me` → `AuthUser {id, email, displayName, roles, createdAt}` (backend sends all of these).
- **Placeholders:** "Votre activité · Bientôt".
- **Issues:** uses a nested `<main>` inside the app's `<main class="container">`, so there are two `main` landmarks. "Gérer les préférences du compte" points to a settings page with no working control.

### `/settings` (`settings.page.ts`)
- **API calls:** none. Everything is a preview ("Bientôt"). The nav items look like tabs but are `<span>`s. Also a nested `<main>`.

### `/modules`, `/modules/:slug`, `/suggest-module`
- **API calls:** none. All three are "Sous développement" placeholders. `/suggest-module` is reachable from the quick-create menu ("Sous développement" is written there too).

### `/login`, `/register`
- **API calls:** `POST /api/v1/auth/login` / `register` → `AuthResponse {accessToken, refreshToken, tokenType, expiresIn, user}`; then the refresh flow (`POST /auth/refresh`, rotation, one shared in-flight request) and `POST /auth/logout`.
- **OK.** `returnUrl` and `?expired=1` banner handled. Unchanged since 2026-11-08.

### `/admin` (layout + overview)
- **Tabs:** Vue d'ensemble, File de révision, Lieux, Comptes. On phone the tab row runs off-screen ("Comptes" cut to "Co", `17-admin-review-phone.png`). It scrolls, but nothing shows that it does.
- **Overview API:** `GET /api/v1/admin/users?page=0&size=1` (total) and `GET /api/v1/associations?status=DISPUTED|PROPOSED&size=100` (counts only live posts since today).

### `/admin/review`
- **API calls:** `GET /api/v1/associations?status=…&page&size` → `{content, page, size, totalElements, totalPages}`; `GET /associations/{id}`, `GET /associations/{id}/history`, `GET /posts/{postId}` (the post text), `POST /associations/{id}/review {decision, reason}`.
- **Issues:** the detail meter still says « 57 / 100 que cette publication appartienne à ce lieu » for a validated or forced place (admin context, acceptable). The legacy English analysis reasoning of old rows is not translated (only notes and history reasons are).

### `/admin/locations` (ours)
- `GET /api/v1/locations?query=&limit=50`, `POST /api/v1/locations` → 201 / 409. Works (live check: n° 22 created, duplicate → French message).

### `/admin/users`
- `GET /api/v1/admin/users?page&size` → identity `PageResponse {content, page, size, totalElements, totalPages}` of `UserResponse`; `PUT /admin/users/{id}/roles {roles}`. Shape matches (`toPage` maps `content`). `AdminUser.enabled` is declared but never sent.

### `/forbidden`, `**` (not found)
- Static. **Issue:** neither page has an `<h1>` (the page title is only in `<title>`).

### Global shell (`app.component.html`)
- **Quick-create "+":** opens on `:hover` / `:focus-within` only. There is no click toggle and no `aria-expanded`; the menu is linked with `aria-describedby`, which is the wrong relation for a menu. On touch it works only because tapping focuses the button.
- **Session name:** truncated on phone ("Smoke Ad…"); the Admin badge is hidden below 520 px.
- **Footer:** "© TounsiGuide" only.

---

## 4. Shared components and core

| File | Notes |
|---|---|
| `shared/location-map.component.ts` | **Dead** (no import). Delete it, or keep it for a future "Voir sur la carte". |
| `shared/map.ts`, `maplibre-gl` 6.15 | Still needed by `place-picker` (map to pick a place). `angular.json` still ships the MapLibre CSS and worker. |
| `shared/place-picker.*` | Directory + OpenStreetMap search, map click → reverse → resolve. Unchanged by the redesign. |
| `shared/post-places.component.ts` | Ours plus earlier work. Now French and handles the "Contesté" state and admin decisions. |
| `core/page.model.ts` | `toPage` accepts `content`, `items` or a bare array. Used by the admin users, review queue and feed. |
| `core/auth.*` | Access token in memory, refresh token in `localStorage`; interceptor retries once on 401. |
| `core/api-error.model.ts` | Handles both `code` (community/location) and `error` (identity) bodies; status 0 → "Gateway unreachable" message. |

### Design system (`styles.css`, 654 lines)
- Tokens on `:root` (brand red scale, warm neutrals, semantic `--background/--surface/--primary/…`, radii, shadows) plus "legacy aliases" (`--brand`, `--bg`, `--ink`, `--line`…). Both sets are in use.
- **Dark mode** only through `prefers-color-scheme` (no in-app toggle). All screenshots came out dark because headless Chrome reported a dark preference.
- Typography: system font stack; `h1` uses `clamp(1.75rem, 3vw, 2.35rem)`.
- **Breakpoints are inconsistent:** 520, 560, 600, 650, 700, 760, 800, 850 and 900 px.
- Duplicate rules (e.g. `.hint` defined twice with different sizes, `.comment-form` twice).
- **Unused selectors:** `composer-guest`, `discover-grid`, `discover-head`, `discovery-card(-featured)`, `discovery-search`, `facts`, `feed-header`, `feed-toolbar(-actions)`, and `.location-map` (only the dead component).
- No undefined CSS variables.

### Language
- The UI text is French. English is left only in the analysis reasoning of rows written before 2026-11-15 (admin screen) and in backend error messages that the UI shows as they are when it has no French mapping (e.g. a 403 "Only an administrator can…" falls back to `error.message` on some screens).

---

## 5. What the frontend expects that the backend does not support (or now conflicts with)

| Frontend expectation | Backend status |
|---|---|
| **Modules**: "Par module" filter, `/modules`, `/modules/:slug`, `/suggest-module`, module field in the post form | Not in any service (planned for Sprint 3). Pure placeholders. |
| **Discover global search** | No post search endpoint. `GET /api/v1/locations?query=` only searches places. |
| **Settings**: profile edit, password change, sessions, notifications | Identity has no such endpoints (only register/login/refresh/logout, `GET /users/me`, `GET /users/{id}`, admin list + roles). |
| **Account "Votre activité"** (my posts, comments, suggestions) | No "posts by author" filter on `GET /api/v1/posts`, nothing in location-service for "my suggestions". |
| **Google Maps link** | Needs `latitude`/`longitude`. Directory and map-picked Locations have them; a Location created without coordinates (admin form allows it) shows a plain tag. |
| **Admin users `enabled`** | Field declared in `AdminUser`; identity's `UserResponse` doesn't send it, and there is no enable/disable endpoint. |
| **Feed admin-decision label** | `/associations/summary` has no `forced`/decider info, so the feed can only say "Confirmé". |
| **Video-first display vs `mediaIds` order** | Backend stores the order sent; the UI re-sorts. Harmless, but the contract's "display order" is not what is displayed. |
| **"Lieu choisi sur la carte"** | A Location really named this exists (n° 21). It comes from a map pick without a name, and it shows in the feed, the admin queue and the place lists. |

### Did our backend changes break or change something the redesign relied on?
- **Pagination (`GET /api/v1/posts` now a page):** the feed was the only consumer and was updated. No other page called it. ✔
- **Soft delete:** the API stays compatible. **One text conflict:** the post deletion confirm (« …et tous ses commentaires ? Cette action est définitive ») is now wrong. ✘ (frontend text to change)
- **Internal token, `spring.web.error.*`, 503 from the gateway:** invisible to the frontend. Errors keep the common format, which `toUiError` reads. ✔
- **Non-numeric ids → `400 BAD_REQUEST` JSON** (before: Spring's default body): handled by `toUiError`. ✔
- **French evidence/reasoning texts, generic-word rule, per-source competing claim:** display only. ✔

---

## 6. Suggested fixes (not done — read-only review)

1. Remove the numbered steps (`step-index` in `post-form`, `.guide-steps` counter, Discover `path-number` and principles numbers), as the teammates announced.
2. Change the delete confirmation to match soft delete, e.g. « Supprimer cette publication ? Elle disparaîtra du fil (les administrateurs la conservent). »
3. Quick-create: hide it on `/create-post`; make it a real disclosure button (`aria-expanded`, click toggle, Escape); keep it clear of card content on phone (bottom padding, or a smaller button).
4. Admin tabs on phone: wrap them, or show a fade/scroll hint.
5. Replace the nested `<main>` in Account and Settings with `<div>`/`<section>`; add an `<h1>` to Forbidden and Not found.
6. Delete `location-map.component.ts` and `.location-map`; prune the unused CSS selectors; pick 3 breakpoints (e.g. 520 / 760 / 900).
7. Either send `mediaIds` in the displayed (video-first) order, or stop re-sorting.
8. Hide the comment form for an admin on a deleted post.
9. Rename the Location "Lieu choisi sur la carte" (n° 21), or make `resolve` refuse a nameless place.
10. Remove the confusing "Les champs marqués sont facultatifs sauf le contenu" hint, or mark the fields.

## 7. Screenshots

`screenshots/NN-page-{desktop|phone}.png`:
- **Anonymous:** 01 discover, 02 feed, 03 post detail (post 59003), 04 modules, 05 login, 06 register, 07 not found.
- **Logged in as admin:** 10 feed, 11 post detail, 12 create post, 13 account, 14 settings, 15 suggest module, 16 admin overview, 17 admin review, 18 admin locations, 19 admin users, 20 quick-create menu open.
