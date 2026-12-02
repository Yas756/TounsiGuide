# TounsiGuide — Sprint 1 Microservices Learning and Execution Guide

**Audience:** Five developers building their first microservices project  
**Backend:** Spring Boot  
**Frontend:** Angular  
**Sprint focus:** Distributed community prototype  
**Expected Sprint 1 increment:** Browse the general feed, create a post, view a post, and add a comment through an integrated Angular + Spring Boot system.

---

## 0. How to use this guide

This is a practical learning and execution guide, not another high-level project report. It explains what to do, why it matters, who should lead it, what must be delivered, and what beginners commonly get wrong.

The team should not try to build the entire TounsiGuide platform during this sprint. Sprint 1 is deliberately narrow. Its purpose is to establish:

1. A working development workflow for five people.
2. A small but real microservice environment.
3. A functioning Angular-to-backend integration.
4. Shared API, Git, coding, testing, and documentation practices.
5. A vertical business slice that can be demonstrated to instructors.

The target workflow is:

```text
Open Angular application
        ↓
Load the general feed
        ↓
Open a post
        ↓
Create a new post
        ↓
Add a comment
        ↓
Refresh and see the integrated result
```

At the end of Sprint 1, the team should understand how the pieces fit together. It is better to have a small system that everyone understands than a large collection of services that nobody can integrate or explain.

---

# 1. Sprint 1 objective and boundaries

## 1.1 Sprint goal

> Build and demonstrate the first integrated TounsiGuide slice: an Angular frontend communicates through a clear backend entry point with a Spring Boot Community Service that supports the general feed, post creation, post details, and comments.

## 1.2 What Sprint 1 should prove

Sprint 1 should prove that the team can:

- Create and run a Spring Boot service.
- Create and run an Angular application.
- Define and consume a REST API.
- Route frontend requests through a common backend entry point.
- Work with Git branches and pull requests.
- Integrate code from five developers without waiting until the end.
- Write basic automated tests.
- Demonstrate a complete vertical slice.

## 1.3 What Sprint 1 should not attempt

Do not attempt to complete these items now:

- Full authentication and authorization.
- Business-page verification.
- Location matching.
- AI integration.
- Business walls.
- Advanced moderation.
- Ratings and reviews.
- Full geographic search or maps.
- Notifications.
- Microservice-per-entity decomposition.
- Kubernetes or production-grade cloud orchestration.
- Complex event-driven infrastructure.

These features are not forgotten. They are intentionally postponed so the team can learn the fundamentals and protect the sprint outcome.

## 1.4 Recommended Sprint 1 architecture

For this sprint, create only the following backend components:

```text
                         Angular Frontend
                                |
                                | HTTP/REST
                                v
                    API Gateway or Backend Entry Point
                                |
                                | HTTP/REST routing
                                v
                       Community Service
                         /          \
                        /            \
                 Posts API       Comments API
```

The Identity Service, Location & Matching Service, and Business Service should be planned but not implemented as full services during Sprint 1.

### Why only one business service now?

The purpose is to learn integration without creating unnecessary distributed-system complexity. The Community Service is the first real business capability. The Gateway gives the team an opportunity to learn routing and service boundaries while keeping the number of moving parts small.

If the team creates four or five services immediately, most of the sprint may be consumed by configuration, network failures, duplicated setup, and debugging unrelated to the product.

---

# 2. Before writing code: decisions the team must make

Do not begin by generating five independent applications. Spend a short, structured preparation period agreeing on shared rules. These decisions prevent avoidable integration problems.

## 2.1 Product decisions for Sprint 1

The team must agree on the smallest behavior that will be demonstrated:

| Decision | Recommended Sprint 1 choice | Why |
|---|---|---|
| Can a visitor read the feed? | Yes, if the team wants a public-feed demonstration. | It validates the community-first concept without authentication. |
| Is login required? | No full login in Sprint 1. | Authentication is intentionally deferred. |
| Is a post linked to a Location? | No. Posts are unassociated. | Location matching belongs to Sprint 2. |
| Are comments stored? | Yes. | Comments demonstrate a meaningful second operation. |
| Can users edit/delete posts? | Optional for Sprint 1; implement only if capacity allows. | Ownership requires authentication and can complicate the first slice. |
| Are reports implemented? | No, or only a placeholder backlog item. | Reporting is not necessary for the first integrated flow. |
| Is media upload included? | No. | It adds storage and validation complexity without supporting the core first demonstration. |
| Is the database final? | No. | Sprint 1 should use a simple, replaceable persistence approach. |

Record these decisions in a short `docs/decisions/sprint-1-decisions.md` file. The purpose is not bureaucracy. It prevents each developer from implementing a different interpretation.

## 2.2 Architecture decisions for Sprint 1

Agree on these points before implementation:

1. The Community Service owns posts and comments.
2. The Gateway is the frontend entry point.
3. Angular does not call the Community Service directly in the final demonstration.
4. The Gateway does not contain business logic for posts.
5. The Community Service does not know about Angular components.
6. No service accesses another service's database directly.
7. Authentication is deferred, but the design must not make future authentication impossible.
8. All API responses use a shared error and pagination approach, even if pagination is minimal initially.
9. The team will use REST for Sprint 1; no message broker is required yet.
10. All developers can run the system locally using documented commands.

