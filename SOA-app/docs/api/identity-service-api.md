# Identity Service API — profile pictures and public profiles

Added 2026-11-22 (updated 2026-12-01 for Phase 15 Keycloak mode). Accounts, login and roles are described in `AUTH_CONTRACT.md`; this file covers the profile picture and Keycloak mode behavior. Through the Gateway (8080) like every other route.

## Keycloak mode (`AUTH_MODE=keycloak`)

- `POST /api/v1/auth/register|login|refresh|logout` return `410 Gone` pointing to the Keycloak OIDC endpoint (`/realms/tounsiguide/protocol/openid-connect/auth`).
- `GET /api/v1/users/me` validates the RS256 Keycloak JWT and auto-provisions the local `users` row (`id = sub`) on first call if absent.
- `POST /internal/users/{id}/roles/BUSINESS_REP` and `PUT /api/v1/admin/users/{id}/roles` also synchronize realm roles in Keycloak via the `tounsiguide-backend` service account (OpenFeign + Resilience4j circuit breaker).

| Method | Path | Auth | Success | Purpose |
|---|---|---|---:|---|
| PUT | `/api/v1/users/me/avatar` | member | 200 | Set the caller's profile picture |
| DELETE | `/api/v1/users/me/avatar` | member | 200 | Remove it (the initials are shown again) |
| GET | `/api/v1/users/public?ids=a,b,c` | **public** (no token) | 200 | Name and picture of up to 100 accounts |

## Profile picture

1. Upload the image to the Community Service: `POST /api/v1/media?purpose=AVATAR` (JPEG, PNG or WebP, 5 MB max).
2. `PUT /api/v1/users/me/avatar` with `{ "mediaId": "<uuid>" }`. A value that is not a UUID answers
   `400` with `details.mediaId` = `Identifiant de photo invalide`.

Both `PUT` and `DELETE` answer the updated `UserResponse`. Every `UserResponse` (register, login, refresh,
`/users/me`, admin list) now carries `avatarUrl`: `/api/v1/media/{id}/file`, or null without picture.
Column `users.avatar_media_id`, migration `V2__user_avatar.sql`.

## Public profiles

`GET /api/v1/users/public?ids=a,b,c` answers `[{ "id", "displayName", "avatarUrl" }]` in the order asked. Unknown
and duplicate ids are left out; no `ids` = `[]`; more than 100 ids = `400` (`100 identifiants au maximum`).
It never returns the e-mail address, the roles or the creation date. The Gateway lets `GET` on this exact path through
without a token (every other `/api/v1/users/**` route still needs one). The frontend batches the ids of one screen
into one call (`UserDirectoryService`).
