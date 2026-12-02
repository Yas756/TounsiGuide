# Contract samples (S2-T03, 2026-11-15)

JSON exchanged between the Community Service and the Location Service. Both sides test against these files, so a
change on one side that the other does not follow breaks a build:

| File | Producer (test: serializes exactly this shape) | Consumer (test: can read it) |
|---|---|---|
| `post-response.json` | Community `PostResponse` (`GET /api/v1/posts/{id}`) | Location `CommunityClient.PostSnapshot` |
| `post-page.json` | Community `PageResponse<PostResponse>` (`GET /api/v1/posts`) | Location `CommunityClient.PostPage` |
| `comment-list.json` | Community `CommentResponse[]` (`GET /api/v1/posts/{id}/comments`) | Location `CommunityClient.CommentSnapshot` |
| `location-response.json` | Location `LocationResponse` (`GET /api/v1/locations/{id}`) | Community `LocationClient` (only the status: 200 exists, 404 unknown) |

Tests: `community-service/.../contract/CommunityContractTest.java` and `location-service/.../contract/LocationContractTest.java`.
The producer test compares field names and JSON types (not values), recursively. To change a contract: update the
sample, the DTO and the consumer together.
