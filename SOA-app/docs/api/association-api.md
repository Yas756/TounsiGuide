# Association API Contract (Location & Matching Service), Sprint 2

**Called through:** the API Gateway, `http://localhost:8080` (the service listens on `8082`)  
**Owner:** `backend/location-service`, database `tounsiguide_location`  
**Authentication:** JWT checked by the Gateway, caller passed as `X-User-Id`, `X-User-Name`, `X-User-Roles`. Reading is public, writing needs a login, review needs `ADMIN`.  
**Internal token (2026-11-15):** the service refuses (`401`) any request without the shared `X-Internal-Token`, including
`/internal/posts/{postId}/changed`; the Gateway and the Community Service send it, and this service sends it when it
reads the Community Service. See `backend/identity-service/AUTH_CONTRACT.md`.  
**Status:** implemented in Sprint 2 (2026-11-09). Choices made where this contract was silent are listed in section 11.

## 1. The idea

An association is a **claim** that a post belongs to a Location. It is not a true/false link: it carries a **confidence score (0 to 100)** that answers one question:

> How likely is it that this post genuinely belongs to this Location?

Every signal (the author's tag, a member's suggestion, a comment that names a place, a dispute, a rule-based or AI analysis) is stored as **evidence** with a weight, and the score is recomputed from the evidence. The system never decides on its own when the claim is challenged: an **administrator** makes the final decision, with the score, the evidence and the reasoning in front of them.

Rules kept from the sprint plan:

- The post text is never changed by anything in this service.
- A post with no confirmed association stays in the feed as "unresolved" (S2-US06, A5).
- A dispute never deletes a post (A6).
- Everything works with the AI provider turned off (A7).
- Post ≠ Location ≠ association (DoD 8). The association lives here, not in the Community Service.

## 2. Model

### Association

| Field | Type | Notes |
|---|---|---|
| `id` | number | |
| `postId` | number | Post in the Community Service (no foreign key across services) |
| `locationId` | number | Location in this service |
| `origin` | `AUTHOR` \| `MEMBER` \| `MENTION` \| `ADMIN` | Who first made the claim: the author's tag, a member's suggestion, a place detected in the text, or an admin |
| `status` | `PROPOSED` \| `CONFIRMED` \| `DISPUTED` \| `REJECTED` | See section 4 |
| `score` | number 0 to 100 | Recomputed after every new piece of evidence |
| `forced` | boolean | `true` after an admin forced it: new evidence is still recorded but no longer changes the status |
| `analysis` | object \| null | Latest output of the `MatchingProvider` (section 5) |
| `createdBy`, `createdAt` | | |
| `decidedBy`, `decidedAt`, `decisionReason` | | Last status change by a person |

One row per (`postId`, `locationId`). A second suggestion of the same place adds evidence to the existing association.  
**At most one association per post is `CONFIRMED` at a time.**

### Evidence (append-only)

| Field | Notes |
|---|---|
| `id`, `associationId` | |
| `type` | see the weights table below |
| `direction` | `SUPPORT` or `OPPOSE` |
| `weight` | taken from configuration when the evidence is created, so old scores can be explained later |
| `actorId`, `actorName` | `null` for evidence created by the system |
| `commentId` | when the evidence comes from a comment |
| `note` | free text, at most 500 characters |
| `createdAt` | |

### Decision history (append-only)

`associationId`, `fromStatus`, `toStatus`, `actorId`, `actorRole`, `reason`, `createdAt`. Covers FR-15 (auditability).

## 3. Confidence score

Sprint 2 computes the score with this formula (the analyzer of section 5 adds evidence, it does not replace the formula):

```text
score = 100 × S / (S + O + P)
  S = sum of SUPPORT weights
  O = sum of OPPOSE weights
  P = prior: 0 for an AUTHOR association, 2 for every other origin
```

Default weights (all in `application.properties`, the values are a starting point):

