# SOA Migration Handoffs

This file tracks progress across all SOA migration phases. Each phase appends its handoff entry here upon completion.

## Phase 0: Baseline, backup, config clean-up (2026-11-23, Antigravity Agent)
- Result: DONE
- Files changed:
  - `backend/community-service/src/main/resources/application.properties` (parameterized datasource and server port)
  - `frontend/tounsiguide-web/src/app/pages/business-page/business-page.page.ts` (moved `business-official` class to the official info section card so E2E test 6 locator resolves correctly)
- New ports / env vars / properties:
  - `community-service`: `server.port=${SERVER_PORT:8081}`
  - `community-service`: `spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/tounsiguide_community?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}`
  - `community-service`: `spring.datasource.username=${DB_USER:root}`
  - `community-service`: `spring.datasource.password=${DB_PASSWORD:}`
- How to run what I added:
  - Backend tests: `mvn test` in `backend/community-service`
  - E2E tests: `cd e2e; npm run build-stack; npm test`
- Validation:
  - Tools check:
    - Java: `21.0.12.1 LTS` (`C:\Program Files\Java\jdk-21.0.12.1\bin\java.exe`)
    - Maven: `Apache Maven 3.10.0` (`C:\Users\Adam Turki\.m2\wrapper\dists\apache-maven-3.10.0\dae9a06d\bin\mvn.cmd`)
    - Node: `v22.0.0`
    - Docker: `Docker version 29.9.3, build 5457199`
    - Docker Compose: `Docker Compose version v5.7.0`
    - Docker daemon: Running (Docker Desktop 4.99.0)
    - MySQL: WAMP on localhost:3306 open
  - Test counts baseline:
    - `api-gateway`: 36 / 36 passed
    - `community-service`: 224 / 224 passed
    - `location-service`: 144 / 144 passed
    - `identity-service`: 21 / 21 passed
    - `business-service`: 88 / 88 passed
    - **Total Backend Tests: 513 / 513 passed**
    - `frontend/tounsiguide-web` unit tests: 175 / 175 passed
    - `frontend/tounsiguide-web` build: SUCCESS
    - `e2e` suite: 12 / 12 passed (including all 7 core Sprint 3 demo steps + ratings + search)
- Not done / known issues:
  - None. All baseline test suites are 100% green.
- Next agent should know:
  - Docker Desktop and Docker Compose are installed and running. Ready for Phase 1 (Dockerfiles).
  - Use `MVN = C:\Users\Adam Turki\.m2\wrapper\dists\apache-maven-3.10.0\dae9a06d\bin\mvn.cmd` and `JAVA_HOME = C:\Program Files\Java\jdk-21.0.12.1` when invoking Maven directly.
  - When building container images in Phase 1, `identity-service` uses Java 17, while other services use Java 21.

## Phase 1: Dockerfiles per service (2026-11-24, Antigravity Agent)
- Result: DONE
- Files created:
  - `backend/api-gateway/Dockerfile` & `.dockerignore` (Maven 3.9 + Temurin 21 -> Temurin 21-jre, EXPOSE 8080)
  - `backend/community-service/Dockerfile` & `.dockerignore` (Maven 3.9 + Temurin 21 -> Temurin 21-jre, EXPOSE 8081, VOLUME /data/media)
  - `backend/location-service/Dockerfile` & `.dockerignore` (Maven 3.9 + Temurin 21 -> Temurin 21-jre, EXPOSE 8082)
  - `backend/identity-service/Dockerfile` & `.dockerignore` (Maven 3.9 + Temurin 17 -> Temurin 17-jre, EXPOSE 8083)
  - `backend/business-service/Dockerfile` & `.dockerignore` (Maven 3.9 + Temurin 21 -> Temurin 21-jre, EXPOSE 8084)
  - `frontend/tounsiguide-web/Dockerfile` & `.dockerignore` (Node 22-alpine -> nginx:alpine, EXPOSE 80)
  - `frontend/tounsiguide-web/nginx.conf` (SPA fallback try_files $uri $uri/ /index.html)
  - `frontend/tounsiguide-web/src/environments/environment.docker.ts` (production: true, apiBaseUrl: 'http://localhost:8080')
  - `frontend/tounsiguide-web/angular.json` (added "docker" configuration)
- Validation:
  - `docker build -t tounsiguide/api-gateway backend/api-gateway` -> SUCCESS
  - `docker build -t tounsiguide/community backend/community-service` -> SUCCESS
  - `docker build -t tounsiguide/location backend/location-service` -> SUCCESS
  - `docker build -t tounsiguide/identity backend/identity-service` -> SUCCESS
  - `docker build -t tounsiguide/business backend/business-service` -> SUCCESS
  - `docker build -t tounsiguide/web frontend/tounsiguide-web` -> SUCCESS
  - All 6 images verified present in local Docker daemon.

## Phase 2: Docker Compose orchestration (2026-11-24, Antigravity Agent)
- Result: DONE
- Files created:
  - `docker-compose.yml` (orchestrates 7 containers: mysql, identity, community, location, business, gateway, web)
  - `docker/mysql/init.sql` (creates all 4 databases: tounsiguide_identity, tounsiguide_community, tounsiguide_location, tounsiguide_business)
- Configuration highlights:
  - MySQL 8.4 exposed on port `3308` (avoids port collisions with host WAMP 3306 MySQL and 3307 MariaDB).
  - API Gateway exposed on port `8080`.
  - Web frontend (Nginx) exposed on port `4200`.
  - Internal microservices communicate over default Docker bridge network (`identity:8083`, `community:8081`, `location:8082`, `business:8084`, `mysql:3306`).
  - Actuator healthchecks + `condition: service_healthy` dependency graph ensuring MySQL is ready before backends, and backends are healthy before Gateway and Web start.
- How to run what I added:
  - Start stack: `docker compose up -d`
  - Stop stack: `docker compose down`
  - View status: `docker compose ps`
  - View logs: `docker compose logs -f`
- Validation:
  - Stack started via `docker compose up -d`.
  - All 7 containers reached `healthy` or running status.
  - Gateway healthcheck: `GET http://localhost:8080/actuator/health` -> `{"status":"UP"}`
  - Web frontend: `GET http://localhost:4200` -> `HTTP/1.1 200 OK`
  - Gateway routing verified:
    - `GET http://localhost:8080/api/v1/posts` -> routed to community-service (200 OK)
    - `GET http://localhost:8080/api/v1/locations` -> routed to location-service (200 OK, 14 seeded Tunisian locations)
    - `GET http://localhost:8080/api/v1/business-pages` -> routed to business-service (200 OK)
- Next agent should know:
  - Full containerized SOA stack runs on ports 8080 (API) and 4200 (Web).
  - Port 3308 is mapped to container MySQL for host DB access if needed.

## Phase 3: Eureka server and clients (2026-11-24, code and images by Antigravity, verified and closed by Claude)
- Result: DONE
- Files changed:
  - New: `backend/discovery-server/` (Boot 4.1.2, Java 21, Spring Cloud 2025.1.4, Dockerfile, `.dockerignore`, context test)
  - `pom.xml` of the 5 services: `spring-cloud-starter-netflix-eureka-client` + Spring Cloud BOM (2025.1.4; identity-service uses 2023.0.3 because it is on Boot 3.3.5)
  - `application.properties` of api-gateway, community, location, business and `application.yml` of identity (Eureka block at the end)
  - `docker-compose.yml`: new service `discovery`, `EUREKA_ENABLED` / `EUREKA_URL` and `depends_on: discovery (healthy)` in the 5 services
- New ports / env vars / properties:
  - Port `8761` (Eureka UI and registry, published on the host)
  - `EUREKA_ENABLED` (default `false`; `true` in compose), `EUREKA_URL` (default `http://localhost:8761/eureka`; `http://discovery:8761/eureka` in compose)
  - `eureka.instance.prefer-ip-address=true` in the 5 services
- How to run what I added:
  - `docker compose up -d`, then open http://localhost:8761
  - After a code change build images one at a time (parallel builds used about 4.7 GB of WSL memory): `docker compose build <service>`
- Validation:
  - `mvn test`, Eureka off (default), one module at a time, 0 failures: discovery-server 1, api-gateway 36, identity 21, business 88, community 224, location 144. **Total 514 / 514.** (baseline 513 + 1 new)
  - community and location tests were run with `DB_URL` on the disposable `tounsiguide_*_e2e` databases, not the real WAMP data
  - Images not rebuilt at closing: built 2026-11-24 11:28-11:29 (discovery 10:56), after the last source edit, and the running containers use them
  - Compose: 8 containers up (7 healthy, web has no healthcheck). Eureka lists 5 instances, all `UP`
  - Through the gateway: `/api/v1/posts`, `/locations`, `/business-pages`, `/modules` -> 200; http://localhost:4200 -> 200
  - E2E on the local stack (`npm run build-stack`, then `npm test -- --trace off`, Eureka off): 12 / 12 passed
