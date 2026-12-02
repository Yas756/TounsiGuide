# TounsiGuide — Three-Sprint Scrum Development Roadmap

**Document status:** Planning baseline  
**Source of truth:** `TounsiGuide_Master_Project_Prompt.docx`  
**Planning principle:** Requirements and validated risks drive subsequent design decisions. This roadmap does not prematurely lock the technology stack, detailed architecture, database schema, AI provider, or mobile implementation approach.

---

## 1. Purpose and planning assumptions

This report defines a practical three-sprint Scrum roadmap for developing and demonstrating the TounsiGuide product concept. Each sprint produces a usable, demonstrable increment rather than only analysis or isolated technical work.

The roadmap follows the master prompt's central workflow:

> A community member publishes a post independently of a business page; the platform can later associate the discussion with a canonical Location; a verified BusinessPage can then display eligible historical and new posts on its business wall without controlling the general feed.

The proposed sequence is deliberately incremental:

1. **Sprint 1 — Community publishing foundation:** establish the general feed, accounts, posts, comments, and basic governance.
2. **Sprint 2 — Location identity and controlled association:** introduce the Location directory, evidence, suggestions, association lifecycle, and correction path.
3. **Sprint 3 — Verified business presence and end-to-end workflow:** introduce page verification, location linking, business walls, wall-specific hiding, and the complete demonstrable journey.

The sprint boundaries are planning boundaries, not final architecture boundaries. The team should preserve the domain distinctions from the master prompt while allowing implementation choices to emerge from validated requirements, university constraints, team capacity, and technical discovery.

### Planning assumptions

- The team works in consecutive sprints of approximately equal duration. Exact duration is to be agreed by the team.
- A sprint increment must be integrated, runnable, and suitable for stakeholder demonstration.
- Every sprint includes refinement, implementation, testing, review, and retrospective activities.
- Open decisions in the master prompt remain explicitly visible and are resolved only when needed by the next increment.
- AI is not a prerequisite for the core workflow. Rule-based or manual matching must remain possible.
- Mobile delivery is evaluated progressively rather than assumed to be complete in parallel with the first web increment.

---

## 2. Product progression and maturity model

| Point in time | Product maturity | What stakeholders can verify |
|---|---|---|
| Before Sprint 1 | Vision and conceptual model | The problem, actors, core rules, and open decisions are understood. |
| Sprint 1 review | Community publishing prototype | A member can register, publish a post, view the feed, comment, and manage owned content. |
| Sprint 2 review | Searchable local-knowledge prototype | A post can remain unresolved, receive location clues, and move through a traceable association lifecycle. |
| Sprint 3 review | End-to-end TounsiGuide MVP slice | A verified business page can link to a Location and display eligible community posts while wall hiding remains separate from feed deletion. |
| After Sprint 3 | MVP candidate / integration baseline | The team has a coherent demonstrator and a prioritized backlog for hardening, mobile expansion, richer search, and deferred capabilities. |

The most important maturity progression is not the number of screens. It is the progressive validation of the platform's integrity rules: publication independence, controlled identity resolution, verified business authority, and separation of wall visibility from platform-wide content status.

---

# 3. Sprint 1 — Community Publishing Foundation

## Sprint goal

Deliver a usable community publishing slice in which registered members can participate in a general feed without requiring a known Location or BusinessPage.

## Sprint scope

Sprint 1 focuses on the original publication environment. It should not attempt to solve location matching, business verification, AI integration, ratings, maps, or advanced personalization. The goal is to validate the basic social interaction and the permission boundaries around user-owned content.

## Key user stories and functional requirements

