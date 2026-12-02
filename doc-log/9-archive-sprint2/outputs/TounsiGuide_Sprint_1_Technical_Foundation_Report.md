# TounsiGuide — Sprint 1 Technical Foundation Report

**Purpose:** Single reference document for Sprint 1 planning and implementation  
**Audience:** Five developers learning microservices  
**Backend:** Spring Boot  
**Frontend:** Angular  
**Database:** Local MySQL  
**Database administration:** phpMyAdmin  
**Architecture:** Angular → API Gateway → Community Service → MySQL

---

## 1. Why this document exists

This document gathers the decisions that the team confirmed during the Sprint 1 meeting. It combines:

- The Sprint 1 technical decisions.
- The first microservice architecture.
- The local database approach.
- The database model.
- The API contract.
- The full CRUD scope for posts and comments.
- The dummy location approach.
- The temporary demo-user approach.
- The deletion rules.
- The responsibilities of the five developers.
- The implementation order.
- The acceptance criteria for the Sprint Review.

The team should use this document as the shared reference before and during implementation. If a developer proposes a change that conflicts with this document, the team must discuss and record the change rather than silently implementing a different design.

This report is intentionally limited to Sprint 1. It does not define the final production architecture of the entire TounsiGuide platform.

---

# 2. Confirmed Sprint 1 decisions

| Topic | Confirmed decision |
|---|---|
| Backend | Spring Boot microservice architecture. |
| Frontend | Angular. |
| First business service | Community Service. |
| API entry point | Minimal API Gateway. |
| Database | Local MySQL database. |
| Database administration | phpMyAdmin. |
| Posts | Full CRUD. |
| Comments | Full CRUD. |
| Location | Static dummy catalog inside the Community Service. |
| Authentication | Deferred to a later sprint. |
| Ownership | Temporary fixed demo user. |
| Deletion | Physical deletion; no deletion log or soft-delete history. |
| Location matching | Deferred to Sprint 2. |
| Business pages | Deferred to Sprint 3. |
| AI matching | Deferred until the matching workflow exists. |

## 2.1 The important clarification about phpMyAdmin

phpMyAdmin is **not** the database. It is a web interface used to inspect and administer a MySQL or MariaDB database.

The application architecture is therefore:

```text
Angular frontend
       ↓ HTTP
API Gateway
       ↓ HTTP
Community Service
       ↓ JDBC/JPA
Local MySQL database
       ↑
phpMyAdmin for administration and inspection
```

The application must never depend on a developer manually inserting records through phpMyAdmin during normal use. Data must be created, read, updated and deleted through the Community Service API.

phpMyAdmin is useful for:

- Checking whether tables were created.
- Inspecting records during development.
- Verifying foreign-key relationships.
- Troubleshooting local data.
- Preparing or resetting demonstration data.

It must not be used as a replacement for the backend API.

---

# 3. Sprint 1 objective

## 3.1 Sprint Goal

> Build a persistent Community Service with full CRUD operations for posts and comments, optional dummy location references, a minimal API Gateway, and an Angular frontend that demonstrates the complete CRUD workflow.

## 3.2 Target architecture

```text
                         Angular Frontend
                                |
                                | REST/HTTP
                                v
                         API Gateway
                                |
                                | REST/HTTP
                                v
                       Community Service
                    /          |          \
                   /           |           \
            Post CRUD    Comment CRUD    Dummy locations
                                |
                                | JPA/JDBC
                                v
                         Local MySQL
                                ↑
                           phpMyAdmin
```

## 3.3 Demonstrable workflow

The minimum Sprint 1 workflow is:

```text
Open Angular
   ↓
View the list of posts
   ↓
Open a post and view its comments
   ↓
Create a post
   ↓
Edit the post
   ↓
Add a comment
   ↓
Edit the comment
   ↓
Delete the comment
   ↓
Delete the post
   ↓
Verify that the deleted post and its comments are removed
```

The team should also demonstrate that a post may optionally reference a dummy location.

---

# 4. Scope and boundaries

## 4.1 Included in Sprint 1

- Spring Boot Community Service.
- Minimal API Gateway.
- Local MySQL database.
- phpMyAdmin setup and documentation.
- Posts with full CRUD.
- Comments with full CRUD.
- Optional dummy locations.
- Temporary demo identity.
- Angular feed and detail screens.
- Angular create and edit forms.
- Angular comment management.
- Validation and standard error responses.
- Basic unit, API, integration and frontend tests.
- Documentation for local execution.

