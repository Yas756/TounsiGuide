# TounsiGuide: inventory of implemented features (from the code)

Audit date: 2026-11-22. Source: `TOUNSIguide/backend/*` (controllers and services) and `TOUNSIguide/frontend/tounsiguide-web`
(routes, API services, pages). Written to correct the sprint user stories: everything below exists in code, unless
flagged otherwise.

**Who may call** (checked in the code, not in the docs):

- **visitor**: no token. The Gateway lets every `GET`/`HEAD` on `/api/v1/**` through without a token, except
  `/api/v1/users/**` and `/api/v1/admin/**` (`/api/v1/users/public` is public).
- **MEMBER**: any logged-in account (every account has MEMBER).
- **author**: the MEMBER who wrote the post or comment.
- **page member**: an account listed in the `page_member` table of that page (OWNER or EDITOR). This is never deduced
  from the global role BUSINESS_REP.
- **BUSINESS_REP**: a global role, granted automatically when a page request is approved. On its own it gives **no
  right**; every page action checks page membership.
- **ADMIN**: global role. "Moderator" = ADMIN. There is no separate moderator role.
- **internal**: service to service only, with the `X-Internal-Token` header. The Gateway does not route `/internal/**`.

Flags: **[no UI]** = backend only, no Angular screen calls it. **[UI only]** = shown in Angular with no backend
behind it. **[in progress 22/11]** = added today by a parallel work session (profile pictures, notifications,
precision requests); it is in the code but may not be finished.

---

## 1. Identity Service (8083), `/api/v1/auth`, `/api/v1/users`, `/api/v1/admin/users`

Roles (`Role.java`): `MEMBER`, `ADMIN`, `BUSINESS_REP`. UI labels (`ROLE_LABEL`): Membre, Administrateur, Représentant.
The header badge shows "Admin" or "Représentant". The admin users list shows "Admin" for ADMIN.

| Feature | Endpoint | Who | Angular |
|---|---|---|---|
| Register (display name, e-mail, password) | `POST /api/v1/auth/register` | visitor | `/register` (RegisterPage), guestGuard |
| Login | `POST /api/v1/auth/login` | visitor | `/login` (LoginPage), guestGuard |
| Refresh the access token | `POST /api/v1/auth/refresh` | holder of a refresh token | `auth.interceptor` (automatic on 401) |
| Logout (revokes the refresh token) | `POST /api/v1/auth/logout` | MEMBER | header "Déconnexion" (`AuthService.logout`) |
| Current profile | `GET /api/v1/users/me` | MEMBER | AuthService.loadProfile; `/account` (Mon compte: name, e-mail, roles, "Membre depuis") |
| Minimal profile of one user (id + name) | `GET /api/v1/users/{id}` | MEMBER | **[no UI]** |
| Public names and pictures of up to 100 accounts | `GET /api/v1/users/public?ids=` | visitor | **[no UI] [in progress 22/11]** |
| Set / remove my profile picture | `PUT` / `DELETE /api/v1/users/me/avatar` | MEMBER | **[no UI] [in progress 22/11]** (the UI shows initials via `app-avatar`) |
| Admin: list accounts | `GET /api/v1/admin/users?page&size` | ADMIN | `/admin/users` (Comptes) |
| Admin: replace an account's roles (UI gives or removes ADMIN and keeps the others) | `PUT /api/v1/admin/users/{id}/roles` | ADMIN | `/admin/users`, button per account |
| Grant BUSINESS_REP after a page approval | `POST /internal/users/{id}/roles/BUSINESS_REP` | internal (Business Service) | none (automatic) |
| Admin account bootstrap at startup | `AdminBootstrap` | n/a | none |
| Profile edit (name, e-mail, password change) | **none** | n/a | **[UI only]** `/settings` is a placeholder page ("En préparation", "Bientôt" for Profil, Sécurité, Notifications) |

## 2. Community Service (8081), posts, comments, likes, media, reports, modules, notifications