## 2.3 Definition of done

Agree on a single definition of done before creating the first task:

A task is done only when:

- The code is committed to a branch.
- The branch is pushed to the shared repository.
- A pull request has been reviewed by at least one other developer.
- Automated tests relevant to the change pass.
- The code is integrated into the current development branch.
- The API or UI behavior is documented when applicable.
- The feature can be demonstrated or verified.
- No known breaking change is left undocumented.

“Works on my machine” is not a definition of done.

---

# 3. Repository and project organization

## 3.1 Recommended repository structure

For a beginner team, a monorepo is easier to coordinate than several unrelated repositories. Use one repository with clear service and frontend directories.

```text
TounsiGuide/
├── README.md
├── .gitignore
├── .editorconfig
├── docs/
│   ├── architecture/
│   │   ├── sprint-1-context.md
│   │   └── service-boundaries.md
│   ├── api/
│   │   ├── community-api.md
│   │   └── error-format.md
│   ├── decisions/
│   │   └── sprint-1-decisions.md
│   └── development/
│       ├── local-setup.md
│       └── contribution-guide.md
├── backend/
│   ├── community-service/
│   │   ├── pom.xml or build.gradle
│   │   ├── src/main/java/...
│   │   ├── src/main/resources/...
│   │   └── src/test/...
│   └── api-gateway/
│       ├── pom.xml or build.gradle
│       ├── src/main/java/...
│       ├── src/main/resources/...
│       └── src/test/...
├── frontend/
│   └── web-app/
│       ├── package.json
│       ├── angular.json
│       ├── src/
│       └── tests/
├── infrastructure/
│   └── local/
│       └── docker-compose.yml
└── .github/
    └── workflows/
        └── ci.yml
```

The exact build tool can be selected by the team. Spring Boot with Maven or Gradle can work. The important point is consistency: choose one and document it.

## 3.2 Why a monorepo is appropriate now

A monorepo gives the team:

- One place for shared documentation.
- One pull-request workflow.
- Easier local setup.
- Easier end-to-end testing.
- Visible service boundaries without repository coordination overhead.
- A single CI pipeline for the Sprint 1 system.

Separate repositories may become useful later, but they create additional coordination cost before the team understands the boundaries.

## 3.3 Repository rules

The default branch should always be in a runnable state. Developers should not push unfinished work directly to it.

Recommended protected branches:

```text
main       → stable and demonstrable
 develop   → integrated sprint work
 feature/* → individual changes
 fix/*     → bug fixes
 docs/*    → documentation-only changes
```

If repository protection is not available, enforce the rules socially and through pull requests.

---

# 4. Git workflow for beginners

## 4.1 Recommended branching strategy

Use short-lived feature branches based on `develop`:

```text
main
  ↑
  └── develop
         ↑
         ├── feature/community-post-api
         ├── feature/angular-feed
         ├── feature/gateway-routing
         ├── docs/sprint-1-setup
         └── test/community-integration
```

### Basic workflow

```bash
git switch develop
git pull origin develop
git switch -c feature/community-post-api
# make a small change
git add .
git commit -m "feat(community): add post creation endpoint"
git push -u origin feature/community-post-api
# open pull request into develop
```

After review and merge:

```bash
git switch develop
git pull origin develop
git branch -d feature/community-post-api
```

## 4.2 Branch naming

Use names that explain the work:

```text
feature/community-post-api
feature/community-comment-api
feature/angular-feed
feature/gateway-community-routing
chore/project-documentation
fix/community-invalid-post
 test/community-post-api
```

Avoid names such as:

```text
my-branch
new-code
final-version
work
last-update
```

Those names provide no information during team coordination.

## 4.3 Commit conventions

Use small, focused commits. Recommended format:

```text
<type>(<scope>): <short description>
```

Examples:

```text
feat(community): add post creation endpoint
feat(frontend): render general feed
fix(gateway): correct community route
 test(community): cover empty post validation
docs(setup): explain local startup commands
chore(ci): add backend test workflow
```

Do not combine unrelated work in one commit. A commit that changes Java, Angular, documentation, and CI for unrelated reasons is difficult to review and revert.

## 4.4 Pull-request checklist

Every pull request should answer:

- What problem does this change solve?
- Which user story or task does it address?
- How can a reviewer test it?
- Which files or services changed?
- Does it change an API contract?
- Are tests included or updated?
- Are local setup instructions affected?
- Are there known limitations?

A pull request should be small enough that another team member can understand it in one review session.

## 4.5 Review behavior

Code review is not a personal judgment. It protects the project.

Reviewers should check:

- Correctness.
- Naming and readability.
- Test coverage.
- API consistency.
- Service-boundary violations.
- Accidental secrets or local configuration.
- Unnecessary complexity.
- Compatibility with future sprints.

The author remains responsible for explaining the change and responding to review comments.

---

# 5. Shared coding and naming standards

## 5.1 General rules

Use these rules across Angular, Spring Boot, documentation, and configuration:

- Use English for code identifiers.
- Use meaningful names rather than abbreviations.
- Keep methods and components focused.
- Avoid large classes that handle HTTP, business logic, and persistence together.
- Do not duplicate business rules in the frontend and backend.
- Keep configuration outside source code when possible.
- Never commit passwords, tokens, private keys, or local machine paths.
- Prefer explicit code over clever code.
- Document decisions, not obvious syntax.

