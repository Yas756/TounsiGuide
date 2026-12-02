// Builds the three sprint documents (PDF) in the layout of the 5 November 2026 versions, with the current status.
//   node build.mjs            -> ../Sprint_1_…pdf, ../Sprint_2_…pdf, ../Sprint_3_…pdf (+ the HTML next to this file)
// Uses the Playwright already installed in TOUNSIguide/e2e and Microsoft Edge (no download).
// Content comes from 2-plan-and-reports/02_Final_Sprint_Plan.md; edit the data below, then run the script again.
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import { fileURLToPath } from 'node:url';

const HERE = path.dirname(fileURLToPath(import.meta.url));
const OUT = path.resolve(HERE, '..');
const require = createRequire(path.resolve(HERE, '../../../TOUNSIguide/e2e/package.json'));
const { chromium } = require('@playwright/test');
const STATUS_DATE = '22 November 2026';

// ---------- status pills ----------
const PILL = {
  done: ['Done', 'ok'], deviated: ['Deviated', 'warn'], moved: ['Moved to Sprint 3', 'info'],
  open: ['To do', 'todo'], progress: ['In progress', 'info'], partial: ['Partly done', 'warn'], action: ['Action needed', 'todo'],
};
const pill = (k, extra = '') => `<span class="pill ${PILL[k][1]}">${PILL[k][0]}</span>${extra ? `<div class="note">${fmt(extra)}</div>` : ''}`;
const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
// `code` and **bold** in cells
const fmt = s => esc(s).replace(/`([^`]+)`/g, '<code>$1</code>').replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>').replace(/-&gt;/g, '→');

function table(head, rows, opts = {}) {
  const cls = opts.cls ? ` class="${opts.cls}"` : '';
  return `<table${cls}><thead><tr>${head.map(h => `<th>${h}</th>`).join('')}</tr></thead><tbody>${
    rows.map(r => `<tr>${r.map((c, i) => `<td${i === 0 && opts.boldFirst ? ' class="b"' : ''}>${typeof c === 'object' && c?.html ? c.html : fmt(c ?? '')}</td>`).join('')}</tr>`).join('')
  }</tbody></table>`;
}
const H = html => ({ html });
const section = (title, body, intro = '') => `<section><h2>${title}</h2>${intro ? `<p>${intro}</p>` : ''}${body}</section>`;

// ---------- shared sections ----------
const SPRINTS = [
  ['Sprint 1', 'Community prototype'], ['Sprint 2', 'Locations, associations and accounts'], ['Sprint 3', 'Business presence and integrated MVP'],
];
const ROLES = table(['Role', 'Primary focus', 'Secondary'], [
  ['D1', 'Community Service', 'API contracts, backend review'],
  ['D2', 'Location & Matching Service (S2), Business Service (S3)', 'Backend tests'],
  ['D3', 'API Gateway, Identity Service, local environment', 'Security, CI'],
  ['D4', 'Angular: feed, locations, wall', 'UX consistency'],
  ['D5', 'Angular: forms, admin screens; end-to-end testing', 'Documentation, demo preparation'],
], { boldFirst: true });
const DOD = table(['#', 'Criterion'], [
  ['1', 'Integrated in Angular **and** in the owning Spring Boot service, through the Gateway.'],
  ['2', 'Acceptance criteria of the user story pass in a demonstration.'],
  ['3', 'Error, empty and loading states are handled in the UI.'],
  ['4', 'Permissions are enforced in the backend service that owns the resource (from Sprint 2).'],
  ['5', 'Unit tests for new business rules and at least one integration test pass.'],
  ['6', 'The API contract in `docs/api/` is updated **before** the frontend consumes the change.'],
  ['7', 'Code is merged through a reviewed pull request into `develop`. (Team decision: the work folder is the main version, see Sprint 2 "Deviated".)'],
  ['8', 'The master-prompt distinctions are preserved: Post ≠ Location ≠ BusinessPage ≠ association ≠ wall visibility.'],
]);
const ACCOUNT_ROLES = table(['Account role (as shown in the app)', 'Code value', 'Who', 'Can do'], [
  ['Visitor', '—', 'Anyone not logged in', 'Read the feed, posts, places, official pages and walls; search.'],
  ['Member', '`MEMBER`', 'Every registered account', 'Publish, comment, like, suggest a place, dispute, report, propose a module, rate a page, request an official page. On **their own** post (as its author) a member confirms, rejects or asks for precision on a suggested place.'],
  ['Representative', '`BUSINESS_REP`', 'A member whose official page request was approved', 'Everything a member does, plus: edit the information of **the official pages they represent**, hide / unhide posts on those walls, see the page history. Never edits or removes a member post.'],
  ['Admin', '`ADMIN`', 'Accounts given the Admin role (the test account moderatrice@ is an Admin too)', 'Everything a member does, plus: review associations, decide on reports, verify page requests, manage places, accounts and modules.'],
]);
const ROLE_NOTE = 'One role vocabulary is used in every story: <strong>Visitor, Member, Representative, Admin</strong> (the account roles of the code). "Author" and "suggestor" are not roles: they name the member who wrote the post or made the suggestion. There is no Moderator or Administrator role: moderation is done by an Admin. "Page member" is not a role either: the representatives of a page are stored in the internal <code>page_member</code> table.';

const LEGEND = table(['Mark', 'Meaning'], [
  [H(pill('done')), 'Delivered and verified (test, endpoint or live check).'],
  [H(pill('partial')), 'Started or covered in part; what is missing is written next to it.'],
  [H(pill('open')), 'Not started yet: still to achieve.'],
  [H(pill('progress')), 'Being built (22 Nov 2026, from the full application test).'],
  [H(pill('action')), 'Done in the code, waits for a manual step (restart, rehearsal).'],
  [H(pill('deviated')), 'Not done as planned, by an explicit team decision.'],
  [H(pill('moved')), 'Deliberately re-planned to a later sprint.'],
]);

// ---------- data per sprint ----------
const S1 = {
  n: 1, badge: ['Delivered', 'ok'], title: 'Community prototype',
  lead: 'Publish and discuss: a post exists without a place or a business page.',
  kpis: [['7/7', 'User stories closed', '6 done, 1 moved to Sprint 3'], ['10/10', 'Work items done'], ['3 Nov', 'Milestone verified']],
  body: [
    section('Sprint card', table(['Item', 'Value'], [
      ['Sprint goal', 'Build a first Angular + Spring Boot slice where a member can publish and discuss.'],
      ['Services', 'Community Service (8081), API Gateway (8080), MySQL'],
      ['Business rule proven', 'A post exists without a Location and without a BusinessPage.'],
      ['Status', H(pill('done', 'Goal met. Milestone verified on 2026-11-03; new Angular app integrated on 2026-11-05; re-verified by the Sprint 2 regression (A8) on 2026-11-15.'))],
    ], { boldFirst: true })),
    section('Delivered user stories', table(['ID', 'User story', 'FR', 'Acceptance criteria', 'Status'], [
      ['S1-US01', 'As a visitor, I want to browse the public feed to discover local discussions.', 'FR-02', 'Feed lists posts; empty state when there are none.', H(pill('done'))],
      ['S1-US02', 'As a member, I want to publish a post without choosing a place or page.', 'FR-02, FR-03', 'Post saved with `locationId = null`; visible after refresh.', H(pill('done'))],
      ['S1-US03', 'As a member, I want to read a post and its comments.', 'FR-02', 'Content, author, date and comments displayed.', H(pill('done'))],
      ['S1-US04', 'As a member, I want to comment on a post.', 'FR-04', 'Comment attached to the right post; 404 for a missing post.', H(pill('done'))],
      ['S1-US05', 'As a member, I want to edit or delete my own post.', 'FR-03', 'PUT updates; DELETE removes post and its comments.', H(pill('done', 'Ownership enforced in Sprint 2; soft delete since S2-B04.'))],
      ['S1-US06', 'As a member, I want to report problematic content.', 'FR-13', 'Report stored, no automatic removal.', H(pill('moved', 'Delivered in Sprint 3 (S3-US07).'))],
      ['S1-US07', 'As a member, I want to tag a post with a place (demo catalog).', 'FR-06 (preview)', 'Only existing catalog ids accepted (404 otherwise).', H(pill('done', 'Demo catalog retired as planned by S2-B09.'))],
    ], { cls: 'stories' })),
    section('Delivered technical work', table(['ID', 'Work item', 'Owner', 'Outcome', 'Status'], [
      ['S1-B01', 'Community Service: post CRUD, DTOs, mapper, validation', 'D1', '`/api/v1/posts`', H(pill('done'))],
      ['S1-B02', 'Comment CRUD as nested resource, cascade on post deletion', 'D2', '`/api/v1/posts/{id}/comments`', H(pill('done'))],
      ['S1-B03', 'Dummy location catalog + seeder, read-only API', 'D1', '`/api/v1/dummy-locations`', H(pill('done'))],
      ['S1-B04', 'Common error format, global exception handler', 'D1', '`RESOURCE_NOT_FOUND`, `VALIDATION_ERROR`', H(pill('done'))],
      ['S1-B05', 'API Gateway: routes, CORS for :4200, health', 'D3', 'Single browser entry point', H(pill('done'))],
      ['S1-F01', 'Angular app with routing (feed, post detail, not-found)', 'D4', '`frontend/tounsiguide-web`', H(pill('done'))],
      ['S1-F02', 'API services per resource, error mapping', 'D4', '`core/` layer', H(pill('done'))],
      ['S1-F03', 'Post form (create/edit), comment management, states', 'D5', 'Forms and states', H(pill('done'))],
      ['S1-T01', 'Service and controller unit tests', 'D2', '6 test classes', H(pill('done'))],
      ['S1-D01', 'API contract, frontend integration rules', 'D5', '`docs/api`, frontend rules guide', H(pill('done'))],
    ])),
    section('Review outcome and carry-over', table(['Carry-over item', 'Why it matters', 'Planned in', 'Status'], [
      ['Put the project under Git (monorepo, `main` / `develop`)', 'Required by the Definition of Done', 'Sprint 2', H(pill('deviated', 'Team decision: the work folder is the main version.'))],
      ['Angular unit tests', 'Automated frontend safety net', 'Sprint 2', H(pill('done'))],
      ['Automated Gateway route and "service down" test', 'Failure path only checked manually', 'Sprint 2', H(pill('done'))],
      ['Reporting (S1-US06)', 'FR-13', 'Sprint 3', H(pill('done', 'Delivered in Sprint 3.'))],
    ])),
    section('Requirements covered', table(['FR', 'Requirement', 'Covered in this sprint'], [
      ['FR-01', 'Authentication and roles', 'demo user'], ['FR-02', 'General feed', '✔'], ['FR-03', 'Post ownership', 'CRUD'],
      ['FR-04', 'Comments as evidence', 'comments'], ['FR-06', 'Location directory', 'dummy catalog'],
    ])),
    section('Exit gate', table(['Transition', 'Gate', 'Status'], [
      ['Sprint 1 → 2', 'A post exists without Location or page; contract stable.', H(pill('done', 'Git part deviated (team decision).'))],
    ])),
    section('Service footprint', table(['Sprint', 'Gateway routes', 'Services', 'Databases'], [['1', 'posts, dummy-locations', 'Community', '`tounsiguide_community`']])),
    section('Account roles used in the user stories', ACCOUNT_ROLES, ROLE_NOTE),
    section('Team roles', ROLES, 'Roles are primary responsibilities, not silos. Every service has a primary and a secondary owner.'),
    section('Definition of Done', DOD, 'A backlog item is <strong>Done</strong> only when all of the following are true:'),
  ],
};

const S2 = {
  n: 2, badge: ['Closed', 'ok'], title: 'Locations, associations and accounts',
  lead: 'Identify the place, know the user: posts are linked to real Locations through traceable evidence.',
  kpis: [['18/20', 'User stories done', '10 added 22 Nov (features built in S2), 2 partly'], ['17/18', 'Work items done', '1 deviated (Git/CI)'], ['8/8', 'Acceptance criteria met']],
  body: [
    section('Sprint card', table(['Item', 'Value'], [
      ['Sprint goal', 'A post can be linked to a real Location through traceable evidence, and protected actions require a logged-in user.'],
      ['New services', 'Location & Matching Service (8082), Identity Service (8083)'],
      ['Extended', 'Community Service (author from token, publication status, pagination), Gateway (new routes, token forwarding)'],
      ['Business rule proven', "A comment never directly changes a post's place; only the author's confirmation or an Admin's decision does. Unresolved posts stay in the feed."],
      ['Review demo', 'Log in -> publish -> another member suggests a place -> author confirms -> status and evidence visible -> a third member disputes -> an Admin reviews.'],
      ['Status', H(pill('done', 'Goal met, closed 2026-11-15. 57 of 61 audited items done; Git/CI deviated by team decision; reporting moved to Sprint 3 as planned.'))],
    ], { boldFirst: true })),
    section('Scope', table(['In scope', 'Out of scope (deferred)'], [
      ['Location directory: create (Admin), search by name/alias/city', 'Maps and geocoding (added later: map picker, Photon)'],
      ['Suggestions as evidence; association lifecycle `PROPOSED → CONFIRMED / REJECTED / DISPUTED`', 'AI matching (interface only)'],
      ['Author confirm / reject / clarify; Admin review and correction', 'Automatic duplicate merge'],
      ['Register, login (JWT), roles MEMBER and ADMIN', 'Social login, password reset e-mails'],
      ['Ownership checks on post and comment edit/delete', 'Business representative role (Sprint 3)'],
      ['Publication status (soft delete) and feed pagination', 'Notifications'],
      ['Migration of dummy `locationId` values to association records', ''],
    ])),
    section('User stories', table(['ID', 'User story', 'FR', 'Acceptance criteria', 'Priority', 'Status'], [
      ['S2-US01', 'As a member, I want to create an account and log in.', 'FR-01', 'Registration validates input; login returns a token; wrong password gives 401.', 'Must', H(pill('done'))],
      ['S2-US02', 'As a member, I want to be the only one who can edit or delete my posts and comments.', 'FR-01, FR-03', 'Another user gets 403 from Community Service; UI hides the buttons but the backend decides.', 'Must', H(pill('done'))],
      ['S2-US03', 'As a member, I want to search Locations by name or city.', 'FR-06, FR-14', 'Search returns matching Locations including alias matches.', 'Must', H(pill('done'))],
      ['S2-US04', "As a member, I want to suggest a Location for someone else's post.", 'FR-04, FR-08', 'Suggestion stored as evidence with status `PROPOSED`; post content unchanged.', 'Must', H(pill('done'))],
      ['S2-US05', 'As a member who wrote the post, I want to confirm, reject or ask for precision on a suggested Location.', 'FR-03, FR-08', 'Only the author can confirm; decision, actor and time are recorded.', 'Must', H(pill('done'))],
      ['S2-US06', 'As a visitor, I want a post with weak evidence to stay unresolved and visible in the feed.', 'FR-07, FR-08', 'No association is created without confirmation or review; post stays in feed.', 'Must', H(pill('done'))],
      ['S2-US07', 'As a member, I want to dispute a wrong association.', 'FR-08, FR-13', 'Status becomes `DISPUTED`; the post is never deleted by this action.', 'Should', H(pill('done'))],
      ['S2-US08', 'As an Admin, I want to review disputed or proposed associations.', 'FR-08, FR-15', 'Admin sets the final status; history of decisions is kept.', 'Should', H(pill('done'))],
      ['S2-US09', 'As a visitor, I want the feed to load page by page.', 'NFR', '`page`/`size` parameters; UI loads more on demand.', 'Should', H(pill('done'))],
      ['S2-US10', 'As an Admin, I want to add a Location to the directory.', 'FR-06', 'Duplicate name + city is rejected with 409.', 'Must', H(pill('done'))],
      ['S2-US11', 'As a member, I want to attach photos and videos to my posts and comments.', 'FR-02, FR-04', 'Only accepted formats and sizes are stored (400 otherwise); media shown in a gallery; unused uploads are cleaned up.', 'Could', H(pill('done', 'Added during Sprint 2 (`media` package); story written 22 Nov.'))],
      ['S2-US12', 'As a member, I want to choose a place on a map or by address when I tag or suggest a Location.', 'FR-06', 'Map picker (MapLibre + OpenFreeMap) and address search (Photon); the directory search still works when the map provider is down.', 'Could', H(pill('done', 'Added during Sprint 2; story written 22 Nov.'))],
      ['S2-US13', 'As a member, I want my session to stay open and to log out.', 'FR-01', 'Refresh token rotates; logout revokes it; an expired session sends me back to the login page.', 'Must', H(pill('done', 'Story written 22 Nov (`/auth/refresh`, `/auth/logout`).'))],
      ['S2-US14', 'As a member, I want an account page that shows my name, e-mail and account role.', 'FR-01', 'Page only for the logged-in member; role shown with the app labels (Membre, Représentant, Administrateur).', 'Should', H(pill('done', 'Story written 22 Nov. « Paramètres » now has the Profil tab (profile picture, S3-US30); its other tabs are still placeholders.'))],
      ['S2-US15', 'As an Admin, I want to list accounts and change their roles.', 'FR-01', 'Admin only (403 otherwise); paged list with search; roles MEMBER / ADMIN changed from `/admin/users`.', 'Should', H(pill('done', 'Story written 22 Nov.'))],
      ['S2-US16', 'As a visitor, I want to see why a post is linked to a place.', 'FR-15', 'Evidence, decisions, actor and time listed for each association (`/associations/{id}/history`).', 'Must', H(pill('done', 'Story written 22 Nov.'))],
      ['S2-US17', 'As an Admin, I want to correct an association directly and re-run the analysis.', 'FR-08, FR-15', 'Validate, force a place or remove, reason required, recorded in the history.', 'Should', H(pill('partial', 'Validate / force / remove are in the review queue; the separate force-set and rescan endpoints have no screen yet.'))],
      ['S2-US18', 'As an Admin, I want to add an alias to an existing Location.', 'FR-06, FR-14', 'Search then finds the place under the alias; duplicate alias rejected.', 'Could', H(pill('partial', 'Backend only: no screen yet.'))],
      ['S2-US19', 'As a visitor, I want to see the place of a post on a map.', 'FR-06', 'A post with a known place shows it on a map on the post page; the post still opens when the map provider is down.', 'Could', H(pill('done', 'Added by the coverage check 22 Nov (`LocationMapComponent`).'))],
      ['S2-US20', 'As a member, I want the places I mention in my post to be detected and suggested automatically.', 'FR-07, FR-08', 'Rule-based analysis of the text and of the place I tagged adds evidence; strong evidence confirms the place, weak evidence leaves the post unresolved; works with the AI provider disabled.', 'Must', H(pill('done', 'Added by the coverage check 22 Nov (`AssociationAnalysisJob`, `RuleBasedAssociationAnalyzer`).'))],
    ], { cls: 'stories' })),
    section('Backlog and ownership', table(['ID', 'Task', 'Service / app', 'Owner', 'Deliverable', 'Status'], [
      ['S2-B01', 'Initialise Git monorepo, branch rules, CI build', 'Repository', 'D3', 'Every change goes through PR', H(pill('deviated', 'CI file prepared, inactive.'))],
      ['S2-B02', 'Identity Service: users, BCrypt, JWT, roles', 'Identity', 'D3', '`/api/v1/auth/register`, `/login`, `/me`', H(pill('done'))],
      ['S2-B03', 'Validate JWT in Community; author from token; 403 on others\' content', 'Community', 'D1', 'Demo user removed', H(pill('done'))],
      ['S2-B04', 'Publication status `PUBLISHED / DELETED`; pagination', 'Community', 'D1', 'Feed excludes deleted posts', H(pill('done'))],
      ['S2-B05', 'Location & Matching Service: Location, aliases, search', 'Location', 'D2', '`/api/v1/locations?query=`', H(pill('done'))],
      ['S2-B06', 'Association + evidence model, transitions, audit fields', 'Location', 'D2', '`/api/v1/posts/{id}/associations`', H(pill('done'))],
      ['S2-B07', 'Rule-based matcher behind a `MatchingProvider` interface', 'Location', 'D2', 'Works with no AI', H(pill('done'))],
      ['S2-B08', 'Location reads post data from Community via REST', 'Location ↔ Community', 'D1 + D2', 'Contract test', H(pill('done'))],
      ['S2-B09', 'Migrate dummy locations; retire `/dummy-locations`', 'Community, Location', 'D1', 'One source of truth for places', H(pill('done'))],
      ['S2-B10', 'Gateway routes for Identity and Location; forward token; CORS', 'Gateway', 'D3', 'One entry point', H(pill('done'))],
      ['S2-F01', 'Login and register, token storage, interceptor, guard', 'Angular', 'D5', 'Logged-in session', H(pill('done'))],
      ['S2-F02', 'Location search and picker', 'Angular', 'D4', 'Replaces dummy dropdown', H(pill('done'))],
      ['S2-F03', '"Suggest a place"; evidence list; status badge', 'Angular', 'D4', 'Association visible', H(pill('done'))],
      ['S2-F04', 'Author actions: confirm, reject, clarify; dispute', 'Angular', 'D5', 'Lifecycle demonstrable', H(pill('done'))],
      ['S2-F05', 'Admin review queue for associations', 'Angular', 'D5', 'Admin decision UI', H(pill('done'))],
      ['S2-T01', 'Angular unit tests for API services and forms', 'Angular', 'D4', 'Automated tests', H(pill('done'))],
      ['S2-T02', 'Security tests: 401 without token, 403 on another user\'s post', 'Community, Identity', 'D3', 'Automated', H(pill('done'))],
      ['S2-T03', 'Contract tests Community ↔ Location; Gateway "service down"', 'All', 'D2 + D3', 'Automated', H(pill('done'))],
    ])),
    section('Acceptance criteria for the sprint', table(['#', 'Criterion', 'Status'], [
      ['A1', 'A logged-in member can create a post; the author shown is the real user.', H(pill('done'))],
      ['A2', 'Another user cannot edit or delete that post (403 from the backend).', H(pill('done'))],
      ['A3', 'A suggestion creates a `PROPOSED` association with evidence; the post text is unchanged.', H(pill('done'))],
      ['A4', "The author's confirmation changes the status to `CONFIRMED`, with actor and timestamp.", H(pill('done'))],
      ['A5', 'A post with no confirmed association stays visible in the feed as unresolved.', H(pill('done'))],
      ['A6', 'A dispute changes the status, never deletes the post.', H(pill('done'))],
      ['A7', 'The system works with the AI provider disabled (rule-based only).', H(pill('done'))],
      ['A8', 'All Sprint 1 scenarios still pass (regression).', H(pill('done'))],
    ])),
    section('Risks', table(['Risk', 'Mitigation', 'Outcome'], [
      ['Authentication consumes the sprint', 'Spring Security resource server with JWT; no OAuth provider; time-box', 'Did not happen'],
      ['Location and Community disagree on contracts', 'Contract reviewed before coding; contract tests', 'Contract tests in both services'],
      ['Two services own "location" during migration', 'S2-B09 removes the dummy catalog in the same sprint', 'Done'],
    ])),
    section('Requirements covered', table(['FR', 'Requirement', 'Covered in this sprint'], [
      ['FR-01', 'Authentication and roles', '✔ Member / Admin'], ['FR-02', 'General feed', '✔ pagination'], ['FR-03', 'Post ownership', '✔ enforced'],
      ['FR-04', 'Comments as evidence', '✔ evidence'], ['FR-06', 'Location directory', '✔'], ['FR-07', 'Matching and deduplication', '✔ rule-based'],
      ['FR-08', 'Association lifecycle', '✔'], ['FR-13', 'Reporting and moderation', '✔ dispute'], ['FR-14', 'Search', '✔ Locations'], ['FR-15', 'Auditability', '✔ associations'],
    ])),
    section('Exit gate', table(['Transition', 'Gate', 'Status'], [
      ['Sprint 2 → 3', 'A post can be confirmed, disputed or left unresolved, with evidence; real users and ownership checks.', H(pill('done', '2026-11-15'))],
    ])),
    section('Service footprint', table(['Sprint', 'Gateway routes', 'Services', 'Databases'], [['2', '+ auth, locations, associations', '+ Identity, + Location & Matching', '+ `tounsiguide_identity`, + `tounsiguide_location`']])),
    section('Account roles used in the user stories', ACCOUNT_ROLES, ROLE_NOTE),
    section('Team roles', ROLES, 'Roles are primary responsibilities, not silos. Every service has a primary and a secondary owner.'),
    section('Definition of Done', DOD, 'A backlog item is <strong>Done</strong> only when all of the following are true:'),
  ],
};

const S3 = {
  n: 3, badge: ['Almost complete', 'warn'], title: 'Business presence and integrated MVP',
  lead: 'Verified businesses and their walls, without control over the general feed.',
  kpis: [['23/43', 'User stories done', '18 built, wait for restarts; 2 partly'], ['20/27', 'Work items done', '5 built, wait for restarts; to do: S3-T02, S3-F08'], ['6/7', 'Acceptance criteria met', 'M7: live rehearsal left']],
  body: [
    section('Still to achieve', table(['#', 'What', 'Who / how', 'Status'], [
      ['1', '**S3-T02** Regression of Sprint 1 and 2 scenarios as one automated suite, and security tests per role (Visitor, Member, Representative, Admin).', 'D3 + D5. Extend `e2e/` (Playwright): today it covers the Sprint 3 chain and search; the per-service unit and security tests are green.', H(pill('open'))],
      ['2', 'Switch on Flyway, the post search, likes and star ratings in the everyday stack.', 'Reload Maven in IntelliJ, restart identity → community → location → business.', H(pill('action'))],
      ['3', '**M7** Rehearse the full demo live with the team.', 'Follow the demo script (`1-sprints/Sprint3_finish_and_restart.md`); the automated version passes.', H(pill('action'))],
      ['5', 'Corrections from the full application test of 22 Nov: all are built (S3-US23…30, S3-US34…43, S3-B13…B17) and wait for the restarts (community and location for notes 1–3; Maven reload and identity, community and business for notes 4–6). Only S3-F08 is still to do.', 'Restart the services, then check; S3-F08 to build.', H(pill('action'))],
      ['4', 'Carry-over not in the Sprint 3 backlog: frontend cleanup from the 2026-11-15 review; restore of a soft-deleted post; Git/CI if the folder is ever pushed.', 'Team choice: do now or move to the post-MVP backlog.', H(pill('open'))],
    ]), `Status on ${STATUS_DATE}. Everything else in this sprint is done and verified (tests: community 181, location 131, business 78, gateway 34, identity 13, Angular 128, end-to-end 12; all green).`),
    section('Sprint card', table(['Item', 'Value'], [
      ['Sprint goal', 'Complete the chain post -> Location -> verified BusinessPage -> wall, with wall-only hiding, reporting and topic modules.'],
      ['New service', 'Business Service (8084)'],
      ['Integrated', 'Community, Location & Matching, Identity, Gateway'],
      ['Business rule proven', "A business can curate its own wall but can never edit, delete or remove from the feed a member's post."],
      ['Review demo', 'Member posts and the post is associated to a Location -> another member requests a page -> Admin verifies -> the requester becomes the page Representative -> page linked to the existing Location -> wall shows older and new posts -> representative hides one -> it is still in the general feed.'],
      ['Status', H(pill('partial', 'Goal reached in the code and proven by the automated end-to-end demo; S3-T02 and the live rehearsal remain.'))],
    ], { boldFirst: true })),
    section('Scope', table(['In scope', 'Out of scope (post-MVP backlog)'], [
      ['Page request with evidence, Admin verify / reject', 'Advanced analytics'], ['Link page to an existing Location (no duplicate)', 'Reputation (star rating moved in scope, S3-US12)'],
      ['Official page representatives (account role Representative, `BUSINESS_REP`)', 'Real-time (push) notifications'], ['Official information (description, hours, contact)', 'Full map navigation'],
      ['Wall from confirmed associations, including historical posts', 'Large-scale automated moderation'], ['Wall-only hiding with audit', 'Mobile app (evaluated, not delivered)'],
      ['Reporting of posts/comments; Admin decision', 'AI as mandatory matching'], ['Topic modules: member proposal; Admin approve / reject, create, edit, archive, restore, delete; browse', 'Multilingual UI'],
      ['**Added 21 Nov:** likes on posts and comments; 1-5 star rating of business pages', 'Reputation scores, review texts, ranking by likes'],
      ['Automatic post ↔ official page link in both creation orders', ''],
      ['**Added 22 Nov (application test):** precision requests as threaded replies with notifications; no trust score shown; « Needs verification » under 50 %; representative shortcuts; page branding; profile pictures', ''],
    ])),
    section('User stories', table(['ID', 'User story', 'FR', 'Acceptance criteria', 'Priority', 'Status'], [
      ['S3-US01', 'As a member who runs a business, I want to request an official page for a Location with proof of authority.', 'FR-09', 'Request stores requester, Location, evidence, status `PENDING`; I follow it in « Mes demandes ».', 'Must', H(pill('done'))],
      ['S3-US02', 'As an Admin, I want to verify or reject a page request.', 'FR-09, FR-15', 'Admin only; decision recorded; a rejection needs a reason; the approved requester becomes the official representative of the page (account role Representative).', 'Must', H(pill('done'))],
      ['S3-US03', 'As an Admin, I want the page linked to the existing Location.', 'FR-10', 'No new Location is ever created; a Location that already has an active page is refused (409).', 'Must', H(pill('done'))],
      ['S3-US04', 'As an official page representative, I want to edit official page information so that I can keep the page accurate and up to date.', 'FR-09', 'Only the representatives of that page can edit (403 for everyone else, including representatives of other pages).', 'Must', H(pill('done'))],
      ['S3-US05', 'As a visitor, I want to see a business wall.', 'FR-11', "Wall lists posts with a `CONFIRMED` association to the page's Location, including posts older than the page.", 'Must', H(pill('done'))],
      ['S3-US06', 'As an official page representative, I want to hide a post from my page wall only.', 'FR-12', 'Post disappears from that wall; still in feed and author profile; action audited.', 'Must', H(pill('done'))],
      ['S3-US07', 'As a member, I want to report a post or a comment.', 'FR-13', 'Report stored with a reason; content is not removed automatically; own content cannot be reported (403); a second report by the same member gives 409.', 'Should', H(pill('done'))],
      ['S3-US08', 'As an Admin, I want to decide on a report.', 'FR-13, FR-15', 'Dismiss, restrict (reason required) or restore; a restricted post leaves the feed, walls and search; its author sees a notice; every decision recorded.', 'Should', H(pill('done'))],
      ['S3-US09', 'As a member, I want to propose a topic module.', 'FR-05', 'Proposal saved as `PROPOSED`; duplicate name gives 409; I follow it in « Mes propositions ».', 'Should', H(pill('done'))],
      ['S3-US10', 'As a visitor, I want to search posts and Locations from one search box.', 'FR-14', 'Results grouped by type.', 'Could', H(pill('done', '21 Nov: header search, « Lieux / Pages officielles / Publications ».'))],
      ['S3-US11', 'As a member, I want to like posts and comments.', 'FR-02, FR-04', 'One like per member and content, can be removed; count visible to everyone; deleted or restricted content cannot be liked.', 'Could', H(pill('done', 'Added and delivered 21 Nov: « J’aime » on feed cards, post page, comments.'))],
      ['S3-US12', 'As a member, I want to rate a business page from 1 to 5 stars.', 'FR-11', 'One rating per member and page, can be changed or removed; the representatives of the page cannot rate it; average and count shown.', 'Could', H(pill('done', 'Added and delivered 21 Nov: « Note de la communauté » on the page, stars in the list.'))],
      ['S3-US13', 'As an Admin, I want to approve or reject a proposed module.', 'FR-05', 'Admin only; a rejection needs a reason; only approved modules are visible and selectable on posts.', 'Should', H(pill('done', 'Split from S3-US09 on 22 Nov.'))],
      ['S3-US14', 'As an Admin, I want to create a module directly.', 'FR-05', 'Created as approved at once; duplicate name gives 409; 403 for non-Admins.', 'Should', H(pill('done', '22 Nov: `POST /modules/admin`, « Nouveau module ».'))],
      ['S3-US15', 'As an Admin, I want to edit a module (name, description, icon).', 'FR-05', 'The slug follows the new name; duplicate name or a rejected module gives 409.', 'Should', H(pill('done', '22 Nov: `PUT /modules/{id}`, « Modifier ».'))],
      ['S3-US16', 'As an Admin, I want to archive a module and restore it later.', 'FR-05', 'Archived modules disappear from the lists and the post form, posts keep their module; restore puts it back to approved; both ask an in-page confirmation.', 'Should', H(pill('done', '22 Nov: real « Restaurer » action (`POST /modules/{id}/restore`).'))],
      ['S3-US17', 'As an Admin, I want to permanently delete a module.', 'FR-05', 'Only an archived, rejected or never-approved module can be deleted (409 for an approved one); the Admin types the module name to confirm; posts are kept and lose the module; 403 for non-Admins.', 'Should', H(pill('done', '22 Nov: `DELETE /modules/{id}`, « Supprimer définitivement ».'))],
      ['S3-US18', 'As a member, when I post about a place that already has an official page, I want my post linked to that page automatically.', 'FR-10, FR-11', 'Scenario A (page first): as soon as the post has a `CONFIRMED` association to the Location, it appears on the wall and shows « Voir la page officielle », with no action from anyone.', 'Must', H(pill('done', 'Checked in the code 22 Nov: the link and the wall are computed live from the confirmed association; nothing is copied.'))],
      ['S3-US19', 'As an official page representative, I want posts published before my page existed to be linked to my page when it is verified.', 'FR-10, FR-11', 'Scenario B (post first): on approval every post with a `CONFIRMED` association to the Location appears on the wall and shows the page link, retroactively.', 'Must', H(pill('done', 'Checked in the code 22 Nov (same live computation).'))],
      ['S3-US20', 'As a visitor, I want the post ↔ page link to follow the place of the post.', 'FR-08, FR-11', 'Dispute: the post leaves the wall until an Admin decides; rejected or changed place: it leaves the old wall and joins the new page if any; deleted or restricted posts never appear.', 'Must', H(pill('partial', 'Done on the wall, the feed and the post page; the link is not yet shown on module pages and in search results.'))],
      ['S3-US21', 'As an official page representative or an Admin, I want to see the history of a page.', 'FR-15', 'Verification, edits, hides and unhides listed with actor, time and reason.', 'Should', H(pill('done', 'Story written 22 Nov (wall history).'))],
      ['S3-US22', 'As an Admin, I want to see the decisions already taken on a reported content.', 'FR-13, FR-15', 'List of dismiss / restrict / restore decisions with actor, time and reason.', 'Could', H(pill('partial', 'Backend only: no screen yet.'))],
      ['S3-US23', 'As a member who suggested a place, I want to be notified when the author of the post asks me for more precision.', 'FR-04, FR-08', 'The request appears as a reply under my suggestion comment, labelled « Demande de précision »; the notification opens the post at that comment.', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US24', 'As a member who suggested a place, I want to answer a precision request directly in its thread.', 'FR-04, FR-08', '« Répondre à la demande » button; my answer is nested and labelled « Réponse à la demande de précision »; the whole exchange stays visible.', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US25', 'As a member, I want a bell showing my unread notifications.', 'FR-04', 'Unread count, notification list, mark one or all as read; I only ever see my own notifications (stored in the community service).', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US26', 'As a visitor or member, I do not want to see raw trust percentages.', 'FR-07, FR-08', 'No score, weight or percentage in any public screen or public API answer; trust scores are sent only to Admins.', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US27', 'As a visitor or member, I want places with low trust marked « Non résolu · À vérifier ».', 'FR-07, FR-08', 'Shown below 50 % trust (configurable), never with a number, on feed, post detail, search, place picker and official page; never on a place an Admin forced or validated.', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US28', 'As an official page representative, I want a « Mes pages » entry in the header and on my account, with direct buttons per page (Voir la page, Gérer, Modifier les informations, Personnaliser, Publications associées).', 'FR-09', 'Each task is reached in one click.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US29', 'As an official page representative, I want to set my page logo, cover banner, background (image or colour), theme colour and slogan with a live preview.', 'FR-09', 'Colours #RRGGBB; slogan at most 160 characters; empty fields clear the value; every change recorded in the page history; 403 for anyone who does not represent the page (Admins excepted, S3-US41).', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US30', 'As a member, I want to add, change or remove my profile picture in « Paramètres > Profil ».', 'FR-01', 'JPEG, PNG or WebP up to 5 MB; preview before saving; removing it brings the initials back.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US31', 'As a visitor, I want to browse the topic modules and read the posts of one module.', 'FR-05', 'Only approved modules are listed, with their post count; the module page lists its posts page by page; restricted and deleted posts are not shown.', 'Should', H(pill('done', 'Added by the coverage check 22 Nov (`/modules`, `/modules/:slug`).'))],
      ['S3-US32', 'As a visitor, I want to browse and search the verified official pages.', 'FR-09, FR-14', 'Only verified pages are listed, searchable by name, with their star average.', 'Should', H(pill('done', 'Added by the coverage check 22 Nov (`/pages`).'))],
      ['S3-US33', 'As an Admin, I want an overview of what waits for my decision.', 'FR-08, FR-09, FR-13', 'Counters for associations to review, reports, page requests and accounts, each opening its Admin tab; 403 for non-Admins.', 'Could', H(pill('done', 'Added by the coverage check 22 Nov (`/admin` overview).'))],
      ['S3-US34', 'As a member who wrote the post, I want to be notified when the suggestor answers my precision request.', 'FR-04, FR-08', 'The notification opens the post at the answer, where I can confirm or reject the place.', 'Must', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US35', 'As a member, I want to reply to any comment and see replies nested under it.', 'FR-04', 'Replies are indented and show « en réponse à X »; deleting a comment deletes its replies.', 'Should', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US36', 'As an Admin, I want to keep seeing trust scores in the review queue.', 'FR-08, FR-15', 'Scores are visible only to the Admin role, to decide on disputed places.', 'Should', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US37', 'As an Admin, I want to spot and filter unresolved places in the Admin pages.', 'FR-08', 'Badge in the review queue and on Admin locations; filter « Seulement les lieux à vérifier ».', 'Should', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-US38', 'As a visitor, I want to see each author\'s picture next to their posts, comments, wall posts, search results and Admin lists.', 'FR-01, FR-02', 'A new picture also shows on older content (looked up by account id); without a picture, or if it fails to load, the initials are shown.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US39', 'As a member, I want my picture in the header and on my account page, with a « Changer la photo » link.', 'FR-01', 'Link opens « Paramètres > Profil ».', 'Could', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US40', 'As a visitor, I want to see a page\'s banner, logo, slogan and colours on the page, and its logo in the page list, official-page links and search.', 'FR-11', 'No banner: gradient in the theme colour; no logo: page initials; text stays readable.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US41', 'As an Admin, I want to customise any official page and see its key figures and history.', 'FR-09, FR-15', 'Editing the official information of a page stays reserved to its representatives (S3-US04).', 'Could', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US42', 'As an official page representative, I want a dashboard (« Mes pages ») listing my pages with their key figures.', 'FR-09, FR-11', 'Rating average and count, visible and hidden wall posts, last update.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-US43', 'As an official page representative, I want a management screen per page with tabs Aperçu, Informations, Image de marque, Publications (hidden posts included, hide / unhide) and Historique, each with its own link.', 'FR-09, FR-12', 'Anyone who neither represents the page nor is an Admin is sent to the « accès refusé » page; representatives see « Gérer cette page » on the page itself.', 'Should', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
    ], { cls: 'stories' })),
    section('Backlog and ownership', table(['ID', 'Task', 'Service / app', 'Owner', 'Deliverable', 'Status'], [
      ['S3-B01', 'Create Business Service: BusinessPage, page representatives (`page_member` table), VerificationRequest', 'Business', 'D2', 'Service running behind Gateway', H(pill('done'))],
      ['S3-B02', 'Request / verify / reject workflow with audit', 'Business', 'D2', '`/api/v1/business-pages/requests`', H(pill('done'))],
      ['S3-B03', 'Page ↔ Location link through Location Service API', 'Business ↔ Location', 'D2', 'Canonical Location reused', H(pill('done'))],
      ['S3-B04', 'Wall query: confirmed associations (Location) + post data (Community)', 'Business', 'D1 + D2', '`/api/v1/business-pages/{id}/wall`', H(pill('done'))],
      ['S3-B05', 'Wall visibility override (hide/unhide), never touching Community data', 'Business', 'D2', 'Separate table, audited', H(pill('done'))],
      ['S3-B06', 'Representative role (`BUSINESS_REP`) and page-representative checks', 'Identity, Business', 'D3', '403 for anyone who does not represent the page', H(pill('done'))],
      ['S3-B07', 'Reports and moderation decisions; publication status `RESTRICTED`', 'Community', 'D1', '`/api/v1/reports`', H(pill('done'))],
      ['S3-B08', 'Topic modules: propose, approve, list; optional module on post', 'Community', 'D1', '`/api/v1/modules`', H(pill('done'))],
      ['S3-B09', 'Versioned DB migrations (Flyway) for all services', 'All', 'D3', 'No more `ddl-auto=update`', H(pill('done', '21 Nov. Takes effect after the restart (item 2 above).'))],
      ['S3-F01', 'Page request form and Admin verification queue', 'Angular', 'D5', 'Verification demonstrable', H(pill('done'))],
      ['S3-F02', 'Business page view and edit official info', 'Angular', 'D4', 'Official presence', H(pill('done'))],
      ['S3-F03', 'Wall view with "hidden" management for page representatives', 'Angular', 'D4', 'Clear feed vs wall difference', H(pill('done'))],
      ['S3-F04', 'Report button and Admin report queue', 'Angular', 'D5', 'Moderation path', H(pill('done'))],
      ['S3-F05', 'Modules: propose, Admin approve, browse by module', 'Angular', 'D4', 'FR-05 visible', H(pill('done'))],
      ['S3-B10', 'Likes on posts and comments (S3-US11)', 'Community', 'D1', '`/api/v1/posts/{id}/like`', H(pill('done', '21 Nov. Flyway V2__likes.'))],
      ['S3-B11', 'Star ratings of business pages (S3-US12)', 'Business', 'D2', '`/api/v1/business-pages/{id}/rating`', H(pill('done', '21 Nov. Flyway V2__page_rating.'))],
      ['S3-F06', '« J’aime » button and star rating widget', 'Angular', 'D4', 'Likes and stars visible', H(pill('done', '21 Nov.'))],
      ['S3-T01', 'End-to-end scenario automated (Playwright or Cypress) for the full chain', 'All', 'D5', 'Repeatable demo', H(pill('done', '21 Nov: `e2e/`, 12 tests on an isolated stack (demo, search, likes, ratings).'))],
      ['S3-T02', 'Regression of Sprint 1 and 2 scenarios; security tests per role', 'All', 'D3 + D5', 'Green test suite', H(pill('open'))],
      ['S3-B12', 'Module lifecycle for Admins: create, edit, restore, permanent delete (S3-US14…17)', 'Community', 'D1', '`/api/v1/modules`', H(pill('done', '22 Nov. Posts lose the module, never deleted; 12 new unit tests.'))],
      ['S3-F07', 'Admin modules tab: « Nouveau module », « Modifier », archive / restore confirmation, delete panel (type the name)', 'Angular', 'D5', 'No browser pop-ups', H(pill('done', '22 Nov. 7 new tests.'))],
      ['S3-B13', 'Precision requests as comment replies; notifications (S3-US23…25)', 'Community, Location', 'D1 + D2', 'Threaded exchange + notification list', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-B14', 'Trust score internal only; « Needs verification » under 50 % (S3-US26, 27)', 'Location, Angular', 'D2 + D4', 'Same status everywhere', H(pill('action', 'Built 22 Nov; live after restarting community and location.'))],
      ['S3-B15', 'Profile pictures, page branding, representative shortcuts (S3-US28…30)', 'Identity, Business, Angular', 'D3 + D4', 'Upload + display everywhere', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-B16', 'Media upload purposes (AVATAR, PAGE_LOGO, PAGE_COVER, PAGE_BACKGROUND): images only, 5 MB, never purged, not attachable to posts or comments', 'Community', 'D1', '`POST /api/v1/media?purpose=`', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-B17', 'Public profile endpoint (id, name, picture; at most 100 ids; no login) and avatar endpoints', 'Identity', 'D3', '`GET /api/v1/users/public?ids=`, `PUT/DELETE /users/me/avatar`', H(pill('action', 'Built 22 Nov; live after a Maven reload and a restart of identity, community and business (Flyway identity V2, community V3, business V3).'))],
      ['S3-F08', 'Show « Voir la page officielle » on module pages and search results (S3-US20)', 'Angular', 'D4', 'Same link everywhere', H(pill('open'))],
    ])),
    section('Acceptance criteria for the sprint (MVP)', table(['#', 'Criterion', 'Status'], [
      ['M1', 'A user publishes a recommendation when no business page exists (master prompt "Definition of success" 1).', H(pill('done'))],
      ['M2', 'The post is later linked to the correct Location without another user altering it directly (2).', H(pill('done'))],
      ['M3', 'A verified page links to the canonical Location and shows historical and new eligible posts (3).', H(pill('done'))],
      ['M4', 'A representative curates their wall without affecting the general feed (4).', H(pill('done'))],
      ['M5', 'The platform can show why a post was associated with a place (evidence, actor, time) (5).', H(pill('done'))],
      ['M6', 'All core workflows run with AI disabled (6).', H(pill('done'))],
      ['M7', 'The full scenario runs reliably in a rehearsed demonstration (7).', H(pill('partial', 'Runs reliably automated (end-to-end tests green 4 runs in a row); live rehearsal with the team still to do.'))],
    ])),
    section('Risks', table(['Risk', 'Mitigation', 'Outcome'], [
      ['Wall needs data from two services', 'Business Service composes data through APIs; never copies posts', 'Done as planned'],
      ['Too much scope (modules, reports, search)', 'Modules and reports "Should", search "Could"; cut in that order', 'Nothing cut: all three delivered'],
      ['Late integration breaks the demo', 'Automated E2E; demo data seed script', 'E2E and seed in place; live rehearsal left'],
    ])),
    section('Requirements covered', table(['FR', 'Requirement', 'Covered in this sprint', 'Status'], [
      ['FR-01', 'Authentication and roles', 'business rep', H(pill('done'))], ['FR-02', 'General feed', 'likes on posts and comments', H(pill('done'))], ['FR-05', 'Module governance', '✔ full Admin lifecycle', H(pill('done'))],
      ['FR-09', 'Business verification', '✔', H(pill('done'))], ['FR-10', 'Page-to-location link', '✔ both creation orders', H(pill('done'))],
      ['FR-11', 'Business wall', '✔ + star rating', H(pill('done'))], ['FR-12', 'Wall-specific hiding', '✔', H(pill('done'))],
      ['FR-13', 'Reporting and moderation', '✔', H(pill('done'))], ['FR-14', 'Search', 'posts + Locations', H(pill('done'))],
      ['FR-15', 'Auditability', 'verification, hiding, moderation', H(pill('done'))],
    ])),
    section('Exit gate', table(['Transition', 'Gate', 'Status'], [
      ['Sprint 3 → MVP', 'Post → Location → page → wall works end to end with permissions and audit.', H(pill('partial', 'Proven by the automated demo; closes with S3-T02 and the live rehearsal.'))],
    ])),
    section('Service footprint', table(['Sprint', 'Gateway routes', 'Services', 'Databases'], [['3', '+ business-pages, reports, modules', '+ Business', '+ `tounsiguide_business`; new tables `likes` (community) and `page_rating` (business)']])),
    section('Account roles used in the user stories', ACCOUNT_ROLES, ROLE_NOTE),
    section('Team roles', ROLES, 'Roles are primary responsibilities, not silos. Every service has a primary and a secondary owner.'),
    section('Definition of Done', DOD, 'A backlog item is <strong>Done</strong> only when all of the following are true:'),
    section('Status legend', LEGEND),
  ],
};

// ---------- page ----------
const CSS = `
@page { size: A4; margin: 18mm 15mm 20mm; }
* { box-sizing: border-box; }
body { font-family: "Inter", "Segoe UI", system-ui, Arial, sans-serif; font-size: 9.6pt; line-height: 1.45; color: #1f1b18; margin: 0; }
.brand { font-size: 10.5pt; color: #6b625a; margin-bottom: 16px; } .brand b { color: #b5142f; }
.eyebrow { font-size: 8.6pt; letter-spacing: .12em; text-transform: uppercase; color: #6b625a; font-weight: 600; display: flex; align-items: center; gap: 8px; }
.badge { font-size: 7.6pt; letter-spacing: .08em; padding: 2px 8px; border-radius: 999px; font-weight: 700; }
.badge.ok { background: #e3f3e8; color: #17703a; } .badge.warn { background: #fdf0d9; color: #95560a; }
h1 { font-size: 24pt; line-height: 1.15; margin: 4px 0 6px; letter-spacing: -.01em; }
.lead { color: #6b625a; font-size: 11pt; margin: 0 0 14px; }
.chips { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; margin-bottom: 10px; }
.chip { border: 1px solid #e3ddd5; border-radius: 8px; padding: 8px 10px; min-height: 52px; }
.chip small { display: block; font-size: 7.6pt; letter-spacing: .1em; text-transform: uppercase; color: #6b625a; }
.chip strong { font-size: 8.8pt; } .chip.on { border-color: #b5142f; background: #fdf1f3; } .chip.on small { color: #b5142f; }
.kpis { display: flex; gap: 8px; margin-bottom: 14px; }
.kpi { background: #f5f2ee; border-radius: 8px; padding: 8px 12px; min-width: 120px; }
.kpi b { display: block; font-size: 17pt; line-height: 1.2; } .kpi span { font-size: 8pt; color: #6b625a; } .kpi em { display: block; font-style: normal; font-size: 7.4pt; color: #95560a; }
.rule { border: 0; border-top: 2.5px solid #b5142f; margin: 0 0 6px; }
.asof { font-size: 8pt; color: #6b625a; margin: 0 0 4px; text-align: right; }
section { margin-top: 18px; }
h2 { font-size: 13pt; margin: 0 0 8px; padding: 0 0 5px 10px; border-left: 4px solid #b5142f; border-bottom: 1px solid #ece7e0; line-height: 1.2; break-after: avoid; }
p { margin: 0 0 8px; }
table { width: 100%; border-collapse: collapse; font-size: 8.6pt; }
thead { display: table-header-group; }
th { background: #f5f2ee; text-align: left; font-weight: 600; padding: 6px 7px; }
td { padding: 6px 7px; border-bottom: 1px solid #ece7e0; vertical-align: top; }
tr { break-inside: avoid; }
td.b { font-weight: 600; width: 120px; }
code { font-family: Consolas, "Cascadia Mono", monospace; font-size: 8pt; background: #f3f0ec; padding: 0 3px; border-radius: 3px; }
.pill { display: inline-block; white-space: nowrap; font-size: 7.4pt; font-weight: 700; padding: 1px 7px; border-radius: 999px; }
.pill.ok { background: #e3f3e8; color: #17703a; } .pill.warn { background: #fdf0d9; color: #95560a; }
.pill.todo { background: #fde4e7; color: #a3112a; } .pill.info { background: #e6eef9; color: #22508f; }
.note { font-size: 7.6pt; color: #6b625a; margin-top: 2px; }
td:first-child { white-space: nowrap; }
`;

function page(s) {
  const chips = SPRINTS.map(([k, v], i) => `<div class="chip${i + 1 === s.n ? ' on' : ''}"><small>${k}</small><strong>${v}</strong></div>`).join('');
  const kpis = s.kpis.map(([v, l, e]) => `<div class="kpi"><b>${v}</b><span>${l}</span>${e ? `<em>${e}</em>` : ''}</div>`).join('');
  return `<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Sprint ${s.n} — ${s.title}</title><style>${CSS}</style></head><body>
<div class="brand"><b>TounsiGuide</b> · Projet d'intégration</div>
<div class="eyebrow">Sprint ${s.n} of 3 <span class="badge ${s.badge[1]}">${s.badge[0]}</span></div>
<h1>${s.title}</h1><p class="lead">${s.lead}</p>
<div class="chips">${chips}</div><div class="kpis">${kpis}</div>
<p class="asof">Status on ${STATUS_DATE}</p><hr class="rule">
${s.body.join('\n')}
</body></html>`;
}

const FILES = { 1: 'Sprint_1_Community_Prototype', 2: 'Sprint_2_Locations_Associations_Accounts', 3: 'Sprint_3_Business_Presence_MVP' };
const browser = await chromium.launch({ channel: process.env.E2E_BROWSER ?? 'msedge' });
const pg = await browser.newPage();
for (const s of [S1, S2, S3]) {
  const html = page(s);
  fs.writeFileSync(path.join(HERE, `${FILES[s.n]}.html`), html);
  await pg.setContent(html, { waitUntil: 'load' });
  await pg.pdf({
    path: path.join(OUT, `${FILES[s.n]}.pdf`), format: 'A4', printBackground: true, displayHeaderFooter: true,
    headerTemplate: '<span></span>',
    footerTemplate: `<div style="width:100%;font-family:Segoe UI,Arial;font-size:7.5pt;color:#8a8178;padding:0 15mm;display:flex;justify-content:space-between"><span>TounsiGuide · Sprint ${s.n} · status ${STATUS_DATE}</span><span><span class="pageNumber"></span> / <span class="totalPages"></span></span></div>`,
    margin: { top: '18mm', bottom: '20mm', left: '15mm', right: '15mm' },
  });
  console.log('written', `${FILES[s.n]}.pdf`);
}
await browser.close();