| Feature | Endpoint | Who | Angular |
|---|---|---|---|
| Feed, newest first, paged (infinite scroll) | `GET /api/v1/posts?page&size` | visitor | `/feed` (FeedPage) |
| Feed of one module | `GET /api/v1/posts?module={slug}` | visitor | `/modules/:slug` (ModuleDetailPage) |
| Post search (text or author, 2–100 chars, can combine with module) | `GET /api/v1/posts?q=` | visitor | `/search` (SearchPage, "Publications" group) |
| One post (restricted posts: only for the author and ADMIN) | `GET /api/v1/posts/{id}` | visitor | `/posts/:id` (PostDetailPage) |
| Several published posts (used by the walls) | `GET /api/v1/posts/batch?ids=` (≤ 50) | visitor / internal | none (Business Service) |
| Create a post (text, optional place, media, module) | `POST /api/v1/posts` | MEMBER | `/create-post` (CreatePostPage + PostFormComponent), authGuard |
| Edit a post | `PUT /api/v1/posts/{id}` | author | `/posts/:id`, "Modifier" |
| Delete a post (soft delete) | `DELETE /api/v1/posts/{id}` | author (or ADMIN) | `/posts/:id`, "Supprimer" |
| Comments of a post | `GET /api/v1/posts/{id}/comments` | visitor (restricted comments: author + ADMIN) | `/posts/:id` |
| One comment | `GET /api/v1/posts/{id}/comments/{cid}` | visitor | **[no UI]** |
| Add / edit / delete a comment | `POST`, `PUT`, `DELETE /api/v1/posts/{id}/comments[/{cid}]` | MEMBER / author | `/posts/:id`, comment form and per-comment buttons |
| Comment replies (threads) | `Comment.parentId` column, used by precision requests | n/a | **[no UI]**: the Angular comment model has no parentId, so the list is flat. There is no "Répondre" button |
| Precision request (post author asks a suggester to give details; stored as a reply and notifies) | `POST /internal/posts/{id}/precision-requests` | internal (Location Service) | **[in progress 22/11]** |
| Likes on posts: summaries for many posts | `GET /api/v1/posts/likes?ids=` | visitor | feed, module page, post detail (LikeButtonComponent) |
| Like / unlike a post | `PUT` / `DELETE /api/v1/posts/{id}/like` | MEMBER | heart button |
| Likes on comments: summaries, like / unlike | `GET /api/v1/posts/{id}/comments/likes`, `PUT`/`DELETE …/comments/{cid}/like` | visitor / MEMBER | `/posts/:id` |
| Media upload (images/videos, checked type and size, 413 when too big) | `POST /api/v1/media` (multipart) | MEMBER | MediaPickerComponent in the post form (with progress) |
| Media metadata / file | `GET /api/v1/media/{id}`, `GET /api/v1/media/{id}/file` | visitor | MediaGalleryComponent (`<img>` / `<video>`) |
| Cleanup of orphan media | `MediaCleanupJob` (scheduled) | n/a | none |
| Report a post or a comment (reason + detail; 409 when the same member reports twice) | `POST /api/v1/reports` | MEMBER (not on their own content) | ReportButtonComponent ("Signaler") on posts and comments |
| Moderation queue (grouped by content, most reported first) | `GET /api/v1/reports/queue` | ADMIN | `/admin/reports` |
| Restricted contents list | `GET /api/v1/reports/restricted` | ADMIN | `/admin/reports` ("Contenus restreints" tab) |
| Dismiss the reports of a content | `POST /api/v1/reports/targets/{type}/{id}/dismiss` | ADMIN | `/admin/reports`, "Rejeter les signalements" |
| Restrict a content platform-wide (reason required; leaves feed, modules, walls) | `POST …/restrict` | ADMIN | `/admin/reports`, "Restreindre" |
| Restore a restricted content | `POST …/restore` | ADMIN | `/admin/reports`, "Rétablir" |
| Moderation decision history of a content | `GET …/history` | ADMIN | **[no UI]** (`ReportApiService.history` exists, no page uses it) |
| Restricted status shown to the author | in post/comment responses | author + ADMIN | `/posts/:id`: banner "Publication restreinte par un modérateur", comment pill |
| Modules: public list with post counts | `GET /api/v1/modules` | visitor | `/modules` (ModulesPage); module picker in the post form |
| Module page | `GET /api/v1/modules/{slug}` | visitor (ADMIN also sees non-approved) | `/modules/:slug` |
| My module proposals (status, refusal reason) | `GET /api/v1/modules/mine` | MEMBER | `/suggest-module` |
| Propose a module | `POST /api/v1/modules` | MEMBER | `/suggest-module` (SuggestModulePage), authGuard |
| Admin module queue by status | `GET /api/v1/modules/queue?status=` | ADMIN | `/admin/modules`, tabs Proposés / Approuvés / Archivés / Refusés |
| Approve / reject (reason required) | `POST /api/v1/modules/{id}/approve`, `/reject` | ADMIN | `/admin/modules`, "Approuver", "Refuser" |
| Archive (with in-page confirmation) | `POST /api/v1/modules/{id}/archive` | ADMIN | `/admin/modules`, "Archiver" → "Confirmer l'archivage" |
| **New 22/11** Create a module directly (APPROVED at once) | `POST /api/v1/modules/admin` | ADMIN | `/admin/modules`, "Nouveau module" form |
| **New 22/11** Edit name (slug follows) / description / icon | `PUT /api/v1/modules/{id}` | ADMIN | `/admin/modules`, "Modifier" |
| **New 22/11** Restore an archived module (with confirmation) | `POST /api/v1/modules/{id}/restore` | ADMIN | `/admin/modules` (Archivés tab), "Restaurer" → "Confirmer la restauration" |
| **New 22/11** Permanently delete a non-approved module (posts kept, `moduleId` set to null; 409 if APPROVED) | `DELETE /api/v1/modules/{id}` → 204 | ADMIN | `/admin/modules`, "Supprimer" → type the module name → "Supprimer définitivement" |
| Notifications: list, unread count, mark one / all read | `GET /api/v1/notifications`, `GET …/unread-count`, `POST …/{id}/read`, `POST …/read-all` | MEMBER | **[no UI] [in progress 22/11]** (no bell in the header yet) |
| Change ping to the Location Service when a post is created or edited | `PostChangeNotifier` → `POST /internal/posts/{id}/changed` | internal | none |

