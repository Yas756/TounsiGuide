# Sprint 3, end: Flyway, E2E, unified search, likes and star ratings (2026-11-21)

All three remaining items are done in the work folder. Nothing was restarted and the real databases were not
changed (backup taken first: `docs/test-data/backup_20261121_1635`).

## What changed

| Item | Where | Result |
|---|---|---|
| S3-B09 Flyway | identity, community, location, business: `pom.xml`, `application.*`, `src/main/resources/db/migration/V1__baseline.sql` | `ddl-auto=validate`. An existing database is marked as version 1 (nothing re-run, data kept); an empty one is built by V1. Verified on copies of the 4 databases: data intact, fresh schema identical, the 4 services start. |
| S3-T01 E2E | new `e2e/` folder (see `e2e/README.md`), Angular config `e2e` | 10 Playwright tests (the 8 demo steps + search) on an isolated stack: ports 9080-9084 + 4300, `*_e2e` databases rebuilt and seeded each run. About 1 minute. |
| S3-US10 search | community `GET /api/v1/posts?q=`, Angular header box + `/search` | Results grouped as « Lieux », « Pages officielles », « Publications ». Accent-insensitive; restricted posts never appear. |
| S3-US11 likes (added) | community `like` package, Flyway `V2__likes.sql`; Angular « J’aime » button | One like per member on posts and comments, removable, count visible to everyone. |
| S3-US12 star ratings (added) | business `rating` package, Flyway `V2__page_rating.sql`; Angular « Note de la communauté » | 1-5 stars per member and page, changeable; page members cannot rate their own page; average in the page list. |

Tests: community 181, location 131, business 78, identity 13, Angular 128, E2E 12. All green; `ng build` OK.

## To switch it on (in IntelliJ, when convenient)

1. **Reload Maven** (Maven tool window → Reload All Maven Projects): Flyway is a new dependency.
2. Restart, in this order: **identity → community → location → business**. Watch for
   `Successfully baselined schema with version: 1` in each log the first time.
3. Gateway and `ng serve`: nothing to do. `ng serve` already shows the search box, the « J’aime » buttons and the
   stars, but they only work once community and business are restarted (Flyway then adds the `likes` and
   `page_rating` tables as version 2).

From now on a schema change is a new file `V2__what_it_does.sql` next to V1. Never edit V1.

## Run the E2E tests

```
cd e2e
npm install
npm run build-stack
npm test
```

`npm run stack` starts the same isolated copy and leaves it running on http://localhost:4300: handy to rehearse
the demo without touching the real data.

## Small cleanups made on the way

- The empty, unused `dummy_locations` table is not in V1 and was removed from the seed script (it stays, empty, in
  the existing community database).
- The project's `mvnw.cmd` fails when the folder path contains an apostrophe (« Projet d'integration »);
  the E2E build calls the Maven already downloaded in `~/.m2/wrapper` instead.
