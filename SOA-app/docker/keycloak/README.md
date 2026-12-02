# Keycloak Realm for TounsiGuide

This directory contains the reproducible Keycloak configuration for TounsiGuide (`tounsiguide` realm).

## Files
- `tounsiguide-realm.json` — Realm export imported automatically by Keycloak (`start-dev --import-realm`).
- `generate_users.py` — Regenerates the 39 seeded users in `tounsiguide-realm.json` from `docs/test-data/01_wipe_and_seed.sql`, preserving their exact UUIDs (`sub`) and realm roles (`MEMBER`, `BUSINESS_REP`, `ADMIN`).

## Configuration Summary
- **Keycloak URL (host):** `http://localhost:8180` (Admin Console: `admin` / `admin`)
- **Realm:** `tounsiguide`
- **Issuer (`iss`):** `http://localhost:8180/realms/tounsiguide` (`KC_HOSTNAME=http://localhost:8180`, `KC_HOSTNAME_BACKCHANNEL_DYNAMIC=true`)
- **Realm Roles:** `MEMBER` (default), `BUSINESS_REP`, `ADMIN`
- **Top-level Token Claim:** `roles` (JSON array of realm roles via `oidc-usermodel-realm-role-mapper`)
- **Clients:**
  - `tounsiguide-web` — Public OIDC client (Authorization Code + PKCE S256, redirects `http://localhost:4200/*`, `http://localhost:4300/*`)
  - `tounsiguide-mobile` — Public OIDC client (Authorization Code + PKCE S256, redirect `tounsiguide://callback`)
  - `tounsiguide-backend` — Confidential client (`secret: dev-only-keycloak-backend-secret`), service account enabled with `realm-management` `manage-users` / `view-users` / `query-users`

## Regenerating Seeded Users
```bash
python docker/keycloak/generate_users.py
```

## Quick Validation (Password Grant)
```bash
curl -s -X POST "http://localhost:8180/realms/tounsiguide/protocol/openid-connect/token" \
  -d "client_id=tounsiguide-web" \
  -d "grant_type=password" \
  -d "username=admin@tounsiguide.test" \
  -d "password=Test1234!"
```