| ID | User story / requirement | Acceptance direction |
|---|---|---|
| S1-US1 | As a visitor, I want to browse publicly available content so that I can discover local discussions before registering. | Public content is readable according to the agreed visibility rules. |
| S1-US2 | As a visitor, I want to register and log in so that I can participate. | Account creation and authentication work with validation and safe failure handling. |
| S1-US3 | As a member, I want to publish a post without selecting a business page or Location so that I can share useful local knowledge immediately. | A post can be created with no association. |
| S1-US4 | As a member, I want to view the general feed so that I can discover community content. | Feed results are ordered, paginated or bounded, and show publication status correctly. |
| S1-US5 | As a member, I want to comment on a post so that I can participate in the discussion. | A comment is attached to the intended post and respects account and moderation rules. |
| S1-US6 | As a post author, I want to edit or delete my own post according to policy. | Ownership is enforced by the backend or equivalent authoritative service, not only by UI controls. |
| S1-US7 | As a user, I want to report problematic content so that it can enter a review process. | A report is recorded without automatically deleting the target. |

These stories cover the master prompt's FR-01, FR-02, FR-03, FR-04, and the initial part of FR-13. The association and business-wall requirements intentionally remain outside this sprint's implementation scope.

## Development activities

1. Confirm the minimum user journeys, visibility assumptions, account states, and ownership rules required for the demonstrator.
2. Convert the conceptual `User`, `Post`, `Comment`, `Report/ModerationCase`, and publication-status concepts into an implementation-ready backlog without prematurely freezing the entire database model.
3. Establish the first integrated application slice: account access, feed, post creation, post detail, comments, and owned-content management.
4. Implement server-side validation and authorization for post and comment operations.
5. Add basic feed retrieval with a clear strategy for ordering and bounded result sets.
6. Record important state changes sufficiently for debugging and later auditability.
7. Maintain the distinction between an unassociated post and a post with a known Location; no placeholder business page should be created merely to support publishing.
8. Establish an automated integration path so that completed work is continuously combined rather than demonstrated only from isolated branches.
9. Refine the backlog for location identity resolution using findings from the first working slice.

## Testing and validation activities

- Validate registration, authentication failure cases, and account-status handling.
- Test that an unauthenticated user cannot perform member-only actions.
- Test that a member cannot edit or delete another member's post or comment.
- Test that a post can be created and displayed without a Location or BusinessPage.
- Test comment creation, retrieval, and association with the correct post.
- Test publication-status behavior for normal, restricted, and deleted content as applicable to the agreed scope.
- Test report creation and confirm that reporting does not itself guarantee removal.
- Test feed ordering, pagination/bounds, empty states, and invalid input handling.
- Conduct a stakeholder usability walkthrough of the post-to-comment journey.
- Record unresolved questions about privacy, moderation, retention, and account deletion for Sprint 2 or later decisions.

## Deliverable increments

1. A runnable community feed slice.
2. Account registration and login flow, subject to the final authentication scope.
3. Post creation, viewing, editing, and deletion for the owner.
4. Commenting on posts.
5. Basic report submission.
6. Automated tests covering the most important permission and ownership rules.
7. A refined backlog and decision log for location identity resolution.

## Sprint review demonstration

The review should show one coherent scenario:

1. A visitor browses the public feed.
2. The visitor registers or logs in.
3. The member publishes a recommendation about a café, service, beach, or other local topic without selecting a business page.
4. Another member views the post and comments with a possible clue.
5. The author edits or clarifies their own post.
6. A user reports a problematic item, demonstrating that reporting creates a review signal rather than silently deleting the content.
7. The team demonstrates that another user cannot edit the original post.

The review should explicitly state that the comment's place clue is only discussion content at this stage; it does not directly attach the post to a Location.

## Sprint exit criteria

Sprint 1 is complete when the integrated slice can be demonstrated from account access through publication and discussion, the critical ownership tests pass, and stakeholders confirm that the general feed is a valid foundation for the later location-association workflow.

---

# 4. Sprint 2 — Location Identity and Controlled Association

## Sprint goal

Enable the platform to represent canonical Locations and manage post-to-location suggestions and associations with evidence, provenance, uncertainty, and correction paths, while preserving unresolved posts in the general feed.

## Sprint scope

