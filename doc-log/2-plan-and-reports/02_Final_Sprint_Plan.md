# TounsiGuide — Final Three-Sprint Plan

**Status:** Presentation version, prepared 2026-11-05; **Sprint 1 and Sprint 2 closed on 2026-11-15** (see §8 and `05_Sprint_2_Closeout.md`); **updated 2026-11-22 (user story audit after the full application test, see §9)**  
**Supersedes for presentation purposes:** the planning tables of `TounsiGuide_Official_Sprint_Report_Microservices_FR.md`, adjusted to what Sprint 1 actually delivered  
**Team:** five developers (roles D1–D5 below)  
**Architecture baseline:** Angular → API Gateway → Spring Boot services, one database per service

---

## 1. Vision and sprint path

> TounsiGuide turns scattered community recommendations about places in Tunisia into searchable, trustworthy local knowledge, while keeping the original social conversation intact.

```text
Sprint 1 — Publish and discuss          ✅ Delivered
        ↓  a post exists without a place or a business page
Sprint 2 — Identify the place, know the user  ✅ Delivered (closed 2026-11-15)
        ↓  a post is linked to a real Location through traceable evidence
Sprint 3 — Verified businesses and their walls
           a verified page shows community posts about its Location, without controlling the feed
```

| Sprint | Theme | Services | Increment shown to stakeholders | Maturity |
|---|---|---|---|---|
| **1** | Community prototype | Community Service, API Gateway | Feed, post CRUD, comment CRUD, optional demo location, error handling | Working distributed prototype ✅ |
| **2** | Locations, associations, accounts | + Location & Matching Service, + Identity Service | Login, suggest a place, confirm/reject/dispute, unresolved posts stay in feed | Business prototype with security basics ✅ |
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

## 2b. Account roles used in the user stories

| Account role (as shown in the app) | Code value | Who | Can do |
|---|---|---|---|
| Visitor | — | Anyone not logged in | Read the feed, posts, places, official pages and walls; search. |
| Member | `MEMBER` | Every registered account | Publish, comment, like, suggest a place, dispute, report, propose a module, rate a page, request an official page. On **their own** post (as its author) a member confirms, rejects or asks for precision on a suggested place. |
| Representative | `BUSINESS_REP` | A member whose official page request was approved | Everything a member does, plus: edit the information of **the official pages they represent**, hide / unhide posts on those walls, see the page history. Never edits or removes a member post. |
| Admin | `ADMIN` | Accounts given the Admin role (the test account moderatrice@ is an Admin too) | Everything a member does, plus: review associations, decide on reports, verify page requests, manage places, accounts and modules. |

One role vocabulary is used in every story: **Visitor, Member, Representative, Admin** (the account roles of the code). "Author" and "suggestor" are not roles: they name the member who wrote the post or made the suggestion. There is no Moderator or Administrator role: moderation is done by an Admin. "Page member" is not a role either: the representatives of a page are stored in the internal `page_member` table.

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

### Status legend

| Mark | Meaning |
|---|---|
| ✅ Done | Delivered and verified with evidence (test, endpoint, live check); see §8 for the evidence of each item |
| ⚠️ Deviated | Not done as planned, by an explicit team decision; documented with the reason |
| ➡️ Moved to Sprint 3 | Deliberately re-planned |
| ⏳ Built | In the work folder, live after restarting the services named next to it |
| 🛠️ In progress | Being built (22 Nov 2026, from the full application test) |
| 🟡 Partly done | Started or covered in part; what is missing is written next to it |
| (no mark) / Not started | Planned, not started |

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
| S1-US05 | As a member, I want to edit or delete my own post. | FR-03 | PUT updates; DELETE removes post and its comments. | ✅ Done — ownership enforced in Sprint 2; DELETE is a soft delete since S2-B04 |
| S1-US06 | As a member, I want to report problematic content. | FR-13 | Report stored, no automatic removal. | ➡️ Moved to Sprint 3 (moderation) |
| S1-US07 | As a member, I want to tag a post with a place (demo catalog). | FR-06 (preview) | Only existing catalog ids accepted (404 otherwise). | ✅ Done — catalog retired as planned by S2-B09 |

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

| Carry-over item | Why it matters | Planned in | Status |
|---|---|---|---|
| Put the project under Git (monorepo, `main` / `develop`) | Required by the team's own Definition of Done | Sprint 2, day 1 | ⚠️ Deviated (team decision) |
| Angular unit tests | No automated frontend safety net | Sprint 2 | ✅ Done (2026-11-15) |
| Automated Gateway route and "service down" test | Failure path only checked manually | Sprint 2 | ✅ Done (2026-11-15) |
| Reporting (S1-US06) | FR-13 | Sprint 3 | ➡️ Moved to Sprint 3 |

---

## 5. Sprint 2 — Locations, associations and accounts

### 5.1 Sprint card

| Item | Value |
|---|---|
| **Sprint goal** | A post can be linked to a real Location through traceable evidence, and protected actions require a logged-in user. |
| **New services** | Location & Matching Service (8082), Identity Service (8083) |
| **Extended** | Community Service (author from token, publication status, pagination), Gateway (new routes, token forwarding) |
| **Business rule proven** | A comment never directly changes a post's place; only the author's confirmation or an Admin's decision does. Unresolved posts stay in the feed. |
| **Review demo** | Log in → publish → another member suggests a place → author confirms → status and evidence visible → a third member disputes → an Admin reviews. |
| **Status** | ✅ Goal met, closed 2026-11-15. 57 of 61 audited items Done, Git/CI deviated by team decision, reporting moved to Sprint 3 as planned (§8). |

### 5.2 Scope

| In scope | Out of scope (deferred) |
|---|---|
| Location directory: create (Admin), search by name/alias/city | Maps and geocoding |
| Suggestions as evidence; association lifecycle `PROPOSED → CONFIRMED / REJECTED / DISPUTED` | AI matching (interface only) |
| Author confirm / reject / clarify; Admin review and correction | Automatic duplicate merge |
| Register, login (JWT), roles MEMBER and ADMIN | Social login, password reset e-mails |
| Ownership checks on post and comment edit/delete | Representative role (Sprint 3) |
| Publication status (soft delete) and feed pagination | Notifications |
| Migration of dummy `locationId` values to association records | — |

### 5.3 User stories