| Evidence type | Direction | Weight | Example |
|---|---|---:|---|
| `AUTHOR_TAG` | support | 10 | The author picked this place when publishing |
| `AUTHOR_CONFIRMED` | support | 10 | The author confirmed a member's suggestion |
| `PAGE_MENTION` | support | 6 | `@Café Roma` linked to a business page (Sprint 3) |
| `MEMBER_SUGGESTION` | support | 3 | A member used "Suggest a place" |
| `TEXT_MENTION` | support | 2 | A comment says "this was at Café Roma" |
| `COMPETING_CLAIM` | oppose | 2 | Evidence for another place on the same post, **once per source** (one comment, one member, or the post text) |
| `MEMBER_DISPUTE` | oppose | 3 | A member disputes the association |
| `BUSINESS_DISPUTE` | oppose | 10 | The business page manager disputes it (Sprint 3) |

What this gives:

| Situation | Score |
|---|---:|
| Author tag only | 100 |
| Author tag + business manager dispute | 50 |
| Author tag + one member dispute | 77 |
| No author tag, one text mention | 50 |
| No author tag, two comments name the same place | 67 |
| No author tag, two members suggest the same place | 75 |
| No author tag, a page mention | 75 |
| Author tag + one comment naming another place (even a name matching several places) | 83 (stays `CONFIRMED`) |
| Author tag + that same comment + a suggestion made from it | 83 (stays `CONFIRMED`) |
| Author tag + one member suggesting two other places | 83 (stays `CONFIRMED`) |
| Author tag + two independent members (or two comments) for other places | 71 → system `DISPUTED` |

> **Softer dispute rule (2026-11-15).** Before, `COMPETING_CLAIM` was added once per competing association, so one
> comment whose words matched two places ("Medina" → "Medina Restaurant" and "Médina de Tunis") already gave
> 10 / (10 + 2 + 2) = 71 and disputed the author's tag; a suggestion from that comment then gave 63. Now a source
> (one comment, one member, or the post text) adds at most one `COMPETING_CLAIM` to each other association: a single
> person can never dispute an author's tag through the score (83), two independent sources still can (71), and an
> explicit member or business dispute (section 4) works as before. Weights and the threshold (75) are unchanged.
> Evidence recorded before this date keeps its old competing claims.

## 4. Lifecycle

```text
                author tag                     dispute, or score < threshold
  (none) ─────────────────────▶ CONFIRMED ───────────────────────────────▶ DISPUTED
     │                             ▲  ▲                                       │
     │ suggestion / mention        │  │ admin VALIDATE or FORCE               │
     ▼                             │  └───────────────────────────────────────┤
  PROPOSED ──── author confirms ───┘                                          │
     │          or admin VALIDATE/FORCE                                       │
     └──── author rejects / admin REMOVE ──▶ REJECTED ◀── admin REMOVE ───────┘
```

| From | To | Who | Rule |
|---|---|---|---|
| none | `CONFIRMED` | author (by tagging the post) | Score 100, no analysis needed |
| none | `PROPOSED` | member suggestion, or a mention found in a comment | |
| `PROPOSED` | `CONFIRMED` | post author, or admin | Adds `AUTHOR_CONFIRMED` evidence |
| `PROPOSED` | `REJECTED` | post author, or admin | |
| `PROPOSED` | `PROPOSED` | post author ("clarify") | Logs a question, no status change |
| `CONFIRMED` | `DISPUTED` | any member (explicit dispute), or the system when the score falls below `tounsiguide.association.dispute-threshold` (default 75) | Starts an analysis (section 5). Skipped while `forced` |
| `DISPUTED` / `PROPOSED` | `CONFIRMED` | admin `VALIDATE` | |
| `DISPUTED` / `PROPOSED` | `CONFIRMED` + `forced` | admin `FORCE` | Kept even if signals disagree |
| any | `REJECTED` | admin `REMOVE` | |