Sprint 2 addresses the product's differentiating identity-resolution problem. It should begin with deterministic search, normalized matching, explicit user confirmation where appropriate, and/or manual review. AI can be investigated behind an interface, but it must not become a delivery dependency or an unquestionable authority.

## Key user stories and functional requirements

| ID | User story / requirement | Acceptance direction |
|---|---|---|
| S2-US1 | As a member, I want to search known Locations so that I can understand which real-world place a discussion may concern. | Search returns candidate Locations with sufficient identifying information. |
| S2-US2 | As a member, I want to suggest a place in a comment so that I can provide useful evidence without changing another user's post. | The suggestion is recorded as evidence or a suggestion object, not as a direct association. |
| S2-US3 | As the original author, I want to confirm, reject, or clarify a suggested Location. | Author action is authenticated, traceable, and does not erase prior evidence. |
| S2-US4 | As the platform, I want to keep a post unresolved when evidence is insufficient. | No forced association or invented Location is created. |
| S2-US5 | As an authorized reviewer, I want to propose, confirm, dispute, or reject an association with a reason. | Status, decision actor/source, date, and supporting evidence are retained. |
| S2-US6 | As an administrator or authorized operator, I want to maintain canonical Locations and identify possible duplicates. | Duplicate handling supports review and does not silently merge records based only on weak similarity. |
| S2-US7 | As a user, I want to request correction of a wrong association. | Correction enters a reviewable path separate from post deletion. |
| S2-US8 | As the platform, I want matching to remain available when an AI service is unavailable. | Rule-based, search-based, or manual fallback remains usable. |

These stories address FR-04, FR-06, FR-07, FR-08, and relevant parts of FR-15. The exact threshold policy for automatic association remains an explicit product decision and should be decided only when the team has enough evidence from the implemented workflow.

## Development activities

1. Review Sprint 1 feedback and select the smallest Location and association workflow that demonstrates the product concept.
2. Define the minimum operational states for `Location`, `PostLocationAssociation`, evidence, suggestions, and correction/review cases.
3. Add Location discovery and maintenance capabilities appropriate to the agreed roles.
4. Represent evidence sources separately: post text, comments, author clarification or confirmation, aliases, address/area clues, and human decisions where relevant.
5. Implement a controlled association lifecycle such as proposed, confirmed, disputed, and rejected.
6. Ensure that the original post remains independently readable in the general feed at every association state.
7. Add a deterministic matching or candidate-search path first. If AI is explored, isolate it behind a replaceable service boundary and record its output as evidence rather than proof.
8. Add duplicate-candidate review or safeguards for obvious conflicting Location records.
9. Add traceable correction handling without deleting the original discussion or silently losing association history.
10. Refine business-page requirements using the discovered association and Location constraints.

## Testing and validation activities

- Test creation and retrieval of a Location with required identity and practical fields.
- Test that a post can have zero, one, or—if retained in scope—multiple associations without being duplicated in the general feed.
- Test that a random comment suggestion does not directly modify the post's association.
- Test author confirmation, rejection, and clarification paths.
- Test proposed, confirmed, disputed, and rejected association states.
- Test evidence retention and decision provenance.
- Test that insufficient evidence leaves the post unresolved.
- Test correction and dispute handling without deleting the source post.
- Test duplicate-candidate behavior and verify that weak similarity does not trigger an irreversible merge.
- Test the fallback path with matching assistance disabled or unavailable.
- Validate explainability: a reviewer can identify why an association was proposed or confirmed.
- Conduct stakeholder review of whether the evidence and status language is understandable.

## Deliverable increments

1. A searchable or browsable basic Location directory.
2. A controlled place-suggestion workflow from comments or clarification.
3. Post-location association lifecycle with evidence and provenance.
4. Author confirmation/rejection or manual review path, depending on the agreed MVP policy.
5. Unresolved-post behavior that preserves the general-feed experience.
6. Correction/dispute workflow.
7. Rule-based or manual matching fallback independent of AI availability.
8. Automated tests for association integrity, evidence, permissions, and fallback behavior.