| ID | User story | FR | Acceptance criteria | Priority | Status |
|---|---|---|---|---|---|
| S2-US01 | As a member, I want to create an account and log in. | FR-01 | Registration validates input; login returns a token; wrong password gives 401. | Must | ✅ Done (2026-11-15) |
| S2-US02 | As a member, I want to be the only one who can edit or delete my posts and comments. | FR-01, FR-03 | Another member gets 403 from Community Service; UI hides the buttons but the backend decides. | Must | ✅ Done (2026-11-15) |
| S2-US03 | As a member, I want to search Locations by name or city. | FR-06, FR-14 | Search returns matching Locations including alias matches. | Must | ✅ Done (2026-11-15) |
| S2-US04 | As a member, I want to suggest a Location for someone else's post. | FR-04, FR-08 | Suggestion stored as evidence with status `PROPOSED`; post content unchanged. | Must | ✅ Done (2026-11-15) |
| S2-US05 | As a member who wrote the post, I want to confirm, reject or ask for precision on a suggested Location. | FR-03, FR-08 | Only the author can confirm; decision, actor and time are recorded. | Must | ✅ Done (2026-11-15) |
| S2-US06 | As a visitor, I want a post with weak evidence to stay unresolved and visible in the feed. | FR-07, FR-08 | No association is created without confirmation or review; post stays in feed. | Must | ✅ Done (2026-11-15) |
| S2-US07 | As a member, I want to dispute a wrong association. | FR-08, FR-13 | Status becomes `DISPUTED`; the post is never deleted by this action. | Should | ✅ Done (2026-11-15) |
| S2-US08 | As an Admin, I want to review disputed or proposed associations. | FR-08, FR-15 | Admin sets the final status; history of decisions is kept. | Should | ✅ Done (2026-11-15) |
| S2-US09 | As a visitor, I want the feed to load page by page. | NFR Performance | `page`/`size` parameters; UI loads more on demand. | Should | ✅ Done (2026-11-15) |
| S2-US10 | As an Admin, I want to add a Location to the directory. | FR-06 | Duplicate name + city is rejected with 409. | Must | ✅ Done (2026-11-15) |
| S2-US11 | As a member, I want to attach photos and videos to my posts and comments. | FR-02, FR-04 | Only accepted formats and sizes are stored (400 otherwise); media shown in a gallery; unused uploads are cleaned up. | Could | ✅ Done — added during Sprint 2 (`media` package); story written 2026-11-22 |
| S2-US12 | As a member, I want to choose a place on a map or by address when I tag or suggest a Location. | FR-06 | Map picker (MapLibre + OpenFreeMap) and address search (Photon); the directory search still works when the map provider is down. | Could | ✅ Done — added during Sprint 2; story written 2026-11-22 |
| S2-US13 | As a member, I want my session to stay open and to log out. | FR-01 | Refresh token rotates; logout revokes it; an expired session sends me back to the login page. | Must | ✅ Done — story written 2026-11-22 (`/auth/refresh`, `/auth/logout`) |
| S2-US14 | As a member, I want an account page that shows my name, e-mail and account role. | FR-01 | Page only for the logged-in member; role shown with the app labels (Membre, Représentant, Administrateur). | Should | ✅ Done — story written 2026-11-22. « Paramètres » now has the Profil tab (profile picture, S3-US30); its other tabs are still placeholders |
| S2-US15 | As an Admin, I want to list accounts and change their roles. | FR-01 | Admin only (403 otherwise); paged list with search; roles MEMBER / ADMIN changed from `/admin/users`. | Should | ✅ Done — story written 2026-11-22 |
| S2-US16 | As a visitor, I want to see why a post is linked to a place. | FR-15 | Evidence, decisions, actor and time listed for each association (`/associations/{id}/history`). | Must | ✅ Done — story written 2026-11-22 |
| S2-US17 | As an Admin, I want to correct an association directly and re-run the analysis. | FR-08, FR-15 | Validate, force a place or remove, reason required, recorded in the history. | Should | 🟡 Partly done — validate / force / remove are in the review queue; the separate force-set and rescan endpoints have no screen yet |
| S2-US18 | As an Admin, I want to add an alias to an existing Location. | FR-06, FR-14 | Search then finds the place under the alias; duplicate alias rejected. | Could | 🟡 Partly done — backend only: no screen yet |
| S2-US19 | As a visitor, I want to see the place of a post on a map. | FR-06 | A post with a known place shows it on a map on the post page; the post still opens when the map provider is down. | Could | ✅ Done — added by the coverage check 2026-11-22 (`LocationMapComponent`) |
| S2-US20 | As a member, I want the places I mention in my post to be detected and suggested automatically. | FR-07, FR-08 | Rule-based analysis of the text and of the place I tagged adds evidence; strong evidence confirms the place, weak evidence leaves the post unresolved; works with the AI provider disabled. | Must | ✅ Done — added by the coverage check 2026-11-22 (`AssociationAnalysisJob`, `RuleBasedAssociationAnalyzer`) |

### 5.4 Backlog and ownership

| ID | Task | Service / app | Owner | Deliverable | Status |
|---|---|---|---|---|---|
| S2-B01 | Initialise Git monorepo, branch rules, CI build for 3 projects | Repository | D3 | Every change goes through PR | ⚠️ Deviated (team decision) — CI file prepared, inactive |
| S2-B02 | Create Identity Service: users, BCrypt passwords, JWT issue, roles | Identity | D3 | `/api/v1/auth/register`, `/login`, `/me` | ✅ Done (2026-11-15) |
| S2-B03 | Validate JWT in Community Service; author from token; 403 on others' content | Community | D1 | Demo user removed | ✅ Done (2026-11-15) |
| S2-B04 | Publication status `PUBLISHED / DELETED` (soft delete); pagination | Community | D1 | Feed excludes deleted posts | ✅ Done (2026-11-15) |
| S2-B05 | Create Location & Matching Service: Location, aliases, search | Location | D2 | `/api/v1/locations?query=` | ✅ Done (2026-11-15) |
| S2-B06 | Association + evidence model, status transitions, audit fields | Location | D2 | `/api/v1/posts/{id}/associations` | ✅ Done (2026-11-15) |
| S2-B07 | Rule-based matcher behind a `MatchingProvider` interface (normalised name, alias, city) | Location | D2 | Works with no AI | ✅ Done (2026-11-15) |
| S2-B08 | Location Service reads post data from Community Service via REST | Location ↔ Community | D1 + D2 | Contract test | ✅ Done (2026-11-15) |
| S2-B09 | Migrate dummy locations into the Location directory; retire `/dummy-locations` | Community, Location | D1 | One source of truth for places | ✅ Done (2026-11-15) |
| S2-B10 | Gateway routes for Identity and Location; forward `Authorization` header; configurable CORS | Gateway | D3 | One entry point for 3 services | ✅ Done (2026-11-15) |
| S2-F01 | Login and register pages, token storage, HTTP interceptor, route guard | Angular | D5 | Logged-in session | ✅ Done (2026-11-15) |
| S2-F02 | Location search and picker | Angular | D4 | Replaces dummy dropdown | ✅ Done (2026-11-15) |
| S2-F03 | "Suggest a place" on a post; evidence list; status badge | Angular | D4 | Association visible | ✅ Done (2026-11-15) |
| S2-F04 | Author actions: confirm, reject, clarify; dispute action | Angular | D5 | Lifecycle demonstrable | ✅ Done (2026-11-15) |
| S2-F05 | Admin review queue for associations | Angular | D5 | Admin decision UI | ✅ Done (2026-11-15) |
| S2-T01 | Angular unit tests for API services and forms | Angular | D4 | Tests run in CI | ✅ Done (2026-11-15) |
| S2-T02 | Security tests: 401 without token, 403 on another user's post | Community, Identity | D3 | Automated | ✅ Done (2026-11-15) |
| S2-T03 | Contract tests Community ↔ Location; Gateway "service down" test | All | D2 + D3 | Automated | ✅ Done (2026-11-15) |

