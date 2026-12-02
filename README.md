# TounsiGuide – SOA backend + Android app

| Folder | What it is |
|---|---|
| `SOA-app/` | The SOA / microservices backend (Spring Boot services, gateway, Eureka, config server, Kafka, Keycloak, MySQL, Python matching service) plus the Angular web app. Copied from `log/TOUNSIguide_sprint3_v2/TOUNSIguide_SOA_rules_application`. |
| `mobile-app/` | The Android app (Kotlin, Gradle). Copied from `TounsiGuideMobile`. |

## Start the backend

```powershell
cd SOA-app
docker compose up -d
```

- API gateway: http://localhost:8080 · Keycloak: http://localhost:8180 · Web app: http://localhost:4200
- `SOA-app/.env` sets `COMPOSE_PROJECT_NAME=tounsiguide_soa_rules_application` so this folder reuses the existing Docker volumes (MySQL data, media) and images.
- Test accounts: `*@tounsiguide.test`, password `Test1234!` (see `SOA-app/docs/test-data`).

## Open the Android app

Open the `mobile-app/` folder in Android Studio, let Gradle sync, then run the `app` configuration on an emulator or phone (the backend must be running).

## Defense documents

The mobile defense docs are in `Projet d'integration\doc-log\mobile`.