## 3. Location & Matching Service (8082), locations and post–place associations

| Feature | Endpoint | Who | Angular |
|---|---|---|---|
| Directory search (name, alias, city) or Locations by ids | `GET /api/v1/locations?query=` / `?ids=` | visitor | `/search` ("Lieux" group), `/admin/locations`, feed (names of places) |
| One Location | `GET /api/v1/locations/{id}` | visitor | LocationTagComponent, post detail |
| Place picker search (directory first, then the map provider Photon) | `GET /api/v1/locations/search?query&lat&lng` | visitor | PlacePickerComponent (post form, page request form) |
| Reverse geocoding (map click) | `GET /api/v1/locations/reverse?lat&lng` | visitor | PlacePickerComponent (map) |
| Resolve a picked place (existing Location, or created from the provider: 201) | `POST /api/v1/locations/resolve` | MEMBER | PlacePickerComponent |
| Admin: add a Location to the directory (with aliases, coordinates) | `POST /api/v1/locations` | ADMIN | `/admin/locations` (Lieux) form |
| Admin: add an alias to a Location | `POST /api/v1/locations/{id}/aliases` | ADMIN | **[no UI]** (aliases can only be typed at creation) |
| Admin: edit or delete a Location | **none** | n/a | n/a |
| Map display | LocationMapComponent (Leaflet) | n/a | post detail, place picker |
| Directory seed | `DirectorySeeder` | n/a | none |
| Associations of a post (with score/confidence, evidence, history) | `GET /api/v1/posts/{id}/associations` | visitor | PostPlacesComponent on `/posts/:id` |
| Summary for many posts (confirmed place + score, open proposals) | `GET /api/v1/associations/summary?postIds=` | visitor | feed ("Confirmé" + "confiance x / 100", "Lieu non résolu · n propositions") |
| Suggest a place for a post | `POST /api/v1/posts/{id}/associations` | MEMBER | `/posts/:id` (suggest with a comment) |
| Confirm / reject / ask a question about a proposal | `POST /api/v1/associations/{id}/confirm`, `/reject`, `/clarify` | author of the post | PostPlacesComponent |
| Dispute a confirmed place (not the author) | `POST /api/v1/associations/{id}/dispute` | MEMBER | PostPlacesComponent ("Contester") |
| Automatic analysis (mentions in text, author claim, scoring, auto-confirm or dispute) | `AssociationAnalysisJob`, `RuleBasedAssociationAnalyzer`, `AssociationScorer` | n/a | none (shown as score and evidence) |
| Admin review queue (DISPUTED first, then lowest score) | `GET /api/v1/associations?status=` | ADMIN | `/admin/review` (File de révision), `/admin` overview counters |
| One association / its decision history | `GET /api/v1/associations/{id}`, `/history` | ADMIN | `/admin/review` |
| Admin decision VALIDATE / REMOVE / FORCE (reason) | `POST /api/v1/associations/{id}/review` | ADMIN | `/admin/review`, "Valider", "Retirer", "Forcer" |
| Admin sets the place of a post directly (forced) | `POST /api/v1/posts/{id}/associations/admin` | ADMIN | **[no UI]** |
| Admin re-runs the analysis of a post | `POST /api/v1/posts/{id}/associations/rescan` | ADMIN | **[no UI]** (`AssociationApiService.rescan` exists, no page calls it) |
| Post ids CONFIRMED for a Location (feeds the walls) | `GET /api/v1/locations/{id}/posts` | visitor / internal | none (Business Service) |
| Post change ping | `POST /internal/posts/{id}/changed` | internal (Community) | none |

## 4. Business Service (8084), official pages

