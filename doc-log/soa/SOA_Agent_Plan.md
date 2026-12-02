# TounsiGuide: SOA upgrade plan, one prompt per agent

Written 2026-11-23. Source: the SOA grading matrix (/200) compared with the work folder on 2026-11-23.
Goal: move the app from about 60-70/200 to full marks on the SOA matrix **without breaking the working app**
that the projet d'integration teacher grades.

## How to use this file

1. Run the phases **in order**, one agent (one fresh session) per phase. Phases marked "parallel OK" can run at the same time
   in separate sessions, but only after their dependencies are done.
2. Give each agent **two things only**: the "Shared context" block below, plus that phase's prompt.
3. Every agent ends by appending its handoff to `doc-log/soa/HANDOFF.md`, so the next agent reads that file instead of
   re-analysing the project. The handoff is the output of one agent and the input of the next.
4. Do not start a phase until the previous phase's **Validation** passed. If it failed, give the same phase prompt to a new
   agent, together with the failure output.
5. After each phase, make a backup copy of the work folder (see Phase 0). There is no Git in the work folder.

### Phase map

| # | Phase | Depends on | SOA criterion (points) | Size |
|---|---|---|---|---|
| 0 | Baseline, backup, config clean-up | none | prerequisite | S |
| 1 | Dockerfiles | 0 | Docker (20) | S |
| 2 | docker-compose for the whole app | 1 | Docker (20) | M |
| 3 | Eureka server and clients | 2 | Registry (10) | M |
| 4 | Gateway through Eureka | 3 | Gateway (20) | S |
| 5 | Config server | 3 | Config (10) | M |
| 6a | OpenFeign in business-service | 3 | Sync calls (20) | S |
| 6b | OpenFeign in community and location | 3 (parallel OK with 6a) | Sync calls (20) | S |
| 7 | Resilience4j circuit breakers | 6a, 6b | Circuit breaker (10) | M |
| 8 | Kafka producer (community) | 2 | Async (20) | M |
| 9 | Kafka consumer (location) | 8 | Async (20) | S |
| 10 | Metrics and traces in the services | 2 (parallel OK with 3-9) | Observability (20) | S |
| 11 | Prometheus, Tempo, Grafana | 10 | Observability (20) | M |
| 12 | Keycloak realm | 2 | Keycloak (20) | M |
| 13 | Gateway checks Keycloak tokens | 12 | OAuth2 (20) | M |
| 14 | Services as OAuth2 resource servers | 13 | OAuth2 (20) | M |
| 15 | identity-service on Keycloak | 13 | Keycloak (20) | M |
| 16 | Angular login with Keycloak, E2E update | 15 | Keycloak (20) | M |
| 17 | Non-Spring service (Python FastAPI) | 3, 7 | REST other framework (10) | M |
| 18 | Postman collection and Newman | all above | Postman (named in every column) | S |
| 19 | Final regression, demo script, docs | all | all | S |

S = under half a day of agent work, M = about one day. Total is about 20 developer-days.

Suggested split for 3-4 people working in parallel after Phase 2: person A takes 3-7 and 17, person B takes 12-16 (Keycloak, the riskiest),
person C takes 8-11, and everyone adds Postman requests for their part (18).

---

## Shared context (paste at the top of EVERY agent prompt)

