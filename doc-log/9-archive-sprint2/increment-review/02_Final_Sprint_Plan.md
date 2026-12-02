# TounsiGuide — Final Three-Sprint Plan

**Status:** Presentation version, prepared 2026-11-05  
**Supersedes for presentation purposes:** the planning tables of `TounsiGuide_Official_Sprint_Report_Microservices_FR.md`, adjusted to what Sprint 1 actually delivered  
**Team:** five developers (roles D1–D5 below)  
**Architecture baseline:** Angular → API Gateway → Spring Boot services, one database per service

---

## 1. Vision and sprint path

> TounsiGuide turns scattered community recommendations about places in Tunisia into searchable, trustworthy local knowledge, while keeping the original social conversation intact.

```text
Sprint 1 — Publish and discuss          ✅ Delivered
        ↓  a post exists without a place or a business page
Sprint 2 — Identify the place, know the user
        ↓  a post is linked to a real Location through traceable evidence
Sprint 3 — Verified businesses and their walls
           a verified page shows community posts about its Location, without controlling the feed
```

| Sprint | Theme | Services | Increment shown to stakeholders | Maturity |
|---|---|---|---|---|
| **1** | Community prototype | Community Service, API Gateway | Feed, post CRUD, comment CRUD, optional demo location, error handling | Working distributed prototype ✅ |
| **2** | Locations, associations, accounts | + Location & Matching Service, + Identity Service | Login, suggest a place, confirm/reject/dispute, unresolved posts stay in feed | Business prototype with security basics |
| **3** | Business presence and integrated MVP | + Business Service | Page request and verification, page linked to Location, wall with historical posts, wall-only hiding, reporting, topic modules | Demonstrable MVP |

---

## 2. Team roles

Roles are primary responsibilities, not silos. Every service has a primary and a secondary owner.

| Role | Primary focus | Secondary |
|---|---|---|
| **D1** | Community Service | API contracts, backend review |
| **D2** | Location & Matching Service (S2), Business Service (S3) | Backend tests |
| **D3** | API Gateway, Identity Service, local environment | Security, CI |
| **D4** | Angular: feed, locations, wall | UX consistency |
| **D5** | Angular: forms, admin screens; end-to-end testing | Documentation, demo preparation |

---

## 3. Shared Definition of Done

A backlog item is **Done** only when all of the following are true:

| # | Criterion |
|---|---|
| 1 | Integrated in Angular **and** in the owning Spring Boot service, through the Gateway. |
| 2 | Acceptance criteria of the user story pass in a demonstration. |
| 3 | Error, empty and loading states are handled in the UI. |
| 4 | Permissions are enforced in the backend service that owns the resource (from Sprint 2). |
| 5 | Unit tests for new business rules and at least one integration test pass. |
| 6 | The API contract in `docs/api/` is updated **before** the frontend consumes the change. |
| 7 | Code is merged through a reviewed pull request into `develop`. |
| 8 | The master-prompt distinctions are preserved: Post ≠ Location ≠ BusinessPage ≠ association ≠ wall visibility. |

---

## 4. Sprint 1 — Community prototype ✅ Delivered

### 4.1 Sprint card

| Item | Value |
|---|---|
| **Sprint goal** | Build a first Angular + Spring Boot slice where a member can publish and discuss. |
| **Services** | Community Service (8081), API Gateway (8080), MySQL |
| **Business rule proven** | A post exists without a Location and without a BusinessPage. |
| **Status** | Goal met. Milestone verified on 2026-11-03; new Angular app integrated on 2026-11-05. |

### 4.2 Delivered user stories

| ID | User story | FR | Acceptance criteria | Status |
|---|---|---|---|---|
| S1-US01 | As a visitor, I want to browse the public feed to discover local discussions. | FR-02 | Feed lists posts; empty state when there are none. | ✅ Done |
| S1-US02 | As a member, I want to publish a post without choosing a place or page. | FR-02, FR-03 | Post saved with `locationId = null`; visible after refresh. | ✅ Done |
| S1-US03 | As a member, I want to read a post and its comments. | FR-02 | Content, author, date and comments displayed. | ✅ Done |
| S1-US04 | As a member, I want to comment on a post. | FR-04 | Comment attached to the right post; 404 for a missing post. | ✅ Done |
| S1-US05 | As an author, I want to edit or delete my post. | FR-03 | PUT updates; DELETE removes post and its comments. | ✅ Done (ownership check deferred to S2) |
| S1-US06 | As a user, I want to report problematic content. | FR-13 | Report stored, no automatic removal. | ➡️ Moved to Sprint 3 (moderation) |
| S1-US07 | As a member, I want to tag a post with a place (demo catalog). | FR-06 (preview) | Only existing catalog ids accepted (404 otherwise). | ✅ Done (temporary) |