## 4.2 Explicitly excluded from Sprint 1

- Real authentication.
- Real authorization based on user accounts.
- Identity Service.
- Location & Matching Service.
- Real geocoding or maps.
- AI matching.
- Business Service.
- Business pages and professional walls.
- Notifications.
- Advanced moderation.
- Ratings and reputation.
- Production deployment.
- Event broker infrastructure.
- Kubernetes.

These exclusions protect the sprint. They are future backlog items, not missing decisions.

---

# 5. Responsibilities of the services

## 5.1 Angular frontend

Angular is responsible for:

- Displaying posts and comments.
- Collecting form input.
- Calling the Gateway.
- Displaying loading, success, empty and error states.
- Providing navigation between feed, post detail and forms.
- Never accessing MySQL directly.
- Never containing the authoritative business rules.

Angular may provide immediate form validation for usability, but the backend must validate again.

## 5.2 API Gateway

The Gateway is responsible for:

- Providing one backend entry point for Angular.
- Routing `/api/v1/posts/**` to the Community Service.
- Hiding internal service addresses from the frontend.
- Providing a place for future cross-cutting concerns.
- Returning a clear response when the Community Service is unavailable.

The Gateway is not responsible for:

- Creating posts.
- Validating post content as a business rule.
- Accessing MySQL.
- Deciding whether a user owns a post.
- Implementing location logic.

## 5.3 Community Service

The Community Service owns:

- Posts.
- Comments.
- The relationship between posts and comments.
- Optional dummy location references for posts.
- Temporary demo-author information.
- CRUD rules and backend validation.
- Database access for its own data.

The Community Service is the only application component that accesses the Sprint 1 MySQL tables.

## 5.4 MySQL

MySQL stores application data persistently. Unlike an in-memory list, it preserves data after the Spring Boot application restarts.

The team does not need advanced database architecture now. One local MySQL database owned by the Community Service is sufficient for Sprint 1.

## 5.5 phpMyAdmin

phpMyAdmin is a development and administration tool. It should be used to inspect and manage the local database, not to replace the Community Service.

---

# 6. Local MySQL and phpMyAdmin setup

## 6.1 Required local components

Each developer should have access to:

- MySQL Server.
- phpMyAdmin.
- A MySQL database named, for example, `tounsiguide_community`.
- A MySQL user for the Community Service.
- The Java and Spring Boot development environment.
- Node.js and Angular CLI.

The team can install MySQL and phpMyAdmin through an existing local package such as XAMPP, WAMP, MAMP, or an equivalent setup. The exact installation method is less important than using the same connection details and documenting them.

## 6.2 Recommended development database configuration

Example values for local development only:

```text
Database host: localhost
Database port: 3306
Database name: tounsiguide_community
Database user: tounsiguide_app
Database password: documented locally, never committed as a secret
```

Do not commit a real password into Git. Use an environment variable or an uncommitted local configuration file.

Example Spring configuration concept:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tounsiguide_community
spring.datasource.username=${DB_USERNAME:tounsiguide_app}
spring.datasource.password=${DB_PASSWORD:change-me-locally}
spring.jpa.hibernate.ddl-auto=update
```

For the first classroom prototype, `ddl-auto=update` may be acceptable. Before production or a more advanced academic milestone, the team should move to explicit database migrations such as Flyway or Liquibase.

The team must understand the trade-off:

- `update` is easy for learning and local development.
- Explicit migrations are safer, reviewable and reproducible.

Do not change this configuration casually across developers. Record the chosen setup in the README.

## 6.3 Database creation

A developer may create the database through phpMyAdmin or a MySQL command:

```sql
CREATE DATABASE tounsiguide_community
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

The application user should have access only to the development database, not unrestricted administrative access.

## 6.4 phpMyAdmin usage rules

Use phpMyAdmin to:

- Confirm that `posts`, `comments` and `dummy_locations` exist.
- Inspect test records.
- Delete or reset local demonstration data when necessary.
- Verify that a comment has the expected `post_id`.

Do not use phpMyAdmin to:

- Bypass missing backend functionality during the final demo.
- Manually update records as the normal application workflow.
- Give the frontend direct database access.
- Hide an API or persistence bug instead of fixing it.