## 5.2 Spring Boot naming

Recommended examples:

```text
PostController
PostService
PostRepository
PostRequest
PostResponse
PostMapper
CommentController
```

Use packages organized by feature rather than only by technical layer when practical:

```text
com.tounsiguide.community.post
├── PostController
├── PostService
├── PostRepository
├── PostRequest
└── PostResponse
```

For a beginner project, a clear layered structure is also acceptable. The important rule is to prevent controllers from containing business logic.

### Backend responsibility separation

```text
Controller → receives HTTP request and returns response
Service    → applies business rules
Repository → accesses persistence
DTO        → defines API input/output shape
```

Do not expose persistence entities directly as the public API model unless the team has explicitly accepted the trade-off.

## 5.3 Angular naming

Recommended examples:

```text
feed-page.component.ts
post-detail.component.ts
create-post-form.component.ts
community-api.service.ts
post.model.ts
comment.model.ts
```

Keep API access in Angular services:

```text
Component → presentation and user interaction
Service   → HTTP calls and API mapping
Model     → typed data structures
```

Do not place raw HTTP calls in every component.

## 5.4 REST naming rules

Use nouns for resources:

```text
GET    /api/v1/posts
GET    /api/v1/posts/{postId}
POST   /api/v1/posts
GET    /api/v1/posts/{postId}/comments
POST   /api/v1/posts/{postId}/comments
```

Avoid action-heavy URLs when a resource operation is enough:

```text
Avoid:  POST /api/createNewPost
Prefer: POST /api/v1/posts
```

Use HTTP methods consistently:

| Method | Typical meaning |
|---|---|
| GET | Read resource(s). |
| POST | Create a resource or trigger a non-idempotent operation. |
| PUT | Replace a resource. |
| PATCH | Partially update a resource. |
| DELETE | Remove or logically delete a resource. |

Use versioned paths from the beginning:

```text
/api/v1/posts
```

This creates room for future changes without immediately breaking the frontend.

## 5.5 HTTP status conventions

| Situation | Status |
|---|---:|
| Successful read | 200 OK |
| Successful creation | 201 Created |
| Successful operation with no body | 204 No Content |
| Invalid input | 400 Bad Request |
| Unauthenticated request later | 401 Unauthorized |
| Authenticated but not allowed later | 403 Forbidden |
| Resource not found | 404 Not Found |
| Conflict | 409 Conflict |
| Unexpected server error | 500 Internal Server Error |

Use one shared error format, for example:

```json
{
  "timestamp": "2026-11-01T12:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "The post content is invalid",
  "path": "/api/v1/posts",
  "details": [
    {
      "field": "content",
      "message": "Content must not be blank"
    }
  ]
}
```

The exact fields can change, but every service should not invent a different error shape.

---

# 6. Team communication and collaboration

## 6.1 Daily coordination

Hold a short daily meeting. Each person answers:

1. What did I complete?
2. What will I do next?
3. What is blocking me?
4. Do I need another service or team member to continue?

Do not turn the daily meeting into a long technical debate. Record deeper discussions separately.

## 6.2 Shared technical decisions

When a decision affects more than one service, record it in `docs/decisions/`.

Examples:

- Whether the Gateway uses a particular routing approach.
- Whether IDs are UUIDs or numeric values.
- Whether dates are stored and transmitted in UTC.
- Whether the first database is in-memory or relational.
- How errors are represented.
- How API versions are named.

A decision record should include:

```text
Decision:
Context:
Options considered:
Chosen option:
Reason:
Consequences:
Date:
Participants:
```

## 6.3 Service ownership without silos

Each service should have:

- A primary developer responsible for coordination.
- A secondary developer who understands the service.
- A shared README.
- At least one test that another developer can run.

The primary owner is not the only person allowed to change the service. The purpose is coordination, not isolation.

## 6.4 Pairing and rotation

Use pairing for unfamiliar or high-risk tasks:

- Pair on the first Spring Boot service setup.
- Pair on the Gateway configuration.
- Pair on the first API contract.
- Pair on the first end-to-end test.
- Rotate one frontend/backend pairing before the Sprint Review.

This avoids a situation where only one person understands the system integration.

---

# 7. Five-person responsibility allocation

The allocation below assigns primary coordination responsibility while keeping work collaborative.

| Developer | Primary focus | Secondary responsibility |
|---|---|---|
| **Developer 1** | Community Service foundation and post API | API conventions and backend review. |
| **Developer 2** | Community Service comments and tests | Persistence and test support. |
| **Developer 3** | API Gateway and local integration | CI, environment setup, and troubleshooting. |
| **Developer 4** | Angular application and feed UI | Frontend API integration and UX consistency. |
| **Developer 5** | Angular forms/detail UI and end-to-end validation | Documentation, demo preparation, and cross-service testing. |

This is not a permanent division of the entire project. It is a Sprint 1 coordination model. Everyone should understand the complete workflow.

## 7.1 Work that can happen in parallel

After the initial contracts are agreed:

```text
Developer 1 → Post API
Developer 2 → Comment API and backend tests
Developer 3 → Gateway and local startup
Developer 4 → Angular feed using mock data
Developer 5 → Angular post form/detail and E2E test plan
```

## 7.2 Work that depends on another task

| Dependent task | Depends on |
|---|---|
| Angular integration with real API | API contract and reachable endpoint. |
| Gateway routing | Community Service route and service location. |
| End-to-end test | Gateway, Community Service, and Angular flow. |
| Final demo | All core features merged into `develop`. |
| CI pipeline | Build commands and test commands agreed. |

## 7.3 Important team rule

Do not allow the frontend to wait two weeks for the backend. Do not allow the backend to build endpoints without showing the frontend team how they will be consumed. Use the API contract and mock responses to work in parallel.

---

# 8. Step-by-step Sprint 1 execution plan

The exact number of days depends on the academic schedule. The sequence matters more than the calendar length.

## Phase 0 — Sprint kickoff and alignment

### Task 0.1 — Confirm the Sprint 1 target

**Objective:** Agree on the exact demonstrable workflow.

**Why it is necessary:** Without a shared target, every developer will optimize for a different result. One person may build a database, another a polished page, and nobody may have an integrated flow.

**Responsible:** Entire team; Developer 5 records the decision.

**Expected deliverable:** `docs/decisions/sprint-1-decisions.md` containing the selected scope.

**Common beginner mistakes:**

- Adding features because they sound useful.
- Treating all master-prompt requirements as Sprint 1 requirements.
- Confusing a design idea with an accepted requirement.

**Connection to the final architecture:** The first slice establishes the Community Service as the owner of posts and comments, which later services will reference rather than duplicate.

### Task 0.2 — Define the vertical slice

**Objective:** Write the exact user journey and acceptance criteria.

**Recommended acceptance criteria:**

- The Angular application starts.
- The feed can be loaded through the Gateway.
- A user can submit a valid post.
- The new post can be retrieved.
- A comment can be submitted for a post.
- Invalid post and comment input produces a clear error.
- The workflow works from a clean local setup.

**Responsible:** Developers 1, 4, and 5; all members review.

**Expected deliverable:** A small acceptance checklist in the README or sprint notes.

**Common mistakes:** Writing criteria such as “the feature works” without stating how it will be tested.

**Connection:** These criteria become the Sprint Review script and the basis for the end-to-end test.

---

## Phase 1 — Repository and standards setup

### Task 1.1 — Create the repository structure

**Objective:** Establish the monorepo directories before creating services.

**Why:** Shared structure prevents every developer from inventing a different layout.

**Responsible:** Developer 3 leads; Developer 5 documents.

**Expected deliverable:** Repository skeleton with `backend`, `frontend`, `docs`, and `infrastructure` directories.

**Common mistakes:**

- Putting all code in the repository root.
- Committing IDE-specific files.
- Creating service folders with inconsistent names.

**Connection:** Future services will be added predictably without reorganizing the repository mid-project.

### Task 1.2 — Add `.gitignore` and `.editorconfig`

**Objective:** Prevent machine-specific files and formatting disagreements.

**Why:** Teams lose time when generated files, IDE folders, build output, or line endings appear in pull requests.

**Responsible:** Developer 3.

**Expected deliverable:** Root-level `.gitignore` covering Java, Maven/Gradle, Angular, Node, IDEs, logs, environment files, and build output; `.editorconfig` covering indentation and line endings.

**Common mistakes:** Committing `.env`, `target/`, `node_modules/`, `.idea/`, or personal IDE settings.

### Task 1.3 — Establish Git branches and pull-request rules

**Objective:** Make collaboration safe from the first change.

**Responsible:** Developer 5 leads process documentation; Developer 3 configures repository settings if available.

**Expected deliverable:** `docs/development/contribution-guide.md` describing:

- `main` and `develop` branches.
- Feature branch naming.
- Commit format.
- Pull-request review requirement.
- How to run tests before opening a pull request.

**Common mistakes:**

- Working directly on `main`.
- Keeping one branch for the entire sprint.
- Making huge commits at the end.
- Merging without review because the deadline is near.

### Task 1.4 — Choose build and runtime conventions

**Objective:** Ensure all five developers use compatible versions.

**Decisions to record:**

- Java version.
- Spring Boot version.
- Maven or Gradle.
- Node.js version.
- Angular version.
- Package manager.
- Local database decision, if any.
- How services are started.

**Responsible:** Developers 1, 3, and 4; entire team approves.

**Expected deliverable:** A “Prerequisites” section in `README.md` and a local setup document.

**Common mistakes:** Assuming everyone has the same JDK or Node version.

**Connection:** Reproducible local setup is necessary before integration and CI can be trusted.

---

## Phase 2 — API contract design before implementation

### Task 2.1 — Define the post resource

**Objective:** Agree on the first API shape before Spring Boot and Angular evolve separately.

**Recommended Sprint 1 post representation:**

```json
{
  "id": "post-123",
  "content": "A useful local recommendation",
  "authorName": "Demo User",
  "createdAt": "2026-11-01T12:00:00Z",
  "status": "PUBLISHED",
  "commentsCount": 0
}
```

Do not include `locationId` as a required field in Sprint 1. The future domain may add location associations, but publication must remain possible without one.