Confirming an association while another one of the same post is `CONFIRMED` moves the old one to `REJECTED` in the same transaction.  
The author cannot dispute or reopen their own confirmed claim: to change it they edit the post's place.

## 5. Matching and AI

The analysis is never a button. It runs automatically, in the background, when

- a post or a comment is created or edited (looks for place mentions),
- an association becomes `DISPUTED`,
- an admin asks for a rescan.

### 5.1 The plug-in point: `AssociationAnalyzer`

Adding the AI later must mean **writing one class and changing one property**, nothing else. So the whole analysis goes through one interface in `location-service` (package `matching.analysis`):

```java
public interface AssociationAnalyzer {
    String name();                                   // "rule-based", "ai", ...
    AnalysisResult analyse(AnalysisContext context);
}
```

`AnalysisContext` is built by the service and already holds **everything an AI could need**, so the AI module never calls another service or the database:

| Field | Content |
|---|---|
| `post` | id, text, author id and name, created date, `locationId` claimed by the author, image URLs and metadata (empty list until posts have images) |
| `comments` | id, text, author, date |
| `associations` | every association of the post with its status, score and evidence |
| `candidateLocations` | directory Locations whose name or alias appears in the text, plus the claimed and suggested ones (name, aliases, city, coordinates, category) |
| `previousAssociations` | for the same author and for the same Locations: past confirmed or rejected associations (history signal) |
| `businessPages` | page info for the candidate Locations (empty until Sprint 3) |
| `trigger` | `POST_CHANGED`, `COMMENT_CHANGED`, `DISPUTED`, `RESCAN` |

`AnalysisResult` is what every analyzer returns:

```java
record AnalysisResult(
    String provider,                 // "rule-based"
    String providerVersion,          // model or rules version, kept for audit
    List<LocationVerdict> verdicts,  // one per Location considered
    String reasoning) {}             // explanation shown to the admin

record LocationVerdict(
    long locationId,
    int supportScore,                // 0..100
    int opposeScore,                 // 0..100
    List<FoundMention> mentions,     // text found, comment id, mention type
    String reasoning) {}
```

What the service does with the result is the same whatever the analyzer:

1. Each `FoundMention` becomes `TEXT_MENTION` (or `PAGE_MENTION`) evidence, and a new `PROPOSED` association if the place had none.
2. The verdict is stored on the association as `analysis` (JSON, with provider and version) and shown to the admin.
3. The analyzer's verdict **never changes a status by itself** and never overrides the evidence formula. Only people decide.

Example of a stored `analysis`:

```json
{
  "provider": "rule-based",
  "providerVersion": "rules-1",
  "supportScore": 62,
  "opposeScore": 38,
  "reasoning": "Two comments name 'Café Roma'; the author tagged 'Café Rome' 300 m away.",
  "mentions": [ { "text": "Café Roma", "commentId": 88, "type": "TEXT_MENTION" } ],
  "analysedAt": "2026-11-09T14:00:00Z"
}
```

### 5.2 Selection and safety

| Property | Default | Meaning |
|---|---|---|
| `tounsiguide.analysis.provider` | `rule-based` | Which `AssociationAnalyzer` bean is used (`@ConditionalOnProperty`) |
| `tounsiguide.analysis.timeout` | `20s` | An AI call longer than this is abandoned |
| `tounsiguide.analysis.fallback` | `rule-based` | Used when the selected analyzer throws, times out or is turned off |

- The analysis runs asynchronously (`@Async`), so publishing and commenting never wait for it.
- If the AI fails, the fallback answers and the result says which provider produced it (A7).
- A contract test (`AssociationAnalyzerContractTest`) is written once and run against every implementation: same context in, valid result out (scores 0 to 100, known Location ids only, reasoning not empty). The AI module passes it before being switched on.

### 5.3 Adding the AI later, step by step