### 4.3 Delivered technical work

| ID | Work item | Owner | Outcome |
|---|---|---|---|
| S1-B01 | Community Service: post CRUD, DTOs, mapper, validation | D1 | ✅ `/api/v1/posts` |
| S1-B02 | Comment CRUD as nested resource, cascade on post deletion | D2 | ✅ `/api/v1/posts/{id}/comments` |
| S1-B03 | Dummy location catalog + seeder, read-only API | D1 | ✅ `/api/v1/dummy-locations` |
| S1-B04 | Common error format, global exception handler | D1 | ✅ `RESOURCE_NOT_FOUND`, `VALIDATION_ERROR` |
| S1-B05 | API Gateway: routes, CORS for :4200, health | D3 | ✅ Single browser entry point |
| S1-F01 | Angular app with routing (feed, post detail, not-found) | D4 | ✅ `frontend/tounsiguide-web` |
| S1-F02 | API services per resource, error mapping | D4 | ✅ `core/` layer |
| S1-F03 | Post form (create/edit), comment management, states | D5 | ✅ |
| S1-T01 | Service and controller unit tests | D2 | ✅ 6 test classes |
| S1-D01 | API contract, frontend integration rules | D5 | ✅ `docs/api`, `docs/milestones` |

### 4.4 Sprint 1 review outcome and carry-over

| Carry-over item | Why it matters | Planned in |
|---|---|---|
| Put the project under Git (monorepo, `main` / `develop`) | Required by the team's own Definition of Done | Sprint 2, day 1 |
| Angular unit tests | No automated frontend safety net | Sprint 2 |
| Automated Gateway route and "service down" test | Failure path only checked manually | Sprint 2 |
| Reporting (S1-US06) | FR-13 | Sprint 3 |

---

## 5. Sprint 2 — Locations, associations and accounts

### 5.1 Sprint card

| Item | Value |
|---|---|
| **Sprint goal** | A post can be linked to a real Location through traceable evidence, and protected actions require a logged-in user. |
| **New services** | Location & Matching Service (8082), Identity Service (8083) |
| **Extended** | Community Service (author from token, publication status, pagination), Gateway (new routes, token forwarding) |
| **Business rule proven** | A comment never directly changes a post's place; only the author's confirmation or a reviewer's decision does. Unresolved posts stay in the feed. |
| **Review demo** | Log in → publish → another member suggests a place → author confirms → status and evidence visible → a third user disputes → admin reviews. |

### 5.2 Scope

| In scope | Out of scope (deferred) |
|---|---|
| Location directory: create (admin), search by name/alias/city | Maps and geocoding |
| Suggestions as evidence; association lifecycle `PROPOSED → CONFIRMED / REJECTED / DISPUTED` | AI matching (interface only) |
| Author confirm / reject / clarify; admin review and correction | Automatic duplicate merge |
| Register, login (JWT), roles MEMBER and ADMIN | Social login, password reset e-mails |
| Ownership checks on post and comment edit/delete | Business representative role (Sprint 3) |
| Publication status (soft delete) and feed pagination | Notifications |
| Migration of dummy `locationId` values to association records | — |

### 5.3 User stories