```text
PROJECT: TounsiGuide, a community platform for places in Tunisia (student project, graded by 3 teachers: SOA, mobile,
projet d'integration). The SOA teacher grades on a /200 matrix: Spring REST, REST in another framework, Eureka,
Config server, Gateway, Resilience4j, sync calls (Feign/RestTemplate), Kafka, external REST service,
Prometheus+Grafana+Tempo, Keycloak, OAuth2 secured endpoints, Docker + Postman tests.

WORK FOLDER (Windows): C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application
  (Active experimental SOA copy for Phases 3+; do NOT modify the older baseline C:\Users\Adam Turki\Desktop\Projet d'integration\TOUNSIguide)
  backend/api-gateway        port 8080  Spring Boot 4.1.2, Java 21, Spring Cloud 2025.1.4, spring-cloud-starter-gateway-server-webmvc,
                                        11 static routes in application.properties, validates HS256 JWT (nimbus-jose-jwt),
                                        forwards X-User-Id / X-User-Roles and X-Internal-Token to services.
  backend/community-service  port 8081  Boot 4.1.2, Java 21, MySQL db tounsiguide_community. Posts, comments, media, likes,
                                        reports, topic modules, notifications. Calls location-service (LocationClient,
                                        PostChangeNotifier -> POST /internal/posts/{id}/changed).
  backend/location-service   port 8082  Boot 4.1.2, Java 21, db tounsiguide_location. Places, associations, matching
                                        (MatchingProvider / AssociationAnalyzer interfaces, "rule-based" default),
                                        external REST: Photon geocoding (photon.komoot.io). Calls community-service.
  backend/identity-service   port 8083  Boot 3.3.5 (!), Java 17 (!), db tounsiguide_identity. Own email/password login,
                                        issues HS256 JWT (issuer tounsiguide-identity, access 15m, refresh 7d),
                                        /api/v1/auth, /api/v1/users, /api/v1/admin/users, /internal/users/{id}/roles/BUSINESS_REP.
                                        Uses application.yml (the others use application.properties).
  backend/business-service   port 8084  Boot 4.1.2, Java 21, db tounsiguide_business. Business pages, requests, walls,
                                        ratings. client/CommunityClient, client/IdentityClient, client/LocationClient.
  frontend/tounsiguide-web   port 4200  Angular 18 standalone, French UI, talks only to the gateway (8080).
  e2e/                                  Playwright (7 tests). Starts its OWN stack on ports 9080-9084 + Angular 4300 with
                                        databases tounsiguide_*_e2e, seeds docs/test-data/01_wipe_and_seed.sql.
                                        Commands: cd e2e; npm run build-stack; npm test.
  docs/api/*.md                         API contracts. docs/test-data/ = seed data, 39 accounts @tounsiguide.test, password Test1234!
  Documentation folder: C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application\doc-log\soa\HANDOFF.md (active HANDOFF.md) and C:\Users\Adam Turki\Desktop\Projet d'integration\doc-log\soa\SOA_Agent_Plan.md (this plan)

FACTS THAT BITE:
- All services share INTERNAL_TOKEN (default dev-only-internal-token-change-me) and JWT_SECRET defaults.
- Service URLs come from env vars COMMUNITY_SERVICE_URL, LOCATION_SERVICE_URL, IDENTITY_SERVICE_URL, BUSINESS_SERVICE_URL.
- Schemas are owned by Flyway (src/main/resources/db/migration), ddl-auto=validate.
- Local MySQL is WAMP on localhost:3306, user root, empty password. MySQL binary: C:\wamp64\bin\mysql\mysql8.4.7\bin.
- mvnw.cmd FAILS because the path contains an apostrophe ("Projet d'integration"). Use the Maven in ~/.m2/wrapper
  (see e2e/README.md, variable MVN) or run Maven from IntelliJ.
- Error bodies never show stack traces (spring.web.error.* settings). Keep that.
- Roles: MEMBER, BUSINESS_REP, ADMIN. Product names in docs: Visitor, Member, Representative, Admin.
  Trust scores are never shown to non-admins.

RULES (always):
1. Work ONLY in the experimental WORK FOLDER above (`...\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`). NEVER open, modify, move or delete any other version folder inside `log/`. Docs/handoffs go in `doc-log/soa/`.
2. Do not touch `C:\Users\Adam Turki\Desktop\Projet d'integration\TOUNSIguide` or `C:\Users\Adam Turki\Desktop\TounsiGuide` (team git repo).
3. Do only your phase. Small, reviewable changes. No refactoring outside the phase.
4. Every new infrastructure dependency must be OPTIONAL by property, with a default that keeps today's local run
   (IntelliJ + WAMP, no Docker) and the E2E stack working. Example: eureka.client.enabled=${EUREKA_ENABLED:false}.
   Exception: phases 15-16 (Keycloak login) replace the login on purpose and must update E2E themselves.
5. Never weaken or delete a test to make it pass. Never commit secrets; dev defaults only, real values through env vars.
6. Before finishing: run the validation of your phase, then append your handoff to doc-log/soa/HANDOFF.md using
   the template there (date, phase, files changed, new ports/env vars, test counts, what is left, known issues).
