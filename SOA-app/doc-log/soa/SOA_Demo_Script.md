# TounsiGuide — SOA Demo Script & Architecture

This guide walks through every SOA criterion on the live Docker Compose stack (`docker compose up -d`).

## 1. Architecture Diagram (PlantUML)

```plantuml
@startuml TounsiGuide_SOA_Architecture
!theme plain
skinparam componentStyle rectangle

actor "Browser / Angular\n(localhost:4200)" as Browser
actor "Mobile App\n(tounsiguide-mobile)" as Mobile

node "Docker Compose Network" {
  component "Web Frontend\n(Nginx :80 -> :4200)" as Web
  component "Keycloak 26\n(:8180, realm tounsiguide)" as Keycloak

  component "API Gateway\n(:8080, lb:// + CircuitBreaker)" as Gateway

  component "Discovery Server\n(Eureka :8761)" as Eureka
  component "Config Server\n(:8888, config-repo)" as Config

  component "identity-service\n(:8083)" as Identity
  component "community-service\n(:8081)" as Community
  component "location-service\n(:8082)" as Location
  component "business-service\n(:8084)" as Business
  component "matching-py\n(FastAPI :8090)" as Matching

  database "MySQL 8.4\n(:3308 -> :3306)" as MySQL
  queue "Kafka KRaft\n(:9092 / :29092)" as Kafka
  component "Kafka UI\n(:8085)" as KafkaUI

  component "Prometheus\n(:9090)" as Prom
  component "Tempo\n(:3200, OTLP :4318)" as Tempo
  component "Grafana\n(:3000)" as Grafana
}

Browser --> Web : HTTP :4200
Browser --> Keycloak : OIDC + PKCE :8180
Browser --> Gateway : REST + Bearer JWT :8080
Mobile --> Keycloak : OIDC + PKCE :8180
Mobile --> Gateway : REST + Bearer JWT :8080

Gateway --> Identity : lb://identity-service
Gateway --> Community : lb://community-service
Gateway --> Location : lb://location-service
Gateway --> Business : lb://business-service

Community --> Location : OpenFeign (local) / Kafka (Compose)
Location --> Community : OpenFeign
Location --> Matching : OpenFeign :8090
Business --> Community : OpenFeign
Business --> Location : OpenFeign
Business --> Identity : OpenFeign
Identity --> Keycloak : OpenFeign Admin API

Community --> Kafka : tounsiguide.post-events
Kafka --> Location : Consumer + DLT
KafkaUI --> Kafka

Gateway ..> Eureka : register / discover
Identity ..> Eureka
Community ..> Eureka
Location ..> Eureka
Business ..> Eureka
Matching ..> Eureka

Gateway ..> Config
Identity ..> Config
Community ..> Config
Location ..> Config
Business ..> Config

Identity --> MySQL
Community --> MySQL
Location --> MySQL
Business --> MySQL

Prom ..> Gateway : /actuator/prometheus
Prom ..> Eureka : eureka_sd_configs
Gateway ..> Tempo : OTLP :4318
Identity ..> Tempo : OTLP :4318
Community ..> Tempo : OTLP :4318
Location ..> Tempo : OTLP :4318
Business ..> Tempo : OTLP :4318
Grafana --> Prom
Grafana --> Tempo
@enduml
```

---

## 2. Demo Checklist by Matrix Criterion

### 2.1 Containerization & Orchestration (Docker Compose)
- **What to show:** All 16 services start cleanly from a fresh state with healthchecks and isolated databases.
- **Command:**
  ```powershell
  docker compose ps
  ```
- **Expected result:** 16 containers running/healthy (`mysql:3308`, `discovery:8761`, `config-server:8888`, `kafka:9092`, `kafka-ui:8085`, `keycloak:8180`, `identity:8083`, `community:8081`, `location:8082`, `business:8084`, `matching:8090`, `gateway:8080`, `web:4200`, `prometheus:9090`, `tempo:3200`, `grafana:3000`).

### 2.2 Heterogeneous Non-Spring Service (Python FastAPI)
- **What to show:** `services/matching-py` (Python 3.12 + FastAPI + uvicorn) exposes `/health`, `/api/v1/analyze`, and OpenAPI `/docs`, and is called by `location-service` (`ANALYSIS_PROVIDER=remote`).
- **URL:** `http://localhost:8090/docs`
- **Command:**
  ```powershell
  curl http://localhost:8090/health
  ```
- **Expected result:** `{"status":"UP","service":"matching-service"}` and interactive Swagger UI at `/docs`.

### 2.3 Service Discovery (Eureka) & Dynamic Gateway Routing
- **What to show:** All 5 Spring services + `matching-service` register in Eureka; `api-gateway` routes via `lb://<service-name>`.
- **URL:** `http://localhost:8761`
- **Command:**
  ```powershell
  curl -H "Accept: application/json" http://localhost:8761/eureka/apps
  ```
- **Expected result:** `API-GATEWAY`, `COMMUNITY-SERVICE`, `LOCATION-SERVICE`, `IDENTITY-SERVICE`, `BUSINESS-SERVICE`, and `MATCHING-SERVICE` all `UP`.