## Sprint review demonstration

The review should show the full identity-resolution story:

1. A member publishes a post without selecting a Location.
2. Another member comments with a possible place name.
3. The platform records the comment as a clue, not as a direct attachment.
4. The author confirms or rejects the clue, or a reviewer examines the evidence.
5. A candidate association is shown with its status, confidence or rationale, and evidence source.
6. A reviewer confirms the association or leaves it unresolved when evidence is insufficient.
7. The team disputes or corrects an incorrect association and demonstrates that the original post remains in the general feed.
8. Matching is repeated with AI assistance unavailable, showing that the core workflow still functions.

## Sprint exit criteria

Sprint 2 is complete when stakeholders can see a post move from unresolved discussion to a traceable Location association—or remain unresolved—without unauthorized direct modification, loss of evidence, or confusion between association status and publication status.

---

# 5. Sprint 3 — Verified Business Presence and End-to-End MVP Slice

## Sprint goal

Complete the distinctive end-to-end workflow by enabling authorized business representatives to request and manage a verified BusinessPage linked to a canonical Location, while displaying eligible community posts on a separate business wall with wall-specific visibility controls.

## Sprint scope

Sprint 3 builds on the stable community and association foundations. It introduces business authority and business-wall behavior, but it does not attempt to deliver every future business feature. Sophisticated analytics, advanced reputation, real-time notifications, personalized feeds, full map navigation, and large-scale automated moderation remain candidates for later work unless explicitly required.

## Key user stories and functional requirements

| ID | User story / requirement | Acceptance direction |
|---|---|---|
| S3-US1 | As a representative, I want to request creation or claim of a BusinessPage so that I can establish an official presence. | A request captures the requester, target page or Location, evidence, status, and review history. |
| S3-US2 | As an administrator, I want to verify or reject a business request so that management rights are granted only after review. | Approval controls page-management rights and is auditable. |
| S3-US3 | As an administrator, I want to link an approved page to an existing Location where possible. | The workflow avoids creating duplicate Locations merely because a page is new. |
| S3-US4 | As an approved page member, I want to manage authorized business information. | Page fields are protected by page role and page status. |
| S3-US5 | As a visitor or member, I want to view a business wall containing eligible associated posts. | The wall queries eligible posts by association, publication status, privacy, and wall-specific overrides. |
| S3-US6 | As a business representative, I want to hide an eligible post from my wall without deleting it from the general feed. | A wall-specific override is recorded and does not change the source post's publication status. |
| S3-US7 | As a business representative, I want to report problematic content for platform review. | Reporting does not guarantee removal and does not grant unilateral moderation authority. |
| S3-US8 | As a stakeholder, I want to see historical posts appear when a page is created later. | The wall uses existing associations rather than copied or reposted content. |

These stories address FR-09 through FR-13 and complete the central end-to-end concept.

## Development activities

1. Confirm the minimum acceptable evidence and reviewer responsibilities for business verification.
2. Add BusinessPage request, review, approval, rejection, and suspension states as needed for the demonstrator.
3. Add page membership and role checks for authorized business representatives.
4. Link an approved BusinessPage to an existing Location, with duplicate-creation safeguards.
5. Implement official business fields separately from community post content.
6. Implement the business wall as a derived view of eligible posts associated with the linked Location.
7. Apply publication status, privacy, association status, and wall-specific visibility rules to wall results.
8. Implement wall-specific hiding with actor, timestamp, and optional reason or status tracking.
9. Preserve the original post, original author, original publication date, and general-feed availability when a representative hides the item from the wall.
10. Integrate the complete journey and remove temporary shortcuts that could obscure permission boundaries.
11. Prepare the final MVP demonstration, known-limitations list, and post-Sprint 3 backlog.

## Testing and validation activities

