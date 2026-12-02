# TounsiGuide Domain Events (Kafka)

Asynchronous domain events published by TounsiGuide microservices (Phases 8–9).

## Transport & Configuration

- **Broker:** Apache Kafka (KRaft single-node in Docker Compose, internal `kafka:29092`, host `localhost:9092`, Kafka UI on `http://localhost:8085`).
- **Mode switch:** `tounsiguide.events.mode` (`${EVENTS_MODE:http}`)
  - `http` *(default locally and in E2E)*: `community-service` calls `POST /internal/posts/{postId}/changed` on `location-service` via OpenFeign (`PostChangeFeignClient`).
  - `kafka` *(default in Docker Compose)*: `community-service` publishes `PostChangedEvent` JSON messages to Kafka.

---

## Topic: `tounsiguide.post-events`

Published by **`community-service`** (`PostChangeNotifier`) after the database transaction commits, whenever a post is created, updated, deleted, commented on, or moderated.

- **Message Key:** `String.valueOf(postId)` (ensures per-post ordering within a partition)
- **Value Format:** JSON (`application/json`, no Spring type headers)
- **Dead-letter topic (Phase 9):** `tounsiguide.post-events.DLT`

### Payload Schema (`PostChangedEvent`)

| Field | Type | Nullable | Description |
|---|---|---|---|
| `postId` | `number` (int64) | No | Identifier of the affected post |
| `type` | `string` | No | Event kind: `CREATED`, `UPDATED`, or `DELETED` |
| `locationId` | `number` (int64) | Yes | Associated location id if known on the event |
| `authorId` | `string` | Yes | Author user id if known on the event |
| `occurredAt` | `string` (ISO-8601 UTC) | No | Timestamp when the event was emitted |

### Example

```json
{
  "postId": 42,
  "type": "CREATED",
  "locationId": 7,
  "authorId": "user-12",
  "occurredAt": "2026-11-29T22:30:00.123456Z"
}
```
