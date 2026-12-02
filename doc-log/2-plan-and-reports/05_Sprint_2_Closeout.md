# TounsiGuide — Sprint 2 Close-out

**Date:** 2026-11-15  
**Scope checked:** Sprint 1 and Sprint 2 of [`02_Final_Sprint_Plan.md`](02_Final_Sprint_Plan.md) (stories, backlog, carry-over, acceptance criteria A1–A8, business rule, review demo), the Sprint 1 frontend rules ([`../milestones/Sprint_1_Integration_Milestone_and_Frontend_Rules.md`](../milestones/Sprint_1_Integration_Milestone_and_Frontend_Rules.md)) and the open items of [`04_Documentation_Audit.md`](04_Documentation_Audit.md).  
**Working copy:** `Projet d'integration\TOUNSIguide` (the team decided this folder is the main version; it is not synced to a Git repository — see the deviations).  
**Item-by-item audit:** [`02_Final_Sprint_Plan.md` §8](02_Final_Sprint_Plan.md#8-sprint-1-and-sprint-2-close-out-2026-11-15).

---

## 1. Verdict

**Sprint 2 goal met.** A post can be linked to a real Location through traceable evidence (suggestion, author confirmation, dispute, admin review with history), and every protected action requires a logged-in user whose rights are checked by the service that owns the resource. Unresolved posts stay in the feed.

| | Count |
|---|---:|
| Items audited (Sprint 1 + Sprint 2 + carry-over + A1–A8 + rules + audit A5) | 61 |
| Done | 57 |
| Deviated (deliberate, documented) | 2 — Git/CI (S2-B01 and the Sprint 1 carry-over "put the project under Git") |
| Moved to Sprint 3 (as planned) | 2 — Reporting (S1-US06 and its carry-over line) |
| Partly / Missing | **0** (five items were Partly this morning and were completed today, see §4) |

Test status on 2026-11-15:

| Suite | Result |
|---|---|
| community-service (`mvn test`) | 111 / 111 |
| location-service | 131 / 131 |
| api-gateway | 31 / 31 |
| identity-service | 10 / 10 |
| Angular (`ng test`, ChromeHeadless) | 55 / 55 |
| `ng build` | OK |

Live checks through the Gateway (8080) the same day: all Sprint 1 scenarios (A8) and the full Sprint 2 review demo, including the admin decisions, passed. The test posts were soft-deleted afterwards.

---

## 2. Acceptance criteria A1–A8

| # | Criterion | Status | Evidence |
|---|---|---|---|
| A1 | A logged-in member can create a post; the author shown is the real user. | ✅ | `POST /api/v1/posts` takes the author from the Gateway's `X-User-*` headers (`CurrentUser`); live: post 59013 created by "Sprint1 Check". Tests: `PostServiceTest.createPostUsesTheLoggedInUserAsAuthor`. |
| A2 | Another user cannot edit or delete that post (403). | ✅ | `OwnershipSecurityTest` (HTTP level: 401 without identity, 403 for another member, admin may delete but not edit); `PostServiceTest`, `CommentServiceTest`. |
| A3 | A suggestion creates a `PROPOSED` association with evidence; the post text is unchanged. | ✅ | `POST /api/v1/posts/{id}/associations` → `PROPOSED`, `MEMBER_SUGGESTION` evidence; the Location Service never writes to the Community Service. `AssociationServiceTest.memberSuggestionCreatesProposedAssociation`. |
| A4 | The author's confirmation changes the status to `CONFIRMED`, with actor and timestamp. | ✅ | `POST /associations/{id}/confirm` (author only, 403 otherwise); `decidedBy`, `decidedAt` and a history row. Live: score 87, history "PROPOSED → CONFIRMED · AUTHOR". |
| A5 | A post with no confirmed association stays visible in the feed as unresolved. | ✅ | Feed shows « Lieu non résolu » from `GET /associations/summary`; comments and mentions only create `PROPOSED`. `AssociationServiceTest`, `feed.page.spec.ts`. |
| A6 | A dispute changes the status and never deletes the post. | ✅ | `POST /associations/{id}/dispute` → `DISPUTED`; the post stays in the feed. Live demo step 6. |
| A7 | The system works with the AI provider disabled. | ✅ | `tounsiguide.analysis.provider=rule-based` (default); `GuardedAssociationAnalyzer` falls back to rule-based; `AssociationAnalyzerContractTest`, `AnalyzerSelectionTest`. |
| A8 | All Sprint 1 scenarios still pass. | ✅ | Live regression 2026-11-15: browse, publish without place, read, comment (404 on a missing post), edit, validation errors, unknown `locationId`, malformed JSON, soft delete, Gateway health. |

Business rule — *a comment never directly changes a post's place; only the author's confirmation or a reviewer's decision does*: ✅. Mentions and suggestions only add evidence or `PROPOSED` associations; the score can at most move a `CONFIRMED` association to `DISPUTED` (a person then decides). Since today, one person can never dispute an author's tag through the score (one competing signal per source).

---

## 3. Review demo script

**Before the review (5 min):**
1. Start MySQL, then identity (8083), community (8081), location (8082), gateway (8080) — all four must share the same `tounsiguide.security.internal-token` (default dev value is fine) — and `ng serve` (4200). In IntelliJ the **gateway does not hot-reload**: restart it after any gateway change.
2. Accounts: one admin (your own admin account, or the test account `smoke-admin@test.local` whose password is in the session scratchpad — delete it after the review), and three members created on `/register` just before the demo: **Sarra** (author), **Ali** (suggests), **Amira** (disputes). Use three browser profiles or private windows.

| # | Who | Action | What the reviewers see |
|---|---|---|---|
| 1 | Sarra | Log in (`/login`) | Top bar shows her name; "+" button appears. |
| 2 | Sarra | `/create-post`: write « Un super café avec terrasse, quelqu'un connaît le nom ? », no place, publish | Back on the feed, the post is first, « Lieu non résolu ». Counter « n / 2000 » under the text box. |
| 3 | Ali | Open the post, write a comment and use « Mentionner un lieu » → *Café Example*, publish | Comment shows the place tag; side panel « Lieu et vérification »: *Café Example* « Proposée », score 60, evidence « Suggestion d'un membre · Ali ». |
| 4 | Sarra | Same post, side panel: **Confirmer** | Status « Confirmé », confidence 87/100, evidence « Confirmée par l'auteur ». Feed card shows *Café Example · Confirmé*. |
| 5 | Amira | Same post: **Contester** with a reason | Badge « Contesté »; text « … est en cours d'examen. Un modérateur va vérifier les éléments et décider. » Score 72. |
| 6 | Admin | `/admin/review` → the disputed card | Post text, score meter, evidence list, French analysis (« pas cité dans le texte ; 1 suggestion d'un membre ; … »), history. |
| 7 | Admin | Write a reason, **Valider** | Card leaves the queue; on the post: « Validé par un administrateur » and « Solidité des éléments : 72 / 100 » (the evidence score, unchanged by the decision); history keeps every step. (Also available: **Forcer**, **Retirer**.) |
| 8 | Admin | `/admin/locations`: add « Café Démo », Tunis; add it again | 201 « … a été ajouté à l'annuaire (n° …) »; then the French 409 « Ce lieu existe déjà… ». |
| 9 | Sarra | Delete the post (author) | Confirmation « Elle disparaîtra du fil… »; post gone from the feed; admin still sees it with « Publication supprimée », read-only. |

Expected failure checks to show if asked: Ali cannot confirm (403); Sarra cannot dispute her own place (403, message); a member opening `/admin` lands on login or « réservée aux administrateurs »; a direct call to 8081 with a forged `X-User-Roles: ADMIN` gets 401 (internal token).

---

## 4. Completed today (were Partly)

| Item | What was missing | Done |
|---|---|---|
| Audit A5 / S1 rules | No length limit visible in the UI | Counters « n / 2000 » (post) and « n / 1000 » (comment, comment edit), `maxlength`, submit disabled over the limit (`post-form.component.spec.ts`, `post-detail.page.spec.ts`) |
| S2-B10 | CORS origins hard-coded | `tounsiguide.cors.allowed-origin-patterns` (env `CORS_ALLOWED_ORIGINS`), `CorsConfigTest` |
| S2-B03 | `DEMO_AUTHOR_ID` constant still in the Community Service | Constant removed; no code path writes as a demo user. The 4 legacy Sprint 1 posts by `demo-user-001` are **kept as data** (safest, reversible; only an admin can delete them). |
| S2-T02 | 403 on another user's post only tested at service level in Community | `OwnershipSecurityTest` (real controller + service + identity resolver) |
| S2-B04 (UI) | Delete confirmation said « définitive … tous ses commentaires »; an admin on a deleted post saw a usable comment form | New confirmation text; deleted post is read-only (no comment form, no edit/delete) — `post-detail.page.spec.ts` |
| S2-T01 | Few form specs | Specs for the login form, the post form, `LocationApiService` |
| S2-B01 | No CI file | `.github/workflows/ci.yml` prepared (4 services + Angular, MySQL service). **Not active**: there is no repository (deviation below). |

---

## 5. Deviations (deliberate)

| Planned | Actual | Why |
|---|---|---|
| S2-B01 Git monorepo, branch rules, CI; DoD #7 "merged through a reviewed PR" | The work folder is the main version; no sync to the team repository; CI workflow prepared but inactive | Team decision (2026-11-15). Risk: no history or review trail. Mitigation: dated backups, documented changes. |
| Integration map: "each service verifies the JWT locally" | The Gateway verifies the JWT and forwards `X-User-*`; services accept requests only with the shared `X-Internal-Token` | One place for token handling; services cannot be called directly with forged headers. See `AUTH_CONTRACT.md`. |
| Common error format everywhere | Identity Service sends `error` (Spring Security style) instead of `code`, `details: null` | Documented in `AUTH_CONTRACT.md`; the frontend reads both. |
| Out of scope: "maps and geocoding" | MapLibre place picker with OpenFreeMap tiles and Photon geocoding (`/locations/search`, `/reverse`, `/resolve`) | Delivered early to make place choice usable; the directory still works when the provider is down. |
| Association model: simple lifecycle | Confidence score from weighted evidence, decision history, pluggable `AssociationAnalyzer` (rule-based), admin force | Needed to explain *why* a post belongs to a place (FR-15) and to plug the AI later without changes. |

---

## 6. Known limitations

- Schema managed by `ddl-auto=update` (Flyway planned in Sprint 3, S3-B09); MySQL `root` without password; dev default internal token and JWT secret (set `INTERNAL_TOKEN`, `JWT_SECRET` outside a laptop).
- No restore endpoint for a soft-deleted post. Media of a deleted post answer 404 even to an admin.
- "Validé par un administrateur" is inferred in the UI (confirmed by someone other than the author); the feed summary only says "Confirmé".
- Analyses written before 2026-11-15 keep English reasoning until their next run; system notes are translated on display.
- Video-first display in the gallery while `mediaIds` keeps the pick order.
- Map tiles (OpenFreeMap) and geocoding (Photon) need Internet.
- Frontend leftovers from the redesign (see [`../frontend-review-2026-11-15/FRONTEND_REVIEW.md`](../frontend-review-2026-11-15/FRONTEND_REVIEW.md)): numbered steps 01/02/03 still shown, quick-create "+" accessibility and overlap, admin tabs overflowing on phone, dead `location-map` component.
- A Location literally named « Lieu choisi sur la carte » (n° 21) exists from an unnamed map pick.
- PDFs in `docs/exports/` regenerated on 2026-11-15 from the current Markdown (the three sprint PDFs, 01–05, the milestone rules and the technical foundation report; the old versions are in `exports/_old_2026-11-05/`). The learning guides (EN/FR) and the Official Sprint Report FR were left as they were: their Markdown has not changed since their PDFs were made. The Markdown files stay authoritative.

---

## 7. Carry-over to Sprint 3

| Item | Origin |
|---|---|
| Reporting and moderation decisions, publication status `RESTRICTED` | S1-US06, S3-US07/08, S3-B07 (the enum comment is already in place) |
| Topic modules (propose, approve, browse; module on posts) | FR-05, S3-US09, S3-B08 — the UI placeholders exist |
| Business Service, verification, walls, wall-only hiding | S3 core |
| Versioned migrations (Flyway) | S3-B09 |
| Automated end-to-end scenario | S3-T01 (today's demo scripts are a starting point) |
| Activate CI if the team ever pushes the folder to a repository | S2-B01 deviation |
| Frontend cleanup from the 2026-11-15 review | §6 above |
| Optional: restore of a soft-deleted post; admin-decision info in `/associations/summary` | Sprint 2 follow-ups |
