# TounsiGuide: user story coverage audit (2026-11-22)

Every line of [`code-inventory.md`](code-inventory.md) mapped to the user story (or, for pure infrastructure, the
technical backlog item) that covers it. Stories are those of `1-sprints/source/build.mjs` and
`2-plan-and-reports/02_Final_Sprint_Plan.md` as of 2026-11-22. Roles: only **Visitor, Member, Representative, Admin**
(see §2b of the sprint plan).

Status: ✅ done · ⏳ built, live after the restarts named in the sprint documents · 🟡 partly done · 🛠️ in progress · ○ not started.

## 1. Identity Service

| Feature (code inventory) | Covered by |
|---|---|
| Register | S2-US01 |
| Login | S2-US01 |
| Refresh the access token | S2-US13 |
| Logout (revokes the refresh token) | S2-US13 |
| Current profile, `/account` page | S2-US14 |
| Minimal profile of one user (id + name) [no UI] | S2-B02 (technical, service-to-service use) |
| Public names and pictures of up to 100 accounts (`/users/public`, no login) | S3-US38 ⏳ (S3-B17) |
| Set / remove my profile picture (`/users/me/avatar`) | S3-US30, S3-US39 ⏳ (S3-B17) |
| Admin: list accounts | S2-US15 |
| Admin: replace an account's roles | S2-US15 |
| Grant BUSINESS_REP after a page approval (internal) | S3-US02, S3-B06 |
| Admin account bootstrap at startup | S2-B02 (technical) |
| Profile edit (name, e-mail, password: no backend); `/settings` has the Profil tab (picture) | S3-US30 ⏳ for the picture; name / password edit — open gap |

## 2. Community Service

| Feature (code inventory) | Covered by |
|---|---|
| Feed, newest first, paged | S1-US01, S2-US09 |
| Feed of one module | S3-US31 |
| Post search (`?q=`) | S3-US10 |
| One post (restricted: author + Admin only) | S1-US03, S3-US08 |
| Several published posts (`/posts/batch`, walls) | S3-B04 (technical), S3-US05 |
| Create a post (text, optional place, media, module) | S1-US02, S2-US11, S3-US13 (module selectable) |
| Edit a post | S1-US05, S2-US02 |
| Delete a post (soft delete) | S1-US05, S2-US02 |
| Comments of a post | S1-US03 |
| One comment [no UI] | S1-B02 (technical) |
| Add / edit / delete a comment | S1-US04, S2-US02 |
| Comment replies (threads) | S3-US35 ⏳, S3-US23, S3-US24 ⏳ |
| Precision request stored as a reply + notification | S3-US23, S3-US24, S3-US34 ⏳ (S3-B13) |
| Likes on posts: summaries | S3-US11 |
| Like / unlike a post | S3-US11 |
| Likes on comments | S3-US11 |
| Media upload | S2-US11 |
| Media metadata / file | S2-US11 |
| Cleanup of orphan media | S2-US11 |
| Report a post or a comment | S3-US07 (S1-US06 moved) |
| Report queue (Admin) | S3-US08 |
| Restricted contents list | S3-US08 |
| Dismiss the reports of a content | S3-US08 |
| Restrict a content platform-wide | S3-US08 |
| Restore a restricted content | S3-US08 |
| Decision history of a reported content [no UI] | S3-US22 🟡 |
| Restricted status shown to the author | S3-US08 |
| Modules: public list with post counts | S3-US31 |
| Module page (Admin also sees non-approved) | S3-US31, S3-US13 |
| My module proposals | S3-US09 |
| Propose a module | S3-US09 |
| Admin module queue by status | S3-US13 |
| Approve / reject (reason required) | S3-US13 |
| Archive (in-page confirmation) | S3-US16 |
| Create a module directly | S3-US14 |
| Edit name / description / icon | S3-US15 |
| Restore an archived module | S3-US16 |
| Permanently delete a non-approved module | S3-US17 |
| Notifications: list, unread count, mark read (bell) | S3-US25 ⏳, S3-US23, S3-US34 ⏳ |
| Change ping to the Location Service on post create / edit | S2-US20 (re-analysis), S2-B08 (technical) |

## 3. Location & Matching Service