7. Read doc-log/soa/HANDOFF.md first. Do not re-analyse the whole project: open only the files your phase names.
```

### HANDOFF.md template (Phase 0 creates the file)

```markdown
## Phase <n>: <name>  (<date>, agent/person)
- Result: DONE | PARTIAL | FAILED
- Files changed: <list>
- New ports / env vars / properties: <list with defaults>
- How to run what I added: <1-3 lines>
- Validation: <commands run + result, test counts per module>
- Not done / known issues: <list>
- Next agent should know: <max 5 lines>
```

---

## Phase 0: Baseline, backup, config clean-up

**Objective:** Record a known-good baseline and remove the one config bug that blocks Docker.

**Current state:** No Git in the work folder. Last recorded test counts (2026-11-21): community ~168+, location ~131+,
gateway ~34, identity ~13, business ~70, Angular ~111, E2E 7. `community-service/src/main/resources/application.properties`
hard-codes `spring.datasource.url`, `username`, `password` (it ignores DB_URL/DB_USER/DB_PASSWORD), unlike the other services.

**Tasks:**
1. Check tools and write versions to HANDOFF: `java -version`, Maven path, `node -v`, `docker version`, `docker compose version`.
   If Docker Desktop is missing, STOP and tell the user (phases 2+ need it).
2. Run `mvn test` in each of the 5 backend folders, `npx ng test --watch=false --browsers=ChromeHeadless` and `npx ng build`
   in the frontend, and the E2E suite. Record exact counts.
3. In community-service application.properties, change datasource url/username/password to `${DB_URL:<current value>}`,
   `${DB_USER:root}`, `${DB_PASSWORD:}`. Also make `server.port=${SERVER_PORT:8081}`.
4. Create `doc-log/soa/HANDOFF.md` with the template and your entry. Copy this plan to `doc-log/soa/` if missing.
5. Make a backup zip of the work folder WITHOUT node_modules, target, e2e/.stack, and WITHOUT any "log" folder, to
   `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_<date>_phase0.zip`.

**Constraints:** Shared rules. Change nothing else.

**Deliverables:** Baseline test table, one-line config fix, HANDOFF.md, backup zip.

**Validation:** community-service tests still pass; app starts in IntelliJ as before.

**Handoff notes:** Baseline counts, tool versions, Docker available yes/no.

---

## Phase 1: Dockerfiles

**Objective:** Every service and the Angular app can be built as a Docker image.

**Current state:** No Dockerfile anywhere. Only `backend/identity-service/docker-compose.yml` (a single MySQL).

**Tasks:**
1. One multi-stage `Dockerfile` per backend service (5): stage 1 `maven:3.9-eclipse-temurin-21` runs `mvn -q -DskipTests package`,
   stage 2 `eclipse-temurin:21-jre` runs the jar. identity-service uses Java 17 images (it is on Boot 3.3.5 / Java 17).
   Building inside Docker also avoids the apostrophe/mvnw problem.
2. `.dockerignore` per service (target, .idea, .mvn/wrapper/*.jar is fine to keep).
3. `frontend/tounsiguide-web/Dockerfile`: node 22 build, then `nginx:alpine` serving the build, with an `nginx.conf`
   that falls back to index.html for Angular routes. Add an Angular configuration `docker` (environment file) whose
   API base URL is `http://localhost:8080` (the browser still reaches the gateway on the host port).
4. Make community-service's media folder configurable to `/data/media` in containers (env TOUNSIGUIDE_MEDIA_DIR already exists).

**Constraints:** Shared rules. Do not change Java code. Do not add docker-compose yet.

**Deliverables:** 6 Dockerfiles, .dockerignore files, nginx.conf, the docker Angular environment.

**Validation:** `docker build` succeeds for all 6 images. Existing tests untouched.

**Handoff notes:** Image names used (`tounsiguide/<service>`), build commands, image sizes.

---

## Phase 2: docker-compose for the whole app

**Objective:** `docker compose up` starts MySQL, the 5 services, the gateway and the web app, and the demo works.

**Current state:** Images build (Phase 1). Services read DB_URL, DB_USER, DB_PASSWORD, SERVER_PORT, INTERNAL_TOKEN, JWT_SECRET,
*_SERVICE_URL, ADMIN_EMAIL/ADMIN_PASSWORD (identity), CORS_ALLOWED_ORIGINS (gateway).

**Tasks:**
1. Create `docker-compose.yml` at the work-folder root (next to README.md), plus `.env.example` with dev values.
2. Services: `mysql` (mysql:8.4, published as host port **3307** so it does not clash with WAMP on 3306, an init script
   `docker/mysql/init.sql` creating the 4 databases), the 5 backend services on their usual ports, `web` on host port 4200.
   Use service names in URLs (`http://community-service:8081`, ...). Healthchecks on `/actuator/health`; `depends_on` with
   `condition: service_healthy`.
3. Named volumes for MySQL data and media files.
4. Optional seed: a documented one-liner to load `docs/test-data/01_wipe_and_seed.sql` into the container DBs.
5. Move/delete the old `backend/identity-service/docker-compose.yml` only if the user agrees; otherwise leave it and say so.
6. Add a "Run with Docker" section to the root README.md.

**Constraints:** Shared rules. No Eureka/Kafka/Keycloak yet. Keep ports 8080-8084 and 4200 identical to today.

**Deliverables:** docker-compose.yml, .env.example, docker/mysql/init.sql, README section.

**Validation:** `docker compose up -d --build`; all containers healthy; on http://localhost:4200 log in as a seeded user,
open the feed, create a post with a place, open a business page. Stop the compose stack, then run the E2E suite (local stack)
to prove nothing broke.

