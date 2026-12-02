# TounsiGuide — Documentation Audit and Cleanup Recommendations

**Status:** Groups A and C approved by Zied on 2026-11-05 (see §5). Groups B, D, E and F are not approved; nothing in them has been done.  
**Reviewed on:** 2026-11-05  
**Scope:** everything under `TOUNSIguide/` (`docs/`, `backend/`, `frontend/`)

---

## 1. Inventory

| # | File | Lang. | Size | Role today | Verdict |
|---|---|---|---:|---|---|
| 1 | `docs/documentation/TounsiGuide_Master_Project_Prompt_V2.docx` | EN | 39 KB | Product specification (canonical) | **Keep**, fix 2 inconsistencies |
| 2 | `docs/outputs/TounsiGuide_Official_Sprint_Report_Microservices_FR.md` | FR | 25 KB | Official 3-sprint baseline | **Keep**, fix V1 reference |
| 3 | `docs/outputs/TounsiGuide_Sprint_1_Technical_Foundation_Report.md` | EN | 37 KB | Sprint 1 decisions, data model | **Keep**, fix 3 contradictions |
| 4 | `docs/api/community-service-api.md` | EN | 3 KB | API contract (source of truth) | **Keep** |
| 5 | `docs/milestones/Sprint_1_Integration_Milestone_and_Frontend_Rules.md` | EN | 12 KB | Frontend rules, milestone evidence | **Keep**, update §6 and §8 |
| 6 | `docs/outputs/TounsiGuide_Sprint_1_Microservices_Learning_and_Execution_Guide.md` | EN | 49 KB | Team learning guide | **Keep one language**, mark superseded parts |
| 7 | `docs/outputs/TounsiGuide_Guide_Apprentissage_Execution_Microservices_Sprint_1_FR.md` | FR | 41 KB | French translation of #6 (shorter: 1,229 vs 1,617 lines) | Duplicate |
| 8 | `docs/outputs/TounsiGuide_Roadmap_Microservices_3_Sprints.md` | FR | 25 KB | "Initial, informal" roadmap | Obsolete |
| 9 | `docs/outputs/TounsiGuide_Three_Sprint_Scrum_Roadmap.md` | EN | 30 KB | Pre-microservices roadmap | Obsolete |
| 10 | `docs/outputs/TounsiGuide_Roadmap_Scrum_Trois_Sprints_FR.md` | FR | 38 KB | French translation of #9 | Obsolete + duplicate |
| 11–15 | `docs/documentation/*.md.pdf` (5 files) | — | 1.5 MB | PDF exports of #2, #3, #5, #6, #7 | Duplicates |
| 16 | `backend/community-service-api.md` | EN | 3 KB | Byte-identical copy of #4 | Duplicate |
| 17 | `backend/*/HELP.md` (2 files) | EN | 3 KB | Spring Initializr boilerplate | Unnecessary |
| 18 | `backend/community-service/community-service.http` | — | 1 KB | Manual API calls on :8081 | Keep (developer tool) |
| 19 | `frontend/ribbit-angular/` (with `dist/`, `.angular/cache`, stray folder `src/app/{core,sidebar,…}`) | — | large | Replaced front end | Unused |
| 20 | `backend/*/target/`, `*/.idea/` | — | large | Build output, personal IDE settings | Should not be shared |

**Missing artifacts:** root `README.md`, root `.gitignore`, a Git repository, `docs/decisions/` (requested by the learning guide §2.1), a documentation index explaining which file wins.

---

## 2. Findings

### 2.1 Duplicate information

| ID | Finding | Evidence | Impact |
|---|---|---|---|
| DUP-1 | API contract exists twice | `backend/community-service-api.md` is identical to `docs/api/community-service-api.md` | Two copies will drift on the next API change |
| DUP-2 | Every recent Markdown document also exists as a PDF | 5 `*.md.pdf` files in `docs/documentation/` | PDFs go stale silently after any Markdown edit |
| DUP-3 | Learning guide in two languages | #6 and #7; the French version is 388 lines shorter, so they already differ | Readers get different guidance depending on language |
| DUP-4 | Scrum roadmap in two languages | #9 and #10 | Same as DUP-3 |
| DUP-5 | The same three-sprint plan is told in four documents | #2, #8, #9, #10 (and now `02_Final_Sprint_Plan.md`) | Unclear which plan the teacher should see |
| DUP-6 | The API contract is restated in three places | `docs/api`, foundation report §9–10, milestone §4 | Two of the three restatements already disagree with the contract (see CON-1, CON-2) |
| DUP-7 | Sprint 1 scope described in five places | #2, #3, #5, #6, #7 | Scope changes must be edited five times |