| Feature (code inventory) | Covered by |
|---|---|
| Directory search (name, alias, city) / by ids | S2-US03 |
| One Location | S2-US03 |
| Place picker search (directory, then Photon) | S2-US12 |
| Reverse geocoding (map click) | S2-US12 |
| Resolve a picked place | S2-US12 |
| Admin: add a Location (list with « à vérifier » filter) | S2-US10, S3-US37 ⏳ |
| Admin: add an alias to a Location [no UI] | S2-US18 🟡 |
| Admin: edit or delete a Location (none) | — not built, no story (see open gaps) |
| Map display (post detail, picker) | S2-US19, S2-US12 |
| Directory seed | S2-B09 (technical) |
| Associations of a post (evidence, history) | S2-US16; score hidden from the public → S3-US26 ⏳; scores for Admins → S3-US36 ⏳ |
| Summary for many posts (feed badge) | S2-US06; « Non résolu · À vérifier » → S3-US27 ⏳ |
| Suggest a place for a post | S2-US04 |
| Confirm / reject / ask for precision | S2-US05 (thread form: S3-US23, S3-US24, S3-US34 ⏳) |
| Dispute a confirmed place | S2-US07 |
| Automatic analysis (mentions, author claim, scoring) | S2-US20, S2-US06 |
| Admin review queue (with trust scores and « à vérifier » badge) | S2-US08, S3-US36, S3-US37 ⏳ |
| One association / its decision history | S2-US08, S2-US16 |
| Admin decision VALIDATE / REMOVE / FORCE | S2-US08, S2-US17 |
| Admin sets the place of a post directly [no UI] | S2-US17 🟡 |
| Admin re-runs the analysis [no UI] | S2-US17 🟡 |
| Post ids CONFIRMED for a Location (walls) | S3-US05, S3-US18, S3-US19 (S3-B04) |
| Post change ping (internal) | S2-US20, S2-B08 (technical) |

## 4. Business Service

| Feature (code inventory) | Covered by |
|---|---|
| Ask for the page of an existing Location | S3-US01, S3-US03 |
| My requests | S3-US01 |
| One request [no UI] | S3-B02 (technical) |
| Admin queue | S3-US02 |
| Approve (page on existing Location, requester becomes representative, BUSINESS_REP) | S3-US02, S3-US03, S3-US19 |
| Reject (reason required) | S3-US02 |
| Public list of verified pages (search, rating) | S3-US32, S3-US10, S3-US12 |
| One page | S3-US05, S3-US04 |
| Page of a Location (« Voir la page officielle ») | S3-US18, S3-US19, S3-US20 🟡 |
| Edit official information | S3-US04 |
| Wall (live, older posts included) | S3-US05, S3-US18, S3-US19 |
| Hide / unhide a post on this wall | S3-US06 |
| Wall history | S3-US21 |
| Audit trail of requests, approvals, edits, hides | S3-US21, S3-US02 (FR-15) |
| Rating summary | S3-US12 |
| Rate 1–5 / remove my rating | S3-US12 |
| Add an editor representative, transfer or close a page (none) | — not built, no story (see open gaps) |

## 5. API Gateway and infrastructure

| Feature (code inventory) | Covered by |
|---|---|
| JWT check, `X-User-*` headers, public `GET` rule | S2-B10, S2-T02 |
| CORS | S1-B05, S2-B10 |
| 503 JSON when a service is down | S2-T03 |
| One route per service path | S1-B05, S2-B10 |
| Versioned schemas (Flyway) | S3-B09 |
| Contract tests Community ↔ Location | S2-B08, S2-T03 |

## 6. Angular pages without their own backend

| Route | Covered by |
|---|---|
| `/` DiscoverPage (landing) | S1-F01, S1-US01 (leads to the feed), S3-US31 (leads to modules) |
| `/settings` (« Paramètres », Profil tab with the picture; other tabs placeholders) | S3-US30 ⏳, S2-US14 — open gap for the other tabs |
| `/forbidden` | S2-F01 (route guard) |
| `**` NotFoundPage | S1-F01 |
| `/admin` layout + overview counters | S3-US33 |

## 7. Added on the evening of 2026-11-22 (notes 4–6: pictures, branding, representative tools)

| Feature (new code) | Covered by |
|---|---|
| Upload of a profile picture / page images (`POST /api/v1/media?purpose=AVATAR, PAGE_LOGO, PAGE_COVER, PAGE_BACKGROUND`; images only, 5 MB, never purged) | S3-US30, S3-US29 ⏳ (S3-B16) |
| Author pictures on posts, comments, walls, search, Admin lists (looked up by account id, initials as fallback) | S3-US38 ⏳ (S3-B17) |
| Own picture in the header and on `/account`, « Changer la photo » | S3-US39 ⏳ |
| Page branding: logo, cover banner, background, theme colour, slogan, live preview, recorded in the page history | S3-US29 ⏳ |
| Branding shown on the page, page list, official-page links and search | S3-US40 ⏳ |
| `/my-pages` (« Mes pages ») with key figures, header and account entries, per-page buttons | S3-US28, S3-US42 ⏳ |
| `/pages/:id/manage` (Aperçu, Informations, Image de marque, Publications, Historique), « Gérer cette page » | S3-US43 ⏳ |
| Page key figures (rating, visible / hidden wall posts, last update) | S3-US42, S3-US41 ⏳ |
| Admin customisation of any page, figures and history | S3-US41 ⏳ |

