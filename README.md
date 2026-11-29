# TounsiGuide

Community platform for recommending places, services and experiences in Tunisia. A post can exist without a place;
members suggest places, the author confirms, disputes go to an administrator, and every decision keeps its evidence.

**Status (2026-11-21):** Sprints 1 and 2 closed; Sprint 3 almost complete (everything done except S3-T02, the
regression and per-role security suite, and a live rehearsal of the demo). Documentation: `../doc-log/`
(start with `doc-log/README.md`; the sprint status is in `doc-log/1-sprints/`).

## Components

| Component | Folder | Port | Database |
|---|---|---:|---|
| Angular 18 web app | `frontend/tounsiguide-web` | 4200 | — |
| API Gateway | `backend/api-gateway` | 8080 | — |
| Community Service (posts, comments, media) | `backend/community-service` | 8081 | `tounsiguide_community` |
| Location & Matching Service (places, associations) | `backend/location-service` | 8082 | `tounsiguide_location` |
| Identity Service (accounts, JWT) | `backend/identity-service` | 8083 | `tounsiguide_identity` |
| Business Service (business pages, requests, walls) — Sprint 3 | `backend/business-service` | 8084 | `tounsiguide_business` |

## Run locally

1. MySQL 8 on `localhost:3306`, user `root`, empty password (databases are created automatically).
2. Start identity, community, location, business, then the gateway (each: `mvn spring-boot:run`, or run the
   application class from the IDE). All services and the gateway must share the same `INTERNAL_TOKEN` (the default
   dev value works). Optional env: `JWT_SECRET`, `ADMIN_EMAIL` / `ADMIN_PASSWORD` (creates a first admin), `CORS_ALLOWED_ORIGINS`.
3. `cd frontend/tounsiguide-web && npm install && npx ng serve`, then open <http://localhost:4200>.

Tests: `mvn test` in each backend folder; end-to-end: see `e2e/README.md`; `npx ng test --watch=false --browsers=ChromeHeadless` and `npx ng build` in
the frontend. A CI workflow is prepared in `.github/workflows/ci.yml` (inactive until the folder lives in a repository).