**Handoff notes:** Compose service names, host ports, how to seed, start time.

---

## Phase 3: Eureka server and clients

**Objective:** A Eureka registry where all Spring services register.

**Current state:** Compose stack works (Phase 2). No Spring Cloud in the services except the gateway (BOM 2025.1.4).
identity-service is Boot 3.3.5, so it needs the Spring Cloud BOM matching Boot 3.3 (2023.0.x), not 2025.1.x.

**Tasks:**
1. New module `backend/discovery-server` (Boot 4.1.2, Java 21, `spring-cloud-starter-netflix-eureka-server`, port **8761**),
   with a Dockerfile like the others.
2. Add `spring-cloud-starter-netflix-eureka-client` + Spring Cloud BOM to gateway, community, location, business, identity.
3. Properties in each: `eureka.client.enabled=${EUREKA_ENABLED:false}`,
   `eureka.client.service-url.defaultZone=${EUREKA_URL:http://localhost:8761/eureka}`, `eureka.instance.prefer-ip-address=true`.
   With the default false, IntelliJ and E2E runs stay unchanged.
4. Compose: add `discovery-server`, set `EUREKA_ENABLED=true` for all services.
5. Make sure existing tests run with Eureka disabled (test properties if needed).

**Constraints:** Shared rules. Do not change routes or clients yet (Phases 4 and 6).

**Deliverables:** discovery-server module, client config in 5 services, compose update.

**Validation:** All module tests pass. In compose, http://localhost:8761 lists 5 instances. E2E still passes (local stack).

**Handoff notes:** Registered application names (must match spring.application.name: api-gateway, community-service,
location-service, identity-service, business-service).

---

## Phase 4: Gateway routes through Eureka

**Objective:** The gateway finds services through Eureka (dynamic routing), still with the same 11 routes and order.

**Current state:** 11 routes in `backend/api-gateway/src/main/resources/application.properties`, URIs from
`tounsiguide.services.*-url` env vars. Route order matters (location-post-associations must stay before community-posts).
Tests: RouteOrderTest, ServiceDownTest, MediaProxyTest, JwtAuthFilterTest, CorsConfigTest, ServiceUnavailableFilterTest.

**Tasks:**
1. Keep the route definitions; change only the URI source: when Eureka is on, `tounsiguide.services.community-url=lb://community-service`
   etc. Easiest: in compose set `COMMUNITY_SERVICE_URL=lb://community-service` (and the 3 others). Add `spring-cloud-starter-loadbalancer`
   if not pulled in.
2. Check that ServiceUnavailableFilter still answers 503 in the common error format when no instance is registered.
3. Add one test showing that an `lb://` URI resolves (or document why a unit test is not possible and test it in compose).

**Constraints:** Shared rules. Route order unchanged. Multipart streaming settings unchanged.

**Deliverables:** gateway config change, compose env change, test.

**Validation:** Gateway tests pass. In compose: stop community-service, the feed returns 503 SERVICE_UNAVAILABLE; start it, it recovers.
E2E passes.

**Handoff notes:** Which URLs are lb:// and where that is set.

---

## Phase 5: Config server

**Objective:** Shared configuration served by a Spring Cloud Config server.

**Current state:** Each service has its own properties; repeated values: INTERNAL_TOKEN, JWT secret/issuer, spring.web.error.*,
management endpoints, service URLs, Eureka settings (Phase 3).

**Tasks:**
1. New module `backend/config-server` (port **8888**, `spring-cloud-config-server`, `native` profile) reading
   `backend/config-repo/` (mounted as a volume in Docker).
2. In config-repo: `application.properties` (shared values above) and `<service-name>.properties` for values that differ per
   environment (DB URL, other service URLs). Keep each service's local file as the fallback.
3. Services: `spring-cloud-starter-config`, `spring.config.import=optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}`
   with `spring.cloud.config.enabled=${CONFIG_ENABLED:false}`.
4. Compose: add config-server, CONFIG_ENABLED=true, services depend on it.
5. Demo value: one harmless property read from config (e.g. `tounsiguide.association.dispute-threshold`) and a short
   note in HANDOFF on how to show it changing (refresh via actuator `/actuator/refresh` if enabled).

**Constraints:** Shared rules. No secrets in config-repo except the existing dev defaults.

**Deliverables:** config-server module, config-repo folder, service changes, compose update.

**Validation:** All tests pass with config disabled. In compose, `curl localhost:8888/location-service/default` returns the values,
services start and work. E2E passes.

**Handoff notes:** Which properties moved, how to change one live.

---

## Phase 6a: OpenFeign in business-service

**Objective:** Replace the hand-written HTTP clients of business-service with OpenFeign clients.