1. Create `AiAssociationAnalyzer implements AssociationAnalyzer` (it can call any external model; the context is already complete).
2. Annotate it `@ConditionalOnProperty(name = "tounsiguide.analysis.provider", havingValue = "ai")`.
3. Run the analyzer contract test.
4. Set `tounsiguide.analysis.provider=ai`.

No change to the endpoints, the database, the frontend or any other service.

### 5.4 Sprint 2 implementation

`RuleBasedAssociationAnalyzer` reads the post and comment text, finds names and aliases of directory Locations with the existing `TextNormalizer`, and returns verdicts computed with the score formula of section 3. `reasoning` is a generated sentence listing the evidence. The existing `MatchingProvider` (place de-duplication for `resolve` and search) is unchanged.

> **Updated 2026-11-15 (review demo fixes).**
> - **Generic words.** A name or alias that is only a generic word (`MentionFinder.GENERIC_WORDS`: médina, souk, plage,
>   café, restaurant, hôtel, parc, musée, mosquée, port, lac, village, marché, centre, avenue, résidence — normalized,
>   with or without an article such as "la") never creates a mention on its own: "près de la médina" no longer proposes
>   "Médina de Tunis" (whose alias is "Medina"), but "la Médina de Tunis" or "Medina Restaurant" still count. This lives
>   in the rule-based `MentionFinder` only; the candidate list given to other analyzers (the future AI) is unchanged.
> - **French texts.** Everything shown to people is now French: analysis `reasoning` / `overallReasoning`
>   (e.g. « « Café Example » : pas cité dans le texte ; 1 suggestion d'un membre ; 1 confirmation de l'auteur ;
>   1 contestation d'un membre (soutien 65/100). »), system evidence notes (« Lieu cité : « X » », « Soutien à « X » sur la
>   même publication ») and decision reasons (« Lieu choisi par l'auteur », « L'auteur a changé de lieu », « Score tombé à 71,
>   sous le seuil de contestation 75 »…). Codes and enums (`TEXT_MENTION`, `DISPUTED`…) stay English. Rows written before
>   this date keep their English text; the frontend translates the known system texts when it shows them
>   (`displayText`), and an analysis is rewritten in French at its next run (any change ping or an admin rescan).
> - **Origin label.** The frontend shows a `MENTION` association as « Détectée dans la publication » or « Détectée dans un
>   commentaire » depending on where the first mention was found (its `commentId`).

## 6. Endpoints

### Public and member

| Method | Path | Auth | Success | Purpose |
|---|---|---|---:|---|
| GET | `/api/v1/posts/{postId}/associations` | public | 200 | All associations of a post, best score first, with evidence |
| GET | `/api/v1/associations/summary?postIds=1,2,3` | public | 200 | For the feed: confirmed place (if any) and number of open proposals per post. At most 100 ids |
| POST | `/api/v1/posts/{postId}/associations` | member | 201 / 200 | Suggest a place (S2-US04). `200` if the association already existed and evidence was added |
| POST | `/api/v1/associations/{id}/confirm` | post author | 200 | (S2-US05) |
| POST | `/api/v1/associations/{id}/reject` | post author | 200 | |
| POST | `/api/v1/associations/{id}/clarify` | post author | 200 | Body `{ "note": "…" }` |
| POST | `/api/v1/associations/{id}/dispute` | member, not the post author | 200 | Body `{ "note": "…" }`, note required (S2-US07) |
| GET | `/api/v1/locations/{locationId}/posts?page=0&size=20` | public | 200 | Post ids confirmed for a Location (Sprint 3 wall) |

Suggest request:

```json
{ "locationId": 14, "note": "It's Café Roma, the sign is visible.", "commentId": 88 }
```

Association response:

```json
{
  "id": 7,
  "postId": 1,
  "location": { "id": 14, "name": "Café Roma", "city": "Tunis" },
  "origin": "MEMBER",
  "status": "PROPOSED",
  "score": 60,
  "forced": false,
  "analysis": { "provider": "rule-based", "supportScore": 60, "opposeScore": 40, "reasoning": "…" },
  "evidence": [
    { "id": 21, "type": "MEMBER_SUGGESTION", "direction": "SUPPORT", "weight": 3,
      "actorName": "Sarra", "commentId": 88, "note": "It's Café Roma…", "createdAt": "…" }
  ],
  "createdAt": "…", "decidedBy": null, "decidedAt": null,
  "postDeleted": false, "postDeletedAt": null
}
```

Summary response:

```json
{ "1": { "confirmed": { "associationId": 7, "locationId": 14, "score": 100 }, "openProposals": 0 },
  "2": { "confirmed": null, "openProposals": 2 } }
```

### Admin

| Method | Path | Success | Purpose |
|---|---|---:|---|
| GET | `/api/v1/associations?status=DISPUTED,PROPOSED&page=0&size=20` | 200 | Review queue, disputed first, then lowest score (S2-US08); associations of deleted posts come last, flagged `postDeleted` |
| GET | `/api/v1/associations/{id}` | 200 | One association with evidence, analysis and history |
| GET | `/api/v1/associations/{id}/history` | 200 | Decision history |
| POST | `/api/v1/associations/{id}/review` | 200 | Body `{ "decision": "VALIDATE" \| "REMOVE" \| "FORCE", "reason": "…" }`, reason required |
| POST | `/api/v1/posts/{postId}/associations/admin` | 201 | Admin sets a place directly (correction). Body `{ "locationId": 14, "reason": "…" }` |
| POST | `/api/v1/posts/{postId}/associations/rescan` | 202 | Run the matcher again |

The admin screen shows the post text next to the association, read from the Community Service by the frontend.

### Internal (not routed by the Gateway)

| Method | Path | Called by | Purpose |
|---|---|---|---|
| POST | `/internal/posts/{postId}/changed` | Community Service, after a post or comment is created, edited or deleted | Location Service then reads the post and its comments and updates the author claim and the mentions |

The Community Service only sends the post id. The Location Service reads what it needs (`GET /api/v1/posts/{id}`, `GET /api/v1/posts/{id}/comments`) and never writes to the Community Service. The work runs in the background, so a slow matcher never slows down publishing; if the call fails it is logged, and `rescan` repairs it.

## 7. How it connects

| Link | How |
|---|---|
| **Users** | Only `X-User-Id` and the display name (snapshot) are stored. No call to the Identity Service |
| **Posts** | `Post.locationId` stays in the Community Service as **the author's claim**. On `changed`, the Location Service turns it into an `AUTHOR` association (new place: old `AUTHOR` association `REJECTED`, reason "author changed the place"; `null`: author claim withdrawn). Who the author is comes from `GET /api/v1/posts/{id}` |
| **Deleted posts** | If the post is gone (`404` on `GET /api/v1/posts/{id}` after a change ping or while building an analysis context), the associations, their statuses, scores, evidence and history are kept **unchanged**; they are only marked `postDeleted = true` with `postDeletedAt` (first time seen). They are hidden from the public lists and the summary, no analysis runs on them any more, and they stay visible to admins (queue, single view) with `postDeleted` so the admin can close them (`REMOVE`). Suggest, dispute, rescan and admin correction answer `404` (the post is read first). See the note below. |
| **Locations** | Same service, normal foreign key |
| **Gateway** | Route `Path=/api/v1/posts/*/associations/**` to location-service **declared before** the `/api/v1/posts/**` route to community-service; `/api/v1/associations/**` to location-service |

> **Updated 2026-11-10 (soft delete, S2-B04).** The Community Service no longer removes a deleted post: it marks it
> `DELETED` and answers `404` to this service (which reads without an admin role). Nothing changes in the way this
> service detects a deletion. New: the association response carries `postDeleted` and `postDeletedAt`, and the
> review queue keeps associations of deleted posts (after the others) instead of leaving them out, so the admin sees a
> "Publication supprimée" badge.