### 5.5 Integration map

| From | To | Type | Purpose |
|---|---|---|---|
| Angular | Gateway | REST + Bearer token | All calls |
| Gateway | Identity / Community / Location | Routing | Path-based |
| Location | Community | REST `GET /api/v1/posts/{id}` | Read post text for evidence (never writes) |
| Community | Location | REST `GET /api/v1/posts/{id}/associations` (via Gateway in UI) | Show association status next to the post |
| Each service | Identity | JWT public key / shared secret | Verify caller locally |

### 5.6 Acceptance criteria for the sprint

| # | Criterion | Status |
|---|---|---|
| A1 | A logged-in member can create a post; the author shown is the real user. | ✅ Done (2026-11-15) |
| A2 | Another member cannot edit or delete that post (403 from the backend). | ✅ Done (2026-11-15) |
| A3 | A suggestion creates a `PROPOSED` association with evidence; the post text is unchanged. | ✅ Done (2026-11-15) |
| A4 | The author's confirmation changes the status to `CONFIRMED`, with actor and timestamp. | ✅ Done (2026-11-15) |
| A5 | A post with no confirmed association stays visible in the feed as unresolved. | ✅ Done (2026-11-15) |
| A6 | A dispute changes the status, never deletes the post. | ✅ Done (2026-11-15) |
| A7 | The system works with the AI provider disabled (rule-based only). | ✅ Done (2026-11-15) |
| A8 | All Sprint 1 scenarios still pass (regression). | ✅ Done (2026-11-15) |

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
| **Business rule proven** | A Representative can curate the wall of their own page but can never edit, delete or remove from the feed a member's post. |
| **Review demo** | Member posts and the post is associated to a Location → another member requests a page → Admin verifies → the requester becomes the page Representative → page linked to the existing Location → wall shows older and new posts → the Representative hides one → it is still in the general feed. |

### 6.2 Scope

| In scope | Out of scope (post-MVP backlog) |
|---|---|
| Page request with evidence, Admin verify / reject | Advanced analytics |
| Link page to an existing Location (no duplicate) | ~~Ratings~~ (star rating added, S3-US12) and reputation |
| Official page representatives (account role Representative, `BUSINESS_REP`) | Real-time (push) notifications |
| Official information (description, hours, contact) | Full map navigation |
| Wall from confirmed associations, including historical posts | Large-scale automated moderation |
| Wall-only hiding with audit | Mobile app (evaluated, not delivered) |
| Likes on posts and comments; 1-5 star rating of business pages (added 2026-11-21) | Reputation scores, review texts, rankings by likes |
| Reporting of posts/comments; Admin decision | AI as mandatory matching |
| Topic modules: member proposal; Admin approve / reject, create, edit, archive, restore, delete; browse | Multilingual UI |
| Automatic post ↔ official page link in both creation orders | |
| **Added 2026-11-22 (application test):** precision requests as threaded replies with notifications; no trust score shown; « Needs verification » under 50 %; representative shortcuts; page branding; profile pictures | |

### 6.3 User stories

Status 2026-11-22 (evening): 43 stories — 23 done, 18 built and waiting for the restarts (S3-US23…30, S3-US34…43), 2 partly done (S3-US20, S3-US22). Work items: 20 of 27 done, 5 built and waiting for the restarts (S3-B13…B17), 2 to do (S3-T02, S3-F08).