**Current state:** `backend/business-service/src/main/java/com/tounsiguide/businessservice/client/` holds CommunityClient,
IdentityClient, LocationClient (plain Spring HTTP clients). Every call sends X-Internal-Token. Errors map to
`common/error/DependencyUnavailableException`. Tests: `client/ClientsTest` and integration tests.

**Tasks:**
1. Add `spring-cloud-starter-openfeign` (+ BOM), `@EnableFeignClients`.
2. Write Feign interfaces with the same endpoints; a `RequestInterceptor` adds X-Internal-Token; an `ErrorDecoder`
   keeps today's exception mapping. URL from the existing properties, or `name=` only when Eureka is enabled.
3. Keep the public method names of the 3 client classes (wrap the Feign interface), so services and tests change minimally.
4. Update ClientsTest to the new implementation (WireMock or MockRestServiceServer equivalent).

**Constraints:** Shared rules. Behaviour (status codes, error format) identical.

**Deliverables:** Feign interfaces, interceptor, error decoder, tests.

**Validation:** business-service tests: same count or more, all green. E2E tests 4-6 (business page flow) pass.

**Handoff notes:** Pattern used (so 6b copies it).

## Phase 6b: OpenFeign in community-service and location-service (parallel OK with 6a)

**Objective:** Same as 6a for the other two services.

**Current state:** community `.../communityservice/location/LocationClient.java` and `PostChangeNotifier.java`;
location `.../locationservice/community/CommunityClient` and `PrecisionRequestClient`. Tests: LocationCallsTokenTest,
PostChangeNotifierTest, CommunityClientTest, PrecisionRequestClientTest.

**Tasks / Constraints / Deliverables:** As 6a, same pattern. Keep `LocationServiceUnavailableException` → 503
LOCATION_SERVICE_UNAVAILABLE. Do not touch PostChangeNotifier's purpose (Phase 8 changes it to Kafka).

**Validation:** community and location tests green; E2E passes.

**Handoff notes:** List of all Feign clients in the project now.

---

## Phase 7: Resilience4j circuit breakers

**Objective:** Circuit breakers with thresholds, timeouts and fallbacks on the inter-service calls and the gateway.

**Current state:** Feign clients everywhere (Phase 6). Today's hand-made resilience: gateway ServiceUnavailableFilter (503),
location analyzer fallback (`tounsiguide.analysis.fallback=rule-based`), 503 exceptions on client errors.

**Tasks:**
1. `spring-cloud-starter-circuitbreaker-resilience4j` in community, location, business; `spring.cloud.openfeign.circuitbreaker.enabled=true`.
2. Config per client in properties: failure-rate-threshold 50, sliding window 10, wait-duration-in-open-state 10s,
   timelimiter 2s (Photon geocoding: keep its 4s).
3. Fallbacks that make sense:
   - business → community `posts/batch` (wall): empty wall + a flag "temporarily unavailable" (no 500).
   - business → location: 503 DependencyUnavailable (keep).
   - community → location check of locationId: 503 LOCATION_SERVICE_UNAVAILABLE (keep).
   - location → Photon: empty results.
4. Gateway: Resilience4j `CircuitBreaker` filter on routes with a fallback forward to the existing 503 JSON answer.
5. Expose `/actuator/circuitbreakers` (and health indicator) for the demo.
6. Tests: one per fallback (open the breaker, check the fallback answer).

**Constraints:** Shared rules. Error formats unchanged.

**Deliverables:** dependencies, config, fallbacks, tests, a 5-line demo recipe in HANDOFF (stop a service, watch the state go OPEN).

**Validation:** All tests green; compose demo recipe works; E2E passes.

**Handoff notes:** Breaker names and where they are configured.

---

## Phase 8: Kafka producer in community-service

**Objective:** Community publishes domain events to Kafka instead of calling location-service synchronously.

**Current state:** `community-service/.../location/PostChangeNotifier.java` sends POST `/internal/posts/{id}/changed` to
location-service when a post is created, edited or deleted. Notifications are stored in community (V10__notifications.sql).

**Tasks:**
1. Compose: `kafka` (apache/kafka 3.x, KRaft single node, port 9092; internal listener for containers) and optionally `kafka-ui` on 8085.
2. community: `spring-kafka`; event `PostChangedEvent {postId, type: CREATED|UPDATED|DELETED, locationId, authorId, occurredAt}`
   as JSON on topic `tounsiguide.post-events` (key = postId).
3. Property `tounsiguide.events.mode=${EVENTS_MODE:http}`: `http` = today's notifier, `kafka` = publish the event.
   Compose sets kafka.
4. Tests: serialization + producer test with an embedded Kafka or a mocked KafkaTemplate.
5. Document the event in `docs/api/events.md`.

**Constraints:** Shared rules. Do not remove the HTTP path (needed for E2E and local runs).