### 2.4 Centralized Configuration & Live Refresh (Spring Cloud Config)
- **What to show:** Shared and per-service properties served from `backend/config-repo/` and refreshed at runtime without restart.
- **URL:** `http://localhost:8888/location-service/default`
- **Command:**
  ```powershell
  # Edit tounsiguide.association.dispute-threshold in backend/config-repo/location-service.properties, then:
  docker compose exec -T location curl -s -X POST -H "X-Internal-Token: dev-only-internal-token-change-me" http://localhost:8082/actuator/refresh
  ```
- **Expected result:** Returns `["tounsiguide.association.dispute-threshold"]` (HTTP 200).

### 2.5 Synchronous Inter-Service Communication (OpenFeign)
- **What to show:** `business-service`, `community-service`, `location-service`, and `identity-service` communicate via `@FeignClient` with `X-Internal-Token` `RequestInterceptor`.
- **Command:**
  ```powershell
  curl http://localhost:8080/api/v1/business-pages/5/wall
  ```
- **Expected result:** `business-service` composes the wall by calling `location-service` and `community-service` via OpenFeign and returns HTTP 200.

### 2.6 Resilience (Resilience4j Circuit Breakers & Fallbacks)
- **What to show:** Stopping `matching` trips `MatchingFeignClient` breaker to `OPEN` and `location-service` falls back to `rule-based`; stopping `community` trips `gateway` breaker to `OPEN` with `503 SERVICE_UNAVAILABLE` JSON.
- **URL:** `http://localhost:8080/actuator/circuitbreakers`
- **Command:**
  ```powershell
  docker compose stop community
  1..6 | ForEach-Object { curl -s http://localhost:8080/api/v1/posts }
  curl http://localhost:8080/actuator/circuitbreakers
  docker compose start community
  ```
- **Expected result:** `community-service` state transitions to `OPEN`; after `docker compose start community` and 10s wait, requests recover to `200 OK`.
- **Feign breaker inside the services (matching fallback):**
  ```powershell
  docker compose stop matching
  # As admin, rescan a post 5+ times: POST http://localhost:8080/api/v1/posts/{id}/associations/rescan
  docker compose exec -T location curl -s -H "X-Internal-Token: dev-only-internal-token-change-me" http://localhost:8082/actuator/circuitbreakers
  docker compose start matching
  ```
  `MatchingFeignClientanalyzeAnalysisContext` goes to `OPEN` and the location logs show the `rule-based` fallback. The same endpoint works on `community` (8081) and `business` (8084).

### 2.7 Asynchronous Messaging (Kafka KRaft + DLT)
- **What to show:** `community-service` publishes `PostChangedEvent` to `tounsiguide.post-events`; `location-service` consumes it (group `location-service`, DLT `tounsiguide.post-events.DLT`).
- **URL:** `http://localhost:8085` (Kafka UI)
- **Command:**
  ```powershell
  docker compose stop location
  # Create a post with locationId: 10 via http://localhost:4200 or POST /api/v1/posts -> message waits in Kafka UI
  docker compose start location
  # Association is created automatically when location consumes the queued event
  ```

### 2.8 Distributed Security (Keycloak OIDC/PKCE + OAuth2 Resource Servers)
- **What to show:** Angular logs in via Keycloak (`tounsiguide-web`, PKCE S256, `fr` locale), `api-gateway` and all 4 domain services validate RS256 JWKS tokens, `@PreAuthorize("hasRole('ADMIN')")` enforces RBAC, and `identity-service` syncs `BUSINESS_REP` / `ADMIN` roles back to Keycloak.
- **URL:** `http://localhost:4200` -> **Se connecter** (redirects to `http://localhost:8180`), Admin Console: `http://localhost:8180/admin/master/console/` (`admin` / `admin`).
- **Test accounts (`Test1234!`):** `sarra@tounsiguide.test` (`MEMBER`), `mehdi@tounsiguide.test` (`BUSINESS_REP`), `admin@tounsiguide.test` (`ADMIN`).

### 2.9 Observability (Prometheus, Tempo, Grafana)
- **What to show:** Live service metrics, circuit breaker states, and distributed traces (`api-gateway` -> `community-service` -> `location-service`).
- **URLs:**
  - Grafana: `http://localhost:3000` (`admin` / `admin`) -> Dashboards -> **TounsiGuide services**
  - Prometheus targets: `http://localhost:9090/targets`
- **Steps:** Open **TounsiGuide services** dashboard, then **Explore -> Tempo -> Search** to inspect distributed `traceId` spans across services.

### 2.10 External REST Service (Photon / OpenStreetMap geocoding)
- **What to show:** `location-service` calls the public Photon API (`https://photon.komoot.io`, `PhotonGeocodingProvider`, REST client with its own `photon` circuit breaker, 4s time limit, empty-result fallback) for the place picker and map clicks.
- **Command:**
  ```powershell
  curl "http://localhost:8080/api/v1/locations/search?query=cafe%20sidi%20bou%20said&limit=5"
  curl "http://localhost:8080/api/v1/locations/reverse?lat=36.8705&lng=10.3417"
  ```
- **Expected result:** `directory` holds the seeded places, `external` holds Photon results with `externalId: "osm:..."` and `externalAvailable: true`. Postman folder `12 External Service (Photon)` tests both calls.

### 2.11 Automated Test Suites (Newman & Playwright)
- **Commands:**
  ```powershell
  cd postman; npm test        # Newman API suite -> postman/report.html
  cd e2e; npm test            # Playwright E2E suite (12/12)
  ```