- Test that an unverified requester cannot manage official page information.
- Test approval, rejection, suspension, and role-revocation behavior as applicable.
- Test that page approval does not imply that community claims are true or endorsed.
- Test page-to-Location linking and duplicate-Location safeguards.
- Test wall eligibility for confirmed associations, unresolved associations, disputed associations, restricted posts, and deleted posts.
- Test historical-post visibility after a page is created.
- Test that hiding from the wall does not remove a post from the general feed or author's profile unless another independent rule applies.
- Test that a representative cannot edit or delete another user's original post.
- Test business reporting and platform moderation separation.
- Test authorization at the service/API boundary, not only through frontend controls.
- Run regression tests for Sprint 1 and Sprint 2 workflows.
- Conduct an end-to-end stakeholder acceptance walkthrough against the definition of success in the master prompt.

## Deliverable increments

1. BusinessPage request and administrator verification workflow.
2. BusinessPage-to-Location linking.
3. Authorized page membership and page information management.
4. Business wall showing eligible current and historical community posts.
5. Wall-specific hide/show behavior independent from source-post publication status.
6. Business reporting path and basic moderation handoff.
7. Integrated end-to-end demonstrator from community post to verified business wall.
8. Regression-tested MVP candidate with documented limitations and follow-up backlog.

## Sprint review demonstration

The review should show the complete product story:

1. A community member publishes a recommendation without selecting a business page.
2. A discussion clue and author confirmation result in a traceable Location association.
3. A business representative requests a page for that existing Location.
4. An administrator reviews evidence and approves the request.
5. The approved page is linked to the existing Location rather than creating a duplicate.
6. The business wall displays the previously published post and its original context.
7. The representative hides the post from the wall.
8. The team verifies that the post remains in the general feed and that the representative cannot edit or delete it.
9. A disputed or restricted association is shown being excluded or handled according to the agreed policy.
10. The same core workflow is shown to remain functional without AI-dependent matching.

## Sprint exit criteria

Sprint 3 is complete when the team can demonstrate the complete post-to-Location-to-BusinessPage-to-business-wall workflow with enforceable permissions, traceable decisions, historical-post behavior, and a clear separation between wall curation and general-feed moderation.

---

# 6. Cross-sprint integration and transition plan

## Sprint 0 / preparation before Sprint 1

Before development begins, the team should establish only the minimum planning baseline:

- Confirm stakeholders, review cadence, sprint length, and definition of done.
- Convert the master prompt into a prioritized product backlog.
- Identify university constraints, especially mobile expectations, supported languages, data/privacy obligations, and hosting or deployment restrictions.
- Decide which open product questions are blocking for Sprint 1. Do not resolve every future decision in advance.
- Agree on the minimum demonstrator environment and test-data policy.

This preparation is not a fourth product sprint. It is a short alignment activity intended to prevent avoidable rework.

## Transition from Sprint 1 to Sprint 2

Sprint 1 provides the stable source of community content that Sprint 2 will analyze and organize. The key dependency is that posts and comments must be independently valid before association logic is introduced.

**Milestone:** A post can exist without a Location.  
**Risk reduced:** The platform does not become dependent on place identification at publication time.  
**Feedback needed:** Are users able to publish and discuss naturally? Are ownership and reporting rules understandable?

Sprint 1 findings should determine whether Sprint 2 needs stronger clarification flows, better search, revised visibility assumptions, or more explicit moderator intervention.

## Transition from Sprint 2 to Sprint 3

Sprint 2 provides the canonical Location and association foundation on which BusinessPages depend. Sprint 3 should not create an independent page-centric content model or duplicate community posts.

**Milestone:** A post can be associated with a Location through a controlled, explainable process.  
**Risk reduced:** Business walls do not become a source of unverified or manually copied content.  
**Feedback needed:** Can users and reviewers understand evidence, confidence, status, and correction behavior?

The team should not begin Sprint 3 until it can demonstrate that an association can be disputed or corrected without deleting the source post or corrupting the general feed.

## Transition after Sprint 3

Sprint 3 produces an MVP candidate, not a claim that every product concern is complete. The next backlog should be prioritized using stakeholder feedback and observed technical risks.