| ID | User story | FR | Acceptance criteria | Priority |
|---|---|---|---|---|
| S2-US01 | As a member, I want to create an account and log in. | FR-01 | Registration validates input; login returns a token; wrong password gives 401. | Must |
| S2-US02 | As an author, I want only me to edit or delete my content. | FR-01, FR-03 | Another user gets 403 from Community Service; UI hides the buttons but the backend decides. | Must |
| S2-US03 | As a member, I want to search Locations by name or city. | FR-06, FR-14 | Search returns matching Locations including alias matches. | Must |
| S2-US04 | As a member, I want to suggest a Location for someone else's post. | FR-04, FR-08 | Suggestion stored as evidence with status `PROPOSED`; post content unchanged. | Must |
| S2-US05 | As an author, I want to confirm, reject or clarify a suggested Location. | FR-03, FR-08 | Only the author can confirm; decision, actor and time are recorded. | Must |
| S2-US06 | As the platform, I want a post with weak evidence to stay unresolved. | FR-07, FR-08 | No association is created without confirmation or review; post stays in feed. | Must |
| S2-US07 | As a user, I want to dispute a wrong association. | FR-08, FR-13 | Status becomes `DISPUTED`; the post is never deleted by this action. | Should |
| S2-US08 | As an admin, I want to review disputed or proposed associations. | FR-08, FR-15 | Admin sets the final status; history of decisions is kept. | Should |
| S2-US09 | As a visitor, I want the feed to load page by page. | NFR Performance | `page`/`size` parameters; UI loads more on demand. | Should |
| S2-US10 | As an admin, I want to add a Location to the directory. | FR-06 | Duplicate name + city is rejected with 409. | Must |

### 5.4 Backlog and ownership

| ID | Task | Service / app | Owner | Deliverable |
|---|---|---|---|---|
| S2-B01 | Initialise Git monorepo, branch rules, CI build for 3 projects | Repository | D3 | Every change goes through PR |
| S2-B02 | Create Identity Service: users, BCrypt passwords, JWT issue, roles | Identity | D3 | `/api/v1/auth/register`, `/login`, `/me` |
| S2-B03 | Validate JWT in Community Service; author from token; 403 on others' content | Community | D1 | Demo user removed |
| S2-B04 | Publication status `PUBLISHED / DELETED` (soft delete); pagination | Community | D1 | Feed excludes deleted posts |
| S2-B05 | Create Location & Matching Service: Location, aliases, search | Location | D2 | `/api/v1/locations?query=` |
| S2-B06 | Association + evidence model, status transitions, audit fields | Location | D2 | `/api/v1/posts/{id}/associations` |
| S2-B07 | Rule-based matcher behind a `MatchingProvider` interface (normalised name, alias, city) | Location | D2 | Works with no AI |
| S2-B08 | Location Service reads post data from Community Service via REST | Location ↔ Community | D1 + D2 | Contract test |
| S2-B09 | Migrate dummy locations into the Location directory; retire `/dummy-locations` | Community, Location | D1 | One source of truth for places |
| S2-B10 | Gateway routes for Identity and Location; forward `Authorization` header; configurable CORS | Gateway | D3 | One entry point for 3 services |
| S2-F01 | Login and register pages, token storage, HTTP interceptor, route guard | Angular | D5 | Logged-in session |
| S2-F02 | Location search and picker | Angular | D4 | Replaces dummy dropdown |
| S2-F03 | "Suggest a place" on a post; evidence list; status badge | Angular | D4 | Association visible |
| S2-F04 | Author actions: confirm, reject, clarify; dispute action | Angular | D5 | Lifecycle demonstrable |
| S2-F05 | Admin review queue for associations | Angular | D5 | Reviewer decision UI |
| S2-T01 | Angular unit tests for API services and forms | Angular | D4 | Tests run in CI |
| S2-T02 | Security tests: 401 without token, 403 on another user's post | Community, Identity | D3 | Automated |
| S2-T03 | Contract tests Community ↔ Location; Gateway "service down" test | All | D2 + D3 | Automated |

### 5.5 Integration map

| From | To | Type | Purpose |
|---|---|---|---|
| Angular | Gateway | REST + Bearer token | All calls |
| Gateway | Identity / Community / Location | Routing | Path-based |
| Location | Community | REST `GET /api/v1/posts/{id}` | Read post text for evidence (never writes) |
| Community | Location | REST `GET /api/v1/posts/{id}/associations` (via Gateway in UI) | Show association status next to the post |
| Each service | Identity | JWT public key / shared secret | Verify caller locally |

### 5.6 Acceptance criteria for the sprint