**Responsible:** Developer 1 leads; Developers 4 and 5 review from Angular needs.

**Expected deliverable:** API contract document and example JSON.

**Common mistakes:**

- Exposing database-specific field names without thinking about API consumers.
- Using different names in Java and Angular without a deliberate mapping.
- Making future fields mandatory before their feature exists.

### Task 2.2 — Define the comment resource

**Recommended endpoints:**

```text
GET  /api/v1/posts/{postId}/comments
POST /api/v1/posts/{postId}/comments
```

**Recommended request:**

```json
{
  "content": "This sounds useful."
}
```

**Recommended response:**

```json
{
  "id": "comment-456",
  "postId": "post-123",
  "content": "This sounds useful.",
  "authorName": "Demo User",
  "createdAt": "2026-11-01T12:05:00Z"
}
```

**Responsible:** Developer 2 leads; Developers 4 and 5 review.

### Task 2.3 — Define error responses

**Objective:** Make frontend error handling predictable.

**Expected deliverable:** Shared error example and list of validation codes.

**Common mistake:** Returning a different error shape from every endpoint. This forces Angular to contain service-specific error logic.

### Task 2.4 — Decide how API contracts are stored

For Sprint 1, a Markdown contract with example requests and responses is sufficient. OpenAPI can be introduced if the team already knows it or wants to learn it without delaying the sprint.

Do not generate a large formal specification that nobody maintains. The contract must reflect the actual API.

---

## Phase 3 — Spring Boot Community Service

### Task 3.1 — Generate the Community Service

**Objective:** Create a clean, independently runnable Spring Boot application.

**Responsible:** Developer 1 leads; Developer 2 pairs.

**Expected deliverable:**

```text
backend/community-service
```

The service should:

- Start successfully.
- Expose a health endpoint.
- Have a clear package name.
- Have a test that starts or exercises the application.
- Have documented startup commands.

**Common mistakes:**

- Copying configuration from an unrelated tutorial without understanding it.
- Adding many dependencies “just in case.”
- Creating a service that only starts inside an IDE.
- Not recording the port.

**Connection:** Every future business service will follow the same baseline pattern.

### Task 3.2 — Implement the post API

**Objective:** Support listing, retrieving, and creating posts.

**Recommended endpoints:**

```text
GET  /api/v1/posts
GET  /api/v1/posts/{postId}
POST /api/v1/posts
```

**Responsible:** Developer 1.

**Expected deliverable:** Controller, request/response DTOs, service layer, persistence or temporary storage, validation, and tests.

**Recommended validation:**

- Content is required.
- Content has a reasonable maximum length.
- Blank content is rejected.
- Created time is generated by the backend.
- Status starts as `PUBLISHED` for the Sprint 1 demo.

**Common mistakes:**

- Accepting every input without validation.
- Returning internal exceptions directly to the client.
- Putting all logic inside the controller.
- Using a global mutable list without considering test isolation.

**Connection:** The post API becomes the source that Location Service will later analyze. It must not require location data now.

### Task 3.3 — Implement the comment API

**Objective:** Allow comments to be created and retrieved for a post.

**Responsible:** Developer 2.

**Expected deliverable:**

```text
GET  /api/v1/posts/{postId}/comments
POST /api/v1/posts/{postId}/comments
```

**Validation:**

- The post must exist.
- Comment content must not be blank.
- Comment content must have a maximum length.
- The backend generates the timestamp.

**Common mistakes:**

- Accepting a comment for a non-existent post.
- Duplicating post retrieval logic in multiple controllers.
- Treating a comment that mentions a place as an association. In TounsiGuide, it is only discussion content in Sprint 1.

**Connection:** In Sprint 2, comments may provide location evidence. Keeping comments as normal content now preserves that future path without making comments responsible for association decisions.

### Task 3.4 — Add error handling and validation

**Objective:** Return predictable errors from the service.

**Responsible:** Developer 1 leads; Developer 2 adds endpoint cases.

**Expected deliverable:** Shared error response and tests for invalid input and missing resources.

**Common mistakes:**

- Returning HTTP 200 with an error message inside the body.
- Returning stack traces to the frontend.
- Forgetting to test invalid requests.

---

## Phase 4 — API Gateway or common entry point

### Task 4.1 — Decide whether to introduce the Gateway now

**Recommendation:** Introduce a minimal Gateway in Sprint 1 if the team has enough capacity to understand it. Do not make it an enterprise gateway.

### Why introduce it now?

- Angular has one backend entry point.
- Future services can be added behind the same entry point.
- Routing responsibility is demonstrated early.
- The frontend does not need to know each service's network address.

### Why keep it minimal?

Authentication, rate limiting, advanced observability, and complex policies can wait. The Gateway should route requests, not contain post business logic.

### Task 4.2 — Create and configure the Gateway

**Objective:** Route `/api/v1/posts/**` to the Community Service.

**Responsible:** Developer 3 leads; Developer 1 pairs.

**Expected deliverable:**

```text
backend/api-gateway
```

The Gateway must:

- Start independently.
- Know the Community Service location through configuration.
- Route post and comment calls.
- Return sensible behavior when the Community Service is unavailable.
- Document its local port and routes.

**Common mistakes:**