- Not done / known issues:
  - Frontend unit tests not rerun (no frontend change in this phase)
  - `.github/workflows/ci.yml` (inactive) does not list discovery-server
- Next agent should know:
  - Registered names: `api-gateway`, `community-service`, `location-service`, `identity-service`, `business-service`
  - The compose service is called `discovery` (not `discovery-server`), so the in-network host is `discovery`
  - Gateway routes still use the static `http://` URLs; nothing uses `lb://` yet (Phase 4)
  - `spring-cloud-starter-loadbalancer` (5.0.4) is already in the gateway jar through the Eureka starter: no need to add it in Phase 4

## Phase 4: Gateway routes through Eureka (2026-11-26, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application` (all Phase 4 modifications and builds were performed in this experimental copy; the baseline `TOUNSIguide` folder was left untouched)
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-26_phase4.zip`
- Files changed:
  - `docker-compose.yml` (`gateway` env vars `COMMUNITY_SERVICE_URL=lb://community-service`, `LOCATION_SERVICE_URL=lb://location-service`, `IDENTITY_SERVICE_URL=lb://identity-service`, `BUSINESS_SERVICE_URL=lb://business-service`)
  - `backend/api-gateway/src/main/resources/application.properties` (comment update only; all 11 route definitions, route order, local `http://localhost:8081..8084` defaults, and multipart settings kept unchanged)
  - `backend/api-gateway/src/main/java/com/tounsiguide/gateway/config/ServiceUnavailableFilter.java` (handle `HttpServerErrorException` 503 thrown by `LoadBalancerFilterFunctions` when no instance is registered, plus `NoRouteToHostException` in Docker bridge networking when a container IP is briefly cached before LB refresh)
  - `backend/api-gateway/src/test/java/com/tounsiguide/gateway/config/ServiceUnavailableFilterTest.java` (added tests for `NoRouteToHostException` and LoadBalancer 503 `HttpServerErrorException`)
  - New: `backend/api-gateway/src/test/java/com/tounsiguide/gateway/LoadBalancerRoutingTest.java` (proves `lb://community-service` resolves via LoadBalancer and missing `lb://location-service` returns `503 SERVICE_UNAVAILABLE` in the common JSON error format)
- New ports / env vars / properties:
  - No new ports. In `docker-compose.yml`, `gateway` sets `*_SERVICE_URL` to `lb://<service-name>`. Local defaults in `application.properties` remain `http://localhost:8081..8084`.
- How to run what I added:
  - `docker compose up -d` (rebuilt `tounsiguide/api-gateway` image is running)
- Validation:
  - `api-gateway` `mvn test`: **40 / 40 passed** (36 baseline + 4 new tests)
  - Compose (`docker compose build gateway && docker compose up -d gateway`): all 8 containers up (`7 healthy`, `web` running); `GET /api/v1/posts`, `/api/v1/locations`, `/api/v1/business-pages` -> 200
  - Failover & recovery in compose: `docker compose stop community` -> `GET /api/v1/posts` returned `503 SERVICE_UNAVAILABLE` in the common error format both immediately (`NoRouteToHostException`) and after 35s LB cache refresh (`Unable to find instance for community-service`); `docker compose start community` -> recovered to `200 OK`
  - E2E on the local stack (`npm run build-stack`, then `npx playwright test --trace off`, Eureka off): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - All 4 `*_SERVICE_URL` env vars on `gateway` in `docker-compose.yml` use `lb://<service-name>`, while `application.properties` keeps `http://localhost:8081..8084` defaults so local IntelliJ/E2E runs with `EUREKA_ENABLED=false` keep working.
  - `ServiceUnavailableFilter` now converts both LoadBalancer "Unable to find instance" 503 exceptions and `NoRouteToHostException` into the common `503 SERVICE_UNAVAILABLE` JSON body.

## Phase 5: Config server (2026-11-29, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-29_phase5.zip`
- Files changed:
  - New: `backend/config-server/` (`ConfigServerApplication` with `@EnableConfigServer`, Boot 4.1.2, Java 21, Spring Cloud 2025.1.4, `native` profile on port `8888`, `Dockerfile`, `.dockerignore`, `ConfigServerApplicationTests`)
  - New: `backend/config-repo/` (`application.properties` + `api-gateway.properties`, `community-service.properties`, `location-service.properties`, `identity-service.properties`, `business-service.properties`)
  - `pom.xml` of all 5 services: added `spring-cloud-starter-config`
  - `application.properties` of api-gateway, community, location, business and `application.yml` of identity: added `spring.config.import=optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}` and `spring.cloud.config.enabled=${CONFIG_ENABLED:false}` (local values kept as fallback)
  - `docker-compose.yml`: added `config-server` (`8888`, mounting `./backend/config-repo:/config-repo:ro`), set `CONFIG_ENABLED=true` and `CONFIG_SERVER_URL=http://config-server:8888` + `depends_on: config-server (service_healthy)` on the 5 services
- New ports / env vars / properties:
  - Port `8888` (`config-server`, published on host)
  - `CONFIG_ENABLED` (default `false`; `true` in Compose), `CONFIG_SERVER_URL` (default `http://localhost:8888`; `http://config-server:8888` in Compose), `CONFIG_REPO_PATH` (default `file:../config-repo`; `file:/config-repo` in Compose)
- How to run what I added:
  - `docker compose up -d`, then verify `curl http://localhost:8888/location-service/default`
  - Live refresh demo (`tounsiguide.association.dispute-threshold` in `backend/config-repo/location-service.properties`): edit the value in `backend/config-repo/location-service.properties`, then run `docker compose exec -T location curl -s -X POST -H "X-Internal-Token: dev-only-internal-token-change-me" http://localhost:8082/actuator/refresh` (since `InternalTokenFilter` protects `/actuator/refresh`)
- Validation:
  - `mvn test` (Config disabled, default), one module at a time, 0 failures: `config-server` 1, `api-gateway` 40, `identity-service` 21, `business-service` 88, `community-service` 224, `location-service` 144 (`community` and `location` run against `tounsiguide_*_e2e` DBs). **Total: 518 / 518 passed.**
  - Compose: all 9 containers up (`8 healthy`, `web` running); `GET http://localhost:8888/location-service/default` returns `file:/config-repo/location-service.properties` and `file:/config-repo/application.properties` (`dispute-threshold: 75`); gateway `/api/v1/posts`, `/api/v1/locations`, `/api/v1/business-pages` -> `200`; `POST /actuator/refresh` on `location` with `X-Internal-Token` -> `[] HTTP:200`
  - E2E on the local stack (`npm run build-stack`, `npx playwright test --trace off`, Config disabled): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - Properties centralized in `config-repo/application.properties`: `spring.web.error.*`, `management.endpoints.web.exposure.include=health,info,refresh`, `management.endpoint.health.show-details=always`, `tounsiguide.security.internal-token`, `tounsiguide.security.jwt.secret`/`issuer`, and `eureka.*`; per-service files hold DB URLs, service URLs, media dir, geocoding, and `tounsiguide.association.*`.
  - `/actuator/refresh` requires `X-Internal-Token` because only `/actuator/health` and `/actuator/info` are public in `InternalTokenFilter`.

## Phase 6: OpenFeign clients (2026-11-29, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-29_phase6.zip`
- Files changed:
  - `backend/business-service`:
    - `pom.xml`: added `spring-cloud-starter-openfeign`
    - `BusinessServiceApplication.java`: added `@EnableFeignClients`
    - New `client/feign/`: `FeignClientConfig.java` (`RequestInterceptor` for `X-Internal-Token`), `FeignErrorDecoder.java`, `CommunityFeignClient.java`, `IdentityFeignClient.java`, `LocationFeignClient.java`
    - Updated `CommunityClient.java`, `IdentityClient.java`, `LocationClient.java` to delegate to the Feign interfaces while preserving public methods, DTOs, and exception mapping (`DependencyUnavailableException`, `ConflictException`, 404 -> empty)
    - Updated `ClientsTest.java` to test the Feign-backed clients against the stub `HttpServer`
  - `backend/community-service`:
    - `pom.xml`: added `spring-cloud-starter-openfeign`
    - `CommunityServiceApplication.java`: added `@EnableFeignClients`
    - New `location/feign/`: `FeignClientConfig.java`, `LocationFeignClient.java`, `PostChangeFeignClient.java`
    - Updated `LocationClient.java` and `PostChangeNotifier.java` to delegate to the Feign interfaces while preserving `LocationServiceUnavailableException`, `UnknownLocationException`, and async post-commit notification behaviour
    - Updated `LocationCallsTokenTest.java` and `PostChangeNotifierTest.java`
  - `backend/location-service`:
    - `pom.xml`: added `spring-cloud-starter-openfeign`
    - `LocationServiceApplication.java`: added `@EnableFeignClients`
    - New `community/feign/`: `FeignClientConfig.java`, `CommunityFeignClient.java`
    - Updated `CommunityClient.java` to delegate to `CommunityFeignClient` while preserving `CommunityServiceUnavailableException`, `EntityNotFoundException`, `ForbiddenException`, and 404 handling
    - Updated `CommunityClientTest.java` and `PrecisionRequestClientTest.java`
