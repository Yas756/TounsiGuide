# TounsiGuide — UML Documentation of the Current System (Sprint 1)

**Status:** Reflects the running system on 2026-11-05  
**Notation:** PlantUML in Markdown. Render with the PlantUML plugin of IntelliJ IDEA / VS Code, or paste a block into <https://www.plantuml.com/plantuml>.  
**Read with:** `01_Technical_Increment_Report.md` (why) and `docs/api/community-service-api.md` (exact JSON).

---

## Contents

1. [How the system works today](#1-how-the-system-works-today)
2. [Deployment view](#2-deployment-view)
3. [Component views](#3-component-views)
4. [Sequence diagrams of the key workflows](#4-sequence-diagrams-of-the-key-workflows)
5. [Domain and data model](#5-domain-and-data-model)
6. [Frontend behaviour](#6-frontend-behaviour)
7. [Responsibilities and dependencies](#7-responsibilities-and-dependencies)
8. [Target view after Sprint 3](#8-target-view-after-sprint-3)

---

## 1. How the system works today

TounsiGuide runs as **four processes on a developer machine**:

1. **Angular web app** (port 4200) renders the feed and post pages in the browser.
2. **API Gateway** (port 8080) is the only backend address the browser knows. It matches the URL path and forwards the request to the right service. It also answers CORS preflight requests.
3. **Community Service** (port 8081) holds all Sprint 1 business logic: posts, comments and the temporary location catalog. It follows a layered design: controller → service → repository.
4. **MySQL** (port 3306) stores the `posts`, `comments` and `dummy_locations` tables. Only the Community Service connects to it.

Every request flows **browser → Gateway → service → database**, and the response travels back the same way. There are no service-to-service calls and no messaging yet. Identity is a fixed demo user assigned by the service.

---

## 2. Deployment view

```plantuml
@startuml deployment
title TounsiGuide — Local deployment (Sprint 1)
skinparam shadowing false

node "Developer machine" {
  node "Browser" {
    artifact "Angular app\n(tounsiguide-web)" as ng
  }
  node "Node.js dev server :4200" as devsrv
  node "JVM :8080" {
    component "API Gateway\nSpring Cloud Gateway MVC" as gw
  }
  node "JVM :8081" {
    component "Community Service\nSpring Boot 4" as cs
  }
  database "MySQL :3306\ntounsiguide_community" as db
  node "phpMyAdmin" as pma
}

devsrv ..> ng : serves bundle
ng --> gw : HTTP/JSON\n(CORS origin :4200)
gw --> cs : HTTP/JSON\n/api/v1/posts/**\n/api/v1/dummy-locations/**
cs --> db : JDBC / Hibernate
pma ..> db : inspection only
@enduml
```

---

## 3. Component views

### 3.1 System components and interfaces

```plantuml
@startuml components
title TounsiGuide — Components and interfaces (Sprint 1)
skinparam shadowing false
skinparam componentStyle rectangle

package "frontend/tounsiguide-web" {
  [Pages\n(feed, post-detail, not-found)] as pages
  [Shared UI\n(post form, error banner,\nlocation tag, avatar)] as shared
  [Core API layer\n(PostApi, CommentApi,\nLocationApi, toUiError)] as core
}

package "backend/api-gateway" {
  [Route: community-posts] as r1
  [Route: community-locations] as r2
  [CorsConfig] as cors
}

package "backend/community-service" {
  [PostController] as pc
  [CommentController] as cc
  [DummyLocationController] as lc
  [PostService] as ps
  [CommentService] as csv
  [DummyLocationService] as ls
  [GlobalExceptionHandler] as eh
  [PostRepository] as pr
  [CommentRepository] as cr
  [DummyLocationRepository] as lr
  [DummyLocationSeeder] as seed
}

database "MySQL" as db

pages --> shared
pages --> core
core --> r1 : /api/v1/posts/**
core --> r2 : /api/v1/dummy-locations/**
cors .. r1
cors .. r2
r1 --> pc
r1 --> cc : nested\n/posts/{id}/comments/**
r2 --> lc
pc --> ps
cc --> csv
lc --> ls
ps --> pr
ps --> ls : validate locationId
ps --> cr : delete comments\nwith post
csv --> cr
csv --> pr : parent must exist
ls --> lr
seed --> lr : insert catalog\nat start-up
eh ..> pc
eh ..> cc
eh ..> lc
pr --> db
cr --> db
lr --> db
@enduml
```

*Verified in code: `PostService` calls `DummyLocationService.validateLocationId()` and `CommentRepository.deleteAllByPostId()`; `CommentService` uses `PostRepository` directly to check the parent post.*

### 3.2 Community Service package structure

```plantuml
@startuml packages
title Community Service — packages (com.tounsiguide.communityservice)
skinparam shadowing false
hide empty members

package post {
  class PostController
  class PostService
  interface PostRepository
  class Post <<entity>>
  class PostMapper
  package post.dto {
    class CreatePostRequest <<dto>>
    class UpdatePostRequest <<dto>>
    class PostResponse <<dto>>
  }
}
package comment {
  class CommentController
  class CommentService
  interface CommentRepository
  class Comment <<entity>>
  class CommentMapper
  package comment.dto {
    class CreateCommentRequest <<dto>>
    class UpdateCommentRequest <<dto>>
    class CommentResponse <<dto>>
  }
}
package location {
  class DummyLocationController
  class DummyLocationService
  interface DummyLocationRepository
  class DummyLocation <<entity>>
  class DummyLocationResponse <<dto>>
  class DummyLocationSeeder
}
package common.error {
  class GlobalExceptionHandler <<advice>>
  class ApiErrorResponse <<dto>>
}

PostController --> PostService
PostService --> PostRepository
PostService --> PostMapper
PostMapper ..> PostResponse
PostController ..> CreatePostRequest
PostController ..> UpdatePostRequest
CommentController --> CommentService
CommentService --> CommentRepository
CommentService --> CommentMapper
CommentMapper ..> CommentResponse
DummyLocationController --> DummyLocationService
DummyLocationService --> DummyLocationRepository
DummyLocationSeeder --> DummyLocationRepository
GlobalExceptionHandler ..> ApiErrorResponse
@enduml
```

### 3.3 Angular application structure

```plantuml
@startuml angular
title Angular app — structure (frontend/tounsiguide-web/src/app)
skinparam shadowing false
skinparam componentStyle rectangle

[AppComponent\n(top bar + router-outlet)] as app
[app.routes.ts\n"" , "posts/:id" , "**"] as routes

package pages {
  [FeedPage] as feed
  [PostDetailPage] as detail
  [NotFoundPage] as nf
}
package shared {
  [PostFormComponent] as form
  [ErrorBannerComponent] as banner
  [LocationTagComponent] as tag
  [AvatarComponent] as av
  [format.ts] as fmt
}
package core {
  [PostApiService] as papi
  [CommentApiService] as capi
  [LocationApiService\n(cached)] as lapi
  [api-error.model.ts\ntoUiError()] as err
  [API models\nApiPost, ApiComment,\nApiLocation, ApiErrorResponse] as models
}
[environment*.ts\napiBaseUrl = :8080] as env
[HttpClient] as http

app --> routes
routes --> feed : lazy
routes --> detail : lazy
routes --> nf : lazy
feed --> form
feed --> banner
feed --> tag
feed --> av
detail --> form
detail --> banner
detail --> tag
detail --> av
feed --> papi
feed --> lapi
detail --> papi
detail --> capi
detail --> lapi
feed --> err
detail --> err
feed ..> fmt
detail ..> fmt
papi --> http
capi --> http
lapi --> http
papi ..> env
capi ..> env
lapi ..> env
papi ..> models
capi ..> models
lapi ..> models
@enduml
```

---

## 4. Sequence diagrams of the key workflows

### 4.1 Load the feed

```plantuml
@startuml seq-feed
title Load the general feed
autonumber
actor Visitor
participant "FeedPage" as FP
participant "PostApiService" as PA
participant "LocationApiService" as LA
participant "API Gateway :8080" as GW
participant "PostController" as PC
participant "DummyLocationController" as LC
participant "PostService" as PS
database MySQL as DB

Visitor -> FP : open "/"
FP -> FP : loading = true (skeleton)
par posts
  FP -> PA : list()
  PA -> GW : GET /api/v1/posts
  GW -> PC : forward
  PC -> PS : findAll()
  PS -> DB : SELECT posts
  DB --> PS : rows
  PS --> PC : List<PostResponse>
  PC --> GW : 200 [ ...posts ]
  GW --> PA : 200
  PA --> FP : ApiPost[]
else locations (cached after first call)
  FP -> LA : list()
  LA -> GW : GET /api/v1/dummy-locations
  GW -> LC : forward
  LC --> GW : 200 [ ...locations ]
  GW --> LA : 200
  LA --> FP : ApiLocation[]
end
FP -> FP : sort newest first,\nresolve locationId to name
FP --> Visitor : post cards or empty state
@enduml
```

### 4.2 Create a post (success and validation failure)

```plantuml
@startuml seq-create
title Create a post
autonumber
actor Member
participant "PostFormComponent" as F
participant "FeedPage" as FP
participant "PostApiService" as PA
participant "API Gateway" as GW
participant "PostController" as PC
participant "PostService" as PS
participant "DummyLocationService" as LS
participant "GlobalExceptionHandler" as EH
database MySQL as DB

Member -> F : type text, optional location, "Publier"
F -> FP : submitted({content, locationId})
FP -> PA : create(body)
PA -> GW : POST /api/v1/posts\n{content, locationId}
note right of GW : the browser sends an OPTIONS preflight first;\nthe Gateway answers with CORS headers
GW -> PC : forward
PC -> PC : @Valid CreatePostRequest
alt content blank
  PC -> EH : MethodArgumentNotValidException
  EH --> GW : 400 VALIDATION_ERROR\ndetails {content: "..."}
  GW --> PA : 400
  PA --> FP : error
  FP --> F : field error shown under the text area
else locationId not in catalog
  PC -> PS : createPost(content, locationId)
  PS -> LS : validateLocationId(locationId)
  LS -> EH : EntityNotFoundException
  EH --> GW : 404 RESOURCE_NOT_FOUND\n"Dummy location not found: 9"
  GW --> FP : error banner shown
else valid
  PC -> PS : createPost(content, locationId)
  PS -> LS : validateLocationId(locationId) (skipped if null)
  PS -> PS : new Post(content, DEMO_AUTHOR_ID,\nDEMO_AUTHOR_NAME, locationId)
  PS -> DB : INSERT post (@PrePersist sets createdAt = updatedAt = now)
  DB --> PS : id
  PS --> PC : PostResponse
  PC --> GW : 201 Created
  GW --> PA : 201 PostResponse
  PA --> FP : ApiPost
  FP -> FP : prepend to list (server data only)
  FP -> F : reset()
end
@enduml
```

### 4.3 Open a post and add a comment

```plantuml
@startuml seq-comment
title Open a post and add a comment
autonumber
actor Member
participant "PostDetailPage" as DP
participant "PostApiService" as PA
participant "CommentApiService" as CA
participant "API Gateway" as GW
participant "PostController" as PC
participant "CommentController" as CC
participant "CommentService" as CS
database MySQL as DB

Member -> DP : open /posts/42
DP -> PA : get(42)
PA -> GW : GET /api/v1/posts/42
GW -> PC : forward
alt post missing
  PC --> GW : 404 RESOURCE_NOT_FOUND
  GW --> DP : 404
  DP --> Member : "Cette publication n'existe pas"
else found
  PC --> GW : 200 PostResponse
  GW --> DP : ApiPost
  DP -> CA : list(42)
  CA -> GW : GET /api/v1/posts/42/comments
  GW -> CC : forward (posts route)
  CC -> CS : findByPost(42)
  CS -> DB : SELECT comments WHERE post_id = 42
  CS --> CC : list
  CC --> DP : 200 [ ...comments ]
  DP --> Member : post + discussion
  Member -> DP : write comment, "Commenter"
  DP -> CA : create(42, {content})
  CA -> GW : POST /api/v1/posts/42/comments
  GW -> CC : forward
  CC -> CS : create(42, request)
  CS -> DB : check post exists, INSERT comment
  CS --> CC : CommentResponse
  CC --> DP : 201 Created
  DP -> DP : append comment
end
@enduml
```

### 4.4 Delete a post (cascade to comments)

```plantuml
@startuml seq-delete
title Delete a post and its comments
autonumber
actor Author
participant "PostDetailPage" as DP
participant "PostApiService" as PA
participant "API Gateway" as GW
participant "PostController" as PC
participant "PostService" as PS
database MySQL as DB

Author -> DP : "Supprimer"
DP -> Author : confirm dialog
Author -> DP : OK
DP -> PA : delete(42)
PA -> GW : DELETE /api/v1/posts/42
GW -> PC : forward
PC -> PS : delete(42)
group transaction
  PS -> DB : commentRepository.deleteAllByPostId(42)
  PS -> DB : postRepository.delete(post)
end
PS --> PC : done
PC --> GW : 204 No Content
GW --> PA : 204
PA --> DP : complete
DP -> DP : navigate to "/" (only after 204)
@enduml
```

### 4.5 Failure path: Gateway or service unavailable

```plantuml
@startuml seq-failure
title Failure handling
autonumber
participant "Page" as P
participant "API service" as S
participant "API Gateway" as GW
participant "Community Service" as CS

P -> S : any call
S -> GW : HTTP request
alt Gateway not running
  GW -[#red]x S : connection refused
  S --> P : HttpErrorResponse status 0
  P -> P : toUiError gives GATEWAY_UNREACHABLE\n"Impossible de joindre l'API Gateway"
else Community Service down
  GW -> CS : forward
  CS -[#red]x GW : connection refused
  GW --> S : 5xx
  S --> P : toUiError gives "service indisponible"
end
P -> P : show error banner with "Réessayer"
@enduml
```

---

## 5. Domain and data model

### 5.1 Entities, DTOs and relationships

```plantuml
@startuml model
title Community Service — domain model (Sprint 1)
skinparam shadowing false
hide empty methods

class Post <<entity>> {
  id : Long
  content : String {not blank, max 2000}
  authorId : String {max 100}
  authorName : String {max 150}
  locationId : Long [0..1]
  createdAt : Instant
  updatedAt : Instant
}
class Comment <<entity>> {
  id : Long
  post : Post (ManyToOne, LAZY)
  content : String {not blank, max 1000}
  authorId : String
  authorName : String
  createdAt : Instant
  updatedAt : Instant
}
class DummyLocation <<entity>> {
  id : Long
  name : String {max 150}
  description : String [0..1] {max 500}
  city : String [0..1] {max 100}
}

Post "1" *-- "0..*" Comment : post_id (deleted with post)
Post "0..*" ..> "0..1" DummyLocation : locationId\n(checked in service, no FK)

class CreatePostRequest <<dto>> {
  content : String {not blank, max 2000}
  locationId : Long [0..1]
}
class PostResponse <<dto>> {
  id, content, authorId, authorName,
  locationId, createdAt, updatedAt
}
class CommentResponse <<dto>> {
  id, postId, content, authorId,
  authorName, createdAt, updatedAt
}
class ApiErrorResponse <<dto>> {
  timestamp : Instant
  status : int
  code : String
  message : String
  path : String
  details : Map<String,String>
}
CreatePostRequest ..> Post : creates
Post ..> PostResponse : mapped by PostMapper
Comment ..> CommentResponse : mapped by CommentMapper
note bottom of DummyLocation
  Temporary. Replaced in Sprint 2 by the canonical
  Location owned by the Location & Matching Service.
end note
note right of Post
  authorId / authorName are always the
  demo user until authentication exists.
end note
@enduml
```

*Verified in code: timestamps are `java.time.Instant`, set by `@PrePersist` / `@PreUpdate`; ids use `GenerationType.IDENTITY`; DTOs are Java records.*

### 5.2 Database tables

```plantuml
@startuml erd
title MySQL tounsiguide_community — tables
skinparam shadowing false
hide circle
hide empty methods

entity posts {
  * id : BIGINT <<PK>>
  --
  * content : VARCHAR(2000)
  * author_id : VARCHAR(100)
  * author_name : VARCHAR(150)
  location_id : BIGINT <<nullable, no FK>>
  * created_at : DATETIME
  * updated_at : DATETIME
}
entity comments {
  * id : BIGINT <<PK>>
  --
  * post_id : BIGINT <<FK fk_comments_post>>
  * content : VARCHAR(1000)
  * author_id : VARCHAR(100)
  * author_name : VARCHAR(150)
  * created_at : DATETIME
  * updated_at : DATETIME
}
entity dummy_locations {
  * id : BIGINT <<PK>>
  --
  * name : VARCHAR(150)
  description : VARCHAR(500)
  city : VARCHAR(100)
}
posts ||--o{ comments
dummy_locations |o..o{ posts : logical link only
@enduml
```

---

## 6. Frontend behaviour

### 6.1 Page state machine (feed and post detail)

```plantuml
@startuml states
title Page state (FeedPage / PostDetailPage)
[*] --> Loading : route activated
Loading --> Ready : 200
Loading --> NotFound : 404 (detail only)
Submitting --> Ready : 404 unknown location, banner shown
Loading --> Error : status 0 / 5xx
Error --> Loading : "Réessayer"
Ready --> Submitting : publish / save / delete
Submitting --> Ready : 201 / 200 / 204\n(state updated from response)
Submitting --> Ready : 400, field errors shown
Submitting --> Ready : other error, banner shown
Ready --> [*] : navigate away
NotFound --> [*]
@enduml
```

### 6.2 Navigation

| URL | Page | Data loaded |
|---|---|---|
| `/` | Feed | `GET /posts`, `GET /dummy-locations` |
| `/posts/:id` | Post detail | `GET /posts/{id}`, then `GET /posts/{id}/comments`, `GET /dummy-locations` (cached) |
| anything else | Not found | — |

---

## 7. Responsibilities and dependencies

| Component | Responsible for | Depends on | Must never |
|---|---|---|---|
| Angular pages | User interaction, display states | API services, shared UI | Build URLs, call 8081, invent ids |
| Angular API services | One method per endpoint | `HttpClient`, `environment` | Hold UI state |
| API Gateway | Routing, CORS | Community Service address | Validate business data, touch the database |
| Controllers | HTTP mapping, DTO validation | Services | Contain business rules |
| Services | Business rules, demo author, timestamps, cascade delete | Repositories, `DummyLocationService` | Expose entities directly |
| Repositories | Persistence | JPA, MySQL | — |
| GlobalExceptionHandler | Uniform error JSON | — | Leak stack traces |
| MySQL | Storage for Community Service only | — | Be accessed by any other service |

---

## 8. Target view after Sprint 3

Shown for orientation. This is **planned**, not built.

```plantuml
@startuml target
title TounsiGuide — target architecture (end of Sprint 3)
skinparam shadowing false
skinparam componentStyle rectangle

[Angular web app] as ng
[API Gateway] as gw
[Identity Service] as id
[Community Service\nposts, comments,\nmodules, reports] as cs
[Location & Matching Service\nlocations, evidence,\nassociations] as loc
[Business Service\npages, verification,\nwall, hiding] as biz
interface "MatchingProvider" as mp
[Rule-based matcher] as rules
[AI provider (optional)] as ai
database "identity DB" as d1
database "community DB" as d2
database "location DB" as d3
database "business DB" as d4

ng --> gw : REST + JWT
gw --> id
gw --> cs
gw --> loc
gw --> biz
loc --> cs : read post text
biz --> loc : confirmed associations
biz --> cs : read posts (no writes)
cs ..> id : verify JWT
loc ..> id : verify JWT
biz ..> id : verify JWT
loc --> mp
rules ..|> mp
ai ..|> mp
id --> d1
cs --> d2
loc --> d3
biz --> d4
@enduml
```