- Hardcoding a developer's machine IP.
- Putting business rules in route configuration.
- Making Angular call both Gateway and direct service URLs.
- Adding security filters before the team understands routing.

### Task 4.3 — Test Gateway routing

Test:

```text
Angular or HTTP client → Gateway → Community Service → response
```

Also test the failure path:

```text
Community Service unavailable → Gateway returns a clear failure → Angular shows an error state
```

**Connection:** This is the team's first real microservice integration. The failure test is as important as the success test.

---

## Phase 5 — Angular frontend development

Frontend development must proceed throughout the sprint, not after the backend is “finished.”

### Task 5.1 — Initialize the Angular application

**Objective:** Create a clean frontend application with agreed structure.

**Responsible:** Developer 4 leads; Developer 5 pairs.

**Expected deliverable:**

```text
frontend/web-app
```

Suggested structure:

```text
src/app/
├── core/
│   ├── api/
│   ├── layout/
│   └── models/
├── features/
│   └── community/
│       ├── feed/
│       ├── post-detail/
│       ├── post-form/
│       └── comment-list/
└── shared/
    ├── loading/
    ├── error-state/
    └── empty-state/
```

Do not over-engineer the frontend architecture. The purpose is to separate shared infrastructure, feature components, and reusable UI states.

### Task 5.2 — Build the feed with mock data first

**Objective:** Allow frontend work to proceed before the backend is ready.

**Responsible:** Developer 4.

**Expected deliverable:** Feed screen rendering representative post data.

**Why mock first?**

- The UI can be developed in parallel.
- The team can discuss the user experience before integration.
- Backend delays do not stop frontend progress.
- The mock data exposes missing fields in the API contract early.

**Common mistakes:**

- Leaving mock data permanently wired into production behavior.
- Creating mock data with fields not present in the real contract.
- Making the UI depend on unrealistic response timing.

### Task 5.3 — Create Angular API services

**Objective:** Isolate HTTP calls from components.

**Responsible:** Developer 5 leads; Developer 4 reviews.

**Recommended services:**

```text
CommunityApiService
```

Responsibilities:

- `getPosts()`
- `getPost(id)`
- `createPost(request)`
- `getComments(postId)`
- `createComment(postId, request)`

The service should use the Gateway base URL from configuration, not a hardcoded service URL.

### Task 5.4 — Integrate the real feed API

**Objective:** Replace the mock feed with the Gateway response.

**Sequence:**

1. Keep the mock data implementation available behind a simple development switch if useful.
2. Point `CommunityApiService` to the Gateway.
3. Map the response to typed Angular models.
4. Display loading and error states.
5. Test empty results.
6. Remove accidental direct calls to the Community Service.

**Responsible:** Developers 4 and 5; Developer 3 supports routing issues.

### Task 5.5 — Build post creation and comments

**Objective:** Complete the user-facing vertical slice.

**Responsible:** Developer 5 leads; Developer 2 validates the API behavior.

**Expected behavior:**

- Form validates blank content.
- Submit button shows a pending state.
- Successful creation updates or refreshes the feed.
- Errors are readable.
- Comment submission is tied to the correct post.

**Common mistakes:**

- Allowing multiple submissions while the first request is pending.
- Hiding all backend errors behind a generic message.
- Updating only local UI state in a way that diverges from backend data.

---

# 9. Integration strategy while components are developed in parallel

## 9.1 Contract-first, not dependency-first

Frontend and backend developers should agree on the request and response shape before both sides are complete. This does not mean writing a huge specification. It means agreeing on the fields needed for the current workflow.

The contract is a team agreement:

```text
Backend promises a response shape.
Frontend consumes that shape.
Both sides test against the same examples.
```

## 9.2 Use mock responses

While the backend is incomplete, Angular can use local mock responses with the same structure as the planned API.

Example:

```json
[
  {
    "id": "post-1",
    "content": "A local recommendation",
    "authorName": "Demo User",
    "createdAt": "2026-11-01T12:00:00Z",
    "status": "PUBLISHED",
    "commentsCount": 1
  }
]
```

Do not invent fields casually. If the frontend needs a field, discuss whether it belongs in the API contract.

## 9.3 Integrate early

Do not wait until every endpoint and screen is complete. Integrate in this order:

```text
Health check
  ↓
GET feed through Gateway
  ↓
POST a post through Gateway
  ↓
GET post detail
  ↓
POST a comment
  ↓
GET comments
  ↓
Handle errors and service outage
```

Each step should be merged and demonstrated before adding the next one.

## 9.4 Avoid shared database shortcuts

The Angular application must not access the database. The Gateway must not access the Community Service database. Future services must not access the Community Service database directly.

Correct:

```text
Angular → Gateway → Community Service → Community database
```

Incorrect:

```text
Angular → database
Business Service → Community database
Location Service → Community database tables
```

Data ownership is one of the central lessons of microservices.

---

# 10. Testing strategy for Sprint 1

## 10.1 Test pyramid

Use several levels of tests:

```text
Many unit tests
        ↑
Some service/API integration tests
        ↑
A small number of end-to-end tests
```

Do not write only one large end-to-end test. It is slow and difficult to diagnose. Do not write only unit tests that never prove the services communicate.

## 10.2 Backend unit tests

Test:

- Valid post creation.
- Blank content rejection.
- Maximum content length.
- Valid comment creation.
- Comment for missing post.
- Post retrieval.
- Missing post behavior.

## 10.3 Controller/API tests

Test:

- HTTP methods and paths.
- Status codes.
- JSON shapes.
- Validation errors.
- Not-found errors.

## 10.4 Gateway tests

Test:

- Route reaches the Community Service.
- Response passes through correctly.
- Failure is handled when the target service is unavailable.

## 10.5 Angular tests

Test:

- Feed renders posts.
- Empty state renders when there are no posts.
- Error state renders when API fails.
- Post form rejects blank input.
- Comment submission calls the expected API service.

## 10.6 End-to-end test

The minimum E2E scenario is:

```text
Start services
  → load Angular feed
  → create a post
  → retrieve or display the post
  → add a comment
  → verify the comment appears
```

The exact testing tool is a team decision. The important point is that at least one test proves the integrated path.

---

# 11. Local development and environment setup

## 11.1 The “one command” target

By the end of Sprint 1, a new developer should be able to follow the README and run the system with a small number of commands.

Possible structure:

```bash
# terminal 1
cd backend/community-service
./mvnw spring-boot:run

# terminal 2
cd backend/api-gateway
./mvnw spring-boot:run

# terminal 3
cd frontend/web-app
npm install
npm start
```

If Docker Compose is used:

```bash
docker compose -f infrastructure/local/docker-compose.yml up --build
```

Do not introduce Docker only to look professional. Use it if it makes the environment reproducible and the team understands the commands.

## 11.2 Configuration rules

Use configuration for:

- Service ports.
- Community Service URL used by the Gateway.
- Gateway URL used by Angular.
- Database connection information if applicable.

Do not hardcode environment-specific values in Java or TypeScript source files.

Use safe development defaults, but do not commit secrets.

## 11.3 Health endpoints

Every backend service should expose a simple health or readiness endpoint. For Sprint 1:

```text
GET /actuator/health
```

or an equivalent documented endpoint.

A health endpoint helps distinguish:

- The service is not running.
- The service is running but the route is wrong.
- The service is running but its dependency is unavailable.

---

# 12. Suggested day-by-day or phase-by-phase schedule

Adapt the timing to the actual sprint length. The order is the important part.

## Phase A — Alignment and setup

**Team activities:**

- Confirm scope and acceptance criteria.
- Create repository structure.
- Agree on versions and commands.
- Agree on API conventions.
- Create branches and issue/task board.

**Exit condition:** Every developer can clone the repository, understand the structure, and describe the Sprint 1 demo.

## Phase B — First service and frontend skeleton

**Backend:**

- Generate Community Service.
- Add health endpoint.
- Add first post endpoint.

**Frontend:**

- Generate Angular app.
- Add navigation and feed layout.
- Add mock data.

**Integration:**

- Agree on first response shape.
- Run the backend and frontend separately.

**Exit condition:** Backend returns a sample post and Angular can render an equivalent mock.

## Phase C — Post flow

**Backend:**

- Finish post list, detail, and create operations.
- Add validation and errors.

**Frontend:**

- Replace mock feed with real API.
- Add creation form.
- Add loading and error states.

**Integration:**

- Angular calls the Gateway or agreed entry point.

**Exit condition:** A real post can be created through Angular and retrieved from the backend.

## Phase D — Gateway and comments

**Backend:**

- Configure Gateway routing.
- Add comment endpoints.

**Frontend:**

- Add post detail and comments.
- Add comment form.

**Integration:**

- Test Angular → Gateway → Community Service for both posts and comments.

**Exit condition:** The full Sprint 1 workflow works through the common entry point.

## Phase E — Quality and review preparation

**Team activities:**

- Add unit, API, Angular, and E2E tests.
- Fix integration failures.
- Clean documentation.
- Prepare demo data.
- Rehearse the Sprint Review.
- Record deferred decisions and Sprint 2 backlog.

**Exit condition:** A clean machine can run the documented workflow and the team can explain the architecture.

---

# 13. Common beginner mistakes and how to avoid them

## Mistake 1 — Creating too many services

**Problem:** The team creates services for posts, comments, users, reports, search, notifications, and AI before one flow works.

**Correction:** Keep posts and comments in Community Service for Sprint 1. Add services only when there is a real boundary and a learning objective.

## Mistake 2 — Treating the Gateway as a business service

**Problem:** The Gateway validates post rules or writes domain data.

**Correction:** The Gateway routes and applies cross-cutting concerns later. Community rules belong in Community Service.

## Mistake 3 — Letting Angular call every service directly

**Problem:** The frontend contains service addresses and becomes tightly coupled to deployment details.

**Correction:** Use the Gateway or common entry point in the final flow.

## Mistake 4 — Sharing a database between services

**Problem:** Developers bypass APIs and modify another service's tables directly.

**Correction:** The owning service exposes an API. In Sprint 1, only Community Service owns post and comment data.

## Mistake 5 — Building the backend in isolation

**Problem:** The backend team produces endpoints that the frontend cannot easily consume.

**Correction:** Define API examples early and integrate one endpoint at a time.

## Mistake 6 — Building the UI with permanent mock data

**Problem:** The interface looks complete but never proves service integration.