| # | Criterion |
|---|---|
| A1 | A logged-in member can create a post; the author shown is the real user. |
| A2 | Another user cannot edit or delete that post (403 from the backend). |
| A3 | A suggestion creates a `PROPOSED` association with evidence; the post text is unchanged. |
| A4 | The author's confirmation changes the status to `CONFIRMED`, with actor and timestamp. |
| A5 | A post with no confirmed association stays visible in the feed as unresolved. |
| A6 | A dispute changes the status, never deletes the post. |
| A7 | The system works with the AI provider disabled (rule-based only). |
| A8 | All Sprint 1 scenarios still pass (regression). |

### 5.7 Risks

| Risk | Mitigation |
|---|---|
| Authentication consumes the sprint | Use Spring Security resource server with JWT; no OAuth provider; time-box to D3 + pairing |
| Location and Community disagree on contracts | Contract written and reviewed before coding; contract tests |
| Two services own "location" during migration | S2-B09 removes the dummy catalog in the same sprint |

---

## 6. Sprint 3 — Business presence and integrated MVP

### 6.1 Sprint card

| Item | Value |
|---|---|
| **Sprint goal** | Complete the chain post → Location → verified BusinessPage → wall, with wall-only hiding, reporting and topic modules. |
| **New service** | Business Service (8084) |
| **Integrated** | Community, Location & Matching, Identity, Gateway |
| **Business rule proven** | A business can curate its own wall but can never edit, delete or remove from the feed a member's post. |
| **Review demo** | Member posts and the post is associated to a Location → representative requests a page → admin verifies → page linked to the existing Location → wall shows older and new posts → representative hides one → it is still in the general feed. |

### 6.2 Scope

| In scope | Out of scope (post-MVP backlog) |
|---|---|
| Page request with evidence, admin verify / reject | Advanced analytics |
| Link page to an existing Location (no duplicate) | Ratings and reputation |
| Page members and BUSINESS_REP role | Real-time notifications |
| Official information (description, hours, contact) | Full map navigation |
| Wall from confirmed associations, including historical posts | Large-scale automated moderation |
| Wall-only hiding with audit | Mobile app (evaluated, not delivered) |
| Reporting of posts/comments; moderator decision | AI as mandatory matching |
| Topic modules: propose, admin approve/reject, browse | Multilingual UI |

### 6.3 User stories

| ID | User story | FR | Acceptance criteria | Priority |
|---|---|---|---|---|
| S3-US01 | As a representative, I want to request a page for a Location with proof of authority. | FR-09 | Request stores requester, Location, evidence, status `PENDING`. | Must |
| S3-US02 | As an admin, I want to verify or reject a page request. | FR-09, FR-15 | Decision is protected and recorded; approved requester becomes page member. | Must |
| S3-US03 | As an admin, I want the page linked to the existing Location. | FR-10 | No new Location created when one exists. | Must |
| S3-US04 | As a page member, I want to edit official page information. | FR-09 | Only members of that page can edit (403 otherwise). | Must |
| S3-US05 | As a visitor, I want to see a business wall. | FR-11 | Wall lists posts with a `CONFIRMED` association to the page's Location, including posts older than the page. | Must |
| S3-US06 | As a representative, I want to hide a post from my wall only. | FR-12 | Post disappears from that wall; still in feed and author profile; action audited. | Must |
| S3-US07 | As a user or representative, I want to report content. | FR-13 | Report stored; content is not removed automatically. | Should |
| S3-US08 | As a moderator, I want to decide on a report. | FR-13, FR-15 | Decision may restrict a post platform-wide; walls respect it. | Should |
| S3-US09 | As a member, I want to propose a topic module; as an admin, approve it. | FR-05 | Only approved modules are visible and selectable on posts. | Should |
| S3-US10 | As a visitor, I want to search posts and Locations from one search box. | FR-14 | Results grouped by type. | Could |

### 6.4 Backlog and ownership

