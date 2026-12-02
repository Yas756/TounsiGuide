# TounsiGuide

Community platform for recommending places, services and experiences in Tunisia. A post can exist without a place;
members suggest places, the author confirms, disputes go to an administrator, and every decision keeps its evidence.

**Status:** Microservices SOA migration complete (Phases 0–19). Demo & architecture guide: [`doc-log/soa/SOA_Demo_Script.md`](doc-log/soa/SOA_Demo_Script.md).

## Components & Ports

| Component | Folder | Host Port | Notes |
|---|---|---:|---|
| Angular 18 web app (Nginx) | `frontend/tounsiguide-web` | 4200 | OIDC + PKCE via Keycloak (`keycloak-js`) |
| API Gateway | `backend/api-gateway` | 8080 | Spring Cloud Gateway MVC (`lb://`, Resilience4j, OAuth2 JWT) |
| Community Service | `backend/community-service` | 8081 | Posts, comments, likes, media, modules, reports (`tounsiguide_community`) |
| Location & Matching Service | `backend/location-service` | 8082 | Places, associations, Kafka consumer, Feign -> `matching-py` (`tounsiguide_location`) |
| Identity Service | `backend/identity-service` | 8083 | User profiles, avatars, Keycloak role sync (`tounsiguide_identity`) |
| Business Service | `backend/business-service` | 8084 | Official pages, requests, walls, ratings (`tounsiguide_business`) |
| Matching Service (Python FastAPI) | `services/matching-py` | 8090 | Text-similarity analyzer (`/api/v1/analyze`, `/docs`) |
| Discovery Server (Eureka) | `backend/discovery-server` | 8761 | Service registry |
| Config Server | `backend/config-server` | 8888 | Serves `backend/config-repo/` |
| Keycloak 26 | `docker/keycloak/` | 8180 | Realm `tounsiguide` (`tounsiguide-web`, `tounsiguide-mobile`, `tounsiguide-backend`) |
| Kafka (KRaft) & Kafka UI | `docker-compose.yml` | 9092 / 8085 | Topic `tounsiguide.post-events` + `.DLT` |
| MySQL 8.4 (Compose) | `docker/mysql/` | 3308 | 4 service databases (`root` / `root`) |
| Prometheus | `docker/prometheus/` | 9090 | Scrapes `/actuator/prometheus` via Eureka SD |
| Tempo | `docker/tempo/` | 3200 | OTLP trace receiver (`4317` / `4318`) |
| Grafana | `docker/grafana/` | 3000 | `admin` / `admin` (`TounsiGuide services` dashboard) |

## Run with Docker Compose (Full SOA Stack)

```powershell
docker compose up -d --build
# Seed test data (39 accounts, password Test1234!).
# Copy the file into the container first: piping it from Windows PowerShell 5.1 re-encodes it
# and turns every accent into mojibake ("CafÃ©" instead of "Café").
docker compose cp docs/test-data/01_wipe_and_seed.sql mysql:/tmp/seed.sql
docker compose exec -T mysql sh -c "mysql -uroot -proot --default-character-set=utf8mb4 < /tmp/seed.sql"
```

Open <http://localhost:4200>.

## Run Locally (IDE / WAMP)

Every infrastructure dependency (`EUREKA_ENABLED`, `CONFIG_ENABLED`, `TRACING_ENABLED`, `EVENTS_MODE=http`, `AUTH_MODE=legacy`, `ANALYSIS_PROVIDER=rule-based`) defaults to off/local so services run standalone against WAMP MySQL on `localhost:3306`.

## Automated Tests

- **Backend (`mvn test` per module):** `discovery-server`, `config-server`, `api-gateway`, `identity-service`, `business-service`, `community-service`, `location-service`
- **Frontend:** `cd frontend/tounsiguide-web; npx ng test --watch=false --browsers=ChromeHeadless`
- **Python (`matching-py`):** `docker run --rm tounsiguide/matching-py pytest -v` (the image includes `test_app.py`)
- **Postman / Newman:** `cd postman; npm install; npm test` (writes `postman/report.html`)
- **Playwright E2E:** `cd e2e; npm run build-stack; npx playwright test --trace off` (see `e2e/README.md`)