---

# 7. Database model

## 7.1 Tables

Sprint 1 requires three tables:

```text
posts
comments
dummy_locations
```

## 7.2 `posts` table

Suggested fields:

| Field | Type | Required | Purpose |
|---|---|---:|---|
| `id` | BIGINT or UUID | Yes | Unique post identifier. |
| `content` | TEXT or VARCHAR | Yes | Post content. |
| `author_id` | VARCHAR | Yes | Temporary demo author identifier. |
| `author_name` | VARCHAR | Yes | Display name for the demo. |
| `location_id` | BIGINT or UUID | No | Optional reference to a dummy location. |
| `created_at` | DATETIME/TIMESTAMP | Yes | Creation time. |
| `updated_at` | DATETIME/TIMESTAMP | Yes | Last update time. |

Recommended constraints:

- `content` cannot be null.
- `content` cannot be blank after validation.
- `location_id` is nullable.
- `author_id` is required even though it is temporary.

## 7.3 `comments` table

| Field | Type | Required | Purpose |
|---|---|---:|---|
| `id` | BIGINT or UUID | Yes | Unique comment identifier. |
| `post_id` | BIGINT or UUID | Yes | Parent post reference. |
| `content` | TEXT or VARCHAR | Yes | Comment content. |
| `author_id` | VARCHAR | Yes | Temporary demo author identifier. |
| `author_name` | VARCHAR | Yes | Display name. |
| `created_at` | DATETIME/TIMESTAMP | Yes | Creation time. |
| `updated_at` | DATETIME/TIMESTAMP | Yes | Last update time. |

The `post_id` relationship must prevent a comment from belonging to a non-existent post.

## 7.4 `dummy_locations` table

| Field | Type | Required | Purpose |
|---|---|---:|---|
| `id` | BIGINT or UUID | Yes | Dummy location identifier. |
| `name` | VARCHAR | Yes | Display name. |
| `description` | VARCHAR/TEXT | No | Short explanation. |
| `city` | VARCHAR | No | Demonstration city. |

Suggested seed data:

```text
1 — Café Example — Tunis
2 — Medina Restaurant — Tunis
3 — Sidi Bou Said Park — Sidi Bou Said
```

## 7.5 Relationship

```text
One dummy location can be referenced by many posts.
One post can have zero or many comments.
Each comment belongs to exactly one post.
```

Conceptually:

```text
DummyLocation 1 ─────── * Post 1 ─────── * Comment
```

The dummy location reference is optional. The following post is valid:

```json
{
  "content": "A recommendation without a selected location",
  "locationId": null
}
```

## 7.6 Deletion rule

The team selected physical deletion, not soft deletion.

When a post is deleted:

```text
DELETE post
DELETE all comments belonging to that post
```

This can be implemented through:

- A database cascade configured carefully, or
- Explicit deletion of comments in the Community Service before deleting the post.

For a first microservices learning project, explicit service-layer behavior is easier to explain. If a database cascade is used, it must be documented and tested.

A deleted post and its comments do not need to remain visible in the Sprint 1 feed.

Important: deletion is a local Sprint 1 rule. Later sprints may need a retention or moderation policy if posts become referenced by locations or professional pages.

> **Note (2026-11-05):** physical deletion is a Sprint 1 simplification. The master prompt (§8) requires a separate publication status (for example published, deleted, restricted). The final sprint plan introduces that status with soft deletion in Sprint 2, before Location associations and business walls start referencing posts.

---

# 8. Temporary demo-user model

## 8.1 Why a demo user is needed

Full CRUD includes update and delete operations. A future production system must verify whether the caller owns the post or comment. Sprint 1 postpones authentication, so the team needs a temporary identity convention.

Use:

```json
{
  "authorId": "demo-user-001",
  "authorName": "Demo User"
}
```

## 8.2 Recommended Sprint 1 behavior

Every create, update and delete request uses the configured demo identity:

```text
authorId = demo-user-001
authorName = Demo User
```

The backend should still store these fields. Do not omit them just because there is no real login yet.

## 8.3 What this does not provide

This does not provide real security. Any caller who can reach the endpoint may be able to perform the operation if the service trusts the demo identity.

The team must document this limitation clearly:

> Sprint 1 uses a temporary demo identity for classroom development. Real authentication and ownership authorization are planned for a later sprint.

Do not describe the demo identity as authentication to instructors.

## 8.4 Future compatibility

When the Identity Service is introduced, the request identity can come from a token instead of a hardcoded demo configuration. Keeping `authorId` and `authorName` in the data model prepares the Community Service for that change.

---

# 9. REST API contract

All frontend requests must go through the Gateway. The paths below describe the API exposed through the Gateway.

Base path:

```text
/api/v1
```

## 9.1 Post endpoints

| Method | Endpoint | Purpose | Success |
|---|---|---|---:|
| GET | `/api/v1/posts` | List posts. | 200 |
| GET | `/api/v1/posts/{postId}` | Get one post. | 200 |
| POST | `/api/v1/posts` | Create a post. | 201 |
| PUT | `/api/v1/posts/{postId}` | Replace/update a post. | 200 |
| DELETE | `/api/v1/posts/{postId}` | Delete a post and its comments. | 204 |

## 9.2 Comment endpoints

| Method | Endpoint | Purpose | Success |
|---|---|---|---:|
| GET | `/api/v1/posts/{postId}/comments` | List comments for a post. | 200 |
| GET | `/api/v1/posts/{postId}/comments/{commentId}` | Get one comment. | 200 |
| POST | `/api/v1/posts/{postId}/comments` | Create a comment. | 201 |
| PUT | `/api/v1/posts/{postId}/comments/{commentId}` | Update a comment. | 200 |
| DELETE | `/api/v1/posts/{postId}/comments/{commentId}` | Delete a comment. | 204 |

## 9.3 Dummy-location endpoints

