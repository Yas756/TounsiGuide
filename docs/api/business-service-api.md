# Business Service API Contract — Sprint 3

**Called through:** the API Gateway, `http://localhost:8080` (the service itself listens on `8084`)
**API prefix:** `/api/v1/business-pages`
**Authentication:** JWT checked by the Gateway, which adds `X-User-Id`, `X-User-Name`, `X-User-Roles` and
`X-Internal-Token`. Reading pages and walls is public; everything else needs a login. The service answers `401` to
any request without the internal token (only `/actuator/health` and `/actuator/info` are open).
**Database:** `tounsiguide_business` (MySQL, created automatically), owned by this service only.
**Code:** `backend/business-service` — status 2026-11-15: S3-B01…B06 done (backend only, no Angular yet).

## Why a separate service

The Business Service owns official business presence (FR-09 to FR-12):

- A **page** is always linked to an **existing** Location of the Location Service (`locationId`). It never creates a
  Location (S3-US03). At most one active page per Location.
- The **wall** is composed on each read: post ids with a `CONFIRMED` association to the page's Location come from the
  Location Service, post data from the Community Service. **No post is copied** into this database.
- The page Représentant can **hide a post from the wall only** (`wall_visibility_override`). The Community Service is never
  called to change a post: the post stays in the general feed and on its author's profile (business rule §6.1).
- Requests, decisions, edits and hide/unhide are written to an append-only audit table (FR-15).

## Roles and permissions

| Who | Can |
|---|---|
| Visitor (no token) | List pages, read a page, read a wall (hidden posts excluded) |
| Member (logged in) | Submit a page request, read their own requests |
| Représentant de la page (`OWNER` / `EDITOR` in `page_member`; the interface shows both as « Représentant », there is no member-management screen) | Edit the official information, hide/unhide wall posts, see hidden posts, read the wall history |
| `ADMIN` | Read the request queue, approve / reject requests, read any wall history. **Not** edit the official information or hide posts unless also the page Représentant (the official information belongs to the business). |

Membership is always checked in `page_member`. The global role `BUSINESS_REP` (added in the Identity Service on
approval) is informative for the UI only: a representative of one page has no right on another page (`403`).

## Endpoints