| ID | User story | FR | Acceptance criteria | Priority | Status |
|---|---|---|---|---|---|
| S3-US01 | As a member who runs a business, I want to request an official page for a Location with proof of authority. | FR-09 | Request stores requester, Location, evidence, status `PENDING`; I follow it in « Mes demandes ». | Must | ✅ Done (2026-11-15) |
| S3-US02 | As an Admin, I want to verify or reject a page request. | FR-09, FR-15 | Admin only; decision recorded; a rejection needs a reason; the approved requester becomes the official representative of the page (account role Representative). | Must | ✅ Done (2026-11-15) |
| S3-US03 | As an Admin, I want the page linked to the existing Location. | FR-10 | No new Location is ever created; a Location that already has an active page is refused (409). | Must | ✅ Done (2026-11-15) |
| S3-US04 | As an official page representative, I want to edit official page information so that I can keep the page accurate and up to date. | FR-09 | Only the representatives of that page can edit (403 for everyone else, including representatives of other pages). | Must | ✅ Done (2026-11-15) |
| S3-US05 | As a visitor, I want to see a business wall. | FR-11 | Wall lists posts with a `CONFIRMED` association to the page's Location, including posts older than the page. | Must | ✅ Done (2026-11-15) |
| S3-US06 | As an official page representative, I want to hide a post from my page wall only. | FR-12 | Post disappears from that wall; still in feed and author profile; action audited. | Must | ✅ Done (2026-11-15) |
| S3-US07 | As a member, I want to report a post or a comment. | FR-13 | Report stored with a reason; content is not removed automatically; own content cannot be reported (403); a second report by the same member gives 409. | Should | ✅ Done (2026-11-15) |
| S3-US08 | As an Admin, I want to decide on a report. | FR-13, FR-15 | Dismiss, restrict (reason required) or restore; a restricted post leaves the feed, walls and search; its author sees a notice; every decision recorded. | Should | ✅ Done (2026-11-15) |
| S3-US09 | As a member, I want to propose a topic module. | FR-05 | Proposal saved as `PROPOSED`; duplicate name gives 409; I follow it in « Mes propositions ». | Should | ✅ Done (2026-11-15) |
| S3-US10 | As a visitor, I want to search posts and Locations from one search box. | FR-14 | Results grouped by type. | Could | ✅ Done (2026-11-21) — header search box → `/search?q=`: « Lieux », « Pages officielles », « Publications », asked in parallel through the Gateway; a service down only empties its group; restricted posts never found; E2E covered |
| S3-US11 | As a member, I want to like posts and comments. | FR-02, FR-04 | One like per member and content; can be removed; count visible to everyone; deleted/restricted content cannot be liked. | Could | ✅ Done (2026-11-21) — community `likes` table, « J'aime » on feed cards, post page and comments |
| S3-US12 | As a member, I want to rate a business page from 1 to 5 stars. | FR-11 | One rating per member and page, can be changed or removed; the representatives of the page cannot rate it; average and count shown on the page and in the list. | Could | ✅ Done (2026-11-21) — business `page_rating` table, « Note de la communauté » on `/pages/:id`, stars on `/pages` |
| S3-US13 | As an Admin, I want to approve or reject a proposed module. | FR-05 | Admin only; a rejection needs a reason; only approved modules are visible and selectable on posts. | Should | ✅ Done — split from S3-US09 on 2026-11-22 |
| S3-US14 | As an Admin, I want to create a module directly. | FR-05 | Created as approved at once; duplicate name gives 409; 403 for non-Admins. | Should | ✅ Done (2026-11-22) — `POST /modules/admin`, « Nouveau module » |
| S3-US15 | As an Admin, I want to edit a module (name, description, icon). | FR-05 | The slug follows the new name; duplicate name or a rejected module gives 409. | Should | ✅ Done (2026-11-22) — `PUT /modules/{id}`, « Modifier » |
| S3-US16 | As an Admin, I want to archive a module and restore it later. | FR-05 | Archived modules disappear from the lists and the post form, posts keep their module; restore puts it back to approved; both ask an in-page confirmation. | Should | ✅ Done (2026-11-22) — real « Restaurer » action (`POST /modules/{id}/restore`) |
| S3-US17 | As an Admin, I want to permanently delete a module. | FR-05 | Only an archived, rejected or never-approved module can be deleted (409 for an approved one); the Admin types the module name to confirm; posts are kept and lose the module; 403 for non-Admins. | Should | ✅ Done (2026-11-22) — `DELETE /modules/{id}`, « Supprimer définitivement » |
| S3-US18 | As a member, when I post about a place that already has an official page, I want my post linked to that page automatically. | FR-10, FR-11 | Scenario A (page first): as soon as the post has a `CONFIRMED` association to the Location, it appears on the wall and shows « Voir la page officielle », with no action from anyone. | Must | ✅ Done — checked in the code 2026-11-22: the link and the wall are computed live from the confirmed association; nothing is copied |
| S3-US19 | As an official page representative, I want posts published before my page existed to be linked to my page when it is verified. | FR-10, FR-11 | Scenario B (post first): on approval every post with a `CONFIRMED` association to the Location appears on the wall and shows the page link, retroactively. | Must | ✅ Done — checked in the code 2026-11-22 (same live computation) |
| S3-US20 | As a visitor, I want the post ↔ page link to follow the place of the post. | FR-08, FR-11 | Dispute: the post leaves the wall until an Admin decides; rejected or changed place: it leaves the old wall and joins the new page if any; deleted or restricted posts never appear. | Must | 🟡 Partly done — done on the wall, the feed and the post page; the link is not yet shown on module pages and in search results (S3-F08) |
| S3-US21 | As an official page representative or an Admin, I want to see the history of a page. | FR-15 | Verification, edits, hides and unhides listed with actor, time and reason. | Should | ✅ Done — story written 2026-11-22 (wall history) |
| S3-US22 | As an Admin, I want to see the decisions already taken on a reported content. | FR-13, FR-15 | List of dismiss / restrict / restore decisions with actor, time and reason. | Could | 🟡 Partly done — backend only: no screen yet |
| S3-US23 | As a member who suggested a place, I want to be notified when the author of the post asks me for more precision. | FR-04, FR-08 | The request appears as a reply under my suggestion comment, labelled « Demande de précision »; the notification opens the post at that comment. | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US24 | As a member who suggested a place, I want to answer a precision request directly in its thread. | FR-04, FR-08 | « Répondre à la demande » button; my answer is nested and labelled « Réponse à la demande de précision »; the whole exchange stays visible. | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US25 | As a member, I want a bell showing my unread notifications. | FR-04 | Unread count, notification list, mark one or all as read; I only ever see my own notifications (stored in the community service). | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US26 | As a visitor or member, I do not want to see raw trust percentages. | FR-07, FR-08 | No score, weight or percentage in any public screen or public API answer; trust scores are sent only to Admins. | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US27 | As a visitor or member, I want places with low trust marked « Non résolu · À vérifier ». | FR-07, FR-08 | Shown below 50 % trust (configurable), never with a number, on feed, post detail, search, place picker and official page; never on a place an Admin forced or validated. | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US28 | As an official page representative, I want a « Mes pages » entry in the header and on my account, with direct buttons per page (Voir la page, Gérer, Modifier les informations, Personnaliser, Publications associées). | FR-09 | Each task is reached in one click. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US29 | As an official page representative, I want to set my page logo, cover banner, background (image or colour), theme colour and slogan with a live preview. | FR-09 | Colours #RRGGBB; slogan at most 160 characters; empty fields clear the value; every change recorded in the page history; 403 for anyone who does not represent the page (Admins excepted, S3-US41). | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US30 | As a member, I want to add, change or remove my profile picture in « Paramètres > Profil ». | FR-01 | JPEG, PNG or WebP up to 5 MB; preview before saving; removing it brings the initials back. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US31 | As a visitor, I want to browse the topic modules and read the posts of one module. | FR-05 | Only approved modules are listed, with their post count; the module page lists its posts page by page; restricted and deleted posts are not shown. | Should | ✅ Done — added by the coverage check 2026-11-22 (`/modules`, `/modules/:slug`) |
| S3-US32 | As a visitor, I want to browse and search the verified official pages. | FR-09, FR-14 | Only verified pages are listed, searchable by name, with their star average. | Should | ✅ Done — added by the coverage check 2026-11-22 (`/pages`) |
| S3-US33 | As an Admin, I want an overview of what waits for my decision. | FR-08, FR-09, FR-13 | Counters for associations to review, reports, page requests and accounts, each opening its Admin tab; 403 for non-Admins. | Could | ✅ Done — added by the coverage check 2026-11-22 (`/admin` overview) |
| S3-US34 | As a member who wrote the post, I want to be notified when the suggestor answers my precision request. | FR-04, FR-08 | The notification opens the post at the answer, where I can confirm or reject the place. | Must | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US35 | As a member, I want to reply to any comment and see replies nested under it. | FR-04 | Replies are indented and show « en réponse à X »; deleting a comment deletes its replies. | Should | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US36 | As an Admin, I want to keep seeing trust scores in the review queue. | FR-08, FR-15 | Scores are visible only to the Admin role, to decide on disputed places. | Should | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US37 | As an Admin, I want to spot and filter unresolved places in the Admin pages. | FR-08 | Badge in the review queue and on Admin locations; filter « Seulement les lieux à vérifier ». | Should | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-US38 | As a visitor, I want to see each author's picture next to their posts, comments, wall posts, search results and Admin lists. | FR-01, FR-02 | A new picture also shows on older content (looked up by account id); without a picture, or if it fails to load, the initials are shown. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US39 | As a member, I want my picture in the header and on my account page, with a « Changer la photo » link. | FR-01 | Link opens « Paramètres > Profil ». | Could | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US40 | As a visitor, I want to see a page's banner, logo, slogan and colours on the page, and its logo in the page list, official-page links and search. | FR-11 | No banner: gradient in the theme colour; no logo: page initials; text stays readable. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US41 | As an Admin, I want to customise any official page and see its key figures and history. | FR-09, FR-15 | Editing the official information of a page stays reserved to its representatives (S3-US04). | Could | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US42 | As an official page representative, I want a dashboard (« Mes pages ») listing my pages with their key figures. | FR-09, FR-11 | Rating average and count, visible and hidden wall posts, last update. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-US43 | As an official page representative, I want a management screen per page with tabs Aperçu, Informations, Image de marque, Publications (hidden posts included, hide / unhide) and Historique, each with its own link. | FR-09, FR-12 | Anyone who neither represents the page nor is an Admin is sent to the « accès refusé » page; representatives see « Gérer cette page » on the page itself. | Should | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |

### 6.4 Backlog and ownership

Status 2026-11-15. Tests: business 70, community 168, identity 13, gateway 34, location 131, Angular 111 — all green; `ng build` OK. API: `docs/api/business-service-api.md`.
Angular routes added: `/pages` (public list), `/pages/:id` (page, wall, representative tools), `/business/requests` (member, request form + my requests), `/admin/business` (admin queue tab), `/admin/reports` (Admin reports tab), `/admin/modules` (modules tab); `/modules`, `/modules/:slug`, `/suggest-module` now use the API.
S1-US06 (report content, moved from Sprint 1) is delivered by S3-US07/S3-B07/S3-F04.

| ID | Task | Service / app | Owner | Deliverable | Status |
|---|---|---|---|---|---|
| S3-B01 | Create Business Service: BusinessPage, page representatives (`page_member` table), VerificationRequest | Business | D2 | Service running behind Gateway | ✅ Done (2026-11-15) — `backend/business-service`, 8084, `tounsiguide_business`; gateway route |
| S3-B02 | Request / verify / reject workflow with audit | Business | D2 | `/api/v1/business-pages/requests` | ✅ Done — submit / mine / queue / approve / reject, `business_audit` |
| S3-B03 | Page ↔ Location link through Location Service API | Business ↔ Location | D2 | Canonical Location reused | ✅ Done — approval reuses the existing `locationId` (never creates one); one active page per Location |
| S3-B04 | Wall query: confirmed associations (Location) + post data (Community) | Business | D1 + D2 | `/api/v1/business-pages/{id}/wall` | ✅ Done — Location `/locations/{id}/posts` + new Community `/posts/batch`; older posts included |
| S3-B05 | Wall visibility override (hide/unhide), never touching Community data | Business | D2 | Separate table, audited | ✅ Done — `wall_visibility_override` + audit; Community never called to change a post |
| S3-B06 | Representative role (`BUSINESS_REP`) and page-representative checks | Identity, Business | D3 | 403 for anyone who does not represent the page | ✅ Done — Identity `BUSINESS_REP` via `/internal/users/{id}/roles/BUSINESS_REP`; `page_member` checks (403) |
| S3-B07 | Reports and Admin decisions; publication status `RESTRICTED` | Community | D1 | `/api/v1/reports` | ✅ Done — report post/comment (reason + detail, 409 duplicate, 403 own content, no automatic removal); admin queue grouped by content; dismiss / restrict (reason required) / restore, all recorded in `moderation_decisions`; `RESTRICTED` out of feed, `/posts/batch` (walls) and Location outputs |
| S3-B08 | Topic modules: propose, approve, list; optional module on post | Community | D1 | `/api/v1/modules` | ✅ Done — propose (409 duplicate), approve / reject (reason required) / archive, public list with post counts, module page; optional `moduleId` on posts (approved only, else 400), `moduleSlug`/`moduleName` in responses, `GET /posts?module=slug` |
| S3-B09 | Versioned DB migrations (Flyway) for all services | All | D3 | No more `ddl-auto=update` | ✅ Done (2026-11-21) — identity, community, location, business: `db/migration/V1__baseline.sql` taken from the live schema, `baseline-on-migrate` keeps existing data (marked V1, nothing re-run), empty databases are built by V1; `ddl-auto=validate`. Verified on copies of the four databases (data intact, fresh schema identical) |
| S3-F01 | Page request form and Admin verification queue | Angular | D5 | Verification demonstrable | ✅ Done — `/business/requests` (place picker, evidence counter, my requests, re-login hint after approval) and `/admin/business` (approve, reject with required reason, French 409/503) |
| S3-F02 | Business page view and edit official info | Angular | D4 | Official presence | ✅ Done — `/pages` (search) and `/pages/:id` (official info, « Page vérifiée », edit for the page representatives, 403 message); nav « Pages pro »; « Voir la page officielle » on confirmed places |
| S3-F03 | Wall view with "hidden" management for page representatives | Angular | D4 | Clear feed vs wall difference | ✅ Done — paged wall (« Afficher plus »), « Afficher les publications masquées », hide (optional reason) / unhide, flagged hidden posts, wall history, explainer line |
| S3-F04 | Report button and Admin report queue | Angular | D5 | Moderation path | ✅ Done — « Signaler » on posts and comments (post page), `/admin/reports` tab « Signalements » (queue with preview, count, reasons; « Rejeter les signalements », « Restreindre » with required reason; « Contenus restreints » with « Rétablir »); author notice on restricted content |
| S3-F05 | Modules: propose, Admin approve, browse by module | Angular | D4 | FR-05 visible | ✅ Done — `/modules` (approved modules with counts), `/modules/:slug` (posts with infinite scroll, « Publier dans ce module »), `/suggest-module` (form + « Mes propositions »), admin tab « Modules », module select in the post form, module chip on post cards; placeholders removed |
| S3-T01 | End-to-end scenario automated (Playwright or Cypress) for the full chain | All | D5 | Repeatable demo | ✅ Done (2026-11-21) — `e2e/` (Playwright: the 8 demo steps, search, likes and ratings — 12 tests) on an isolated stack (ports 9080-9084 + 4300, `*_e2e` databases rebuilt by Flyway and seeded each run); see `e2e/README.md` |
| S3-T02 | Regression of Sprint 1 and 2 scenarios; security tests per role | All | D3 + D5 | Green test suite | Not started |
| S3-B10 | Likes on posts and comments (S3-US11) | Community | D1 | `/api/v1/posts/{id}/like`, `/posts/likes?ids=` | ✅ Done (2026-11-21) — Flyway `V2__likes.sql`, idempotent, 404 on deleted/restricted content; 8 unit tests |
| S3-B11 | Star ratings of business pages (S3-US12) | Business | D2 | `/api/v1/business-pages/{id}/rating` | ✅ Done (2026-11-21) — Flyway `V2__page_rating.sql`, no self-rating (403), `ratingAverage`/`ratingCount` on page responses; 7 unit + 1 integration test |
| S3-F06 | « J'aime » button (feed, post page, comments) and star rating widget (page, list) | Angular | D4 | Likes and stars visible | ✅ Done (2026-11-21) — `shared/like-button.component.ts`, `shared/star-rating.component.ts`; 11 unit tests; E2E `likes-and-ratings.spec.ts` |
| S3-B12 | Module lifecycle for Admins: create, edit, restore, permanent delete (S3-US14…17) | Community | D1 | `/api/v1/modules` | ✅ Done (2026-11-22) — posts lose the module, never deleted; 12 new unit tests |
| S3-F07 | Admin modules tab: « Nouveau module », « Modifier », archive / restore confirmation, delete panel (type the name) | Angular | D5 | No browser pop-ups | ✅ Done (2026-11-22) — 7 new tests |
| S3-B13 | Precision requests as comment replies; notifications (S3-US23…25) | Community, Location | D1 + D2 | Threaded exchange + notification list | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-B14 | Trust score internal only; « Needs verification » under 50 % (S3-US26, 27) | Location, Angular | D2 + D4 | Same status everywhere | ⏳ Built (2026-11-22), live after restarting community and location |
| S3-B15 | Profile pictures, page branding, representative shortcuts (S3-US28…30) | Identity, Business, Angular | D3 + D4 | Upload + display everywhere | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-B16 | Media upload purposes (AVATAR, PAGE_LOGO, PAGE_COVER, PAGE_BACKGROUND): images only, 5 MB, never purged, not attachable to posts or comments | Community | D1 | `POST /api/v1/media?purpose=` | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-B17 | Public profile endpoint (id, name, picture; at most 100 ids; no login) and avatar endpoints | Identity | D3 | `GET /api/v1/users/public?ids=`, `PUT/DELETE /users/me/avatar` | ⏳ Built (2026-11-22), live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3) |
| S3-F08 | Show « Voir la page officielle » on module pages and search results (S3-US20) | Angular | D4 | Same link everywhere | Not started |