The location catalog is static and owned by the Community Service for Sprint 1.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/dummy-locations` | List available dummy locations. |
| GET | `/api/v1/dummy-locations/{locationId}` | Get one dummy location. |

Creating and editing locations is not required in Sprint 1. The team may seed them through application initialization or database setup.

---

# 10. API request and response examples

## 10.1 List posts

```http
GET /api/v1/posts
```

Response:

```json
[
  {
    "id": 1,
    "content": "A useful local recommendation",
    "authorId": "demo-user-001",
    "authorName": "Demo User",
    "locationId": 1,
    "createdAt": "2026-11-01T12:00:00Z",
    "updatedAt": "2026-11-01T12:00:00Z"
  }
]
```

The response is a DTO, never the JPA entity. As implemented, it exposes the flat `locationId` (no nested location object and no comment count). The authoritative format is `docs/api/community-service-api.md`.

> **Updated 2026-11-05:** the examples in this section were aligned with the implemented API contract.

## 10.2 Get one post

```http
GET /api/v1/posts/1
```

Response:

```json
{
  "id": 1,
  "content": "A useful local recommendation",
  "authorId": "demo-user-001",
  "authorName": "Demo User",
  "locationId": 1,
  "createdAt": "2026-11-01T12:00:00Z",
  "updatedAt": "2026-11-01T12:00:00Z"
}
```

## 10.3 Create a post

```http
POST /api/v1/posts
Content-Type: application/json
```

Request:

```json
{
  "content": "A useful local recommendation",
  "locationId": 1
}
```

A post without a location is also valid:

```json
{
  "content": "A recommendation without a selected location",
  "locationId": null
}
```

The backend adds the temporary author and timestamps. The frontend should not be trusted to provide authoritative dates or author identity.

Response: `201 Created`

```json
{
  "id": 1,
  "content": "A useful local recommendation",
  "authorId": "demo-user-001",
  "authorName": "Demo User",
  "locationId": 1,
  "createdAt": "2026-11-01T12:00:00Z",
  "updatedAt": "2026-11-01T12:00:00Z"
}
```

## 10.4 Update a post

```http
PUT /api/v1/posts/1
Content-Type: application/json
```

Request:

```json
{
  "content": "An updated local recommendation",
  "locationId": 2
}
```

Response: `200 OK` with the updated post.

The service should verify that the referenced dummy location exists. If the location does not exist, return `400 Bad Request` or `404 Not Found` according to the team’s documented convention. **As implemented:** `404 RESOURCE_NOT_FOUND` (`Dummy location not found: {id}`).

## 10.5 Delete a post

```http
DELETE /api/v1/posts/1
```

Response:

```text
204 No Content
```

The Community Service must also delete the comments associated with post `1`.

## 10.6 List comments

```http
GET /api/v1/posts/1/comments
```

Response:

```json
[
  {
    "id": 10,
    "postId": 1,
    "content": "This recommendation looks useful.",
    "authorId": "demo-user-001",
    "authorName": "Demo User",
    "createdAt": "2026-11-01T12:05:00Z",
    "updatedAt": "2026-11-01T12:05:00Z"
  }
]
```

## 10.7 Create a comment

```http
POST /api/v1/posts/1/comments
Content-Type: application/json
```

Request:

```json
{
  "content": "This recommendation looks useful."
}
```

The backend must first verify that post `1` exists.

Response: `201 Created`

```json
{
  "id": 10,
  "postId": 1,
  "content": "This recommendation looks useful.",
  "authorId": "demo-user-001",
  "authorName": "Demo User",
  "createdAt": "2026-11-01T12:05:00Z",
  "updatedAt": "2026-11-01T12:05:00Z"
}
```

## 10.8 Update a comment

```http
PUT /api/v1/posts/1/comments/10
Content-Type: application/json
```

Request:

```json
{
  "content": "This recommendation looks very useful."
}
```

The service must verify both:

- The parent post exists.
- The comment belongs to that post.

This prevents a comment from one post being updated through another post's URL.

## 10.9 Delete a comment

```http
DELETE /api/v1/posts/1/comments/10
```

Response:

```text
204 No Content
```

---

# 11. Validation and error contract

## 11.1 Validation rules

Recommended Sprint 1 rules:

| Field | Rule |
|---|---|
| Post content | Required, not blank, maximum length agreed by team. |
| Comment content | Required, not blank, maximum length agreed by team. |
| `locationId` | Optional, but must reference an existing dummy location when provided. |
| `postId` | Must reference an existing post. |
| `commentId` | Must reference a comment belonging to the selected post. |

The exact maximum content lengths must be recorded. A reasonable starting point is:

```text
Post: 2,000 characters
Comment: 1,000 characters
```

**As implemented (2026-11-05):** these exact limits are enforced by `@Size` on the request DTOs and by the column lengths.

## 11.2 Common status codes

| Situation | Status |
|---|---:|
| Successful read | 200 OK |
| Successful creation | 201 Created |
| Successful deletion | 204 No Content |
| Invalid request | 400 Bad Request |
| Missing resource | 404 Not Found |
| Conflict | 409 Conflict (not used yet in Sprint 1) |
| Unexpected error | 500 Internal Server Error (not part of the documented contract yet) |

## 11.3 Standard error response

```json
{
  "timestamp": "2026-11-01T12:10:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "The post content is invalid",
  "path": "/api/v1/posts",
  "details": {
    "content": "Content must not be blank"
  }
}
```

> **Updated 2026-11-05:** `details` is a map of field name to message, as implemented and documented in `docs/api/community-service-api.md`. An earlier draft of this report showed an array of `{field, message}` objects.

The response language can be decided by the team. The JSON field names should remain consistent across endpoints.

---

# 12. Implementation responsibilities for five developers

| Developer | Primary responsibility | Expected deliverables |
|---|---|---|
| Developer 1 | Post domain and post CRUD. | Post entity/DTOs, repository, service, controller, validation and tests. |
| Developer 2 | Comment domain and comment CRUD. | Comment entity/DTOs, relationship rules, service, controller and tests. |
| Developer 3 | Gateway, MySQL setup and local environment. | Gateway routes, configuration, database setup, health checks and local setup documentation. |
| Developer 4 | Angular feed and post screens. | List, detail, create and edit post flows. |
| Developer 5 | Angular comment flows, integration and documentation. | Comment CRUD UI, E2E scenarios, API documentation and Sprint Review preparation. |

## 12.1 Shared responsibilities

All five developers must participate in:

- The API contract review.
- Pull-request reviews.
- Local environment verification.
- Integration testing.
- Sprint Review rehearsal.
- Explaining the complete architecture.

The responsibility table identifies coordination owners. It does not create isolated silos.

## 12.2 Work that can happen in parallel

After the contract is accepted:

```text
Developer 1 → Post CRUD
Developer 2 → Comment CRUD
Developer 3 → MySQL, phpMyAdmin, Gateway
Developer 4 → Angular feed and post UI with mocks
Developer 5 → Angular comment UI, tests and documentation
```

## 12.3 Dependencies

| Work | Dependency |
|---|---|
| Post controller | Post contract and validation decisions. |
| Comment controller | Post relationship and post existence behavior. |
| Angular real integration | Stable contract and reachable Gateway. |
| Gateway routing | Community Service route and port. |
| E2E testing | Backend, Gateway and Angular all running. |
| Final demonstration | All CRUD paths merged and database setup documented. |

---

# 13. Step-by-step implementation order

## Step 1 — Create the repository and documentation skeleton

Create the monorepo directories and the initial README.

**Why:** The team needs a shared home and shared instructions before parallel development begins.

**Deliverable:** Repository skeleton, contribution guide, Sprint 1 decision document, and this technical foundation report.

**Common mistake:** Starting implementation in personal folders and trying to combine everything later.

## Step 2 — Verify the local MySQL setup

Each developer should confirm:

- MySQL is running.
- phpMyAdmin opens.
- The database exists.
- The configured application user can connect.
- The Community Service can use the same connection format.

**Why:** Database setup problems are easier to solve before entities and endpoints are written.

**Deliverable:** A documented local database setup that at least two developers have tested.

**Common mistake:** Assuming phpMyAdmin being accessible means the application has valid database credentials.

## Step 3 — Generate the Community Service

Create the Spring Boot application with only the dependencies needed for:

- Web/API support.
- MySQL connectivity.
- JPA or the selected persistence approach.
- Validation.
- Testing.
- Health checks if used.

**Deliverable:** Service starts and connects to MySQL.

**Common mistake:** Adding security, messaging and multiple unrelated libraries before the first endpoint works.

## Step 4 — Implement the post model and CRUD

Implement entity, DTOs, repository, service and controller.

**Deliverable:** Post CRUD works through direct Community Service calls first.

**Why direct first:** It isolates business and persistence problems before Gateway routing is added.

**Common mistake:** Testing only through Angular and being unable to tell whether the problem is in the database, backend, Gateway or frontend.

## Step 5 — Implement comments and post relationship

Implement comment CRUD and verify that comments cannot exist without valid posts.

**Deliverable:** Comment CRUD works and the relationship is tested.

**Common mistake:** Allowing a comment URL for post A to modify a comment belonging to post B.

## Step 6 — Seed dummy locations

Insert a small fixed catalog of dummy locations.

**Deliverable:** The frontend can list or select dummy locations, and a post may reference one optionally.

**Common mistake:** Building real matching logic under the name “dummy location.”

## Step 7 — Add and test the Gateway

Configure the Gateway to route all frontend API paths to the Community Service.

**Deliverable:** The same CRUD calls work through the Gateway.

**Common mistake:** Making Angular call the Community Service directly after Gateway routing exists.

## Step 8 — Build Angular with mocks, then integrate

Develop the screens with contract-compatible mock data, then replace mock calls with Gateway calls.

**Deliverable:** Angular demonstrates post and comment CRUD through the Gateway.

**Common mistake:** Keeping mock behavior for create, update or delete while only the list uses the real API.

## Step 9 — Test the complete flow

Run the full workflow against MySQL:

```text
Create post
  → Read post
  → Update post
  → Create comment
  → Read comment
  → Update comment
  → Delete comment
  → Delete post
  → Verify post and comments are gone