- New ports / env vars / properties:
  - None (all Feign clients reuse existing `tounsiguide.*.url` / `tounsiguide.services.location-url` properties with local `http://localhost:808x` defaults).
- How to run what I added:
  - `mvn test` on `business-service`, `community-service`, `location-service` (with `DB_URL` pointed at `tounsiguide_*_e2e` for community/location)
  - `cd e2e && npm run build-stack && npx playwright test --trace off`
- Validation:
  - `mvn test` across all 6 backend modules, 0 failures: `config-server` 1, `api-gateway` 40, `identity-service` 21, `business-service` 88, `community-service` 224, `location-service` 144. **Total: 518 / 518 passed.**
  - E2E (`npm run build-stack`, `npx playwright test --trace off`): **12 / 12 passed.**
- Not done / known issues:
  - None.
- Next agent should know:
  - All inter-service HTTP calls now go through OpenFeign (`@FeignClient` interfaces) with `X-Internal-Token` injected via `RequestInterceptor` in each service's `FeignClientConfig`.
  - `PostChangeNotifier` still uses HTTP via `PostChangeFeignClient`; Phase 8 will replace it with Kafka.

## Phase 7: Resilience4j circuit breakers (2026-11-29, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-29_phase7.zip`
- Files changed:
  - `pom.xml` of `api-gateway`, `business-service`, `community-service`, `location-service`: added `spring-cloud-starter-circuitbreaker-resilience4j`
  - `config-repo/application.properties` and local `application.properties` of the 4 services:
    - Exposed `circuitbreakers` in `management.endpoints.web.exposure.include` + `management.health.circuitbreakers.enabled=true`
    - Enabled `spring.cloud.openfeign.circuitbreaker.enabled=true` + `alphanumeric-ids.enabled=true`
    - Configured `resilience4j.circuitbreaker.configs.default` (`failure-rate-threshold=50`, `sliding-window-size=10`, `minimum-number-of-calls=5`, `wait-duration-in-open-state=10s`, `permitted-number-of-calls-in-half-open-state=3`, `ignore-exceptions` for 4xx Feign errors) and `timelimiter` (`2s` default; `4s` for `photon` in `location-service`)
  - `backend/business-service`:
    - `PageResponse.java`: added optional `@JsonInclude(NON_NULL) Boolean temporarilyUnavailable` (with 5-arg backward-compatible constructor)
    - `WallService.java`: catches `DependencyUnavailableException` on `communityClient.findPublishedPosts` and returns empty wall + `temporarilyUnavailable=true` (HTTP 200)
    - Updated `BusinessFlowIntegrationTest.java`, `WallServiceTest.java`, and added `WallCircuitBreakerFallbackTest.java`
  - `backend/community-service`:
    - Added `LocationCircuitBreakerFallbackTest.java` (verifies `503 LocationServiceUnavailableException` when breaker is open)
  - `backend/location-service`:
    - `PhotonGeocodingProvider.java`: wrapped `fetch(...)` with Resilience4j `CircuitBreaker` `"photon"` returning empty results on failure/open
    - Added `PhotonCircuitBreakerTest.java`
  - `backend/api-gateway`:
    - `application.properties`: added `CircuitBreaker=<service-name>` filter to all 11 routes (`community-service`, `location-service`, `identity-service`, `business-service`)
    - `ServiceUnavailableFilter.java`: added `CallNotPermittedException` and `TimeoutException` to `unreachable(...)`
    - New `GatewayCircuitBreakerAdvice.java`: translates `ResponseStatusException` from Gateway MVC's `CircuitBreaker` filter into the common `503 SERVICE_UNAVAILABLE` JSON body
    - Added `CircuitBreakerFallbackTest.java`
- Breaker names & where configured:
  - Gateway routes (`api-gateway/src/main/resources/application.properties`): `community-service`, `location-service`, `identity-service`, `business-service`
  - OpenFeign clients (`business-service`, `community-service`, `location-service` `application.properties` via `spring.cloud.openfeign.circuitbreaker.enabled=true`): per-client method breakers inheriting `resilience4j.circuitbreaker.configs.default`
  - Geocoding (`location-service/src/main/resources/application.properties` + `PhotonGeocodingProvider.java`): `photon` (4s timelimiter)
- 5-line Compose demo recipe (stop a service, watch state go `OPEN`):
  1. `docker compose stop community`
  2. Hit `http://localhost:8080/api/v1/posts` 5+ times -> each returns `503 SERVICE_UNAVAILABLE`
  3. `curl http://localhost:8080/actuator/circuitbreakers` -> `"community-service": { "state": "OPEN", "failedCalls": 5, "notPermittedCalls": 1 }`
  4. `docker compose start community`
  5. Wait 10s (`wait-duration-in-open-state`), hit `/api/v1/posts` -> `200 OK` and breaker returns to `CLOSED`
- Validation:
  - `mvn test` across all 6 backend modules, 0 failures: `config-server` 1, `api-gateway` 41, `identity-service` 21, `business-service` 90, `community-service` 225, `location-service` 145. **Total: 523 / 523 passed.**
  - Compose: rebuilt and started all 9 containers; ran the 5-line demo recipe (`community-service` transitioned to `OPEN` after 5 failed calls, 6th call short-circuited with `notPermittedCalls: 1`, `503 SERVICE_UNAVAILABLE` returned; restarted `community`).
  - E2E (`npm run build-stack`, `npx playwright test --trace off`): **12 / 12 passed.**
- Not done / known issues:
  - None.
- Next agent should know:
  - Gateway `/actuator/circuitbreakers` is public (no `X-Internal-Token` on gateway), whereas backend service `/actuator/circuitbreakers` endpoints require `X-Internal-Token`.


## Phase 8: Kafka producer in community-service (2026-11-29, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-29_phase8.zip`
- Files changed:
  - `docker-compose.yml`: added `kafka` (`apache/kafka:3.9.0` KRaft single-node, host port `9092`, internal `kafka:29092`), `kafka-ui` (`provectuslabs/kafka-ui:latest`, host port `8085`), `kafka-data` volume, and set `EVENTS_MODE=kafka` + `KAFKA_BOOTSTRAP_SERVERS=kafka:29092` + `depends_on: kafka (service_healthy)` on `community`
  - `backend/community-service/pom.xml`: added `spring-boot-starter-kafka` and `spring-kafka-test`
  - `backend/community-service/src/main/resources/application.properties` & `backend/config-repo/community-service.properties`: added `tounsiguide.events.mode=${EVENTS_MODE:http}`, `tounsiguide.events.topic=${POST_EVENTS_TOPIC:tounsiguide.post-events}`, `spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}`, `StringSerializer` + `JacksonJsonSerializer` (`spring.json.add.type.headers=false`)
  - New: `backend/community-service/.../location/PostChangedEvent.java` (`record PostChangedEvent(Long postId, PostEventType type, Long locationId, String authorId, Instant occurredAt)`)
  - New: `backend/community-service/.../location/KafkaTopicConfig.java` (`@ConditionalOnProperty(name = "tounsiguide.events.mode", havingValue = "kafka")` creating `tounsiguide.post-events` topic)
  - `backend/community-service/.../location/PostChangeNotifier.java`: routes post-change notifications to `KafkaTemplate` when `tounsiguide.events.mode=kafka` (key = `postId`) or `PostChangeFeignClient` when `http` (default)
  - `backend/community-service/.../post/PostService.java` & `PostServiceTest.java`: pass `CREATED`, `UPDATED`, `DELETED`, `locationId`, and `authorId` to `PostChangeNotifier`
  - New: `backend/community-service/src/test/java/.../location/PostChangeNotifierKafkaTest.java` (4 tests: Kafka dispatch + key, failure isolation, HTTP mode, JSON serialization)
  - New: `docs/api/events.md`
- New ports / env vars / properties:
  - Ports: `9092` (`kafka`), `8085` (`kafka-ui`)
  - Properties / env vars: `tounsiguide.events.mode=${EVENTS_MODE:http}`, `tounsiguide.events.topic=${POST_EVENTS_TOPIC:tounsiguide.post-events}`, `spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}`