### 6.5 Acceptance criteria for the sprint (MVP)

| # | Criterion |
|---|---|
| M1 | A user publishes a recommendation when no business page exists (master prompt "Definition of success" 1). |
| M2 | The post is later linked to the correct Location without another user altering it directly (2). |
| M3 | A verified page links to the canonical Location and shows historical and new eligible posts (3). |
| M4 | A Representative curates their page wall without affecting the general feed (4). |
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

✅ = delivered and verified (status 2026-11-15; Sprint 3 column: S3-B01…B09, S3-F01…F05, S3-T01 and S3-US10 done (2026-11-21)).

| FR | Requirement | S1 | S2 | S3 |
|---|---|:-:|:-:|:-:|
| FR-01 | Authentication and roles | demo user | ✅ Member / Admin | Representative |
| FR-02 | General feed | ✅ | ✅ pagination | likes |
| FR-03 | Post ownership | CRUD | ✅ enforced | — |
| FR-04 | Comments as evidence | comments | ✅ evidence | — |
| FR-05 | Module governance | — | — | ✅ full Admin lifecycle |
| FR-06 | Location directory | dummy | ✅ | — |
| FR-07 | Matching and deduplication | — | ✅ rule-based | — |
| FR-08 | Association lifecycle | — | ✅ | — |
| FR-09 | Business verification | — | — | ✅ |
| FR-10 | Page-to-location link | — | — | ✅ both creation orders |
| FR-11 | Business wall | — | — | ✅ (+ star rating) |
| FR-12 | Wall-specific hiding | — | — | ✅ |
| FR-13 | Reporting and moderation | ➡️ (S1-US06 moved) | ✅ dispute | ✅ |
| FR-14 | Search | — | ✅ Locations | posts + Locations |
| FR-15 | Auditability | — | ✅ associations | ✅ verification, hiding, moderation |

### 7.2 Exit gates between sprints

| Transition | Gate |
|---|---|
| Sprint 1 → 2 | ✅ A post exists without Location or page; contract stable. (Project under Git: deviated, see §8.3.) |
| Sprint 2 → 3 | ✅ (2026-11-15) A post can be confirmed, disputed or left unresolved, with evidence; real users and ownership checks. |
| Sprint 3 → MVP | Post → Location → page → wall works end to end with permissions and audit. |

### 7.3 Service growth

| Sprint | Gateway routes | Services | Databases |
|---|---|---|---|
| 1 | posts, dummy-locations | Community | `tounsiguide_community` |
| 2 | + auth, locations, associations | + Identity, + Location & Matching | + `tounsiguide_identity`, + `tounsiguide_location` |
| 3 | + business-pages, reports, modules | + Business | + `tounsiguide_business` (tables `likes` and `page_rating` added 2026-11-21) |

---

## 8. Sprint 1 and Sprint 2 close-out (2026-11-15)

