# doc-log — TounsiGuide documentation

All project documentation lives here (tidied on 2026-11-21). The application code is in `../TOUNSIguide`;
it keeps only the documents the code itself uses (`docs/api` contracts and `docs/test-data` seed). The `../log`
folder (application versions) is separate and is never modified.

| Folder | What is inside | Read this first |
|---|---|---|
| `1-sprints/` | The three sprint documents (PDF, same layout as the first versions, with the status of 21 Nov 2026) and the Sprint 3 wrap-up note | `Sprint_3_Business_Presence_MVP.pdf` (page 1 = what is still to achieve) |
| `1-sprints/source/` | `build.mjs` that rebuilds the three PDFs, and their HTML | Edit the data in `build.mjs`, then `node build.mjs` |
| `2-plan-and-reports/` | The full plan and reports: 01 technical increment, **02 final sprint plan (most detailed status)**, 03 UML, 04 documentation audit, 05 Sprint 2 close-out (Markdown + PDF) | `02_Final_Sprint_Plan.md` |
| `3-product/` | Master project prompt V2 (what and why) | |
| `4-conception/` | UML class diagrams (PNG, JPEG, SVG, PlantUML) | |
| `5-reviews/` | Frontend review of 15 Nov with screenshots | |
| `6-guides/` | Sprint 1 integration milestone and frontend rules | |
| `9-archive-sprint1/` | Sprint 1 era: learning guides (EN/FR), official sprint report FR, technical foundation report, roadmaps, master prompt V1. Kept for history only | |

## Where things are in the code folder

| Need | Where |
|---|---|
| API contracts | `../TOUNSIguide/docs/api/` (+ `backend/identity-service/AUTH_CONTRACT.md`) |
| Test data (seed, backup script) | `../TOUNSIguide/docs/test-data/` |
| End-to-end tests | `../TOUNSIguide/e2e/` (`README.md`) |

## When two documents disagree

1. `2-plan-and-reports/02_Final_Sprint_Plan.md` (kept up to date), 2. the sprint PDFs in `1-sprints/`,
3. the other reports, 4. the archive.

Removed in the cleanup (sent to the Windows Recycle Bin, so they can still be restored from there): exact duplicates
(the `outputs` folder outside the project, the PDFs in `exports/_old_2026-11-05`, a duplicate milestone PDF), the
previous versions of the sprint PDFs, stale copies of the API contracts in `backend/`, Spring Initializr `HELP.md`
files, the master-prompt repair scripts and backups (`.work`), the old database backup of 16 Nov (the 21 Nov one is
kept) and generated test reports.