- How to run what I added:
  - `docker compose up -d` (Kafka UI at `http://localhost:8085`, topic `tounsiguide.post-events`)
  - Verify message: `docker compose exec -T kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:29092 --topic tounsiguide.post-events --from-beginning`
- Validation:
  - `community-service` `mvn test` (`EVENTS_MODE=http` default, `tounsiguide_community_e2e`): **229 / 229 passed** (225 baseline + 4 new in `PostChangeNotifierKafkaTest`; total backend: **527 / 527**).
  - Compose: 11 containers up (`9 healthy`, `kafka-ui` and `web` running); registered user + created post (`id: 2`) via `http://localhost:8080/api/v1/posts` -> consumed `2 => {"postId":2,"type":"CREATED","locationId":null,"authorId":"...","occurredAt":"..."}` from `tounsiguide.post-events`; `http://localhost:8085` -> `200`.
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `EVENTS_MODE=http` default): **12 / 12 passed**.
- Not done / known issues:
  - `location-service` does not yet consume `tounsiguide.post-events` (Phase 9).
- Next agent should know:
  - Topic: `tounsiguide.post-events` (key = `String.valueOf(postId)`), JSON without Spring type headers (`spring.json.add.type.headers=false`); see `docs/api/events.md`.
  - Example payload: `{"postId":42,"type":"CREATED","locationId":7,"authorId":"user-12","occurredAt":"2026-11-29T22:30:00Z"}`.
  - Switch property: `tounsiguide.events.mode=${EVENTS_MODE:http}` (`kafka` in Compose).


## Phase 9: Kafka consumer in location-service (2026-11-30, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-11-30_phase9.zip`
- Files changed:
  - `backend/location-service/pom.xml`: added `spring-boot-starter-kafka` and `spring-kafka-test`
  - `backend/location-service/src/main/resources/application.properties` & `backend/config-repo/location-service.properties`: added `tounsiguide.events.mode=${EVENTS_MODE:http}`, `tounsiguide.events.topic=${POST_EVENTS_TOPIC:tounsiguide.post-events}`, `spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}`, consumer group `location-service`, `JacksonJsonDeserializer` (`use.type.headers=false`, default type `PostChangedEvent`), and producer serializers for DLT
  - New: `backend/location-service/.../association/PostChangedEvent.java`
  - New: `backend/location-service/.../association/KafkaConsumerConfig.java` (`@ConditionalOnProperty(name = "tounsiguide.events.mode", havingValue = "kafka")`, declares `tounsiguide.post-events.DLT` and `DefaultErrorHandler` with `DeadLetterPublishingRecoverer` + `FixedBackOff(1000L, 3L)`)
  - New: `backend/location-service/.../association/PostChangedEventListener.java` (`@KafkaListener` on `tounsiguide.post-events`, group `location-service`, delegates directly to `AssociationAnalysisJob.postChanged(postId)`)
  - New: `backend/location-service/src/test/java/.../association/PostChangedEventListenerTest.java` (4 tests: delegation to `AssociationAnalysisJob`, null/missing `postId`, transient exception propagation for retry/DLT, JSON deserialization without type headers)
  - `docker-compose.yml`: set `EVENTS_MODE=kafka`, `KAFKA_BOOTSTRAP_SERVERS=kafka:29092`, and `depends_on: kafka (service_healthy)` on `location`
- New ports / env vars / properties:
  - Consumer group: `location-service`, DLT: `tounsiguide.post-events.DLT`
  - Reuses `EVENTS_MODE` (`http` locally/E2E, `kafka` in Compose), `POST_EVENTS_TOPIC`, `KAFKA_BOOTSTRAP_SERVERS`
- How to run what I added:
  - Demo with `location` stopped: `docker compose stop location`, create a post via `POST /api/v1/posts`, verify message waits in `tounsiguide.post-events` (Kafka UI `http://localhost:8085`), `docker compose start location` -> association is created automatically on startup.
- Validation:
  - `location-service` `mvn test` (`EVENTS_MODE=http` default, `tounsiguide_location_e2e`): **149 / 149 passed** (145 baseline + 4 new in `PostChangedEventListenerTest`; total backend: **531 / 531**).
  - Compose: rebuilt and restarted `location` (`EVENTS_MODE=kafka`); created post `id: 5` with `locationId: 10` -> `GET /api/v1/posts/5/associations` returned `CONFIRMED` `AUTHOR` association with `AUTHOR_TAG` + `TEXT_MENTION`; deleted post `id: 5` -> `GET /api/v1/posts/5/associations` updated to `REJECTED` (`"L'auteur a retiré le lieu"`).
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `EVENTS_MODE=http` default): **12 / 12 passed**.
- Not done / known issues:
  - Optional second consumer in `community-service` for notifications skipped (notifications are already created synchronously in `CommentService`/`ReportService`).
- Next agent should know:
  - Consumer group is `location-service`, DLT is `tounsiguide.post-events.DLT` (after 3 retries at 1s backoff).
  - Both `InternalPostController` (`/internal/posts/{postId}/changed`) and `PostChangedEventListener` call `AssociationAnalysisJob.postChanged(postId)` — no duplicated logic.


## Phase 10: Metrics and traces in the services (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase10.zip`
- Files changed:
  - `pom.xml` of all 7 Spring modules (`api-gateway`, `community-service`, `location-service`, `business-service`, `identity-service`, `discovery-server`, `config-server`): added `micrometer-registry-prometheus`, `micrometer-tracing-bridge-otel`, `opentelemetry-exporter-otlp`
  - `backend/config-repo/application.properties` and local `application.properties` / `application.yml` of all 7 modules:
    - Exposed `prometheus` in `management.endpoints.web.exposure.include`
    - Added `management.tracing.enabled=${TRACING_ENABLED:false}`, `management.tracing.sampling.probability=${TRACING_SAMPLING:1.0}`, `management.otlp.tracing.endpoint=${OTLP_URL:http://localhost:4318/v1/traces}`
    - Added `logging.pattern.level=%5p [${spring.application.name:},%X{traceId:-},%X{spanId:-}]` in `config-repo/application.properties`
  - `InternalTokenFilter.java` (`community-service`, `location-service`, `business-service`): added `/actuator/prometheus` to `OPEN_PATHS` so Prometheus can scrape without `X-Internal-Token`
  - `SecurityConfig.java` (`identity-service`): added `/actuator/info` and `/actuator/prometheus` to `.permitAll()`
- New ports / env vars / properties:
  - `TRACING_ENABLED` (default `false`; set `true` in Compose in Phase 11), `TRACING_SAMPLING` (default `1.0`), `OTLP_URL` (default `http://localhost:4318/v1/traces`)
  - Actuator endpoint: `/actuator/prometheus` on all 7 services (gateway `/actuator/**` is skipped by `JwtAuthFilter` and is not routed publicly)
- How to run what I added:
  - `curl http://localhost:8080/actuator/prometheus` (and `:8761`, `:8888`, or inside Compose network `:8081`, `:8082`, `:8083`, `:8084`)
- Validation:
  - `mvn test` across all 7 backend modules (`TRACING_ENABLED=false` default), 0 failures: `discovery-server` 1, `config-server` 1, `api-gateway` 41, `identity-service` 21, `business-service` 90, `community-service` 229, `location-service` 149 (`community` and `location` run against `tounsiguide_*_e2e` DBs). **Total: 532 / 532 passed.**
  - Compose: rebuilt all 7 Spring images and restarted stack (`11 containers up`, `9 healthy`, `kafka-ui` and `web` running); `/actuator/prometheus` returned `HTTP 200` on all 7 services (`gateway:8080`, `discovery:8761`, `config-server:8888`, `community:8081`, `location:8082`, `identity:8083`, `business:8084`).
  - E2E (`npm run build-stack`, `npx playwright test --trace off`): **12 / 12 passed.**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 11 (Prometheus, Tempo, Grafana in `docker-compose.yml` + `docker/prometheus/`, `docker/tempo/`, `docker/grafana/provisioning/` + set `TRACING_ENABLED=true` and `OTLP_URL=http://tempo:4318/v1/traces` in Compose).