**Deliverables:** Producer, event class, topic config, docs/api/events.md, compose update.

**Validation:** community tests green. In compose, creating a post shows a message in the topic (kafka-ui or console consumer).

**Handoff notes:** Topic name, event JSON example, property name.

## Phase 9: Kafka consumer in location-service

**Objective:** location-service reacts to post events from Kafka (same effect as today's /internal endpoint).

**Current state:** location handles `/internal/posts/{id}/changed` (re-scoring associations, postDeleted flags). Event format in docs/api/events.md.

**Tasks:**
1. `spring-kafka` consumer group `location-service` on `tounsiguide.post-events`, enabled only when `EVENTS_MODE=kafka`.
2. Call the SAME service method the internal endpoint calls (no duplicated logic). Idempotent handling.
3. Dead-letter topic `tounsiguide.post-events.DLT` after 3 retries.
4. Optional second consumer: community consumes its own events to create notifications. Only if quick; otherwise note it.
5. Tests for the listener.

**Constraints:** Shared rules. Keep the internal endpoint.

**Validation:** location tests green. In compose with EVENTS_MODE=kafka: create a post with a place, its association appears;
delete it, it is flagged deleted. E2E passes (http mode).

**Handoff notes:** Consumer group, DLT, how to demo with location-service stopped (events wait in Kafka, processed on restart).

---

## Phase 10: Metrics and traces in the services (parallel OK with 3-9)

**Objective:** Every Spring service exposes Prometheus metrics and sends traces.

**Current state:** Actuator exposes only health,info (identity: health only).

**Tasks:**
1. In the 5 services + gateway (+ discovery/config servers if present): `micrometer-registry-prometheus`,
   `micrometer-tracing-bridge-otel`, `opentelemetry-exporter-otlp`.
2. `management.endpoints.web.exposure.include=health,info,prometheus` (+ circuitbreakers if Phase 7 is done),
   `management.tracing.sampling.probability=${TRACING_SAMPLING:1.0}`,
   `management.otlp.tracing.endpoint=${OTLP_URL:http://localhost:4318/v1/traces}`,
   `management.tracing.enabled=${TRACING_ENABLED:false}`.
3. Make sure trace ids propagate across Feign calls and the gateway (log pattern with traceId).
4. Check the gateway JWT filter does not block `/actuator/prometheus`, and that the gateway does NOT route `/actuator/**` publicly.

**Validation:** All tests green; `curl localhost:808x/actuator/prometheus` returns metrics on each service.

**Handoff notes:** Endpoints, property names.

## Phase 11: Prometheus, Tempo, Grafana

**Objective:** Dashboards with metrics and traces, provisioned automatically.

**Tasks:**
1. Compose: `prometheus` (9090, config `docker/prometheus/prometheus.yml` scraping all services; Eureka service discovery
   `eureka_sd_configs` is a plus), `tempo` (3200, OTLP 4317/4318, `docker/tempo/tempo.yml`), `grafana` (3000, admin/admin dev).
2. Grafana provisioning in `docker/grafana/provisioning/`: datasources Prometheus + Tempo; one dashboard "TounsiGuide services"
   (requests/s, error rate, p95 latency per service, JVM memory, circuit breaker states).
3. Set TRACING_ENABLED=true and OTLP_URL=http://tempo:4318/v1/traces for services in compose.

**Validation:** Grafana shows all services UP and live graphs after clicking around; a trace for "create post" shows
gateway → community → location spans in Tempo.

**Handoff notes:** URLs, logins, a 4-step demo recipe.

---

## Phase 12: Keycloak realm

**Decision behind phases 12-16:** Keycloak becomes the login for web AND mobile. identity-service stays as the profile
service (avatar, public profile, page-rep role link) keyed by the Keycloak user id. The gateway keeps sending
X-User-Id / X-User-Roles downstream, so community, location and business keep their current contract.

**Objective:** A reproducible Keycloak realm with roles, clients and the test users.

**Current state:** identity-service owns users and passwords (db tounsiguide_identity, tables users + user_roles, V1/V2 migrations).
Test accounts: docs/test-data (39 accounts, Test1234!).

**Tasks:**
1. Compose: `keycloak` (quay.io/keycloak/keycloak 26.x, `start-dev --import-realm`, host port **8180**, its own database in MySQL or dev H2).
   Set `KC_HOSTNAME` so the token issuer is the same for the browser, the phone and the containers (write the chosen value in HANDOFF).
2. `docker/keycloak/tounsiguide-realm.json`: realm `tounsiguide`; realm roles `MEMBER`, `BUSINESS_REP`, `ADMIN`; default role MEMBER;
   clients `tounsiguide-web` (public, PKCE, redirect http://localhost:4200/*), `tounsiguide-mobile` (public, PKCE, redirect for the
   app scheme, e.g. `tounsiguide://callback`), `tounsiguide-backend` (confidential, service account with realm-management
   manage-users, used by identity-service to grant BUSINESS_REP); a protocol mapper putting realm roles in a top-level `roles` claim.
3. Users: generate realm users from the seed data with THE SAME ids as in tounsiguide_identity.users (Keycloak import accepts "id"),
   so existing posts/pages keep their authors. Write a small script `docker/keycloak/generate_users.py` that reads the seed SQL.
4. A short `docker/keycloak/README.md`.

**Constraints:** Shared rules. No code change in services yet.

**Validation:** Keycloak admin console shows the realm; a password-grant curl for one test user returns a token whose `sub`
equals that user's id in the seed and whose `roles` claim is correct.

**Handoff notes:** Realm/client names, issuer URL, claim names, user id mapping.

## Phase 13: Gateway validates Keycloak tokens

**Objective:** The gateway accepts Keycloak access tokens (RS256, JWKS) and keeps the downstream headers unchanged.

**Current state:** `backend/api-gateway/.../security/JwtAuthFilter` validates HS256 with nimbus and the shared secret,
then sets X-User-Id / X-User-Roles. Tested by JwtAuthFilterTest.

**Tasks:**
1. `spring-boot-starter-oauth2-resource-server` in the gateway; `spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_ISSUER:...}`
   (and jwk-set-uri using the internal container hostname if the issuer host is not reachable from inside Docker).
2. Map `sub` → X-User-Id and `roles` → X-User-Roles exactly as today. Strip any incoming X-User-* headers.
3. Property `tounsiguide.security.mode=${AUTH_MODE:legacy}` (legacy = HS256 today, keycloak = new) so E2E still works until Phase 16.
4. Public routes stay public (GET posts, locations, pages); the rest needs a valid token, same as today.
5. Tests with a locally generated RS256 key (no running Keycloak in unit tests).

**Validation:** Gateway tests green (old + new). In compose with AUTH_MODE=keycloak, a curl with a Keycloak token creates a post.

**Handoff notes:** Property names, how roles are mapped.

## Phase 14: Services as OAuth2 resource servers

**Objective:** Secured endpoints are configured in Spring Security code in each service (matrix: "endpoints sécurisés dans le code").

**Current state:** community, location, business trust X-User-* headers only when X-Internal-Token is right (InternalTokenFilter,
CurrentUser argument resolver). Role checks are hand-written in services.

**Tasks (one service at a time, start with business-service, the smallest):**
1. Add `spring-boot-starter-security` + oauth2-resource-server. A `SecurityFilterChain`: public GETs permitted, `/api/v1/admin/**`
   and admin actions `hasRole('ADMIN')`, page-rep actions `hasAnyRole('BUSINESS_REP','ADMIN')`, `/internal/**` only with the internal token.
2. The gateway relays the Authorization header; services validate it (issuer from config server). Keep CurrentUser working by
   reading the JWT when present, headers otherwise (AUTH_MODE).
3. Add `@PreAuthorize` on 2-3 clear admin endpoints per service as visible examples.
4. Update/extend the security tests (OwnershipSecurityTest style) with `spring-security-test` `jwt()`.

**Constraints:** Shared rules. If one service is too big for one session, split: 14a business, 14b location, 14c community.

**Validation:** All tests green per service; E2E passes in legacy mode.

**Handoff notes:** Rule table per service.

## Phase 15: identity-service on Keycloak

**Objective:** identity-service stops handling passwords and becomes the profile service on top of Keycloak.

**Current state:** identity-service (Boot 3.3.5, Java 17) issues tokens, stores passwords, AdminBootstrap creates an admin from env,
`POST /internal/users/{id}/roles/BUSINESS_REP` grants the page-rep role. Contract in `backend/identity-service/AUTH_CONTRACT.md`
and `docs/api/identity-service-api.md`. Tests: AuthFlowTest, AvatarAndPublicProfileTest, InternalRoleTest.

**Tasks:**
1. Optional but recommended first: upgrade identity-service to Boot 4.1.2 / Java 21 like the others (separate step, tests green before continuing).
2. When AUTH_MODE=keycloak: register/login endpoints answer 410 with a pointer to Keycloak (or proxy register to the Keycloak admin API);
   `/api/v1/users/me` creates the profile row on first call from the token (id = sub).
3. BUSINESS_REP grant calls the Keycloak admin API with the `tounsiguide-backend` service account (Feign client + circuit breaker).
4. Admin role changes (`PUT /api/v1/admin/users/{id}/roles`) also go to Keycloak.
5. Update AUTH_CONTRACT.md and identity-service-api.md.

**Validation:** identity tests green (legacy + keycloak); in compose, approving a page request gives the user BUSINESS_REP in Keycloak.

**Handoff notes:** What legacy endpoints still exist and until when.

## Phase 16: Angular login with Keycloak, E2E update

**Objective:** The web app logs in through Keycloak; E2E runs in Keycloak mode; legacy mode can then be switched off.

**Current state:** Angular has its own login/register pages calling /api/v1/auth and an auth interceptor + authGuard.

**Tasks:**
1. Add `keycloak-angular` + `keycloak-js` (or `angular-oauth2-oidc`), code flow + PKCE, client `tounsiguide-web`.
2. Keep the existing AuthService API (current user, roles, isAdmin...) so pages do not change; replace its internals.
3. "Se connecter" / "Créer un compte" redirect to Keycloak (French theme/locale `fr`).
4. E2E: start Keycloak in the E2E stack (or a dedicated test realm), update the login helper; all 7 tests green.
5. Switch compose defaults to AUTH_MODE=keycloak.

**Validation:** ng tests + build green; E2E 7/7 green; manual login with 3 roles in compose.

**Handoff notes:** What the mobile team must use (realm, client `tounsiguide-mobile`, issuer, redirect URI, roles claim).

---

## Phase 17: Non-Spring service (Python FastAPI)

**Objective:** A REST service in another framework, integrated in the architecture (matrix criterion 2).

**Current state:** location-service has `MatchingProvider` / `AssociationAnalyzer` interfaces with a rule-based default and a
fallback mechanism (`tounsiguide.analysis.provider`, `.fallback`, `.timeout`). Eureka (Phase 3) and Resilience4j (Phase 7) exist.

**Tasks:**
1. New folder `services/matching-py`: FastAPI + uvicorn, port **8090**, `POST /api/v1/analyze` (post text + candidate places →
   scores), `GET /health`, OpenAPI docs at /docs. Simple scoring (text similarity), JSON in/out. pytest tests. Dockerfile.
2. Registers in Eureka with `py-eureka-client` as `matching-service` (only when EUREKA_ENABLED).
3. location-service: new `RemoteAssociationAnalyzer` (Feign, circuit breaker, fallback rule-based) selected by
   `tounsiguide.analysis.provider=remote`. Default stays rule-based.
4. Compose: add the service; location uses provider=remote in compose.

**Validation:** pytest green; location tests green; in compose, stopping matching-service falls back to rule-based (breaker OPEN visible).

**Handoff notes:** Endpoint contract, how to demo.

## Phase 18: Postman collection and Newman

**Objective:** A Postman collection that tests every criterion, runnable with Newman.

**Tasks:**
1. `postman/TounsiGuide.postman_collection.json` + `postman/local.postman_environment.json`, folders: 01 Auth (Keycloak token),
   02 Community, 03 Location, 04 Identity, 05 Business, 06 Gateway & errors (401/403/404/503), 07 Eureka & Config,
   08 Resilience (circuit breaker states), 09 Kafka (create post then check association), 10 Matching (FastAPI), 11 Actuator/Prometheus.
   Each request has test scripts (status, schema of key fields). Use docs/api/*.md as the source.
2. A compose profile or npm script running Newman against the compose stack, writing an HTML report.

**Validation:** Newman run all green on a fresh `docker compose up` + seed.

## Phase 19: Final regression, demo script, docs

**Objective:** Prove everything works together and prepare the SOA demo.

**Tasks:**
1. Fresh clone-like run: `docker compose down -v`, `up --build`, seed, Newman, E2E, all unit tests. Record counts.
2. `doc-log/soa/SOA_Demo_Script.md`: one short section per matrix column (what to show, URL, command, expected result),
   in the matrix order, plus the architecture diagram (PlantUML) with all components and ports.
3. Update root README.md and doc-log README with the new components and ports
   (8761 Eureka, 8888 Config, 9092 Kafka, 8180 Keycloak, 9090 Prometheus, 3200 Tempo, 3000 Grafana, 8090 matching, 3307 MySQL).
4. Final backup zip.

**Validation:** Everything green; a teammate can follow the demo script without help.

---

## Notes for the mobile app (to share with whoever builds it)

- Log in with Keycloak (OIDC code flow + PKCE, client `tounsiguide-mobile`), never the old /api/v1/auth endpoints.
  Use AppAuth (Android/iOS) or `flutter_appauth`.
- Talk only to the gateway (8080). From the Android emulator the host is `10.0.2.2`; from a real phone use the PC's LAN IP,
  and make sure the token issuer (KC_HOSTNAME) is reachable under the same name.
- The Postman collection (Phase 18) doubles as the API reference for the mobile team.