## 8. Errors

Same format as the other services: `400 VALIDATION_ERROR`, `401 UNAUTHORIZED`, `403 FORBIDDEN` (not the author, not an admin, author disputing their own post), `404 RESOURCE_NOT_FOUND` (post, Location or association), `409 CONFLICT` (transition not allowed from the current status, for example confirming a `REJECTED` association), `503 COMMUNITY_SERVICE_UNAVAILABLE`.

## 9. Configuration

| Property | Default |
|---|---|
| `tounsiguide.matching.provider` | `rule-based` (place de-duplication, unchanged) |
| `tounsiguide.analysis.provider` / `.timeout` / `.fallback` | `rule-based` / `20s` / `rule-based` (section 5.2) |
| `tounsiguide.association.dispute-threshold` | `75` |
| `tounsiguide.association.prior-weight` | `2` |
| `tounsiguide.association.weights.<TYPE>` | table in section 3 |
| `tounsiguide.community.url` | `http://localhost:8081` |

## 10. Sprint scope

| Sprint 2 | Later |
|---|---|
| Model, lifecycle, score, evidence, history | AI `AssociationAnalyzer` (images, metadata, reasoning), section 5.3 |
| Author tag → `AUTHOR` association; migration of existing `Post.locationId` values | `PAGE_MENTION` and `BUSINESS_DISPUTE` (need business pages, Sprint 3) |
| Suggest, confirm, reject, clarify, dispute | Weighted trust per user |
| Rule-based text mentions in comments | |
| Admin queue and review (validate, remove, force) | |

## 11. Implementation notes (choices where the contract was silent)

| Topic | What the code does |
|---|---|
| Analyzer selection | `RuleBasedAssociationAnalyzer` is always registered, because it is also the fallback. Any other analyzer (the AI) is registered only through its own `@ConditionalOnProperty`; `GuardedAssociationAnalyzer` picks the one named by `tounsiguide.analysis.provider` and falls back on error, timeout, invalid result or missing bean. |
| `COMPETING_CLAIM` | Added automatically to every other non-`REJECTED` association of the post when a `MEMBER_SUGGESTION`, `TEXT_MENTION` or `PAGE_MENTION` is recorded, at most once per source (2026-11-15): same `commentId`, or same member when there is no comment, or the post text. It carries the source member and comment. Known limit: a member's comment and a later suggestion by the same member *without* `commentId` count as two sources. |
| System dispute | Only when the score **crosses** the threshold (from ≥ 75 to < 75), so an admin-validated association with a low score is not disputed again by the next unrelated signal. |
| Same person twice | A member cannot suggest the same place twice or dispute the same association twice (`409`). |
| Dispute of a `DISPUTED` association | Allowed: another member's dispute is added as evidence (no status change). |
| Forced associations | Never changed by the system or by an author edit. While one is `CONFIRMED`, a new author tag stays `PROPOSED`, and the author's `confirm` answers `409`. Only an admin can replace it. |
| Admin direct correction | `POST /posts/{id}/associations/admin` creates (or reuses) the association as `CONFIRMED` and `forced`. |
| Repeated mentions | One `TEXT_MENTION` per (association, comment) — the post text counts as one source — so repeated change pings never inflate the score. |
| Change ping trigger | The Community Service only sends the post id, so the analysis trigger is always `POST_CHANGED`, also after a comment change. |
| Startup migration | Runs at every start but only processes posts whose author claim is missing (idempotent). Skipped with a warning when the Community Service is down; `tounsiguide.association.migrate-on-startup=false` turns it off. |
| Pages | `GET /associations` and `GET /locations/{id}/posts` answer `{ content, page, size, totalElements, totalPages }`; `size` is capped at 100. |
| `analysis` JSON | Also contains `overallReasoning` (the reasoning for the whole post) next to the per-Location `reasoning`. |
