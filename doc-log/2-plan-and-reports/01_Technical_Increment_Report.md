# TounsiGuide — Technical Increment Report (Sprint 1 baseline + Sprint 2 update)

**Status:** Sprint 1 baseline reviewed on 2026-11-05; **Sprint 2 update on 2026-11-15 (§0 — read it first)**  
**Audience:** New team members, reviewers, instructors  
**Scope:** Angular web app, API Gateway, Identity Service, Community Service, Location & Matching Service, MySQL  
**Companion documents:** `02_Final_Sprint_Plan.md`, `03_UML_Documentation.md`, `04_Documentation_Audit.md`

---

## Contents

0. [Sprint 2 update — the system on 2026-11-15](#0-sprint-2-update--the-system-on-2026-11-15)
1. [The increment in one page](#1-the-increment-in-one-page)
2. [Product context: why this increment exists](#2-product-context-why-this-increment-exists)
3. [Architecture overview](#3-architecture-overview)
4. [Technology stack](#4-technology-stack)
5. [Feature-by-feature description](#5-feature-by-feature-description)
6. [Cross-cutting technical decisions](#6-cross-cutting-technical-decisions)
7. [Key workflows](#7-key-workflows)
8. [Assumptions, limitations and temporary solutions](#8-assumptions-limitations-and-temporary-solutions)
9. [Running the system locally](#9-running-the-system-locally)
10. [Quality status: tests and verification](#10-quality-status-tests-and-verification)
11. [Where to find things](#11-where-to-find-things)
12. [Glossary](#12-glossary)

## 0. Sprint 2 update — the system on 2026-11-15

> Sections 1–12 below describe the **Sprint 1 baseline** (2026-11-05) and are kept as history. This section is the
> current state after Sprint 2 (closed 2026-11-15, see `05_Sprint_2_Closeout.md`). Where they disagree, this section wins.

### 0.1 Architecture now

```text
Angular 18 (4200) ──HTTP + Bearer JWT──▶ API Gateway (8080)
                                           │ verifies the JWT (HS256), strips client X-User-* / X-Internal-Token,
                                           │ adds X-User-Id / X-User-Name / X-User-Roles + X-Internal-Token,
                                           │ 503 SERVICE_UNAVAILABLE when a service is down
             ┌─────────────────────────────┼──────────────────────────────┐
             ▼                             ▼                              ▼
  Identity Service (8083)      Community Service (8081)  ◀──REST──▶  Location & Matching Service (8082)
  tounsiguide_identity         tounsiguide_community                 tounsiguide_location
  users, roles, refresh tokens posts, comments, media                Locations, aliases, associations,
  JWT issue/refresh/logout     (files on local disk)                 evidence, decisions
```

| Service | Port | Database | Responsibility |
|---|---:|---|---|
| API Gateway (Spring Cloud Gateway MVC) | 8080 | — | Single entry point; JWT check; identity headers; internal token; CORS (configurable, `tounsiguide.cors.allowed-origin-patterns`); routes `auth`, `users`, `admin/users` → identity, `posts`, `media` → community, `locations`, `associations`, `posts/*/associations` → location |
| Identity Service | 8083 | `tounsiguide_identity` | Register, login, refresh (rotating), logout; roles MEMBER / ADMIN; admin user list and role change; BCrypt |
| Community Service | 8081 | `tounsiguide_community` | Posts (soft delete, pagination), comments, photo/video media; ownership checks; change ping to Location |
| Location & Matching Service | 8082 | `tounsiguide_location` | Location directory (search, admin create, aliases), geocoding (Photon) and map resolve, post ↔ Location associations with scored evidence, admin review |

**Trust between services.** Only the Gateway checks JWTs. Community and Location accept a request only when it carries
the shared secret `X-Internal-Token` (`tounsiguide.security.internal-token`, env `INTERNAL_TOKEN`), so a direct call to
8081/8082 with forged `X-User-Roles: ADMIN` gets `401`. Their calls to each other carry the token too. Identity checks
the JWT itself and needs no token. See `backend/identity-service/AUTH_CONTRACT.md`.

### 0.2 What changed per service in Sprint 2

| Area | Now | Contract |
|---|---|---|
| Accounts | JWT access token (15 min, memory) + rotating refresh token (stored); roles from the token | `AUTH_CONTRACT.md` |
| Ownership | Author edits; author or admin deletes; `403` otherwise | `community-service-api.md` |
| Publication status | `PUBLISHED` / `DELETED` (`varchar`, default `PUBLISHED`; `RESTRICTED` planned for Sprint 3). `DELETE` = soft delete: comments and media kept, everything `404` except for an admin | `community-service-api.md` §Deletion |
| Feed | `GET /api/v1/posts?page&size` (size 1–50, default 20), newest first then id; same page shape as Location (`content, page, size, totalElements, totalPages`); Angular infinite scroll | `community-service-api.md` §List |
| Media | `POST /api/v1/media` then `mediaIds`; JPEG/PNG/WebP ≤ 10 MB, MP4/WebM ≤ 50 MB; `Range` support; local disk storage behind `MediaStorage` | `community-service-api.md` §Media |
| Errors | Common format everywhere in Community/Location/Gateway, incl. `400 BAD_REQUEST` for malformed JSON or a non-numeric id; no stack traces (`spring.web.error.*`) | API docs |
| Locations | Directory search (name, alias, city), admin create (`409` on same name + city), map search/reverse/resolve with de-duplication (`MatchingProvider`) | `location-service-api.md` |
| Associations | Claim with a 0–100 score `100 × S / (S + O + P)` from weighted evidence (author tag 10, suggestion 3, mention 2, competing claim 2 once per source, dispute 3…); lifecycle `PROPOSED → CONFIRMED / REJECTED / DISPUTED`; system dispute below 75; admin `VALIDATE / FORCE / REMOVE` with reason and history; deleted posts flagged `postDeleted` | `association-api.md` |
| Analysis | `AssociationAnalyzer` plug-in (rule-based today, AI later), runs in the background after each change ping; generic words (« médina », « café »…) never create a mention alone; French reasoning | `association-api.md` §5 |
| Service-to-service | Community → Location: location check, `POST /internal/posts/{id}/changed`. Location → Community: posts (paged), post, comments. Contract samples in `docs/api/contract-samples` | `association-api.md` §6–7 |

### 0.3 Running it (local)

Start MySQL (root, no password), then identity (8083), community (8081), location (8082), gateway (8080), then
`ng serve` in `frontend/tounsiguide-web`. The three Spring services that talk to each other must share the same
`INTERNAL_TOKEN` (the dev default works). On this machine Maven is run with
`%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.10.0\…\bin\mvn.cmd` (the wrapper breaks on the apostrophe in the path).
In IntelliJ, community and location hot-reload through devtools; the gateway and identity need a manual restart.

### 0.4 Quality on 2026-11-15

`mvn test`: community 111, location 131, gateway 31, identity 10 — all green. `ng test`: 55 specs green; `ng build` OK.
Includes security tests (401/403), contract tests on shared JSON samples, a Gateway "service down" test (503) and
Angular specs for services, forms, the feed and the admin pages. CI workflow prepared in `.github/workflows/ci.yml`
(inactive: no repository, by team decision).

### 0.5 Status of the Sprint 1 temporary solutions (§8)

| Item (§8) | Status 2026-11-15 |
|---|---|
| Demo identity | ✅ Resolved — Identity Service + JWT; demo constant removed; 4 legacy demo posts kept as data |
| Dummy locations | ✅ Resolved — Location directory (ids 1–3 kept), `/dummy-locations` retired, author claims migrated to associations |
| Physical deletion | ✅ Resolved — soft delete |
| No pagination | ✅ Resolved — paged feed |
| `ddl-auto=update` | ⏳ Still in use — Flyway in Sprint 3 (S3-B09) |
| DB credentials | ⏳ Still `root`/empty by default (env overrides: `DB_URL` in identity and location, `DB_USER`/`DB_PASSWORD` in identity) |
| Fixed service URLs | ✅ Resolved — `COMMUNITY_SERVICE_URL`, `LOCATION_SERVICE_URL`, `IDENTITY_SERVICE_URL` |
| Dev-only CORS | ✅ Resolved — configurable origin patterns |
| Reporting (S1-US06) | ➡️ Sprint 3 |
| Topic modules (FR-05) | ➡️ Sprint 3 (UI placeholders only) |
| Version control | ⚠️ Deviation — no repository by team decision |
| Frontend tests | ✅ Resolved — 55 specs |

---

## 1. The increment in one page

TounsiGuide is a community platform for recommending places, services and experiences in Tunisia. Its long-term workflow is:

```text
A member publishes a post  →  the community discusses it  →  the post is associated with a real Location
→  a verified business claims a page for that Location  →  the page's wall shows the eligible posts
```

**Sprint 1 delivers the first step of that chain:** the general community feed, as a working distributed system.

| What a user can do today | Through |
|---|---|
| Browse the general feed | Angular `/` → Gateway → Community Service → MySQL |
| Publish a post, with or without a (demo) location | Angular feed form → `POST /api/v1/posts` |
| Open a post and read its discussion | Angular `/posts/:id` → `GET /posts/{id}` + `GET /posts/{id}/comments` |
| Edit or delete a post (comments are deleted with it) | `PUT` / `DELETE /api/v1/posts/{id}` |
| Comment, edit a comment, delete a comment | Nested routes `/api/v1/posts/{id}/comments/**` |
| See readable validation, not-found and "server unreachable" errors | Shared backend error format, mapped in Angular |

| Built component | Port | Role |
|---|---:|---|
| `frontend/tounsiguide-web` (Angular 18) | 4200 | User interface |
| `backend/api-gateway` (Spring Cloud Gateway, Web MVC) | 8080 | Single entry point for the browser, routing, CORS |
| `backend/community-service` (Spring Boot 4) | 8081 | Owns posts, comments, the dummy location catalog |
| MySQL `tounsiguide_community` | 3306 | Persistence, owned by Community Service only |

**Deliberately not built yet:** authentication, real locations and matching, business pages, topic modules, reporting/moderation, AI. Section 8 lists every temporary solution.

---

## 2. Product context: why this increment exists

### 2.1 The product rule this sprint proves

The master specification (`docs/documentation/TounsiGuide_Master_Project_Prompt_V2.docx`) sets a non-negotiable principle:

> *Community-first publishing: users can publish relevant posts without first finding or selecting a business page. The general feed is the original publication environment.*

Everything later in the product (location association, business walls) **reads from** posts that already exist. If posting depended on a Location or a BusinessPage, the core idea of TounsiGuide (capture recommendations even when a place is not yet identified) would be lost. Sprint 1 therefore builds the post and the discussion first, and proves that **a post can exist without a Location and without a BusinessPage.**

### 2.2 Why microservices, and why only one business service

The master prompt originally recommended a modular monolith (§11). The team later made an explicit decision (§17) to use a *deliberately limited* microservices architecture, both for the product and as a learning objective (service decomposition, integration, distributed authorization, testing).

To keep that manageable, Sprint 1 builds **only one business service** (Community) plus a **minimal Gateway**. The other planned services (Identity, Location & Matching, Business) are designed on paper but not created. Rationale, taken from the Sprint 1 learning guide: creating four or five services at once would spend the sprint on configuration and network debugging instead of the product.

### 2.3 Planned service boundaries (context for newcomers)

| Service | Owns | Status |
|---|---|---|
| Community Service | Posts, comments, general feed | **Built (Sprint 1)** |
| API Gateway | Single browser entry point | **Built, minimal (Sprint 1)** |
| Location & Matching Service | Canonical Locations, evidence, post-location associations | Planned (Sprint 2) |
| Identity Service | Accounts, authentication, roles | Planned (Sprint 2–3) |
| Business Service | Business pages, verification, page members, wall, wall hiding | Planned (Sprint 3) |

---

## 3. Architecture overview

```text
┌──────────────────────────┐
│ Browser                  │
│ Angular app :4200        │
└────────────┬─────────────┘
             │ HTTP/JSON (CORS: origin http://localhost:4200)
             ▼
┌──────────────────────────┐
│ API Gateway :8080        │  routes only, no business logic
│ Spring Cloud Gateway MVC │
└────────────┬─────────────┘
             │ HTTP/JSON (fixed route to localhost:8081)
             ▼
┌──────────────────────────────────────────────────────┐
│ Community Service :8081 (Spring Boot)                │
│  Controller → Service → Repository (Spring Data JPA) │
│  posts · comments · dummy locations · error handler  │
└────────────┬─────────────────────────────────────────┘
             │ JDBC / Hibernate
             ▼
┌──────────────────────────┐        ┌───────────────┐
│ MySQL tounsiguide_       │ ◄───── │ phpMyAdmin    │ inspection only
│ community :3306          │        └───────────────┘
└──────────────────────────┘
```

**Rules that hold the architecture together** (from `docs/milestones/Sprint_1_Integration_Milestone_and_Frontend_Rules.md`):

1. The browser only ever calls the Gateway (8080). Port 8081 is an internal detail.
2. Only the Community Service touches its MySQL tables. phpMyAdmin is a developer tool, never part of the application flow.
3. The Gateway routes; it never validates or decides business rules.
4. The backend owns `id`, author fields and timestamps; clients never send them.
5. The frontend changes its display only after the server confirms (201 / 200 / 204).

UML component, sequence and class diagrams are in `03_UML_Documentation.md`.

---

## 4. Technology stack

| Layer | Technology | Version (from build files) | Why it was chosen |
|---|---|---|---|
| Frontend | Angular (standalone components, signals, new control flow) | 18.2 | Course requirement; standalone + signals keep the app simple without NgModules or a state library. |
| Frontend HTTP | Angular `HttpClient` | 18.2 | Required by the frontend rules; typed requests, interceptors available later for auth tokens. |
| Frontend routing | `@angular/router` with lazy-loaded pages and component input binding | 18.2 | Feed and detail are separate URLs (shareable, refresh-safe); later sprints add routes without rewrites. |
| Language | TypeScript | 5.5 | Typed API models catch contract drift at compile time. |
| Gateway | Spring Cloud Gateway Server **Web MVC** | Spring Cloud 2025.1.4 | Servlet-based (same programming model as the service), simpler for a beginner team than the reactive gateway. |
| Backend service | Spring Boot (Web MVC, Data JPA, Validation, Actuator) | 4.1.2 | Team skill set; Validation gives declarative `@NotBlank`-style rules; Actuator gives health checks. |
| Java | JDK | 21 (LTS) | Current LTS; records available for DTOs. |
| Build | Maven (wrapper `mvnw`) | — | Generated by Spring Initializr; no global Maven install needed. |
| Persistence | MySQL + `mysql-connector-j`, Hibernate `ddl-auto=update` | — | Team decision: real persistence instead of an in-memory list, so data survives restarts. |
| DB admin | phpMyAdmin | — | Visual inspection of tables during development. |
| Dev tooling | Spring DevTools, IntelliJ IDEA, `.http` request file | — | Fast restart; manual API checks in the IDE. |

---

## 5. Feature-by-feature description

Each feature is described with the same seven headings requested for onboarding: objective, architecture, technologies, implementation, decisions and rationale, workflow, and limitations.

> **Note on sources.** Every statement below was checked against the source code: the Angular app, all 25 Community Service Java files, the Gateway configuration and `CorsConfig.java`, and the 23 backend tests (all passing on 2026-11-05).

### 5.1 Feature F1 — General feed (list posts)

| Aspect | Description |
|---|---|
| **Business objective** | Let anyone discover local recommendations and questions. The feed is the product's primary entry point (master prompt §4.1, FR-02). |
| **Architecture** | `FeedPage` (Angular) → `PostApiService.list()` → `GET /api/v1/posts` on the Gateway → `PostController` → `PostService` → `PostRepository` → `posts` table. |
| **Technologies** | Angular signals and `@for`/`@empty` templates; Spring Web MVC; Spring Data JPA. |
| **Implementation** | The page loads posts and the location catalog in parallel. Posts are sorted newest first on the client. While loading, three skeleton cards are shown; on failure, an error banner with a *Retry* button; with no data, an empty-state message. Each card shows author initials, relative time ("il y a 5 heures"), an "edited" marker when `updatedAt` differs from `createdAt`, the location tag, and a link to the discussion. |
| **Decisions & rationale** | *No pagination yet*: the Sprint 1 dataset is tiny; the master prompt requires pagination for feeds later (NFR Performance). *Sorting on the client*: the contract does not define an order; sorting in the UI is presentation only and does not duplicate a business rule. *No comment count on cards*: the API has no count field, and fetching comments per post would cause N+1 requests. |
| **Workflow** | See sequence diagram "Load the feed" in `03_UML_Documentation.md`. |
| **Limitations** | Whole list returned in one call; no search or filters; author is always "Demo User". |

### 5.2 Feature F2 — Create a post (with optional location)

| Aspect | Description |
|---|---|
| **Business objective** | A member publishes a recommendation **without** having to select a place (FR-02, FR-03). Proves "a post can exist without Location or BusinessPage". |
| **Architecture** | `PostFormComponent` (shared, used for create and edit) emits a `PostRequest {content, locationId}` → `FeedPage.publish()` → `PostApiService.create()` → `POST /api/v1/posts` → `PostController` (validates `CreatePostRequest`) → `PostService` (checks the location exists, assigns the demo author, sets timestamps) → `PostRepository.save()` → `201 Created` with `PostResponse`. |
| **Technologies** | Angular `FormsModule` with signal-backed fields; Bean Validation in Spring; JPA. |
| **Implementation** | The submit button is disabled until the text is non-blank (convenience only). The location dropdown defaults to "Aucun lieu précis" (`null`). If the catalog cannot load, the dropdown is disabled with a hint, and posting still works. On `201`, the returned post is put at the top of the feed and the form is cleared. On `400 VALIDATION_ERROR`, each entry of `details` is shown under its field. |
| **Decisions & rationale** | *Update the UI only from the server response* (rule 6): never invent a local id or show a post that might not be persisted. *Client sends only `content` and `locationId`* (rule 5): identity and timestamps are backend-owned so that the Identity Service can later supply the author from a token without changing the client contract. *Backend validates again*: a client can be bypassed. |
| **Workflow** | Sequence diagram "Create a post". |
| **Limitations** | No media, no module selection. Content is limited to 2,000 characters (`@Size` on `CreatePostRequest`/`UpdatePostRequest`, column length 2,000); the Angular form does not show a counter yet, so the limit only appears as a backend validation message. |

### 5.3 Feature F3 — Post detail, edit and delete

| Aspect | Description |
|---|---|
| **Business objective** | Read one post with its discussion (S1-US03) and let the author manage their content (FR-03, S1-US05). |
| **Architecture** | Route `/posts/:id` → `PostDetailPage` (route param bound as a signal input) → `PostApiService.get/update/delete` → `GET/PUT/DELETE /api/v1/posts/{id}`. |
| **Technologies** | Angular router with `withComponentInputBinding()`, lazy loading; Spring `@Transactional` service methods (`PostService.deletePost` calls `CommentRepository.deleteAllByPostId` and then deletes the post in one transaction; there is no database-level cascade). |
| **Implementation** | The post loads first; comments load separately so a comment failure never hides the post. Edit swaps the text for the same `PostFormComponent`, pre-filled. Delete asks for confirmation, and navigates back to the feed only after `204 No Content`. A missing id (`404 RESOURCE_NOT_FOUND`) shows a dedicated "this post does not exist" state. |
| **Decisions & rationale** | *Physical deletion, comments deleted with the post, in one transaction* (team decision, foundation report §7.6): simplest model to explain in Sprint 1. The report flags that later sprints need a publication status (published / deleted / restricted) once Locations and walls reference posts. *Deletion of comments is a backend rule*: the frontend never deletes comments itself (rule 8). |
| **Workflow** | Sequence diagram "Delete a post". |
| **Limitations** | Anyone can edit or delete anything: ownership cannot be checked without authentication. |

### 5.4 Feature F4 — Comments (full CRUD)

| Aspect | Description |
|---|---|
| **Business objective** | Discussion under a post (FR-04). In Sprint 2, comments become **evidence** for location matching ("Are you talking about Café Medina?"), which is why they are first-class persisted resources now. |
| **Architecture** | Nested resource: `CommentApiService` → `/api/v1/posts/{postId}/comments[/{commentId}]` → `CommentController` → `CommentService` → `CommentRepository` → `comments` table (`post_id` foreign key). The Gateway's posts route `/api/v1/posts/**` already covers these paths. |
| **Technologies** | Same as F1–F3; `CreateCommentRequest`, `UpdateCommentRequest`, `CommentResponse` DTOs. |
| **Implementation** | Comments are listed oldest first, with inline edit and delete. A hint invites users to name the place in a comment so the author can confirm it, preparing the Sprint 2 behaviour. |
| **Decisions & rationale** | *Nested URLs* make the parent explicit and let the service reject a comment that belongs to another post (`404`). *Comments stay inside Community Service* (master prompt §17.2) rather than becoming their own service. |
| **Workflow** | Sequence diagram "Add a comment". |
| **Limitations** | No threading, no reporting, no moderation status. |

### 5.5 Feature F5 — Temporary dummy location catalog

| Aspect | Description |
|---|---|
| **Business objective** | Let a post optionally reference a place now, so that the data model and UI already carry `locationId`, without building the Location & Matching Service early. |
| **Architecture** | `DummyLocationSeeder` inserts a fixed set at start-up → `dummy_locations` table → `DummyLocationService` / `DummyLocationController` → read-only `GET /api/v1/dummy-locations[/{id}]`, routed by the Gateway's second route. `PostService` calls `DummyLocationService.validateLocationId()`, which rejects a non-null `locationId` that does not exist with **`404 RESOURCE_NOT_FOUND`** ("Dummy location not found: …"), not with a 400. `posts.location_id` is a plain column with no foreign key; the check exists only in the service. Angular's `LocationApiService` loads the catalog once and caches it (`shareReplay`). |
| **Technologies** | `DummyLocationSeeder` implements `CommandLineRunner` and inserts the three rows only when the table is empty; RxJS caching in Angular. |
| **Implementation** | Fields: `id`, `name`, `description` (optional), `city` (optional). Suggested seed data: Café Example (Tunis), Medina Restaurant (Tunis), Sidi Bou Said Park. |
| **Decisions & rationale** | *Named "dummy" on purpose* in URLs and classes so nobody mistakes it for the future canonical Location model. *Read-only* so no client can create locations, which would contradict the future rule that the platform, not users, controls associations. |
| **Workflow** | Covered in "Create a post". |
| **Limitations** | Lives in the wrong service long-term; the author *chooses* a location directly, which is acceptable only because the catalog is fake. In Sprint 2 this becomes a *suggestion* reviewed through the association lifecycle. Migration path is in `02_Final_Sprint_Plan.md`. |

### 5.6 Feature F6 — Consistent errors and validation

| Aspect | Description |
|---|---|
| **Business objective** | Users see why an action failed; developers debug contract issues quickly. |
| **Architecture** | `GlobalExceptionHandler` (`@RestControllerAdvice`) converts exceptions into `ApiErrorResponse {timestamp, status, code, message, path, details}`. Angular's `toUiError()` maps any `HttpErrorResponse` to a `UiError`, displayed by `ErrorBannerComponent` or per field. |
| **Implementation** | Known codes: `RESOURCE_NOT_FOUND` (404, from `EntityNotFoundException`: missing post, missing comment, comment under the wrong post, unknown location) and `VALIDATION_ERROR` (400, from `@Valid` DTOs) with `details` as a map `field → message`. Malformed JSON, a non-numeric id or an unexpected server error are **not** handled by `GlobalExceptionHandler` yet, so they return Spring's default error body instead of the shared format. Status `0` (Gateway down or CORS) becomes "Impossible de joindre l'API Gateway…". |
| **Decisions & rationale** | One error shape across endpoints keeps the frontend simple and is reusable by every future service. The frontend reads `code` and `details` rather than relying on generic browser text (rule 7). |
| **Limitations** | No `409 Conflict` cases yet; no correlation id for tracing a request across services. |

### 5.7 Feature F7 — API Gateway routing and CORS

| Aspect | Description |
|---|---|
| **Business objective** | One stable entry point so new services can be added in Sprints 2–3 without changing the frontend's base URL. |
| **Architecture** | `ApiGatewayApplication` + `application.properties` routes: `community-posts` (`/api/v1/posts`, `/api/v1/posts/**` → `http://localhost:8081`) and `community-locations` (`/api/v1/dummy-locations/**` → same). `CorsConfig` registers a `CorsFilter` allowing origin `http://localhost:4200`, methods GET/POST/PUT/DELETE/OPTIONS, JSON headers. |
| **Decisions & rationale** | *Web MVC flavour* rather than reactive WebFlux: same model as the service, easier for beginners. *Fixed URLs, no service discovery*: two processes on one machine do not justify Eureka/Consul yet. *CORS at the Gateway*: the browser only talks to the Gateway, so that is the only place it is needed. |
| **Limitations** | No authentication filter, rate limiting, retries, circuit breaker or discovery. Gateway behaviour when the Community Service is down has not been documented as tested. CORS is development-only. |

### 5.8 Feature F8 — Angular application structure

| Aspect | Description |
|---|---|
| **Business objective** | A maintainable base that the next two sprints can extend (locations, login, business pages, admin) without a rewrite. |
| **Architecture** | `core/` (API models, one API service per resource, error mapping), `shared/` (post form, error banner, avatar, location tag, formatting helpers), `pages/` (feed, post-detail, not-found). Routes are lazy-loaded. Environments: `environment.ts` (production) and `environment.development.ts` (swapped in by `angular.json` for `ng serve`). |
| **Decisions & rationale** | Replaced the earlier "Ribbit" template, which was a generic social-feed demo with fake likes, communities and a hardcoded user, no router, and only two of twelve endpoints wired. Keeping API calls in services (rule 9) and API models separate from display logic (rule 4) means a contract change touches one file. UI language is French, matching most team documentation; multilingual support is an open decision in the master prompt. |
| **Limitations** | No unit tests yet; production `apiBaseUrl` still points to localhost. |

---

## 6. Cross-cutting technical decisions

| # | Decision | Rationale | Revisit when |
|---|---|---|---|
| D1 | Limited microservices: one business service + Gateway in Sprint 1 | Learn integration without drowning in infrastructure | Each new service is introduced (Sprint 2, 3) |
| D2 | Database per service; MySQL owned by Community Service | Prevents coupling; future services must use APIs, not tables | Never relax; add one schema per new service |
| D3 | Authentication deferred, fixed demo user `demo-user-001` | Demonstrate the business flow early; master prompt §17.4 allows it | Sprint 2 (Identity Service) |
| D4 | Physical deletion with cascade to comments | Simplest model for Sprint 1 | Before Location/Business reference posts (Sprint 2) |
| D5 | Dummy location catalog inside Community Service | Keep `locationId` in the model without building matching | Sprint 2 (Location & Matching Service) |
| D6 | REST only, no message broker | Two components do not need async messaging | Sprint 2 if `PostCreated` events are adopted |
| D7 | `ddl-auto=update` schema management | Fast iteration while the model changes daily | Before Sprint 3 demo (switch to Flyway/Liquibase or `validate`) |
| D8 | Gateway with fixed routes, CORS for :4200 | Minimum needed for a browser client | When deployment or more origins appear |
| D9 | Contract-first API (`docs/api/community-service-api.md`) | Frontend and backend worked in parallel | Every endpoint change updates the contract first |
| D10 | Frontend shows only server-confirmed state | Avoids "ghost" data and duplicated business logic | Permanent rule |

---

## 7. Key workflows

### 7.1 The Sprint 1 demonstration path

```text
Start MySQL → start Community Service (8081) → start Gateway (8080) → start Angular (4200)
→ open feed → publish a post without location → publish a post with a dummy location
→ open a post → add a comment → edit the comment → edit the post → delete the comment
→ delete the post (comments disappear with it) → refresh: data matches the database
```

### 7.2 Request lifecycle (any call)

1. A page calls an API service method (never `HttpClient` directly).
2. The service builds the URL from `environment.apiBaseUrl` (the Gateway).
3. The browser sends a CORS preflight (`OPTIONS`) for write methods; the Gateway answers.
4. The Gateway matches the path predicate and forwards to `localhost:8081`.
5. The controller validates the DTO; the service applies rules and calls the repository.
6. Success returns a DTO; failure returns `ApiErrorResponse`.
7. The page updates its signals from the response, or shows a `UiError`.

Detailed sequence diagrams: `03_UML_Documentation.md` §4.

---

## 8. Assumptions, limitations and temporary solutions

| Item | Current state | Risk if forgotten | Planned resolution | Status 2026-11-15 |
|---|---|---|---|---|
| Demo identity | Every write is attributed to `demo-user-001 / Demo User` | Anyone can edit or delete anything | Identity Service + token propagation (Sprint 2) | ✅ Done (2026-11-15) |
| Dummy locations | Static catalog, author picks directly | Confused with real Location model | Location & Matching Service; migrate `locationId` to association records (Sprint 2) | ✅ Done (2026-11-15) |
| Physical deletion | Post and comments removed permanently | Walls and associations would lose history | Publication status field + soft delete (Sprint 2) | ✅ Done (2026-11-15) |
| No pagination | Whole feed in one response | Slow once data grows | Page/size parameters (Sprint 2) | ✅ Done (2026-11-15) |
| `ddl-auto=update` | Hibernate alters tables automatically | Silent schema drift between developers | Versioned migrations (Sprint 3 at the latest) | ⏳ Open — Sprint 3 (S3-B09) |
| DB credentials | `root` with empty password in `application.properties` | Unsafe outside a laptop | Environment variables / profile per developer | ⏳ Open — env overrides exist, defaults still `root` |
| Fixed service URLs | Gateway hardcodes `localhost:8081` | Breaks when deployed | Configuration per environment | ✅ Done (2026-11-15) |
| Dev-only CORS | Only `http://localhost:4200` | Other ports fail with CORS errors | Configurable allowed origins | ✅ Done (2026-11-15) |
| Reporting (S1-US06) | Not implemented | Planned user story missing from Sprint 1 | Moved to Sprint 3 with moderation (see plan) | ➡️ Moved to Sprint 3 |
| Topic modules (FR-05) | Not planned in any sprint report | MVP requirement in master prompt silently dropped | Added to Sprint 3 plan as a scoped item | ➡️ Sprint 3 (planned) |
| Version control | No Git repository found in the project folder | Lost work, no review trail | Initialise the monorepo before Sprint 2 (see audit) | ⚠️ Deviated (team decision) |
| Frontend tests | None | Regressions unnoticed | Component and service tests (Sprint 2) | ✅ Done (2026-11-15) |

---

## 9. Running the system locally

| Step | Command / action | Check |
|---|---|---|
| 1 | Start MySQL; create database `tounsiguide_community` | phpMyAdmin shows the database |
| 2 | `cd backend/community-service && ./mvnw spring-boot:run` | `GET http://localhost:8081/actuator/health` → `UP` (DB `UP`) |
| 3 | `cd backend/api-gateway && ./mvnw spring-boot:run` | `GET http://localhost:8080/actuator/health` → `UP` |
| 4 | `cd frontend/tounsiguide-web && npm install && npm start` | Open `http://localhost:4200` |

Troubleshooting order: a browser **CORS** error means check the Angular origin/port against `CorsConfig` first; a **status 0** banner means the Gateway is not running; a **502/503** means the Gateway is up but the Community Service is not.

---

## 10. Quality status: tests and verification

| Area | Evidence | Gaps |
|---|---|---|
| Community Service unit tests | 23 tests, all passing (2026-11-05): `PostServiceTest` (6), `CommentServiceTest` (6), `DummyLocationServiceTest` (4), three controller tests (2 each), context test (1) | Coverage not measured; controller tests cover GET only (no POST/PUT/DELETE or validation-error tests) |
| Context test | `CommunityServiceApplicationTests` (`@SpringBootTest`, `contextLoads`) | Uses the real local MySQL (no test profile, no H2 or Testcontainers): fails if MySQL is stopped, and on an empty database it creates the schema and seeds locations |
| Gateway | Manual PowerShell checks (milestone doc §7) | No automated route tests |
| Angular | Production build passes; scripted end-to-end run against a mock of the contract (16 checks: CRUD, validation, 404, Gateway down, phone width) | No unit tests in the repo; not yet automated against the real stack — ✅ resolved in Sprint 2 (55 Angular specs, see §0.4) |
| End-to-end on real stack | Verified manually by the team (post created from Angular visible in MySQL) | No repeatable E2E script |

---

## 11. Where to find things

| Need | Location |
|---|---|
| Product rules, roles, MVP | `docs/documentation/TounsiGuide_Master_Project_Prompt_V2.docx` |
| Official 3-sprint baseline (FR) | `docs/outputs/TounsiGuide_Official_Sprint_Report_Microservices_FR.md` |
| Sprint 1 technical decisions | `docs/outputs/TounsiGuide_Sprint_1_Technical_Foundation_Report.md` |
| API contract | `docs/api/community-service-api.md` |
| Rules for any frontend | `docs/milestones/Sprint_1_Integration_Milestone_and_Frontend_Rules.md` |
| Angular app | `frontend/tounsiguide-web` (README inside) |
| Gateway routes | `backend/api-gateway/src/main/resources/application.properties` |
| Service config | `backend/community-service/src/main/resources/application.properties` |
| Manual API calls | `backend/community-service/community-service.http` |

---

## 12. Glossary

| Term | Meaning |
|---|---|
| **Post** | A member's original publication in the general feed. Owned by Community Service. |
| **Comment** | A reply under a post; in Sprint 2 it can carry location evidence. |
| **Location** | (Sprint 2) Canonical record of a real-world place. Not the same as a BusinessPage. |
| **Dummy location** | Sprint 1 placeholder catalog; will be replaced. |
| **Association** | (Sprint 2) Link between a post and a Location, with status, confidence and evidence. |
| **BusinessPage** | (Sprint 3) Official, verified presence of a business, linked to a Location. |
| **Wall** | (Sprint 3) A BusinessPage's view of eligible posts associated with its Location. |
| **Wall hiding** | (Sprint 3) Removing a post from one wall only, never from the feed. |
| **Gateway** | The only backend address the browser knows. |
| **Demo user** | Fixed identity used until authentication exists. |
