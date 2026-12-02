# TounsiGuide — Sprint 1 Integration Milestone and Frontend Rules

**Status:** Achieved and verified  
**Date:** 2026-11-03  
**Scope:** Community Service, API Gateway, and Angular integration boundary  
**Audience:** All current and future frontend contributors

## 1. Milestone statement

Sprint 1 has reached its first working end-to-end integration milestone. A frontend can now create and read posts through the API Gateway, while the Community Service persists the data in MySQL.

The verified runtime path is:

```text
Angular application :4200
        ↓
API Gateway :8080
        ↓
Community Service :8081
        ↓
PostService / CommentService / LocationService
        ↓
MySQL
```

The Gateway is the only backend entry point that a browser frontend is allowed to use.

## 2. Verified architecture

### Community Service

The Community Service owns:

- Post persistence and CRUD operations.
- Comment persistence and CRUD operations.
- The temporary dummy-location catalog.
- Validation that a supplied `locationId` exists.
- Temporary demo-user assignment.
- Consistent API error responses.
- Deletion of a post and its comments in one transaction.

The Community Service listens locally on:

```text
http://localhost:8081
```

This is an internal service URL. It is not a frontend URL.

### API Gateway

The Gateway is a separate Spring Boot application using Spring Cloud Gateway Server Web MVC. It listens locally on:

```text
http://localhost:8080
```

Current fixed routes are:

```text
/api/v1/posts/**            → http://localhost:8081
/api/v1/dummy-locations/**  → http://localhost:8081
```

Nested comment routes are covered by the posts route:

```text
/api/v1/posts/{postId}/comments/**
```

The Gateway currently uses fixed local URLs. Service discovery, authentication, rate limiting, load balancing, and circuit breakers are intentionally postponed.

### Browser CORS

The Gateway currently allows the Angular development origin:

```text
http://localhost:4200
```

It allows:

```text
GET, POST, PUT, DELETE, OPTIONS
```

and JSON requests through the `CorsFilter` configuration.

If a future Angular project runs on another origin or port, that origin must be explicitly added to the Gateway CORS configuration. Do not solve this by using `mode: 'no-cors'`; that makes the response unreadable and hides the actual integration problem.

## 3. Mandatory rules for every future Angular project

These rules are contractual. A replacement UI must follow them to remain compatible with the current architecture.

### Rule 1 — Use the Gateway as the only backend base URL

The frontend must call:

```text
http://localhost:8080
```

The frontend must never call:

```text
http://localhost:8081
```

The frontend must never connect directly to MySQL.

The Community Service port is an internal implementation detail. Bypassing the Gateway creates a second architecture and will break the intended deployment model.

### Rule 2 — Keep the base URL configurable

The base URL must be stored in Angular environment configuration, not repeated inside components or services.

Development example:

```typescript
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080',
};
```

API services must build URLs from that value:

```typescript
const postsUrl = `${environment.apiBaseUrl}/api/v1/posts`;
```

Do not hardcode `localhost:8081` anywhere in the frontend.

### Rule 3 — Use Angular HttpClient

The application must register `provideHttpClient()` during bootstrap and use Angular `HttpClient` for REST calls.

Do not use direct database libraries, browser SQL clients, ad hoc WebSocket calls, or duplicated fetch logic in components.

A clean boundary is:

```text
Component → frontend API service → Gateway → backend service
```

### Rule 4 — Keep API models separate from UI models

Backend DTOs and UI display models are not the same thing.

The frontend should define API-facing interfaces such as:

```typescript
export interface ApiPost {
  id: number;
  content: string;
  authorId: string;
  authorName: string;
  locationId: number | null;
  createdAt: string;
  updatedAt: string;
}
```

If the UI needs fields such as `initials`, `liked`, formatted time, or local presentation labels, calculate them in a mapper or store layer. Do not pretend that they are backend fields.

### Rule 5 — Respect backend ownership of fields

The frontend must not send these fields when creating or updating resources:

```text
id
authorId
authorName
createdAt
updatedAt
```

The backend owns them.

Create or update a post with:

```json
{
  "content": "A useful local recommendation",
  "locationId": 1
}
```

`locationId` may be `null`, but a non-null value must come from the dummy-location catalog.

Create or update a comment with:

```json
{
  "content": "This recommendation is useful."
}
```

The temporary demo user is assigned by the backend.

### Rule 6 — Treat HTTP status codes as part of the contract

Frontend services must handle at least these statuses:

```text
200 OK       Successful read or update
201 Created  Successful creation
204 No Content Successful deletion
400 Bad Request Invalid request or validation failure
404 Not Found Resource or parent resource does not exist
```

A successful `POST` response must be used to update the UI. Do not invent a local ID before the server responds.

A resource should be removed from the UI only after the backend confirms deletion with `204 No Content`.

### Rule 7 — Use the common error response

The backend error format is:

```json
{
  "timestamp": "2026-11-02T12:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/v1/posts",
  "details": {
    "content": "Content must not be blank"
  }
}
```

The frontend should inspect `code`, `message`, and `details`. It must not rely only on the browser’s generic error text.

Known codes:

```text
RESOURCE_NOT_FOUND
VALIDATION_ERROR
```

### Rule 8 — Do not duplicate backend business logic

The frontend may perform user-friendly validation, but the backend remains authoritative.

The frontend must not:

- Assign database IDs.
- Assign author identity.
- Decide whether a location exists.
- Delete comments manually when deleting a post.
- Reimplement post ownership rules.
- Assume that a successful local signal update means persistence succeeded.

### Rule 9 — Keep API calls out of presentational components

Components should coordinate user interaction. API calls belong in dedicated services.

Recommended structure:

```text
src/app/core/
├── api-post.model.ts
├── api-comment.model.ts
├── api-location.model.ts
├── post-api.service.ts
├── comment-api.service.ts
└── location-api.service.ts
```

A component may inject a feature store or facade, but it should not construct raw URLs or duplicate HTTP error handling.

### Rule 10 — Make the frontend origin explicit

The normal development setup is:

```text
Angular:         http://localhost:4200
API Gateway:     http://localhost:8080
Community:       http://localhost:8081
MySQL:           localhost:3306
```

If the Angular development server uses another port, update the Gateway CORS configuration before debugging application code.

Do not interpret a browser CORS error as a database or DTO error until the preflight request has been checked.

## 4. Current API contract

### Posts

```text
GET    /api/v1/posts
GET    /api/v1/posts/{postId}
POST   /api/v1/posts
PUT    /api/v1/posts/{postId}
DELETE /api/v1/posts/{postId}
```

### Comments

```text
GET    /api/v1/posts/{postId}/comments
GET    /api/v1/posts/{postId}/comments/{commentId}
POST   /api/v1/posts/{postId}/comments
PUT    /api/v1/posts/{postId}/comments/{commentId}
DELETE /api/v1/posts/{postId}/comments/{commentId}
```

### Dummy locations

```text
GET /api/v1/dummy-locations
GET /api/v1/dummy-locations/{locationId}
```

The detailed request and response contract is maintained in:

```text
docs/api/community-service-api.md
```

## 5. Required frontend integration sequence

A new Angular project should be integrated in this order:

1. Confirm the application runs independently.
2. Configure `provideHttpClient()`.
3. Add environment configuration with `apiBaseUrl: 'http://localhost:8080'`.
4. Add API-facing TypeScript interfaces.
5. Implement a read-only posts service using `GET /api/v1/posts`.
6. Verify the browser request passes through the Gateway.
7. Implement post creation using `POST /api/v1/posts`.
8. Update the UI only after the server returns `201 Created`.
9. Implement post update and deletion.
10. Implement comments using the nested post routes.
11. Load locations from `/api/v1/dummy-locations`.
12. Add user-friendly handling for the common error response.

Do not implement all CRUD operations in one unverified change. Each operation must be tested through the Gateway.