## Phase 11: Prometheus, Tempo, Grafana (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase11.zip`
- Files changed:
  - New: `docker/prometheus/prometheus.yml` (scrapes `discovery-server`, `config-server`, and all Eureka-registered services via `eureka_sd_configs` from `http://discovery:8761/eureka`)
  - New: `docker/tempo/tempo.yml` (OTLP gRPC `4317` + HTTP `4318`, query HTTP `3200`, local storage under `/tmp/tempo`)
  - New: `docker/grafana/provisioning/datasources/datasources.yml` (Prometheus + Tempo datasources)
  - New: `docker/grafana/provisioning/dashboards/dashboards.yml` & `tounsiguide-services.json` ("TounsiGuide services": Services UP, Circuit Breakers Open, Requests/s, 5xx Error rate, p95 Latency, JVM Heap Memory Used)
  - `docker-compose.yml`: added `tempo`, `prometheus`, `grafana` services and set `TRACING_ENABLED=true` + `OTLP_URL=http://tempo:4318/v1/traces` on all 7 Spring services
  - `pom.xml` of the 6 Spring Boot 4.1.2 services (`api-gateway`, `community-service`, `location-service`, `business-service`, `discovery-server`, `config-server`): added `spring-boot-starter-opentelemetry` (required for OTel tracing auto-configuration in Boot 4)
  - `pom.xml` of `community-service`, `location-service`, `business-service`: added `io.github.openfeign:feign-micrometer` so W3C `traceparent` propagates across OpenFeign calls
  - `config-repo/application.properties` and local `application.properties` of the 6 Boot 4.1.2 services: updated OTLP endpoint property to Boot 4's `management.opentelemetry.tracing.export.otlp.endpoint=${OTLP_URL:http://localhost:4318/v1/traces}`; kept `management.otlp.tracing.endpoint` in `config-repo/identity-service.properties` and `identity-service/application.yml` (Boot 3.3.5)
- New ports / env vars / URLs / logins:
  - Prometheus: `http://localhost:9090` (targets: `http://localhost:9090/targets`)
  - Tempo: `http://localhost:3200` (OTLP gRPC `4317`, OTLP HTTP `4318`)
  - Grafana: `http://localhost:3000` (login: `admin` / `admin`; provisioned dashboard: `TounsiGuide services`)
- 4-step demo recipe:
  1. Open `http://localhost:3000` (`admin` / `admin`) -> Dashboards -> **TounsiGuide services** -> confirm all 7 services show `UP` and live JVM/HTTP metrics.
  2. Open `http://localhost:4200`, log in, and create a post tagged with a place (or `POST http://localhost:8080/api/v1/posts` with `locationId: 10`).
  3. In Grafana -> **Explore** -> select **Tempo** datasource -> Search `TraceQL` `{ name = "http post /api/v1/posts" }`.
  4. Open the trace to inspect the distributed spans across `api-gateway` -> `community-service` -> `location-service`.
- Validation:
  - `mvn test` (`business-service` 90, `community-service` 229, `location-service` 149 after `feign-micrometer` + `spring-boot-starter-opentelemetry`): 0 failures (all 7 backend modules total: **532 / 532**).
  - Compose: 14 containers up; Prometheus `/api/v1/targets` shows all 7 Spring services (`discovery-server`, `config-server`, `API-GATEWAY`, `COMMUNITY-SERVICE`, `LOCATION-SERVICE`, `IDENTITY-SERVICE`, `BUSINESS-SERVICE`) `up`; Grafana `/api/dashboards/uid/tounsiguide-services` provisioned (6 panels); Tempo `/api/search` verified trace `dade74a5899477e10b3d74725a08f7bc` (`http post /api/v1/posts`) spanning `api-gateway:3, community-service:3, location-service:1`.
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `TRACING_ENABLED=false` default): **12 / 12 passed.**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 12 (Keycloak realm).


## Phase 12: Keycloak realm (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase12.zip`
- Files changed:
  - New: `docker/keycloak/tounsiguide-realm.json` (realm `tounsiguide`, locale `fr`/`en`, roles `MEMBER`/`BUSINESS_REP`/`ADMIN` with `MEMBER` default, clients `tounsiguide-web`, `tounsiguide-mobile`, `tounsiguide-backend`, `oidc-usermodel-realm-role-mapper` putting realm roles into top-level `roles` claim, 39 seeded users with exact UUIDs from `tounsiguide_identity.users`, plus `service-account-tounsiguide-backend` with `realm-management` `manage-users`/`view-users`/`query-users`)
  - New: `docker/keycloak/generate_users.py` (reads `docs/test-data/01_wipe_and_seed.sql` and updates `tounsiguide-realm.json` with all 39 users and their roles)
  - New: `docker/keycloak/README.md`
  - `docker-compose.yml`: added `keycloak` (`quay.io/keycloak/keycloak:26.1.3`, `start-dev --import-realm`, host port `8180`, dev H2, `KC_HOSTNAME=http://localhost:8180`, `KC_HOSTNAME_BACKCHANNEL_DYNAMIC=true`)
- New ports / env vars / properties:
  - Host port `8180`: Keycloak OIDC + Admin Console (`http://localhost:8180/admin/master/console/`, `admin` / `admin`)
  - Issuer URL (`iss`): `http://localhost:8180/realms/tounsiguide` (`KC_HOSTNAME=http://localhost:8180`, `KC_HOSTNAME_BACKCHANNEL_DYNAMIC=true`)
  - Clients: `tounsiguide-web` (public, PKCE S256, `http://localhost:4200/*`, `http://localhost:4300/*`), `tounsiguide-mobile` (public, PKCE S256, `tounsiguide://callback`), `tounsiguide-backend` (confidential, `secret=dev-only-keycloak-backend-secret`, service account with `realm-management` `manage-users`)
  - Roles claim: top-level `roles` JSON array
- How to run what I added:
  - `docker compose up -d keycloak` (or `docker compose up -d`), then open `http://localhost:8180/admin/master/console/` (`admin` / `admin`)
  - Regenerate users from seed SQL: `python docker/keycloak/generate_users.py`
- Validation:
  - Keycloak admin console: `GET http://localhost:8180/admin/master/console/` -> `HTTP 200`
  - OIDC discovery from host (`http://localhost:8180/realms/tounsiguide/.well-known/openid-configuration`) and from inside Compose (`http://keycloak:8080/realms/tounsiguide/.well-known/openid-configuration`): both return `issuer: http://localhost:8180/realms/tounsiguide` (and container view returns `jwks_uri: http://keycloak:8080/realms/tounsiguide/protocol/openid-connect/certs`)
  - Password grant tokens (`tounsiguide-web`, `Test1234!`):
    - `admin@tounsiguide.test` -> `sub: 50635ef7-455a-5063-9184-6671eea557bc`, `roles: ['ADMIN', 'MEMBER']`
    - `mehdi@tounsiguide.test` -> `sub: c656a0b2-971a-59e5-b43d-48890a65b01f`, `roles: ['BUSINESS_REP', 'MEMBER']`
    - `sarra@tounsiguide.test` -> `sub: 7e044748-bdee-54ca-82a1-c03808f66c25`, `roles: ['MEMBER']`
  - Service account `client_credentials` (`tounsiguide-backend`): `resource_access.realm-management.roles` includes `manage-users`, `view-users`, `query-users`
  - E2E (`npm run build-stack`, `npx playwright test --trace off`): **12 / 12 passed** (no Java/Angular code changed; backend 532/532 baseline untouched)
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 13 (Gateway validates Keycloak tokens).
  - Inside Docker Compose, `api-gateway` can use `issuer-uri=http://localhost:8180/realms/tounsiguide` and `jwk-set-uri=http://keycloak:8080/realms/tounsiguide/protocol/openid-connect/certs`.


## Phase 13: Gateway validates Keycloak tokens (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase13.zip`
- Files changed:
  - `backend/api-gateway/pom.xml`: added `spring-boot-starter-oauth2-resource-server`
  - New: `backend/api-gateway/src/main/java/com/tounsiguide/gateway/security/SecurityConfig.java` (stateless `SecurityFilterChain`, CSRF disabled, permits requests through to `JwtAuthFilter`)
  - `backend/api-gateway/src/main/java/com/tounsiguide/gateway/security/JwtAuthFilter.java`: added `tounsiguide.security.mode` (`legacy` HS256 vs `keycloak` RS256 JWKS via `NimbusJwtDecoder` + `JwtValidators.createDefaultWithIssuer`), mapping `sub` -> `X-User-Id`, `roles` -> `X-User-Roles` (comma-joined), `name` -> `X-User-Name` (URL-encoded), while keeping `X-User-*` / `X-Internal-Token` stripping and public-read rules unchanged
  - `backend/api-gateway/src/main/resources/application.properties` & `backend/config-repo/api-gateway.properties`: added `tounsiguide.security.mode=${AUTH_MODE:legacy}`, `spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_ISSUER:http://localhost:8180/realms/tounsiguide}`, `spring.security.oauth2.resourceserver.jwt.jwk-set-uri=${KEYCLOAK_JWKS_URI:http://localhost:8180/realms/tounsiguide/protocol/openid-connect/certs}`
  - `docker-compose.yml`: added `AUTH_MODE: "${AUTH_MODE:-legacy}"`, `KEYCLOAK_ISSUER`, and `KEYCLOAK_JWKS_URI: "http://keycloak:8080/realms/tounsiguide/protocol/openid-connect/certs"` to `gateway`
  - `backend/api-gateway/src/test/java/com/tounsiguide/gateway/security/JwtAuthFilterTest.java`: added 5 RS256 unit tests using an in-memory RSA keypair (valid token mapping, expired token 401, wrong key 401, wrong issuer 401, public read vs protected write)