### 2.2 Redundant records

| ID | Finding | Recommendation |
|---|---|---|
| RED-1 | Five-developer role tables appear in the learning guide (§7), foundation report (§12) and official report (§8) with different wording | Keep one table in the sprint plan |
| RED-2 | Git workflow and commit conventions repeated in learning guide (§4) and foundation report (§16) | Keep in a single contribution guide |
| RED-3 | Definition of Done appears in four documents with different criteria | Keep the one in the sprint plan |

### 2.3 Obsolete sections

| ID | Where | What is obsolete | Superseded by |
|---|---|---|---|
| OBS-1 | #9, #10 (Scrum roadmaps) | Plan predates the microservices decision; Sprint 1 includes registration/accounts; states the stack is not locked | Master prompt §17, official report |
| OBS-2 | #8 (Roadmap Microservices) | Self-described as "initial, informal"; replaced by the official report written later | Official report |
| OBS-3 | Milestone §8 | "Likes are still frontend-only", "Angular comment and post deletion integration remains to be completed", "production configuration remains to be added" | New Angular app (all done; likes no longer exist) |
| OBS-4 | Milestone §6 | Acceptance checklist left unticked although all items are now met | Increment report §10 |
| OBS-5 | Master prompt §11 | "Begin with a modular monolith rather than microservices" | Master prompt §17 (team decision) |
| OBS-6 | Learning guides §2.1 | "Posts are unassociated", "edit/delete optional", "persistence replaceable" | Foundation report §2 (full CRUD, dummy locations, MySQL) |
| OBS-7 | Learning guides §1.4, §4 | "Gateway or backend entry point" left open | Gateway built (milestone) |

### 2.4 Contradictory descriptions

| ID | Topic | Document A says | Document B says | Correct (as built) |
|---|---|---|---|---|
| CON-1 | Error `details` format | Foundation report §11.3: array of `{field, message}` | API contract: map `{ "content": "..." }` | **Map** (contract and implementation) |
| CON-2 | Post response | Foundation report §10: nested `location {id,name,city}` and `commentsCount` | API contract: flat `locationId`, no count | **Flat `locationId`** |
| CON-3 | Deletion model | Foundation report: physical deletion, no status | Master prompt §8: publication status (published/deleted/restricted); official report S1: "gérer les statuts" | Physical (Sprint 1), status planned for Sprint 2 |
| CON-4 | Reporting in Sprint 1 | Official report: S1-US06 in Sprint 1 | Foundation report: excluded; learning guide: "No, or placeholder" | Not built; moved to Sprint 3 |
| CON-5 | Status codes | Foundation report: 409 and 500 in contract | API contract: only 400 and 404 | 400 / 404 |
| CON-6 | Mobile stack | Master prompt §11: "Android Studio + Angular + Kotlin" | Master prompt §14: "Ionic + Angular + Capacitor" | Open decision; out of MVP scope |
| CON-7 | Master prompt version | Official report and Scrum roadmaps cite `TounsiGuide_Master_Project_Prompt.docx` | Only `…_V2.docx` exists | V2 |
| CON-8 | Topic modules (FR-05) | Master prompt §12: part of the MVP | Absent from official report and both roadmaps | Added to Sprint 3 in the final plan |
| CON-9 | Which document is authoritative | Foundation report: "single reference document"; official report: "baseline officielle"; Scrum roadmap: "planning baseline" | Milestone §9 gives a different order | Needs one index (recommendation E1) |
| CON-10 | Repository layout | Learning guide §3.1: `docs/architecture`, `docs/decisions`, `docs/development`, root README, CI | Actual: `docs/outputs`, `docs/documentation`, no README, no Git | Adopt layout in E1 |
| CON-11 | Content length limits | Foundation report: "must be recorded" (suggests 2,000 / 1,000) | API contract: no limit stated | Unknown; to be checked in code and written into the contract |