| Method | Path | Auth | Success | Purpose |
|---|---|---|---:|---|
| POST | `/api/v1/business-pages/requests` | member | 201 | Request the page of a Location, with evidence (S3-US01) |
| GET | `/api/v1/business-pages/requests/mine?page&size` | member | 200 | The caller's requests, newest first |
| GET | `/api/v1/business-pages/requests?status=PENDING&page&size` | admin | 200 | Verification queue (`PENDING` oldest first; other statuses or none: newest first) |
| GET | `/api/v1/business-pages/requests/{id}` | requester or admin | 200 | One request |
| POST | `/api/v1/business-pages/requests/{id}/approve` | admin | 200 | Approve: creates the page on the existing Location, requester becomes `OWNER`, Identity adds `BUSINESS_REP` (S3-US02/03) |
| POST | `/api/v1/business-pages/requests/{id}/reject` | admin | 200 | Reject with a reason (required) |
| GET | `/api/v1/business-pages?q=&page&size` | public | 200 | Active pages by name; `q` filters on the name |
| GET | `/api/v1/business-pages/{id}` | public | 200 | One page with its Location and whether the caller is its Représentant |
| GET | `/api/v1/business-pages/by-location/{locationId}` | public | 200 | The active page of a Location (`404` when none), for links from posts and Locations |
| PUT | `/api/v1/business-pages/{id}` | page Représentant | 200 | Replace the official information (S3-US04) |
| GET | `/api/v1/business-pages/{id}/wall?page&size&includeHidden` | public | 200 | The wall (S3-US05) |
| POST | `/api/v1/business-pages/{id}/wall/{postId}/hide` | page Représentant | 200 | Hide a post from this wall only (S3-US06) |
| POST | `/api/v1/business-pages/{id}/wall/{postId}/unhide` | page Représentant | 200 | Show it again |
| GET | `/api/v1/business-pages/{id}/wall/history?page&size&all` | page Représentant or Admin | 200 | Hide/unhide history, newest first; `all=true` = every action on the page |
| PUT | `/api/v1/business-pages/{id}/branding` | page Représentant or Admin | 200 | Logo, cover, background, colours, tagline, see [Branding](#branding-and-representative-shortcuts) |
| GET | `/api/v1/business-pages/mine` | member | 200 | The active pages the caller is a member of, with `memberRole` |
| GET | `/api/v1/business-pages/{id}/stats` | page Représentant or Admin | 200 | Key figures of the page (representative dashboard) |
| GET | `/api/v1/business-pages/{id}/rating` | public | 200 | Star rating summary (S3-US12), see [Star ratings](#star-ratings-s3-us12) |
| PUT | `/api/v1/business-pages/{id}/rating` | member, not the Représentant of this page | 200 | Rate 1 to 5 stars, or change the rating |
| DELETE | `/api/v1/business-pages/{id}/rating` | member | 200 | Remove the caller's rating |

Paging everywhere: `page` from 0, `size` from 1 to 50 (default 20; values out of range are clamped). Paged answers
use `{ content, page, size, totalElements, totalPages }`.

### Page request

```json
POST /api/v1/business-pages/requests
{ "locationId": 14, "proposedName": "Café des Délices", "evidence": "Registre de commerce n° 123…", "contact": "+216 71 000 000" }
```

| Field | Rule |
|---|---|
| `locationId` | required, positive; the Location must exist (`404 RESOURCE_NOT_FOUND` otherwise) |
| `proposedName` | optional, ≤ 120; the page name on approval (default: the Location name) |
| `evidence` | required, not blank, ≤ 2000 |
| `contact` | optional, ≤ 255 |

`409 CONFLICT` when the Location already has an active page, or when the caller already has a `PENDING` request for
the same Location. Two different members may each have a pending request for the same Location; the first one
approved wins and approving the other then answers `409`.

```json
{
  "id": 7, "locationId": 14, "locationName": "Café des Délices", "locationCity": "Sidi Bou Saïd",
  "requesterId": "4b0e…", "requesterName": "Sarra", "proposedName": "Café des Délices",
  "evidence": "Registre de commerce n° 123…", "contact": "+216 71 000 000",
  "status": "PENDING", "createdAt": "2026-11-15T20:00:00Z",
  "decidedBy": null, "decidedByName": null, "decidedAt": null, "decisionReason": null, "pageId": null
}
```

`status`: `PENDING` → `APPROVED` (with `pageId`) or `REJECTED` (with `decisionReason`). A decided request cannot be
decided again (`409`). `locationName` / `locationCity` are `null` when the Location Service cannot be reached (lists
still answer).

### Approve: one transaction, no half-state

Approval checks the request is `PENDING`, re-reads the Location (`404` if it disappeared), refuses a second page
(`409`), then saves the page, the requester as `OWNER` (the page Représentant), the decision and the audit row, and **last** calls
`POST /internal/users/{requesterId}/roles/BUSINESS_REP` on the Identity Service. If Identity is down the answer is
`503 IDENTITY_SERVICE_UNAVAILABLE` and the whole transaction is rolled back: no page, request still `PENDING`, the admin
retries later. Granting the role is idempotent. A unique index on active pages per Location also protects two
concurrent approvals (`409`).

The new role appears in the representative's next access token (login or refresh, ≤ 15 min). Nothing depends on it:
page rights come from `page_member`.

### Reject

```json
POST /api/v1/business-pages/requests/7/reject
{ "reason": "Preuve insuffisante : joindre le registre de commerce." }
```

`reason` required, ≤ 1000.

### Business page

```json
{
  "id": 30, "locationId": 14,
  "location": { "id": 14, "name": "Café des Délices", "city": "Sidi Bou Saïd", "address": "…", "category": "cafe" },
  "name": "Café des Délices", "description": "…", "openingHours": "8h-23h", "phone": "+216 71 000 000",
  "email": "contact@cafe.tn", "website": "https://cafe.tn", "address": "…",
  "status": "ACTIVE", "verifiedAt": "2026-11-15T20:05:00Z", "createdAt": "…", "updatedAt": "…",
  "member": true, "memberRole": "OWNER"
}
```

`location` is `null` when the Location Service cannot be reached (the page itself still answers). `member` /
`memberRole` describe the caller (`false` / `null` for visitors and non-members). Deleted pages answer `404`.

### Edit official information — PUT

All fields are replaced (a missing or blank field is cleared, except `name`). `locationId` cannot be changed.

| Field | Rule |
|---|---|
| `name` | required, ≤ 120 |
| `description` | ≤ 2000 |
| `openingHours` | ≤ 500 (free text) |
| `phone` | ≤ 40, digits and `+ ( ) . / -` and spaces |
| `email` | ≤ 254, valid e-mail |
| `website` | ≤ 255, starts with `http://` or `https://` |
| `address` | ≤ 255 |

Not the page Représentant (Admin included): `403 FORBIDDEN`.

### Wall

```json
GET /api/v1/business-pages/30/wall?page=0&size=20
{
  "content": [
    { "id": 812, "content": "…", "authorId": "…", "authorName": "Sarra", "locationId": 14,
      "createdAt": "2026-10-01T10:00:00Z", "updatedAt": "…", "media": [ … ],
      "hidden": false, "hiddenReason": null, "hiddenAt": null }
  ],
  "page": 0, "size": 20, "totalElements": 1, "totalPages": 1
}
```

- Posts: every post with a `CONFIRMED` association to the page's Location (`GET /api/v1/locations/{id}/posts` on the
  Location Service), **including posts written before the page existed**; post data from
  `GET /api/v1/posts/batch?ids=…` on the Community Service (published posts only, so deleted posts never show, and
  `RESTRICTED` posts (S3-B07 moderation) are excluded the same way, even for members asking for hidden posts).
- Order: newest post first (post id descending).
- Hidden posts are left out. `includeHidden=true` is honoured **only for the page Représentant**; they then get the hidden
  posts too, flagged `hidden: true` with the reason and date, so they can unhide them. For anyone else the parameter
  is ignored.
- `totalElements` counts confirmed, non-hidden posts. A post deleted in Community but not yet flagged by the Location
  Service is skipped, so a page can rarely hold fewer items than `size`.
- `503 LOCATION_SERVICE_UNAVAILABLE` / `503 COMMUNITY_SERVICE_UNAVAILABLE` when a dependency is down (no partial wall).

### Hide / unhide

```json
POST /api/v1/business-pages/30/wall/812/hide
{ "reason": "Hors sujet" }          ← body optional, reason ≤ 500
→ { "pageId": 30, "postId": 812, "hidden": true, "reason": "Hors sujet", "actorId": "…", "actorName": "Sarra", "changedAt": "…" }
```

| Case | Answer |
|---|---|
| Not the Représentant of this page | `403` |
| Post not on this wall (no `CONFIRMED` association) | `404` (hide only) |
| Hiding a hidden post / unhiding a visible post | `409` |

Never calls the Community Service to change anything.

### Wall history

`AuditEntry` items: `{ id, action (POST_HIDDEN | POST_UNHIDDEN), pageId, requestId, postId, actorId, actorName, reason, createdAt }`.

## Errors

Same format as the other services:

```json
{ "timestamp": "…", "status": 403, "code": "FORBIDDEN", "message": "Seuls les représentants de la page peuvent la modifier", "path": "/api/v1/business-pages/30", "details": {} }
```

| Status | `code` | When |
|---:|---|---|
| 400 | `VALIDATION_ERROR` | Body validation (`details.<field>`) |
| 400 | `BAD_REQUEST` | Malformed JSON, non-numeric id, unknown `status` value |
| 401 | `UNAUTHORIZED` | No user on a protected endpoint, or no/invalid `X-Internal-Token` |
| 403 | `FORBIDDEN` | Not admin / not the page Représentant / someone else's request |
| 404 | `RESOURCE_NOT_FOUND` | Unknown page, request, Location, or post not on the wall |
| 409 | `CONFLICT` | Duplicate request, page already exists, already decided, already hidden / not hidden |
| 503 | `LOCATION_SERVICE_UNAVAILABLE`, `COMMUNITY_SERVICE_UNAVAILABLE`, `IDENTITY_SERVICE_UNAVAILABLE` | A dependency is down |

Messages are in French; stack traces are never returned (`spring.web.error.*`).

## Calls to other services (all with `X-Internal-Token`)

| Service | Call | Used for |
|---|---|---|
| Location (8082) | `GET /api/v1/locations/{id}`, `GET /api/v1/locations?ids=…` | Check the Location exists, show its name/city |
| Location (8082) | `GET /api/v1/locations/{id}/posts?page&size=100` | Confirmed post ids (all pages read, at most 5,000) |
| Community (8081) | `GET /api/v1/posts/batch?ids=…` (≤ 50 per call) | Post data for one page of the wall |
| Identity (8083) | `POST /internal/users/{id}/roles/BUSINESS_REP` | Add the role on approval (not routed by the Gateway) |

## Star ratings (S3-US12)

Added 2026-11-21. Any logged-in member rates an active page from 1 to 5 stars; rating again replaces the stars; the
the Représentant of the page (`OWNER`/`EDITOR`) cannot rate it (`403`). A rating is only an opinion: it never changes the page,
its wall or any post.

`PUT` body: `{ "stars": 4 }` (`400 VALIDATION_ERROR` unless 1 to 5). `GET`, `PUT` and `DELETE` answer the summary:

```json
{ "pageId": 30, "average": 4.5, "count": 2, "distribution": [0, 0, 0, 1, 1], "myStars": 4, "canRate": true }
```

`average` is rounded to one decimal (null without ratings); `distribution[0]` counts 1-star ratings … `distribution[4]`
5-star ones; `myStars` is null for a visitor or when not rated; `canRate` is false for a visitor and for the page Représentant.
Page responses (`GET /business-pages`, `GET /{id}`, `GET /by-location/{id}`) also carry `ratingAverage` (null without
ratings) and `ratingCount`. Unknown or deleted page: `404`.

## Branding and representative shortcuts

Added 2026-11-22 (migration `V3__page_branding.sql`).

**`PUT /{id}/branding`**: the whole branding; a null or empty field clears it. The official information (`PUT /{id}`)
is not touched. The page Représentant (`OWNER`/`EDITOR`) and Admin; anyone else `403`, no user `401`. Audited as
`PAGE_BRANDING_UPDATED`.

```json
{ "logoMediaId": "7b0e…", "coverMediaId": null, "backgroundMediaId": null,
  "themeColor": "#1A7F5A", "backgroundColor": "#FDF6E3", "tagline": "Le meilleur thé à la menthe" }
```

Images are ids from `POST /api/v1/media?purpose=PAGE_LOGO|PAGE_COVER|PAGE_BACKGROUND` (UUID format, otherwise
`details.logoMediaId` = `Identifiant d'image invalide`); colours `^#[0-9A-Fa-f]{6}$` (stored upper case, otherwise
`Couleur invalide (format #RRGGBB)`); tagline at most 160 characters. Every page response now carries `logoUrl`,
`coverUrl`, `backgroundUrl` (paths `/api/v1/media/{id}/file`, or null), `themeColor`, `backgroundColor` and `tagline`.

**`GET /mine`**: plain list (not paged) of the caller's active pages, oldest membership first, same shape as
`GET /{id}` (with `memberRole`). The Location details are left null when the Location Service is down.

**`GET /{id}/stats`**:

```json
{ "pageId": 30, "ratingAverage": 4.5, "ratingCount": 2, "ratingDistribution": [0, 0, 0, 1, 1],
  "wallPostCount": 7, "hiddenPostCount": 1, "memberCount": 1,
  "lastUpdatedAt": "2026-11-20T10:00:00Z", "lastActivityAt": "2026-11-21T09:12:00Z" }
```

`wallPostCount` = posts visible on the wall (the same Location Service call as the wall; null when it is down);
`lastUpdatedAt` = last change of the information or branding; `lastActivityAt` = last history entry.

Angular: `/my-pages` (« Tableau de bord représentant »), `/pages/:id/manage?tab=apercu|informations|marque|publications|historique`
(page Représentant and Admin, otherwise `/forbidden`), « Mes pages » on `/account` and in the header for representatives.

## Data model (`tounsiguide_business`)

| Table | Content |
|---|---|
| `business_page` | id, location_id, active_location_id (unique; = location_id while ACTIVE, null when DELETED), name, description, opening_hours, phone, email, website, address, status, request_id, verified_by, verified_at, created_at, updated_at |
| `page_member` | page_id, user_id, user_name, role (`OWNER`/`EDITOR`), added_at; unique (page_id, user_id) |
| `verification_request` | location_id, requester_id/name, proposed_name, evidence, contact, status, decided_by/name, decided_at, decision_reason, page_id, created_at |
| `wall_visibility_override` | page_id, post_id (unique pair), hidden, reason, actor_id/name, changed_at |
| `page_rating` | page_id, user_id (unique pair), user_name, stars (1-5, checked), created_at, updated_at (S3-US12) |
| `business_audit` | action (`REQUEST_SUBMITTED`, `REQUEST_APPROVED`, `REQUEST_REJECTED`, `PAGE_UPDATED`, `POST_HIDDEN`, `POST_UNHIDDEN`), page_id, request_id, post_id, actor_id/name, reason, created_at — append only |

Schema managed by Flyway since S3-B09: `db/migration/V1__baseline.sql`, `V2__page_rating.sql`.

## Angular screens (S3-F01…F03)

| Route | Who | Uses |
|---|---|---|
| `/pages` | public | `GET /business-pages?q` |
| `/pages/:id` | public; Représentant tools for the page Représentant; history for the Représentant and Admin | `GET /{id}`, `PUT /{id}`, `GET /{id}/wall`, `hide`/`unhide`, `GET /{id}/wall/history` |
| `/business/requests` | logged in | `POST /requests`, `GET /requests/mine` |
| `/admin/business` (tab « Pages pro ») | admin | `GET /requests?status=PENDING`, `approve`, `reject` |
| `/pages/:id` « Note de la communauté », `/pages` average stars | public; rating for logged-in non-members | `GET/PUT/DELETE /{id}/rating` |
| Feed (confirmed place) and post page (places panel) | public | `GET /by-location/{locationId}` → « Voir la page officielle » (404 = no link) |

Code: `core/business-api.service.ts`, `core/business.model.ts`, `pages/business-*`, `pages/admin/admin-business.page.ts`,
`shared/official-page-link.component.ts`. After an approval the requester sees « Reconnectez-vous pour gérer votre page »
until their session carries `BUSINESS_REP` (page rights themselves do not depend on it).

## Not in this increment

Adding more Représentants to a page (`EDITOR`), deleting a page (the `DELETED` status and unique-index design are ready), reports and
`RESTRICTED` posts (S3-B07), modules (S3-B08).