- New ports / env vars / properties:
  - `AUTH_MODE` -> `tounsiguide.security.mode` (default `legacy`; set `keycloak` to validate Keycloak RS256 tokens)
  - `KEYCLOAK_ISSUER` -> `spring.security.oauth2.resourceserver.jwt.issuer-uri` (default `http://localhost:8180/realms/tounsiguide`)
  - `KEYCLOAK_JWKS_URI` -> `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` (default `http://localhost:8180/realms/tounsiguide/protocol/openid-connect/certs`; `http://keycloak:8080/...` in Compose)
- How to run what I added:
  - Test Keycloak mode in Compose: `$env:AUTH_MODE="keycloak"; docker compose up -d gateway`
  - Restore default legacy mode: `Remove-Item Env:AUTH_MODE; docker compose up -d gateway`
- Validation:
  - `api-gateway` `mvn test`: **46 / 46 passed** (41 baseline + 5 new RS256 tests; total backend: **537 / 537**)
  - Compose (`AUTH_MODE=keycloak`, rebuilt `tounsiguide/api-gateway`):
    - `POST http://localhost:8080/api/v1/posts` with Keycloak password-grant token (`sarra@tounsiguide.test`) -> `201 Created` (`id: 8`, `authorId: 7e044748-bdee-54ca-82a1-c03808f66c25`)
    - `POST http://localhost:8080/api/v1/posts` without token -> `401`
    - `GET http://localhost:8080/api/v1/posts` without token -> `200`
    - Restored `gateway` to default `AUTH_MODE=legacy`
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `AUTH_MODE=legacy` default): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 14 (Services as OAuth2 resource servers, starting with `business-service`).
  - `gateway` already relays the `Authorization` header downstream (only `X-User-*` and `X-Internal-Token` are rewritten).


## Phase 14: Services as OAuth2 resource servers (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase14.zip`
- Files changed:
  - `backend/business-service/pom.xml`, `backend/location-service/pom.xml`, `backend/community-service/pom.xml`: added `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server`, and `spring-security-test` (test)
  - New: `SecurityConfig.java` in `business-service`, `location-service`, and `community-service` (`@EnableMethodSecurity`, stateless `SecurityFilterChain`, `JwtAuthenticationConverter` mapping `roles` claim -> `ROLE_*`, `GatewayHeaderAuthenticationFilter` for `AUTH_MODE=legacy`, JSON `401 UNAUTHORIZED` / `403 FORBIDDEN` handlers)
  - `CurrentUser.java` & `CurrentUserArgumentResolver.java` in all 3 services: resolve from `JwtAuthenticationToken` when present, falling back to `X-User-*` headers (`legacy` mode); updated public-read controllers to use `fromSecurityContextOrNull` / `isAdminFromContextOrHeader` / `userIdFromContextOrHeader`
  - `@PreAuthorize("hasRole('ADMIN')")` added on admin endpoints: `PageRequestController` (`list`, `approve`, `reject`), `AssociationController` (`queue`, `get`, `history`, `review`, `adminSet`, `rescan`), `LocationController` (`create`, `addAlias`), `ReportController` (`queue`, `restricted`, `dismiss`, `restrict`), `TopicModuleController` (`queue`, `approve`, `reject`)
  - `application.properties` in all 3 services & `backend/config-repo/application.properties`: added `tounsiguide.security.mode=${AUTH_MODE:legacy}`, `spring.security.oauth2.resourceserver.jwt.issuer-uri`, `spring.security.oauth2.resourceserver.jwt.jwk-set-uri`
  - `docker-compose.yml`: added `AUTH_MODE`, `KEYCLOAK_ISSUER`, `KEYCLOAK_JWKS_URI` to `community`, `location`, `business`
  - `BrandingAndDashboardIntegrationTest.java` & `BusinessFlowIntegrationTest.java`: applied `.apply(springSecurity())` to `MockMvcBuilders`
  - New: `OAuth2SecurityTest.java` in `business-service` (4 tests), `location-service` (4 tests), `community-service` (4 tests) using `spring-security-test` `jwt()`
- Rule table per service:
  - **business-service:**
    - `permitAll`: `/actuator/health/**`, `/actuator/info`, `/actuator/prometheus`; `GET /api/v1/business-pages`, `/by-location/*`, `/{id}`, `/*/wall`, `/*/rating`
    - `ADMIN`: `GET /api/v1/business-pages/requests`, `POST /api/v1/business-pages/requests/*/approve|reject`
    - `authenticated`: `/mine`, `/requests/mine`, `POST /requests`, `GET /requests/*`, `PUT /api/v1/business-pages/**`, `GET /*/stats`, `/*/wall/**`, `PUT/DELETE /*/rating` (page ownership enforced by `PageAccess`)
  - **location-service:**
    - `permitAll`: `/actuator/**`, `/internal/**` (protected by `InternalTokenFilter`); `GET /api/v1/locations/**`, `GET /api/v1/posts/*/associations`, `GET /api/v1/associations/summary`
    - `ADMIN`: `GET /api/v1/associations`, `/associations/*`, `/associations/*/history`; `POST /api/v1/locations`, `/locations/*/aliases`, `/associations/*/review`, `/posts/*/associations/admin|rescan`
    - `authenticated`: `POST /api/v1/locations/resolve`, `POST /api/v1/posts/*/associations`, `POST /api/v1/associations/*/confirm|reject|clarify|dispute`
  - **community-service:**
    - `permitAll`: `/actuator/**`, `/internal/**` (protected by `InternalTokenFilter`); `GET /api/v1/posts/**`, `GET /api/v1/media/*`, `GET /api/v1/media/*/file`, `GET /api/v1/modules`, `GET /api/v1/modules/*` (except `/mine` & `/queue`)
    - `ADMIN`: `GET /api/v1/modules/queue`, `GET /api/v1/reports/queue|restricted|targets/*/*/history`, `POST /api/v1/reports/targets/*/*/dismiss|restrict|restore`, `POST|PUT|DELETE /api/v1/modules/**` (except `POST /api/v1/modules` & `GET /mine`)
    - `authenticated`: `GET /api/v1/modules/mine`, `POST /api/v1/modules`, `POST /api/v1/reports`, posts/comments/likes/media writes, `/api/v1/notifications/**`
- Validation:
  - `business-service` `mvn test`: **94 / 94 passed** (90 + 4 new)
  - `location-service` `mvn test` (`tounsiguide_location_e2e`): **153 / 153 passed** (149 + 4 new)
  - `community-service` `mvn test` (`tounsiguide_community_e2e`): **233 / 233 passed** (229 + 4 new)
  - Total backend: **549 / 549 passed**
  - Compose (`AUTH_MODE=keycloak`, rebuilt `business`, `location`, `community`): `MEMBER` `GET` on `/api/v1/reports/queue`, `/api/v1/associations`, `/api/v1/business-pages/requests` -> `403`; `ADMIN` -> `200`; restored to default `AUTH_MODE=legacy`
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `AUTH_MODE=legacy` default): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 15 (`identity-service` on Keycloak).