Audit of every Sprint 1 and Sprint 2 item against the working copy (`Projet d'integration\TOUNSIguide`), with the
evidence used. Summary, demo script and limitations: [`05_Sprint_2_Closeout.md`](05_Sprint_2_Closeout.md).

**Result: 61 items — 57 Done, 2 Deviated (Git/CI), 2 Moved to Sprint 3 (reporting), 0 Partly or Missing.**
Items marked *(today)* were Partly in the morning and were completed on 2026-11-15.

Test counts on 2026-11-15: community 111, location 131, gateway 31, identity 10, Angular 55 — all green; `ng build` OK.

### 8.1 Sprint 1

| ID | Status | Evidence / note |
|---|---|---|
| S1-US01 Browse the feed | ✅ Done | `GET /api/v1/posts` (paged since S2-B04); empty state in `feed.page.html`. |
| S1-US02 Publish without a place | ✅ Done | `locationId = null` accepted; live 2026-11-15 (post 59013). |
| S1-US03 Read a post and its comments | ✅ Done | `/posts/:id` page; `GET /posts/{id}`, `GET /posts/{id}/comments`. |
| S1-US04 Comment | ✅ Done | Nested routes; 404 `RESOURCE_NOT_FOUND` on a missing post (live). |
| S1-US05 Edit / delete own post | ✅ Done | Ownership enforced since S2 (`OwnershipSecurityTest`). Delete is now a **soft delete** (S2-B04): comments kept. |
| S1-US06 Report content | ➡️ Moved to Sprint 3 → ✅ delivered 2026-11-15 | Documented in §4.2, §4.4, technical report §8; delivered by S3-US07/08 (S3-B07, S3-F04, see §6.4). |
| S1-US07 Tag with a demo place | ✅ Done → retired | Replaced by the Location directory (S2-B09); ids 1–3 kept. |
| S1-B01 Post CRUD | ✅ Done | `post` package, `PostServiceTest`, `PostControllerTest`. |
| S1-B02 Comment CRUD | ✅ Done | `comment` package; cascade replaced by soft delete. |
| S1-B03 Dummy catalog | ✅ Done → retired | `/api/v1/dummy-locations` answers 404 since S2-B09 (live). |
| S1-B04 Common error format | ✅ Done | `GlobalExceptionHandler`; since 2026-11-15 also `400 BAD_REQUEST` for malformed JSON and non-numeric ids, no stack trace (live). |
| S1-B05 Gateway routes, CORS, health | ✅ Done | `RouteOrderTest`, `CorsConfigTest`; health UP (live). |
| S1-F01 Angular app with routing | ✅ Done | `app.routes.ts`. |
| S1-F02 API services per resource | ✅ Done | `core/*-api.service.ts`; no `HttpClient` in pages or shared components. |
| S1-F03 Post form, comments, states | ✅ Done | Loading skeletons, error banners with retry, empty states on feed, post, admin pages. |
| S1-T01 Unit tests | ✅ Done | Now 283 backend tests in four services. |
| S1-D01 API contract, frontend rules | ✅ Done | `docs/api/*`, milestone document (update note 2026-11-15). |
| Frontend rules 1–10 (milestone §3) | ✅ Done | Gateway only (`environment.apiBaseUrl`), `HttpClient`, API models separate, backend owns ids/authors/dates, common error format read by `toUiError`, no business logic duplicated (limits mirror the DTOs). |
| Audit A5 — content limits | ✅ Done *(today)* | Counters « n / 2000 » and « n / 1000 », `maxlength`, submit disabled over the limit. |

**Sprint 1 carry-over (§4.4)**

| Item | Status | Evidence / note |
|---|---|---|
| Put the project under Git | ⚠️ Deviated | Team decision: the work folder is the main version; no repository sync. |
| Angular unit tests | ✅ Done | 55 specs (`ng test`). |
| Gateway route and "service down" tests | ✅ Done | `RouteOrderTest`, `ServiceDownTest` (503 `SERVICE_UNAVAILABLE`). |
| Reporting (S1-US06) | ➡️ Moved to Sprint 3 | As planned. |

### 8.2 Sprint 2