```

**Deliverable:** Passing integration/E2E test or a documented manual test script plus automated coverage for the most important paths.

## Step 10 — Rehearse the Sprint Review

Every team member should be able to start or explain at least one part of the system. Demonstrate both successful and invalid requests.

**Deliverable:** Repeatable demo script and known limitations list.

---

# 14. Angular frontend requirements

## 14.1 Required screens and components

| Frontend element | Required behavior |
|---|---|
| Feed page | List posts and provide create action. |
| Post card | Display content, author, date and optional location. |
| Post detail | Display one post and its comments. |
| Create post form | Submit content and optional dummy location. |
| Edit post form | Update an existing post. |
| Comment list | List comments for the selected post. |
| Create comment form | Add a comment. |
| Edit comment control | Update an existing comment. |
| Delete controls | Delete post or comment with confirmation where appropriate. |
| Loading state | Show pending requests. |
| Empty state | Explain when no posts or comments exist. |
| Error state | Show readable API failures. |

## 14.2 Angular API service

All HTTP calls should be centralized in an Angular service such as:

```text
CommunityApiService
```

It should contain methods corresponding to the contract:

```text
getPosts()
getPost(postId)
createPost(request)
updatePost(postId, request)
deletePost(postId)
getComments(postId)
getComment(postId, commentId)
createComment(postId, request)
updateComment(postId, commentId, request)
deleteComment(postId, commentId)
getDummyLocations()
```

Components should use this service rather than constructing URLs themselves.

## 14.3 Frontend validation is not backend validation

Angular may prevent an empty form submission, but the Community Service must still reject empty content. A client can be bypassed; the backend is authoritative.

---

# 15. Testing and validation plan

## 15.1 Backend unit tests

Test:

- Creating a valid post.
- Rejecting blank post content.
- Updating a post.
- Deleting a post.
- Creating a comment for an existing post.
- Rejecting a comment for a missing post.
- Updating a comment belonging to the correct post.
- Rejecting a comment that belongs to another post.
- Deleting comments when their post is deleted.
- Validating a dummy location reference.

## 15.2 Repository and database tests

Verify:

- The application connects to MySQL.
- Tables are created or migrated as documented.
- Data persists after a service restart.
- Foreign-key behavior is correct.
- Post deletion removes dependent comments.

## 15.3 API tests

Verify:

- Endpoints and HTTP methods.
- Request and response JSON.
- Status codes.
- Validation errors.
- Not-found behavior.
- CRUD persistence.

## 15.4 Gateway tests

Verify:

- Every required route reaches the Community Service.
- Angular does not need the internal service address.
- Gateway behavior when the Community Service is unavailable.

## 15.5 Angular tests

Verify:

- Feed rendering.
- Post creation and editing.
- Comment creation and editing.
- Delete behavior.
- Empty and loading states.
- Error handling.

## 15.6 End-to-end scenario

The minimum integrated scenario is:

```text
Start MySQL
  → start Community Service
  → start Gateway
  → start Angular
  → create post through Angular
  → edit post through Angular
  → create comment
  → edit comment
  → delete comment
  → delete post
  → verify database state through the API and, if needed, phpMyAdmin