**Correction:** Use mocks temporarily, then replace them with Gateway calls before the review.

## Mistake 7 — Adding authentication too early

**Problem:** The team spends most of Sprint 1 configuring identity instead of demonstrating the product.

**Correction:** Use controlled demo access now, document the future security boundary, and introduce real authentication in Sprint 2 unless a blocking requirement appears.

## Mistake 8 — Putting business logic in controllers

**Problem:** Controllers become large and difficult to test.

**Correction:** Controllers translate HTTP; services apply business rules; repositories access persistence.

## Mistake 9 — Treating error handling as optional

**Problem:** A service failure produces a blank page or stack trace.

**Correction:** Define error responses and frontend error states in Sprint 1.

## Mistake 10 — Merging everything on the final day

**Problem:** Integration failures appear too late to fix.

**Correction:** Merge and test vertical slices continuously.

## Mistake 11 — One person understands the entire integration

**Problem:** The team depends on one “integration expert.”

**Correction:** Pair on Gateway, API contract, and E2E testing; rotate explanations and review sessions.

## Mistake 12 — Confusing a comment with a location association

**Problem:** A comment saying “Café Medina” automatically attaches the post to that place.

**Correction:** In Sprint 1, it is only comment content. Sprint 2 will introduce evidence and controlled association.

---

# 14. What instructors should be able to see at Sprint Review

The Sprint Review should not be a slide presentation only. It should be a live, repeatable demonstration.

## Recommended demonstration script

1. Show the repository structure briefly.
2. Start the Community Service.
3. Start the Gateway.
4. Start the Angular application.
5. Open the general feed.
6. Show existing demonstration posts.
7. Open a post detail.
8. Add a new post from Angular.
9. Confirm the backend response.
10. Show the new post in the feed.
11. Add a comment.
12. Refresh or reload the page.
13. Show the comment again.
14. Demonstrate one validation error.
15. Stop the Community Service and show the frontend error state or Gateway failure response.
16. Explain what was intentionally postponed and why.
17. Show the API contract and one automated integration test.

## Questions the team should be able to answer

- Which service owns posts?
- Why does Angular call the Gateway rather than the Community Service directly?
- What happens if the Community Service is unavailable?
- Where is business logic located?
- How did the team work in parallel?
- What is the API contract?
- How are errors represented?
- What will become a separate service in Sprint 2?
- Why is authentication not complete yet?
- How will a future Location Service use posts without owning them?

If the team cannot answer these questions, the sprint is not only an implementation problem; it is a learning gap that must be addressed in the review preparation.

---

# 15. Sprint 1 success criteria

Sprint 1 is successful when all of the following are true:

## Product behavior

- Angular displays the general feed.
- Angular can create a post.
- Angular can display post details.
- Angular can add a comment.
- The post and comment data come from the backend rather than permanent mock data.
- A post does not require a Location or BusinessPage.

## Architecture

- Community Service owns posts and comments.
- The Gateway or common entry point is used by Angular.
- The Gateway does not contain post business logic.
- The system has clear service boundaries.
- No service accesses another service's database directly.

## Engineering practice

- The repository structure is documented.
- Developers use feature branches and pull requests.
- API contracts and error formats are documented.
- At least one reviewer approves changes.
- The local setup works from a clean checkout.
- Unit, API, Angular, and at least one end-to-end integration test exist.
- The team can explain its decisions and limitations.

## Learning outcome

Each team member should be able to explain:

- What a microservice is in this project.
- Why the Community Service owns posts.
- How Angular reaches the backend.
- What the Gateway does and does not do.
- How a REST request travels through the system.
- How a pull request reaches the integrated branch.
- How Sprint 2 can add locations without rewriting the Community Service.

---

# 16. Intentionally postponed work for Sprint 2 and later

Document these items so postponement is understood as deliberate scope control, not forgotten work.

| Deferred item | Planned direction |
|---|---|
| Authentication | Introduce Identity Service or approved external identity solution in Sprint 2 or 3. |
| Authorization | Enforce resource ownership and roles at the owning service. |
| Location directory | Add Location & Matching Service in Sprint 2. |
| Association evidence | Add controlled suggestion and association lifecycle in Sprint 2. |
| Business pages | Add Business Service in Sprint 3. |
| Business wall | Build as an eligible view over associated content in Sprint 3. |
| AI matching | Add an optional provider behind the matching interface after rules/manual flow works. |
| Notifications | Defer until core workflows are stable. |
| Maps and geographic discovery | Decide after MVP needs are validated. |
| Ratings and reputation | Remain outside Sprint 1 unless explicitly re-scoped. |

---

# 17. Final advice to the team

Do not measure Sprint 1 by how many classes, endpoints, or services were created. Measure it by whether five beginners can jointly explain and run one complete workflow.

The most valuable Sprint 1 outcome is not merely:

```text
“We created a Spring Boot service and an Angular app.”
```

It is:

```text
“We defined a service boundary, agreed on an API contract,
worked in parallel, integrated through a Gateway,
tested the result, and can explain why the next service
can be added without taking ownership of the wrong data.”
```

That foundation is what will make Sprint 2 location matching and Sprint 3 business pages manageable. A small, clean, integrated first slice is the correct starting point for a team learning microservices for the first time.