Likely post-Sprint 3 work includes:

- Hardening authorization, privacy, retention, and account deletion.
- Improving search, indexing, pagination, and performance.
- Expanding mobile delivery if required and validated against university constraints.
- Strengthening audit history and moderation tooling.
- Adding richer Location data and geographic discovery if justified.
- Introducing AI assistance only where it improves matching quality without creating a single point of failure.
- Resolving deferred decisions around ratings, multilingual support, notifications, and reputation.

---

# 7. Scrum operating model for the three sprints

## Backlog management

Stories should be refined just enough to make the next increment buildable. Each story should include acceptance criteria, permission implications, data-integrity considerations, and a demonstrable outcome. Large cross-cutting items should be split vertically wherever possible.

## Definition of done for an increment

A feature is not considered complete merely because code exists. The minimum definition of done should include:

- The behavior is integrated into the runnable product slice.
- Acceptance criteria are met.
- Authorization and invalid-state behavior are tested.
- Regression tests for affected prior behavior pass.
- The feature has no known conflict with the master prompt's product principles.
- Stakeholder-facing demonstration data or steps are prepared.
- Known limitations and unresolved decisions are documented.

## Review and retrospective focus

Each Sprint Review should collect feedback on both usability and domain correctness. Stakeholders should be asked not only whether the feature looks useful, but also whether the platform is preserving the intended distinctions between posts, Locations, pages, associations, and wall visibility.

Each retrospective should identify:

- Rework caused by unclear requirements.
- Authorization or data-integrity risks discovered late.
- Manual steps that should be simplified.
- Test gaps that could threaten the next increment.
- Decisions that need explicit product-owner confirmation.

---

# 8. Principal risks and mitigation strategy

| Risk | Impact | Mitigation in this roadmap |
|---|---|---|
| Premature architecture or technology commitment | Rework and constraints before requirements are understood | Keep Sprint 1 and Sprint 2 focused on validated workflows and domain rules; defer detailed choices until evidence exists. |
| Treating a comment as a direct association | Unauthorized or incorrect location identity | Model comments as evidence or suggestions; only controlled workflows change association state. |
| Conflating Location and BusinessPage | Duplicate records and incorrect authority model | Build canonical Location behavior before page verification and require page-to-Location linking. |
| Business representatives controlling the general feed | Suppression of criticism and policy violations | Implement wall-specific visibility separately from source-post status and test it explicitly. |
| Overreliance on AI | Core product fails when the service is unavailable or uncertain | Deliver deterministic/manual fallback and store AI output as evidence, not truth. |
| Scope expansion into maps, ratings, analytics, or multilingual support | Failure to complete the distinctive MVP workflow | Treat these as deferred unless a documented requirement makes them essential. |
| Weak authorization enforcement | Security and integrity failures | Test permissions at the authoritative backend/service boundary and include negative cases in every sprint. |
| Building isolated modules without continuous integration | Late integration failure | Require a runnable, integrated increment and regression validation at every Sprint Review. |
| Unresolved privacy and retention rules | Compliance and trust risk | Make these explicit backlog decisions before production-oriented hardening. |

---

# 9. Final roadmap outcome

At the end of the three-sprint sequence, TounsiGuide should have a demonstrable MVP slice that proves the product's distinctive value rather than merely presenting disconnected screens:

- Community members can publish useful local knowledge without an official page.
- Discussions can later be connected to a canonical Location through controlled and explainable evidence handling.
- Verified business representatives can manage an official page linked to that Location.
- Historical and new eligible posts can appear on the business wall.
- Wall curation does not give businesses control over the general feed.
- The core flow remains usable without AI.
- Stakeholders have seen tangible progress at the end of every sprint and have had opportunities to correct direction before the next layer is built.

This roadmap should be treated as the initial delivery plan. Any change that affects permissions, identity resolution, privacy, the Location/BusinessPage distinction, or the separation between wall visibility and publication status should be recorded as an explicit product decision and reflected in the backlog and project documentation.