```

phpMyAdmin can confirm the final database state, but the application behavior must be proven through the API and frontend.

---

# 16. Git and collaboration rules

## 16.1 Branches

```text
main       → stable
 develop   → integrated sprint work
 feature/* → individual changes
 fix/*      → corrections
 docs/*     → documentation
```

Examples:

```text
feature/post-crud
feature/comment-crud
feature/mysql-configuration
feature/gateway-routing
feature/angular-post-form
feature/angular-comment-crud
```

## 16.2 Pull-request rule

No change reaches `develop` without at least one review. The reviewer should verify code, tests, contract compatibility, configuration and service boundaries.

## 16.3 Commit examples

```text
feat(community): add post CRUD endpoints
feat(community): add comment relationship
feat(database): configure local mysql connection
feat(gateway): route community api
feat(frontend): add post edit form
test(community): verify cascade comment deletion
docs(setup): document phpmyadmin configuration
```

## 16.4 Integration rhythm

Merge small vertical slices:

```text
Post list through Gateway
  ↓
Post creation through Gateway
  ↓
Post update through Gateway
  ↓
Comment creation through Gateway
  ↓
Comment update and deletion
  ↓
Post deletion and dependent-comment cleanup
```

Do not wait until the last day to connect all services.

---

# 17. Sprint Review demonstration

## 17.1 Preparation

Before the review:

- Reset or prepare predictable MySQL data.
- Verify that dummy locations exist.
- Confirm that the Gateway routes correctly.
- Test the demo from a clean start.
- Prepare one valid and one invalid request.
- Confirm that the API contract matches the implementation.
- Rehearse the deletion behavior.

## 17.2 Recommended live demonstration

1. Explain that phpMyAdmin is used for inspection, while the application uses the API.
2. Show the repository structure.
3. Start MySQL and confirm the database.
4. Start the Community Service.
5. Start the Gateway.
6. Start Angular.
7. List posts.
8. Create a post without a location.
9. Create a post with a dummy location.
10. Edit the post.
11. Open its details.
12. Create a comment.
13. Edit the comment.
14. Delete the comment.
15. Delete the post.
16. Confirm that the post and its comments are gone.
17. Demonstrate invalid content validation.
18. Show a test or API request proving the Gateway path.
19. Explain what is postponed to Sprint 2 and Sprint 3.

## 17.3 Questions instructors may ask

The team should be able to answer:

- Why is phpMyAdmin not part of the application request path?
- Which service owns the database?
- Why is location optional?
- Why is the dummy catalog not a separate microservice yet?
- How does a comment know which post it belongs to?
- What happens when a post is deleted?
- Is the demo user real authentication?
- Why is authentication postponed?
- What does the Gateway do?
- How will the future Location Service integrate without accessing the Community database?
- Why is MySQL acceptable for the current sprint?

---

# 18. Definition of done for Sprint 1

The Sprint 1 increment is complete when:

## Functional behavior

- Posts support create, read, update and delete.
- Comments support create, read, update and delete.
- A post may optionally reference a dummy location.
- A comment cannot exist without a valid post.
- Deleting a post also deletes its comments.
- Data remains available after the Community Service restarts.
- The frontend performs the workflow through the Gateway.

## Technical behavior

- MySQL is documented and operational.
- phpMyAdmin can inspect the database.
- Only the Community Service accesses MySQL.
- The Gateway routes all frontend API calls.
- The API uses consistent paths, methods, status codes and errors.
- The temporary demo identity is documented as a limitation.
- No authentication claim is made for Sprint 1.

## Team behavior

- Changes are made through feature branches.
- Pull requests are reviewed.
- The repository setup is documented.
- At least two developers can set up the database and run the backend.
- At least two developers understand the Gateway configuration.
- All five developers can explain the complete request path.
- The final demonstration is repeatable.

---

# 19. Risks and controls

| Risk | Impact | Control |
|---|---|---|
| Different local MySQL setups | Developers cannot reproduce issues. | Document versions, port, database name and credentials convention. |
| phpMyAdmin used instead of API | Demo hides backend defects. | Create and modify data through Angular/API during demonstrations. |
| Shared database accessed by future services | Strong coupling. | Only Community Service owns Sprint 1 tables. |
| Full CRUD without real auth | Unauthorized updates in the prototype. | Use a documented demo-user limitation and plan Identity Service later. |
| Physical deletion of referenced data | Future references may break. | Accept as a Sprint 1 simplification and revisit before Location/Business integration. |
| Too many services | Integration becomes unmanageable. | Create only Community Service and minimal Gateway now. |
| Direct Angular-to-service calls | Deployment coupling. | Route through Gateway in the final flow. |
| Inconsistent API responses | Frontend complexity. | Review and maintain this contract. |
| Late integration | Final demo fails. | Integrate one CRUD slice at a time. |

---

# 20. Future transition after Sprint 1

## Sprint 2

The Location & Matching Service can be introduced. It should eventually become the owner of canonical locations and matching decisions. The Community Service should then reference or consume location decisions through a defined contract rather than implementing real matching internally.

The Identity Service can also replace the fixed demo identity with real authentication and authorization.

## Sprint 3

The Business Service can introduce professional pages, verification, page members and the business wall. It should consume approved relationships and publication data through contracts rather than accessing Community Service tables directly.

## Future AI integration

AI may later assist location/post matching. It should be added behind a matching interface after deterministic rules, evidence handling and manual review are working. The application must remain functional if the AI provider is unavailable.

---

# 21. Final summary for the meeting

The team has made a manageable Sprint 1 decision:

```text
Angular
   ↓
API Gateway
   ↓
Community Service
   ├── Full CRUD for posts
   ├── Full CRUD for comments
   ├── Optional static dummy locations
   ├── Temporary demo user
   └── MySQL persistence
          ↑
      phpMyAdmin for inspection
```

The first implementation action after this report is not to create every future microservice. It is to establish the repository, verify the local MySQL connection, agree on the API contract, and build one complete post CRUD path.

The recommended first vertical slice is:

```text
MySQL connection
  → Community Service health check
  → create post
  → read post
  → update post
  → delete post
  → verify persistence
```

Then add comments, Gateway routing and Angular integration incrementally.

The main objective of Sprint 1 is not to simulate a large enterprise system. It is to prove that the team can build, persist, expose, consume, test and explain one clean business capability using microservice practices.