## Stories added by the coverage check

| ID | Story | Status |
|---|---|---|
| S2-US19 | As a visitor, I want to see the place of a post on a map. | ✅ Done |
| S2-US20 | As a member, I want the places I mention in my post to be detected and suggested automatically. | ✅ Done |
| S3-US31 | As a visitor, I want to browse the topic modules and read the posts of one module. | ✅ Done |
| S3-US32 | As a visitor, I want to browse and search the verified official pages. | ✅ Done |
| S3-US33 | As an Admin, I want an overview of what waits for my decision. | ✅ Done |

Added on the evening of 2026-11-22 with notes 1–3 (built, live after the restart):

| ID | Story | Status |
|---|---|---|
| S3-US34 | As a member who wrote the post, I want to be notified when the suggestor answers my precision request. | ⏳ Built |
| S3-US35 | As a member, I want to reply to any comment and see replies nested under it. | ⏳ Built |
| S3-US36 | As an Admin, I want to keep seeing trust scores in the review queue. | ⏳ Built |
| S3-US37 | As an Admin, I want to spot and filter unresolved places in the Admin pages. | ⏳ Built |

Added with notes 4–6 (built, live after a Maven reload and a restart of identity, community and business):

| ID | Story | Status |
|---|---|---|
| S3-US38 | As a visitor, I want to see each author's picture next to their posts, comments, wall posts, search results and Admin lists. | ⏳ Built |
| S3-US39 | As a member, I want my picture in the header and on my account page, with a « Changer la photo » link. | ⏳ Built |
| S3-US40 | As a visitor, I want to see a page's banner, logo, slogan and colours on the page, and its logo in the page list, official-page links and search. | ⏳ Built |
| S3-US41 | As an Admin, I want to customise any official page and see its key figures and history. | ⏳ Built |
| S3-US42 | As an official page representative, I want a dashboard (« Mes pages ») listing my pages with their key figures. | ⏳ Built |
| S3-US43 | As an official page representative, I want a management screen per page with tabs Aperçu, Informations, Image de marque, Publications (hidden posts included, hide / unhide) and Historique, each with its own link. | ⏳ Built |

S3-US28…30 were rewritten to match what was built (« Mes pages » buttons, branding with live preview, picture in
« Paramètres > Profil »).

S3-US23…27 were rewritten to match what was built (notification to the suggestor, « Répondre à la demande », bell,
no raw percentages, « Non résolu · À vérifier »).

Also reworded for the single role vocabulary: S1-US05 "As an author" → "As a member … my own post"; S2-US06 "As the
platform" → "As a visitor".

## Contradictions and duplicates fixed

| Story / place | Before | After |
|---|---|---|
| S3-US04 | "As a page member" | "As an official page representative, I want to edit official page information so that I can keep the page accurate and up to date." |
| S3-US08 | "As a moderator" | "As an Admin" (no Moderator role exists; `moderatrice@` is an Admin account) |
| S3-US01 | Requester called "representative" before approval | "As a member who runs a business"; becomes Representative only on approval |
| S3-US07 | "As a user or representative" | "As a member" (a Representative is a member) |
| S3-US09 | One story for two roles (propose + approve) | Split: S3-US09 propose (Member), S3-US13 decide (Admin) |
| S3-US12 | "page members cannot rate" | "the representatives of the page cannot rate it" |
| Sprint 2 | "reviewer" (decision, UI) | "Admin" |
| Sprint 3 scope | "Page members and BUSINESS_REP role" | "Official page representatives (account role Representative, `BUSINESS_REP`)" |
| Sprint 3 scope | "Real-time notifications" out of scope, yet notifications being built | Real-time (push) notifications stay out of scope; in-app notifications are S3-US25 |

## Open gaps

| Item | What is missing |
|---|---|
| S2-US17 | Separate force-set and rescan endpoints have no screen |
| S2-US18 | Add an alias to an existing Location: backend only |
| S3-US20 | « Voir la page officielle » not on module pages and search results (S3-F08) |
| S3-US22 | Report decision history: backend only |
| `/settings` | Profil tab works (picture, S3-US30); name / e-mail / password edit and the Sécurité and Notifications tabs are still placeholders with no backend |
| S3-US23…27, S3-US34…37 | Built 2026-11-22; live only after restarting community and location |
| S3-US28…30, S3-US38…43 | Built 2026-11-22; live only after a Maven reload and a restart of identity, community and business |
| Not built, no story yet | Location edit / delete; adding another representative to a page, transfer or close a page |