PageRole (`PageRole.java`): `OWNER` (approved requester), `EDITOR` (no endpoint adds one yet). UI labels: Propriétaire,
Éditeur, shown only as a pill on the page for its own members.

| Feature | Endpoint | Who | Angular |
|---|---|---|---|
| Ask for the page of an existing Location (evidence, contact, proposed name; 409 if the place already has a page or I already have a pending request) | `POST /api/v1/business-pages/requests` | MEMBER | `/business/requests` (Demander une page), authGuard |
| My requests (status, refusal reason) | `GET /api/v1/business-pages/requests/mine` | MEMBER | `/business/requests` |
| One request | `GET /api/v1/business-pages/requests/{id}` | requester or ADMIN | **[no UI]** |
| Admin queue (PENDING oldest first) | `GET /api/v1/business-pages/requests?status=` | ADMIN | `/admin/business` (Pages professionnelles) |
| Approve: page created on the existing Location, requester becomes OWNER, BUSINESS_REP granted | `POST …/requests/{id}/approve` | ADMIN | `/admin/business`, "Approuver" |
| Reject (reason required) | `POST …/requests/{id}/reject` | ADMIN | `/admin/business`, "Refuser" |
| Public list of verified pages (search on name, with rating) | `GET /api/v1/business-pages?q=` | visitor | `/pages` (BusinessPagesPage), `/search` ("Pages" group) |
| One page | `GET /api/v1/business-pages/{id}` | visitor | `/pages/:id` (BusinessPagePage) |
| Page of a Location (404 = none) | `GET /api/v1/business-pages/by-location/{locationId}` | visitor | OfficialPageLinkComponent: "Voir la page officielle" in the feed and on post detail (confirmed place only) |
| Edit official information | `PUT /api/v1/business-pages/{id}` | page member | `/pages/:id`, edit form |
| Wall: CONFIRMED posts of the Location, live (posts older than the page included) | `GET /api/v1/business-pages/{id}/wall?includeHidden` | visitor (`includeHidden` for page members only) | `/pages/:id` |
| Hide / unhide a post on this wall only (reason optional) | `POST …/wall/{postId}/hide`, `/unhide` | page member | `/pages/:id`, "Masquer de ce mur" / "Afficher à nouveau" (after "Afficher les publications masquées") |
| Wall history (hide/unhide, audit) | `GET …/wall/history` | page member or ADMIN | `/pages/:id`, "Historique du mur" |
| Audit trail of requests, approvals, edits, hides | `AuditService` (table `audit_entry`) | n/a | only the wall part is shown |
| Rating summary (average, count, my rating) | `GET /api/v1/business-pages/{id}/rating` | visitor | StarRatingComponent on `/pages/:id`, stars in `/pages` |
| Rate 1–5 / remove my rating | `PUT` / `DELETE …/rating` | MEMBER, not a page member (403) | StarRatingComponent |
| Add an EDITOR, transfer or close a page | **none** | n/a | n/a |

## 5. API Gateway (8080)

JWT check, `X-User-*` headers to the services, public `GET` rule, CORS (GET/POST/PUT/PATCH/DELETE), and a 503 JSON
answer when a service is down (`ServiceUnavailableFilter`). One route per service path (`/api/v1/modules/**` → community, etc.).

## 6. Angular pages without their own backend

| Route | Page | Note |
|---|---|---|
| `/` | DiscoverPage | Static landing page ("Explorer le fil", "Parcourir les modules"); no API call |
| `/settings` | SettingsPage | **[UI only]** placeholder, "En préparation"; no settings endpoint exists |
| `/forbidden` | ForbiddenPage | Shown by `roleGuard` when a logged-in member lacks the role |
| `**` | NotFoundPage | 404 page "Page introuvable" |
| `/admin` | AdminLayoutPage + AdminOverviewPage | Tabs; overview counters read the association queue, reports, page requests, users |

## 7. Gaps worth fixing in the stories

1. **Backend without UI:** notifications (whole API), profile picture, public profiles, comment replies/threads,
   moderation history, admin association force-set and rescan, add an alias to an existing Location, one comment,
   one page request.
2. **UI without backend:** `/settings` (profile, security and notification settings are placeholders).
3. **Missing on both sides:** profile edit (name, password), Location edit/delete, page EDITOR management, notifications
   bell.
4. **"Voir la page officielle"** is shown in the feed and on post detail only. It is not on the module page's post
   list or in search results.
5. **Roles:** there is no MODERATOR role. "Modérateur" in the UI texts means an ADMIN. The test account
   `moderatrice@tounsiguide.test` is just a second ADMIN. "Page member" is not a global role. It appears only as the
   Propriétaire/Éditeur pill on a page, for that page's own members.