| ID | Task | Service / app | Owner | Deliverable |
|---|---|---|---|---|
| S3-B01 | Create Business Service: BusinessPage, PageMember, VerificationRequest | Business | D2 | Service running behind Gateway |
| S3-B02 | Request / verify / reject workflow with audit | Business | D2 | `/api/v1/business-pages/requests` |
| S3-B03 | Page ↔ Location link through Location Service API | Business ↔ Location | D2 | Canonical Location reused |
| S3-B04 | Wall query: confirmed associations (Location) + post data (Community) | Business | D1 + D2 | `/api/v1/business-pages/{id}/wall` |
| S3-B05 | Wall visibility override (hide/unhide), never touching Community data | Business | D2 | Separate table, audited |
| S3-B06 | Role BUSINESS_REP and page membership checks | Identity, Business | D3 | 403 for non-members |
| S3-B07 | Reports and moderation decisions; publication status `RESTRICTED` | Community | D1 | `/api/v1/reports` |
| S3-B08 | Topic modules: propose, approve, list; optional module on post | Community | D1 | `/api/v1/modules` |
| S3-B09 | Versioned DB migrations (Flyway) for all services | All | D3 | No more `ddl-auto=update` |
| S3-F01 | Page request form and admin verification queue | Angular | D5 | Verification demonstrable |
| S3-F02 | Business page view and edit official info | Angular | D4 | Official presence |
| S3-F03 | Wall view with "hidden" management for representatives | Angular | D4 | Clear feed vs wall difference |
| S3-F04 | Report button and moderation queue | Angular | D5 | Moderation path |
| S3-F05 | Modules: propose, admin approve, browse by module | Angular | D4 | FR-05 visible |
| S3-T01 | End-to-end scenario automated (Playwright or Cypress) for the full chain | All | D5 | Repeatable demo |
| S3-T02 | Regression of Sprint 1 and 2 scenarios; security tests per role | All | D3 + D5 | Green test suite |

### 6.5 Acceptance criteria for the sprint (MVP)

| # | Criterion |
|---|---|
| M1 | A user publishes a recommendation when no business page exists (master prompt "Definition of success" 1). |
| M2 | The post is later linked to the correct Location without another user altering it directly (2). |
| M3 | A verified page links to the canonical Location and shows historical and new eligible posts (3). |
| M4 | A representative curates their wall without affecting the general feed (4). |
| M5 | The platform can show why a post was associated with a place (evidence, actor, time) (5). |
| M6 | All core workflows run with AI disabled (6). |
| M7 | The full scenario runs reliably in a rehearsed demonstration (7). |

### 6.6 Risks

| Risk | Mitigation |
|---|---|
| Wall needs data from two services | Business Service composes data through APIs; cache if slow; never copies posts |
| Too much scope (modules, reports, search) | Modules and reports are "Should", search is "Could"; cut in that order |
| Late integration breaks the demo | Automated E2E from week 1 of the sprint; demo data seed script |

---

## 7. Cross-sprint view

### 7.1 Requirement coverage

| FR | Requirement | S1 | S2 | S3 |
|---|---|:-:|:-:|:-:|
| FR-01 | Authentication and roles | demo user | ✅ member/admin | ✅ business rep |
| FR-02 | General feed | ✅ | pagination | — |
| FR-03 | Post ownership | CRUD | ✅ enforced | — |
| FR-04 | Comments as evidence | comments | ✅ evidence | — |
| FR-05 | Module governance | — | — | ✅ |
| FR-06 | Location directory | dummy | ✅ | — |
| FR-07 | Matching and deduplication | — | ✅ rule-based | — |
| FR-08 | Association lifecycle | — | ✅ | — |
| FR-09 | Business verification | — | — | ✅ |
| FR-10 | Page-to-location link | — | — | ✅ |
| FR-11 | Business wall | — | — | ✅ |
| FR-12 | Wall-specific hiding | — | — | ✅ |
| FR-13 | Reporting and moderation | — | dispute | ✅ |
| FR-14 | Search | — | Locations | posts + Locations |
| FR-15 | Auditability | — | associations | verification, hiding, moderation |

### 7.2 Exit gates between sprints

| Transition | Gate |
|---|---|
| Sprint 1 → 2 | ✅ A post exists without Location or page; contract stable; project under Git. |
| Sprint 2 → 3 | A post can be confirmed, disputed or left unresolved, with evidence; real users and ownership checks. |
| Sprint 3 → MVP | Post → Location → page → wall works end to end with permissions and audit. |

### 7.3 Service growth

| Sprint | Gateway routes | Services | Databases |
|---|---|---|---|
| 1 | posts, dummy-locations | Community | `tounsiguide_community` |
| 2 | + auth, locations, associations | + Identity, + Location & Matching | + `tounsiguide_identity`, + `tounsiguide_location` |
| 3 | + business-pages, reports, modules | + Business | + `tounsiguide_business` |