## Phase 15: `identity-service` on Keycloak (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase15.zip`
- Files changed:
  - `backend/identity-service/pom.xml` & `Dockerfile`: upgraded to Spring Boot **4.1.2** / **Java 21** / Spring Cloud **2025.1.4** (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway`, `spring-boot-starter-opentelemetry`, Boot 4 modular test starters), and added `spring-cloud-starter-openfeign`, `feign-micrometer`, and `spring-cloud-starter-circuitbreaker-resilience4j`
  - `backend/identity-service/src/main/java/.../IdentityServiceApplication.java`: added `@EnableFeignClients`
  - `backend/identity-service/src/main/java/.../config/SecurityProperties.java`, `SecurityConfig.java`, `AdminBootstrap.java`: added `tounsiguide.security.mode` (`legacy` HS256 vs `keycloak` RS256 JWKS decoder), disabled `AdminBootstrap` in `keycloak` mode, exposed `/actuator/circuitbreakers`
  - `backend/identity-service/src/main/java/.../controller/AuthController.java` & `exception/ApiException.java`: `/api/v1/auth/register|login|refresh|logout` return `410 Gone` pointing to Keycloak when `AUTH_MODE=keycloak`
  - `backend/identity-service/src/main/java/.../domain/User.java`, `controller/UserController.java`, `service/UserService.java`: `/api/v1/users/me` auto-provisions the local `users` row (`id = sub`) on first call from the Keycloak JWT in `keycloak` mode; `addRole` and `updateRoles` sync realm roles to Keycloak
  - New `backend/identity-service/src/main/java/.../keycloak/`: `KeycloakProperties.java`, `KeycloakRole.java`, `KeycloakTokenResponse.java`, `KeycloakAdminFeignClient.java` (Feign client + Resilience4j circuit breaker using `role-mappings/realm` and `role-mappings/realm/available` with `tounsiguide-backend` service account), `KeycloakRoleService.java`
  - `backend/identity-service/src/main/resources/application.yml` & `backend/config-repo/identity-service.properties`: added Boot 4 OTLP endpoint (`management.opentelemetry.tracing.export.otlp.endpoint`), `tounsiguide.keycloak.*`, and Resilience4j circuit breaker / timelimiter config
  - `docker-compose.yml`: added `KEYCLOAK_ADMIN_URL: "http://keycloak:8080"` and `KEYCLOAK_BACKEND_SECRET: "dev-only-keycloak-backend-secret"`
  - `backend/identity-service/AUTH_CONTRACT.md` & `docs/api/identity-service-api.md`: documented `AUTH_MODE=keycloak` behavior
  - `AuthFlowTest.java`, `AvatarAndPublicProfileTest.java`, `InternalRoleTest.java`: updated imports for Boot 4 (`org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`, `tools.jackson.databind.*`)
  - New: `backend/identity-service/src/test/java/com/tounsiguide/identity/KeycloakModeTest.java` (4 tests: `410 Gone` on `/auth/*`, `/users/me` auto-provisioning, `BUSINESS_REP` sync to Keycloak Admin API, `ADMIN` role update sync + `403` for non-admin)
- Legacy endpoints status:
  - `/api/v1/auth/register`, `/login`, `/refresh`, `/logout` remain active when `AUTH_MODE=legacy` (default for local/E2E until Phase 16) and return `410 Gone` when `AUTH_MODE=keycloak`.
- Validation:
  - `identity-service` `mvn test`: **25 / 25 passed** (21 existing + 4 new in `KeycloakModeTest`; total backend: **553 / 553**)
  - Compose (`AUTH_MODE=keycloak`, rebuilt `tounsiguide/identity`): `POST /api/v1/auth/login` -> `410`; `GET /api/v1/users/me` with `sarra` token -> `200`; `POST /api/v1/business-pages/requests` (`sarra`) + `POST /api/v1/business-pages/requests/1/approve` (`admin`) -> `APPROVED` and fresh Keycloak token for `sarra@tounsiguide.test` contains `roles: ["BUSINESS_REP", "MEMBER"]`; restored Compose to default `AUTH_MODE=legacy`
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `AUTH_MODE=legacy` default): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 16 (Angular login with Keycloak + E2E update + switch Compose defaults to `AUTH_MODE=keycloak`).


## Phase 16: Angular login with Keycloak, E2E update (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase16.zip`
- Files changed:
  - `frontend/tounsiguide-web/package.json` & `package-lock.json`: added `keycloak-js` (`^26.2.5`)
  - `frontend/tounsiguide-web/src/environments/environment*.ts` (`environment.ts`, `development`, `docker`, `e2e`): added `keycloak: { url: 'http://localhost:8180', realm: 'tounsiguide', clientId: 'tounsiguide-web' }`
  - `frontend/tounsiguide-web/src/app/core/auth.service.ts`: replaced `/api/v1/auth` calls with Keycloak OIDC Authorization Code + PKCE (`S256`, `check-sso`, `checkLoginIframe: false`, `locale: 'fr'`), keeping the existing `AuthService` signal/method API intact (`user`, `isLoggedIn`, `isAdmin`, `hasRole`, `isOwner`, `loadProfile`, `setAvatar`, `removeAvatar`, `logout`, `endSession`), and added `KEYCLOAK_FACTORY` `InjectionToken` for unit testing
  - `frontend/tounsiguide-web/src/app/core/auth.interceptor.ts`: updated `switchMap` to consume the refreshed access token string from `auth.refresh()`
  - `frontend/tounsiguide-web/src/app/pages/login/login.page.ts` & `.html` & `register/register.page.ts` & `.html`: redirect to Keycloak login/registration (`locale: 'fr'`) on init with a manual retry button and error banner if Keycloak is unreachable
  - `frontend/tounsiguide-web/src/app/core/auth.service.spec.ts` (new, 5 tests) & `login/login.page.spec.ts` (updated, 2 tests)
  - `docker/keycloak/tounsiguide-realm.json`: set `tounsiguide-web` `post.logout.redirect.uris` to `"+"` so both `:4200` and `:4300` post-logout redirects are accepted
  - `e2e/scripts/config.mjs`, `e2e/scripts/start-service.mjs`, `e2e/scripts/start-keycloak.mjs` (new), `e2e/playwright.config.ts`, `e2e/global-setup.ts`: E2E backend services now run with `AUTH_MODE=keycloak`, Playwright ensures Keycloak is up on `:8180`, and `global-setup.ts` resets `lina@tounsiguide.test`'s `BUSINESS_REP` role in Keycloak before each run
  - `e2e/tests/helpers.ts`, `e2e/tests/sprint3-demo.spec.ts`, `e2e/tests/likes-and-ratings.spec.ts`: updated `loginAs` / `loginOnPage` for Keycloak's `#username` / `#password` / `#kc-login` form and `/login|realms\/tounsiguide/` URL assertion
  - `docker-compose.yml`: switched `AUTH_MODE` default from `legacy` to `keycloak` on `identity`, `community`, `location`, `business`, and `gateway`
- Validation:
  - `frontend/tounsiguide-web` `ng test --watch=false --browsers=ChromeHeadless`: **179 / 179 passed** (175 baseline + 5 new in `auth.service.spec.ts` - 1 replaced in `login.page.spec.ts`)
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `AUTH_MODE=keycloak`): **12 / 12 passed** (including all 7 Sprint 3 demo steps, likes/ratings, and unified search)
  - Compose: rebuilt `tounsiguide/web` and recreated `keycloak` + all backend/gateway/web containers with default `AUTH_MODE=keycloak` (`15 containers up`); `http://localhost:4200` -> `200`, `http://localhost:8080/actuator/health` -> `UP`, `POST /api/v1/auth/login` -> `410 Gone`, `GET /api/v1/users/me` verified for `sarra`, `mehdi`, and `admin`
- Not done / known issues:
  - None.
- Next agent should know:
  - **Mobile team OIDC configuration:** Realm `tounsiguide`, client `tounsiguide-mobile` (public, PKCE `S256`), issuer `http://localhost:8180/realms/tounsiguide` (or host LAN IP / `10.0.2.2:8180` matching `KC_HOSTNAME`), redirect URI `tounsiguide://callback`, roles claim `roles` (top-level array: `MEMBER`, `BUSINESS_REP`, `ADMIN`). Never call `/api/v1/auth/*` (returns `410 Gone` in `keycloak` mode).
  - Ready for Phase 17 (Non-Spring service: Python FastAPI `matching-py`).


## Phase 17: Non-Spring service — Python FastAPI `matching-py` (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase17.zip`
- Files changed:
  - New `services/matching-py/`:
    - `app.py`: FastAPI + uvicorn service on port `8090` exposing `GET /health`, `POST /api/v1/analyze` (accent-folded text similarity scoring returning `AnalysisResult` with `provider="remote"`), OpenAPI `/docs`, and optional Eureka registration as `matching-service` via `py-eureka-client` when `EUREKA_ENABLED=true`
    - `test_app.py`: 4 `pytest` tests (`health`, accent-folded matching, competing candidates, empty candidates)
    - `requirements.txt`, `Dockerfile` (`python:3.12-slim`), `.dockerignore`
  - `backend/location-service`:
    - New `matching/analysis/MatchingFeignClient.java` (`@FeignClient(name = "matching-service", url = "${tounsiguide.analysis.remote-url:http://localhost:8090}")`)
    - New `matching/analysis/RemoteAssociationAnalyzer.java` (`@ConditionalOnProperty(name = "tounsiguide.analysis.provider", havingValue = "remote")`)
    - `src/main/resources/application.properties` & `backend/config-repo/location-service.properties`: parameterized `tounsiguide.analysis.provider=${ANALYSIS_PROVIDER:rule-based}` and `tounsiguide.analysis.remote-url=${MATCHING_SERVICE_URL:http://localhost:8090}`
    - New `matching/analysis/RemoteAssociationAnalyzerTest.java` (2 tests: remote response + fallback to `rule-based` on failure)
  - `docker-compose.yml`: added `matching` service (`8090:8090`, `EUREKA_ENABLED=true`) and set `ANALYSIS_PROVIDER=${ANALYSIS_PROVIDER:-remote}` + `MATCHING_SERVICE_URL=http://matching:8090` on `location`
- New ports / env vars / properties:
  - Port `8090`: `matching-py` FastAPI (`http://localhost:8090/health`, `http://localhost:8090/docs`, `POST /api/v1/analyze`)
  - `ANALYSIS_PROVIDER` -> `tounsiguide.analysis.provider` (default `rule-based` locally/E2E, `remote` in Compose)
  - `MATCHING_SERVICE_URL` -> `tounsiguide.analysis.remote-url` (default `http://localhost:8090`, `http://matching:8090` in Compose)
- Endpoint contract & demo:
  - `POST /api/v1/analyze` accepts `AnalysisContext` JSON (`post`, `comments`, `associations`, `candidateLocations`, `trigger`) and returns `AnalysisResult` (`provider`, `providerVersion`, `verdicts[]`, `reasoning`).
  - Demo fallback: `docker compose stop matching` -> `POST /api/v1/posts/{id}/associations/rescan` (5+ times) -> `location` logs fallback to `rule-based` and `MatchingFeignClientanalyzeAnalysisContext` circuit breaker transitions to `OPEN` on `/actuator/circuitbreakers`; `docker compose start matching` restores remote analysis.
- Validation:
  - `services/matching-py` `pytest -v` (in `tounsiguide/matching-py` Python 3.12 container): **4 / 4 passed**
  - `location-service` `mvn test` (`tounsiguide_location_e2e`): **155 / 155 passed** (153 baseline + 2 new in `RemoteAssociationAnalyzerTest`; total backend: **555 / 555**)
  - Compose: `matching` (`8090`) and `location` rebuilt and running (`16 containers up`); `GET /health` -> `UP`, `GET /docs` -> `200`, Eureka `/eureka/apps/MATCHING-SERVICE` -> `200`; stopping `matching` + 5 rescans -> `MatchingFeignClientanalyzeAnalysisContext` circuit breaker `OPEN` and `GuardedAssociationAnalyzer` fell back to `rule-based`; restarted `matching`
  - E2E (`npm run build-stack`, `npx playwright test --trace off`, `ANALYSIS_PROVIDER=rule-based` default): **12 / 12 passed**
- Not done / known issues:
  - None.
- Next agent should know:
  - Ready for Phase 18 (Postman collection and Newman).


## Phase 18: Postman collection and Newman (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Files changed:
  - New: `postman/TounsiGuide.postman_collection.json` (11 folders: `01 Auth`, `02 Community`, `03 Location`, `04 Identity`, `05 Business`, `06 Gateway & Errors`, `07 Eureka & Config`, `08 Resilience`, `09 Kafka`, `10 Matching (FastAPI)`, `11 Actuator & Observability`; 35 requests, 77 assertions)
  - New: `postman/local.postman_environment.json`
  - New: `postman/package.json` (`newman` + `newman-reporter-htmlextra`, `npm test` writes `postman/report.html`)
- How to run what I added:
  - `cd postman; npm install; npm test`
- Validation:
  - Newman against Compose stack: **35 / 35 requests, 77 / 77 assertions passed**, `postman/report.html` generated.

## Phase 19: Final regression, demo script, docs (2026-12-01, Antigravity Agent)
- Result: DONE
- Work folder: `C:\Users\Adam Turki\Desktop\Projet d'integration\log\TOUNSIguide_sprint3_v2\TOUNSIguide_SOA_rules_application`
- Backup: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_phase19.zip`
- Files changed:
  - New: `doc-log/soa/SOA_Demo_Script.md` (PlantUML architecture diagram with all 16 components/ports + step-by-step demo guide per matrix criterion)
  - Updated: `README.md` (full SOA component & port table, Docker Compose + seed instructions, local IDE/WAMP mode, and all test commands)
- Validation (fresh `docker compose down -v` + `up --build` + `01_wipe_and_seed.sql` + full test suites):
  - Compose: all 16 containers up/healthy (`mysql:3308`, `discovery:8761`, `config-server:8888`, `kafka:9092`, `kafka-ui:8085`, `keycloak:8180`, `identity:8083`, `community:8081`, `location:8082`, `business:8084`, `matching:8090`, `gateway:8080`, `web:4200`, `prometheus:9090`, `tempo:3200`, `grafana:3000`)
  - Newman (`cd postman; npm test` after fresh seed): **35 / 35 requests, 77 / 77 assertions passed**
  - Backend Maven (`mvn test`, 7 modules): `discovery-server` 1, `config-server` 1, `api-gateway` 46, `identity-service` 25, `business-service` 94, `community-service` 233, `location-service` 155 -> **555 / 555 passed**
  - Python `matching-py` (`pytest -v` in `tounsiguide/matching-py`): **4 / 4 passed**
  - Frontend Angular (`ng test --watch=false --browsers=ChromeHeadless`): **179 / 179 passed**
  - Playwright E2E (`npx playwright test --trace off`, `AUTH_MODE=keycloak`): **12 / 12 passed**
- Not done / known issues:
  - None. SOA migration complete.


## Post-verification fixes (2026-12-01, Claude, requested by Zied)
- Result: DONE
- Backup of every touched file before the change: `C:\Users\Adam Turki\Desktop\Projet d'integration\backups\TOUNSIguide_2026-12-01_verification-fixes_originals\` (the three `OAuth2SecurityTest.java` changes are additive: one new test at the end of each file)
- Problems found by the live verification and fixed:
  1. **Phase 14 regression:** `/actuator/refresh` and `/actuator/circuitbreakers` answered 401 on community, location and business even with `X-Internal-Token`, because `SecurityConfig` ended with `anyRequest().authenticated()`. The demo-script config refresh (section 2.4) and the matching breaker demo failed. Fix: `SecurityConfig` of the 3 services permits `/actuator/**`; `InternalTokenFilter` still requires the internal token for every actuator endpoint except health/info/prometheus, and the gateway still does not route `/actuator/**`. New test `operationalActuatorEndpointsNeedOnlyTheInternalToken` in each `OAuth2SecurityTest` (token -> 200, no token -> 401).
  2. **Prometheus target `matching-service` down:** Eureka SD scraped `/actuator/prometheus` on the FastAPI service (404). Fix: `services/matching-py/app.py` serves Prometheus metrics on `/actuator/prometheus` (`prometheus-client`, counter `matching_http_requests_total` + histogram `matching_http_request_duration_seconds`); new pytest `test_prometheus_metrics_endpoint`.
  3. **matching-py image had no tests:** `Dockerfile` now copies `test_app.py`, so `docker run --rm tounsiguide/matching-py pytest -v` works (README updated).
  4. **Accents shown as mojibake ("CafÃ©") in the Compose data:** the README seed one-liner piped the SQL through Windows PowerShell 5.1, which re-encodes it. README now copies the file into the container (`docker compose cp` + `mysql < /tmp/seed.sql`); verified this keeps the UTF-8 bytes. The running Compose data stays double-encoded until it is re-seeded.
  5. **Missing `.env.example`** (Phase 2 deliverable): added; documents `AUTH_MODE` and `ANALYSIS_PROVIDER` and lists the dev-only credentials.
  6. **No Postman test for the "Service Externe" column:** new folder `12 External Service (Photon)` (place search with OSM results, reverse geocoding). Demo script: new section 2.10 External REST Service, plus the in-service Feign breaker command in 2.6.
- Validation:
  - `mvn test` in throwaway `maven:3.9-eclipse-temurin-21` containers (source mounted read-only and copied to /tmp, so no `target/` in the work folder), against seeded throwaway `*_verif` databases on the Compose MySQL (dropped afterwards): business **95/95**, community **234/234**, location **156/156** (each +1 new test).
  - `pytest` in the rebuilt `tounsiguide/matching-py` image: **5/5**.
  - Rebuilt `tounsiguide/business`, `community`, `location`, `matching-py` and recreated only those containers: `/actuator/circuitbreakers` -> 200 with internal token, 401 without, on all 3; demo-script refresh -> HTTP 200; Prometheus target `matching-service` -> up.
  - Newman (`node node_modules/newman/bin/newman.js run ... -r cli`): **37 / 37 requests, 82 / 82 assertions passed**.
- Not done / known issues:
  - 503 is still not in Postman: producing it needs a stopped service, so it stays a manual demo step (section 2.6).
  - The Compose data must be re-seeded to remove the mojibake (this wipes the Compose databases); waiting for Zied's go.