### 2.5 Unused or unnecessary artifacts

| ID | Artifact | Why it is unnecessary |
|---|---|---|
| UNU-1 | `frontend/ribbit-angular/` | Replaced by `frontend/tounsiguide-web`; contains build output, cache and a broken folder named `{core,sidebar,composer,feed,rail,toast}` |
| UNU-2 | `backend/*/target/` | Maven build output, regenerated by every build |
| UNU-3 | `*/.idea/` | Personal IntelliJ settings (`workspace.xml`), already listed in the services' own `.gitignore` |
| UNU-4 | `backend/*/HELP.md` | Spring Initializr boilerplate; the service `.gitignore` even ignores it |
| UNU-5 | `*.md.pdf` naming | Double extension; unclear whether the PDF or the Markdown is the master |
| UNU-6 | Folder name `docs/outputs/` | Reflects how the files were generated, not what they are |

---

## 3. Documentation Cleanup Recommendations

Grouped so you can approve them independently. Every action is reversible except where marked ⚠️.

### Group A — Fix contradictions in the documents we keep (text edits only)

| ID | Action | Files |
|---|---|---|
| A1 | Align error `details` (map) and post response (flat `locationId`) with the API contract | Foundation report §10, §11.3 |
| A2 | Add a note that physical deletion is a Sprint 1 simplification replaced by publication status in Sprint 2 | Foundation report §7.6 |
| A3 | Replace `TounsiGuide_Master_Project_Prompt.docx` with `…_V2.docx` | Official report header |
| A4 | Tick the acceptance checklist and update the limitations list | Milestone §6, §8 |
| A5 | Record content length limits once confirmed in code | API contract |
| A6 | Mark §11 "modular monolith" and the Kotlin mobile line as superseded by §17 / open decision | Master prompt (Word) |

### Group B — Archive superseded documents (move, do not delete)

| ID | Action |
|---|---|
| B1 | Move #8, #9, #10 to `docs/archive/` with a one-line header "Superseded by the official sprint report on 2026-11-05" |
| B2 | Keep the learning guide in **one** language (recommend English, the more complete version) and move the other to `docs/archive/` |

### Group C — Remove duplicates

| ID | Action |
|---|---|
| C1 | ⚠️ Delete `backend/community-service-api.md` (identical copy of `docs/api/community-service-api.md`) |
| C2 | Move the 5 PDFs to `docs/exports/`, rename without `.md`, and regenerate them only when presenting |

### Group D — Remove unused code artifacts

| ID | Action |
|---|---|
| D1 | ⚠️ Delete `frontend/ribbit-angular/` (or move it to an `archive/` folder outside `frontend/` if you want to keep it) |
| D2 | ⚠️ Delete `backend/*/target/` and `backend/*/HELP.md` |
| D3 | Leave `.idea/` locally but exclude it from version control (root `.gitignore`) |

### Group E — Restructure and index

| ID | Action |
|---|---|
| E1 | Adopt this layout and add `docs/README.md` stating which document wins when two disagree |
| E2 | Add a root `README.md` (what TounsiGuide is, how to run the four components, link to `docs/README.md`) |
| E3 | Add a root `.gitignore` (`node_modules/`, `dist/`, `.angular/`, `target/`, `.idea/`, `.vscode/`) |

Proposed layout:

```text
docs/
├── README.md                    index + source-of-truth order
├── product/
│   └── TounsiGuide_Master_Project_Prompt_V2.docx
├── planning/
│   ├── Official_Sprint_Report_FR.md
│   └── Final_Sprint_Plan.md                    (new, 02)
├── architecture/
│   ├── Technical_Increment_Report.md           (new, 01)
│   ├── UML_Documentation.md                    (new, 03)
│   └── Sprint_1_Technical_Foundation_Report.md
├── api/
│   └── community-service-api.md
├── guides/
│   ├── Sprint_1_Learning_and_Execution_Guide.md
│   └── Frontend_Integration_Rules.md           (today's milestone doc)
├── exports/                     PDFs for presentations
└── archive/                     superseded documents, read-only
```