| ID | Status | Evidence / note |
|---|---|---|
| S2-US01 Account and login | ✅ Done | Identity `/api/v1/auth/register`, `/login`, `/refresh`, `/logout`; `AuthFlowTest` (validation, wrong password 401). |
| S2-US02 Only the author edits/deletes | ✅ Done | 403 from Community (`OwnershipSecurityTest`); UI hides buttons. |
| S2-US03 Search Locations | ✅ Done | `GET /api/v1/locations?query=` (name, alias, city); `LocationServiceTest`. |
| S2-US04 Suggest a place | ✅ Done | `POST /posts/{id}/associations` → `PROPOSED` + evidence. |
| S2-US05 Confirm / reject / clarify | ✅ Done | `/associations/{id}/confirm`, `/reject`, `/clarify` (author only); UI buttons « Confirmer », « Rejeter », « Demander une précision ». |
| S2-US06 Weak evidence stays unresolved | ✅ Done | Mentions only `PROPOSED`; feed « Lieu non résolu ». |
| S2-US07 Dispute | ✅ Done | `/associations/{id}/dispute` (note required, not the author) → `DISPUTED`. |
| S2-US08 Admin review + history | ✅ Done | `/admin/review`; `VALIDATE / FORCE / REMOVE` with reason; `/associations/{id}/history`. Live 2026-11-15. |
| S2-US09 Feed page by page | ✅ Done | `?page&size` (1–50), infinite scroll (`feed.page.spec.ts`). |
| S2-US10 Admin adds a Location (409) | ✅ Done | `POST /api/v1/locations`; `/admin/locations` page with French 409 (live). |
| S2-B01 Git, branch rules, CI | ⚠️ Deviated | No repository (team decision). `.github/workflows/ci.yml` prepared, inactive. |
| S2-B02 Identity Service | ✅ Done | BCrypt, JWT HS256, roles MEMBER/ADMIN, refresh rotation; port 8083. |
| S2-B03 JWT in Community, author from token, demo user removed | ✅ Done *(today)* | Gateway verifies JWT → `X-User-*`; `DEMO_AUTHOR_ID` constant removed; 4 legacy demo posts kept as data (Admin-only changes). |
| S2-B04 Soft delete + pagination | ✅ Done | `PublicationStatus`, `deletedAt/By`; page response; delete-confirm text and read-only deleted post in the UI *(today)*. |
| S2-B05 Location Service, aliases, search | ✅ Done | `location-service` (8082, `tounsiguide_location`). |
| S2-B06 Association + evidence model, transitions, audit | ✅ Done | `Association`, `AssociationEvidence`, `AssociationDecision`; `association-api.md`. |
| S2-B07 Rule-based matcher behind an interface | ✅ Done | `MatchingProvider` (de-duplication) + `AssociationAnalyzer` (`RuleBasedAssociationAnalyzer`, guarded fallback). |
| S2-B08 Location reads Community via REST, contract test | ✅ Done | `CommunityClient`; `CommunityContractTest` + `LocationContractTest` on `docs/api/contract-samples`. |
| S2-B09 Migrate dummy locations, retire `/dummy-locations` | ✅ Done | `DirectorySeeder` (ids 1–3), `AuthorClaimMigration`; old route 404. |
| S2-B10 Gateway routes, `Authorization`, configurable CORS | ✅ Done *(today)* | Routes in `application.properties`; `tounsiguide.cors.allowed-origin-patterns`; `CorsConfigTest`. |
| S2-F01 Login/register, token storage, interceptor, guards | ✅ Done | `auth.service.ts`, `auth.interceptor.ts`, `auth.guard.ts`; `login.page.spec.ts`. |
| S2-F02 Location search and picker | ✅ Done | `place-picker` (directory + map). |
| S2-F03 Suggest a place, evidence list, status badge | ✅ Done | Comment « Mentionner un lieu », `post-places` panel. |
| S2-F04 Author actions + dispute | ✅ Done | `post-places.component.ts` (+ spec). |
| S2-F05 Admin review queue | ✅ Done | `admin-review.page.*` (+ spec). |
| S2-T01 Angular tests for services and forms | ✅ Done | 55 specs incl. post/association/location services, login and post forms *(extended today)*. "Run in CI": see S2-B01. |
| S2-T02 Security tests 401/403 | ✅ Done *(today)* | Gateway `JwtAuthFilterTest`, Identity `AuthFlowTest`, Community `OwnershipSecurityTest`, `InternalTokenFilterTest`. |
| S2-T03 Contract tests, Gateway "service down" | ✅ Done | Contract samples + tests; `ServiceDownTest`. |
| A1–A8 | ✅ Done | See [`05_Sprint_2_Closeout.md` §2](05_Sprint_2_Closeout.md#2-acceptance-criteria-a1a8). |
| Business rule (§5.1) | ✅ Done | Mentions/suggestions only add evidence; one person can never dispute an author's tag through the score. |
| Review demo (§5.1) | ✅ Done | Rehearsed live 2026-11-15 including Admin review. |

### 8.3 Deviations and additions

| Planned | Actual | Reason |
|---|---|---|
| S2-B01 / DoD #7: Git, PR review, CI | Work folder = main version; CI file prepared, inactive | Team decision 2026-11-15 |
| §5.5 each service verifies the JWT | Gateway verifies; services require `X-Internal-Token` | Single token check; no direct calls with forged headers |
| §5.2 maps and geocoding out of scope | Map place picker (MapLibre + OpenFreeMap) and Photon geocoding delivered | Usable place choice; directory still works without the provider |
| Simple association lifecycle | Weighted-evidence score, decision history, analyzer plug-in, admin force | Explainability (FR-15) and a ready AI hook |
| Not planned | Photo/video upload on posts and comments | Added in Sprint 2 (`media` package) |
| Identity error format | `error` instead of `code` | Documented in `AUTH_CONTRACT.md` |

### 8.4 Moves to Sprint 3

Reporting/moderation and `RESTRICTED` (S1-US06), topic modules (UI placeholders only), Business Service, Flyway, automated E2E, CI activation if a repository is ever used, frontend clean-up from the 2026-11-15 review.

---

## 9. User story audit of 2026-11-22

Done after the full application test, on Zied's review notes 7–11. Full feature-by-feature mapping:
[`../5-reviews/stories-audit-2026-11-22/Stories_Coverage_Audit.md`](../5-reviews/stories-audit-2026-11-22/Stories_Coverage_Audit.md).

**(a) Role decision.** Stories use only the account role names of the code (§2b): Visitor, Member, Representative
(`BUSINESS_REP`), Admin (`ADMIN`). No separate moderation role exists: reports are decided by an Admin.
The old page-level wording became "official page representative" / "representatives of the page". S3-US04 was reworded as Zied asked:
*As an official page representative, I want to edit official page information so that I can keep the page accurate and up to date.*

**(b) Post ↔ official page link, checked in the code.** Both creation orders work (S3-US18 page first, S3-US19 post first)
because nothing is stored: the wall (`WallService` asks the Location Service for the `CONFIRMED` post ids at each load) and
the « Voir la page officielle » link (`OfficialPageLinkComponent`, `GET /business-pages/by-location/{id}`) are computed live.
Approval reuses the existing Location and gives 409 if it already has an active page. A dispute takes the post off the wall
until an Admin decides. Gap: the link is not shown on module pages and in search results (S3-F08, to do).

**(c) Modules.** Before 2026-11-22 only approve / reject / archive existed (re-approving was the only way to restore, and
archive used `window.confirm`). On 2026-11-22 create, edit, restore and permanent delete were added (S3-B12 / S3-F07).
Tests: `TopicModuleServiceTest` 22/22, `TopicModuleControllerTest` 8/8, Angular 135/135. Six unrelated community test errors
(`LocationCallsTokenTest`, `MediaUploadLimitTest`) come from local loopback networking on this PC.

**(d) Coverage check.** Every implemented feature of the code inventory now maps to a story; five stories were added for
features no story covered: S2-US19, S2-US20, S3-US31, S3-US32, S3-US33.

**(e) Evening of 2026-11-22: notes 1–3 built.** Precision requests, hidden trust scores and unresolved places are built in
the work folder and go live after restarting community and location. S3-US23…27 were rewritten to match what was built,
and S3-US34…37 added (author notified of the answer, replies to any comment, trust scores for Admins only, Admin filter of
places to verify). S3-B13 and S3-B14 are built.

**(f) Evening of 2026-11-22: notes 4–6 built and tested.** Profile pictures, page branding and representative shortcuts
are built; they go live after a Maven reload and a restart of identity, community and business (Flyway identity V2,
community V3, business V3). S3-US28…30 were rewritten to match what was built, and S3-US38…43 added (pictures next to every
author, own picture in the header, page banner / logo / colours shown everywhere, Admin customisation and figures,
representative dashboard « Mes pages », per-page management screen). Backlog S3-B15 is built, S3-B16 (media upload purposes)
and S3-B17 (public profiles and avatar endpoints) added. All corrections from the application test are now built; only
S3-F08 (official-page link on module pages and search) is still to do.