## 6. Acceptance checklist for a replacement UI

A future frontend is considered integrated only when all of the following are true:

> **Status 2026-11-05:** all items are met by `frontend/tounsiguide-web`, verified against the running Gateway and Community Service.

> **Status 2026-11-15:** ✅ re-verified live through the Gateway (Sprint 1 regression, A8). Two items now hold in their Sprint 2 form: `DELETE` is a soft delete (the post and its comments disappear for everyone but administrators), and places come from the Location & Matching Service directory instead of the catalog endpoint.

- [x] It calls port `8080`, not port `8081`.
- [x] The API base URL is environment-configured.
- [x] `provideHttpClient()` is registered.
- [x] `GET /api/v1/posts` loads data from the backend.
- [x] `POST /api/v1/posts` persists a post in MySQL.
- [x] A page refresh retrieves the created post from the backend.
- [x] `PUT /api/v1/posts/{id}` updates persisted data.
- [x] `DELETE /api/v1/posts/{id}` removes the post and its comments.
- [x] Comments use the nested post routes.
- [x] Locations are loaded from the catalog endpoint instead of hardcoded in components.
- [x] `400` and `404` responses are displayed meaningfully.
- [x] No component contains a direct Community Service URL.
- [x] No frontend code connects directly to MySQL.
- [x] CORS is configured for the actual frontend origin.

## 7. Verified evidence for this milestone

The following has been demonstrated during Sprint 1:

- Community Service starts with MySQL health reported as `UP`.
- Post full CRUD works through the Community Service.
- Comment full CRUD works through the Community Service.
- Deleting a post removes its comments.
- Dummy locations are seeded and exposed through read-only endpoints.
- Invalid non-null location IDs are rejected.
- Shared `404` and validation error responses exist.
- API Gateway starts on port `8080`.
- Gateway routes posts and nested comments to Community Service.
- Gateway routes dummy locations to Community Service.
- Gateway health reports `UP`.
- Gateway requests were tested through PowerShell.
- Angular can read posts through the Gateway.
- Angular can create posts through the Gateway.
- CORS was configured for Angular at `http://localhost:4200`.
- A post created from Angular was verified in MySQL.

## 8. Known limitations and intentional postponements

The following are not defects in this milestone:

- Authentication and authorization are postponed.
- The demo user is temporary.
- The dummy-location catalog is temporary.
- The Gateway uses fixed local service URLs.
- Service discovery is not configured.
- The Angular production environment file exists, but its `apiBaseUrl` still points to `localhost:8080` until a deployment target is chosen.
- The current CORS rule is development-only.

> **Updated 2026-11-05:** removed three items resolved by `frontend/tounsiguide-web`: frontend-only likes (the feature no longer exists), Angular post and comment deletion (implemented), and the missing production environment file (added).

> **Sprint 2 note (2026-11-15):** the rules in §3 still apply unchanged. Several Sprint 1 facts changed: `DELETE /api/v1/posts/{id}` is now a soft delete (comments kept, see `docs/api/community-service-api.md` §Deletion); `GET /api/v1/posts` is paged; places come from the Location & Matching Service (`/api/v1/locations`, the `/dummy-locations` catalog is retired); the demo user is replaced by real accounts (Identity Service, JWT through the Gateway); service URLs and CORS origins are configurable (`*_SERVICE_URL`, `CORS_ALLOWED_ORIGINS`). Current state: `docs/increment-review/01_Technical_Increment_Report.md` §0.

These limitations must not be “fixed” by a future frontend contributor through client-side workarounds. They are tracked architectural decisions for later sprints.

## 9. Source-of-truth hierarchy

When implementing a future UI, consult sources in this order:

1. The current master project prompt.
2. The current official sprint reports and approved architecture decisions.
3. `docs/api/community-service-api.md`.
4. This milestone and frontend-rules document.
5. The actual backend controllers and DTOs.

If the API changes, update the API contract and this document before changing frontend services. Do not silently adapt the frontend to an undocumented backend change.