Proposed source-of-truth order for `docs/README.md`:

1. `product/` master prompt (what and why)
2. `planning/` official report and final sprint plan (when)
3. `api/` contracts (exact interfaces)
4. `architecture/` increment report and UML (how it is built)
5. `guides/` (how to work)
6. `archive/` (history only, never authoritative)

### Group F — Version control (cannot be done from this session)

| ID | Action |
|---|---|
| F1 | Initialise one Git repository at `TOUNSIguide/` with `main` and `develop`, as the learning guide prescribes, before Sprint 2 starts. This needs a command on your computer; I can do it through a Remote Control session if you want. |

---

## 4. Approval needed

Please reply with the groups you approve (for example "A, B, E"), or approve item by item. Until then, no file outside `docs/increment-review/` will be changed.

---

## 5. Execution log

| ID | Status (2026-11-05) |
|---|---|
| A1 | Done. Foundation report §10 examples use flat `locationId`; §11.3 `details` is a map; 409/500 marked as not in the contract yet. |
| A2 | Done. Note added under foundation report §7.6. |
| A3 | Done. Official report header cites `TounsiGuide_Master_Project_Prompt_V2.docx`. |
| A4 | Done. Milestone §6 ticked with a status line; three resolved items removed from §8 with an update note. |
| A5 | Done. Limits read from the DTOs (post 2,000, comment 1,000) and added to the API contract, plus the 404 for an unknown `locationId` and the error cases not yet covered by the common format. |
| A6 | Done. Two red italic notes added in the master prompt §11 (modular monolith superseded; mobile stack still open). |
| C1 | Done. Hash-checked, then moved to the Windows Recycle Bin. |
| C2 | Copies written to `docs/exports/` without the `.md` part of the name; originals in `docs/documentation/` hash-checked and moved to the Windows Recycle Bin. The PDFs predate the A edits, so regenerate them before presenting. |

### Status update 2026-11-15 (Sprint 2 close-out)

| ID | Status (2026-11-15) |
|---|---|
| A5 | Closed. Limits now also visible in the UI: counters « n / 2000 » (post) and « n / 1000 » (comment), `maxlength`, submit disabled over the limit. The "not covered by the common format" cases (malformed JSON, non-numeric id) now answer `400 BAD_REQUEST` in the common format, without stack traces. |
| C1 | Reopened and handled: `backend/community-service-api.md` had come back as an **older** copy, and `backend/location-service-api.md` also exists. Both are not deleted but marked "Superseded — stale copy" at the top; `docs/api/` is authoritative. |
| C2 | Done: PDFs regenerated on 2026-11-15 from the current Markdown (the three sprint PDFs, 01–05, the milestone rules and the technical foundation report; the old versions are in `exports/_old_2026-11-05/`). The learning guides (EN/FR) and the Official Sprint Report FR were left as they were: their Markdown has not changed since their PDFs were made. |
| D1 | Done (folder `frontend/ribbit-angular/` no longer present). |
| D2 | Open by choice: `target/` folders are build output used by the running IntelliJ processes; `HELP.md` files are kept as personal notes. |
| D3, E3 | Not applicable while the folder is not a Git repository (team decision). |
| E1 | Done: `docs/README.md` (index and source-of-truth order, adapted to the current folders). |
| E2 | Done: root `README.md` (what it is, components and ports, how to run and test). |
| B1, B2 | Still open (archiving the superseded Sprint 1 drafts); not needed for the Sprint 2 close-out. |
| F1 | **Deviation (team decision 2026-11-15):** the work folder is the main version and is not synced to a repository. A CI workflow is prepared in `.github/workflows/ci.yml` but inactive. |
| New | Sprint 1–2 close-out audit: `02_Final_Sprint_Plan.md` §8 and `05_Sprint_2_Closeout.md`. Frontend inspection: `docs/frontend-review-2026-11-15/`. |
