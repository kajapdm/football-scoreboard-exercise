# AI prompt log

Note: Earlier entries were originally logged before their corresponding commits existed, so some earlier commit references drifted from reality. From entry 7 onward, the workflow changed to commit first and log the entry afterward to keep the notes aligned with the actual history. Commit granularity also drifted at two points: entries 5-6 and 8-9 were each committed together rather than separately, because multiple prompts ran in sequence without a commit in between. Going forward, run `git status` before starting each new prompt to confirm the previous step was committed first.

## 1) Project scaffold setup
- Prompt: "Set up a Maven skeleton for a Java 21 scoreboard project with JUnit 5 and AssertJ."
- What was generated: A new Maven-based project structure under the repository root with Java 21 configured in the build, JUnit 5 and AssertJ dependencies added, and the standard source/test directories prepared for future implementation.
- Decisions / trade-offs: Kept the setup minimal and conventional so the project would build cleanly with the default Maven layout, without introducing extra frameworks or custom configuration.
- Related commit message: `38d5044 chore: initial Maven project skeleton (Java 21, JUnit 5, AssertJ)`

## 2) README API contract draft
- Prompt: "Draft a README API contract for the scoreboard with 5 operations, including exceptions, a Match record, and a sealed MatchStatus interface."
- What was generated: A README section describing the public API contract for start match, update score, finish match, get summary, and a bonus placeholder operation, including inputs, return types, and the expected exceptions for each.
- Decisions / trade-offs: The contract was kept intentionally design-first and non-implementation-focused, with the exception behavior documented clearly and the Match/MatchStatus model described as a future-facing API shape rather than a fully implemented class hierarchy.
- Related commit message: `23050c5 docs: log AI.md entries for scaffold and API contract steps`

## 3) TDD skill creation
- Prompt: "Create a Claude Code skill at .claude/skills/tdd-feature/SKILL.md for this project. It should define a repeatable loop for implementing each scoreboard operation: state the requirement, write one failing test at a time, implement the minimal code, run the full test suite, refactor if needed, and stop with a paste-ready summary for AI.md."
- What was generated: A concise Claude Code skill file at `.claude/skills/tdd-feature/SKILL.md` that defines a short, repeatable TDD workflow tailored to the scoreboard project.
- Decisions / trade-offs: Kept the skill intentionally brief and instructional so it can be invoked repeatedly without adding unnecessary prose or process overhead.
- Related commit message: `05b0895 chore: add TDD feature skill`

## 4) Review checklist skill creation
- Prompt: "Create a Claude Code skill at .claude/skills/review/SKILL.md for this project. It should be a short checklist invoked before considering any feature done, covering responsibility, tests, exceptions, dependency discipline, docs, and compile cleanliness."
- What was generated: A concise review checklist skill file at `.claude/skills/review/SKILL.md` for fast scanning before marking work as complete.
- Decisions / trade-offs: Kept the checklist short and focused on the most important release gates so it can be used frequently without overhead.
- Related commit message: `f3d87dc chore: add review skill`

## 5) Start match implementation
- Prompt: "Use the tdd-feature skill to implement 'start a new match' from the README API contract, covering valid start, duplicate match, and invalid input."
- What was generated: Added a minimal scoreboard implementation with `Scoreboard.startMatch`, a `Match` record with compact-constructor validation, and a sealed `MatchStatus` hierarchy, plus JUnit 5 / AssertJ tests for valid starts, duplicate active matches, reverse-order duplicates, and invalid same-team input.
- Decisions / trade-offs: Kept the implementation minimal and aligned with the README contract. Extra behavior beyond starting a match was intentionally left out until it is covered by additional tests.
- Related commit message: `42797b4 test: add blank team name coverage; docs: clarify README contract semantics` (bundled with entry 6's review fixes)

## 6) Review cycle for startMatch
- Prompt: "Run the review skill against the current startMatch implementation and its tests, including whether the blank-team-name case from the README contract has test coverage."
- What was generated: A review pass that checked the implementation against the checklist, identified two gaps, and confirmed the fixes for both.
- Decisions / trade-offs: The review surfaced that blank-team-name handling should be defined explicitly as `null`, empty string, or whitespace-only input, and that duplicate-match detection should be case-sensitive while remaining order-insensitive. These semantics were documented in the README.
- Related commit message: `42797b4 test: add blank team name coverage; docs: clarify README contract semantics`

## 7) Planning decision for updateScore and bonus feature
- Prompt: "Document the planning decision around updateScore and the bonus feature for the scoreboard project."
- What was generated: A short design note capturing the decision to keep `updateScore` increase-only and to prioritize concurrency-safety as the bonus feature over score correction.
- Decisions / trade-offs: `updateScore` stays increase-only per the original contract because score correction is deferred as a future extension; concurrency-safety was chosen as the more valuable bonus feature for a live data system because it prevents silent data corruption. The trade-off accepted is that score correction remains documented as out-of-scope rather than implemented.
- Related commit message: `d155033 docs: record updateScore planning decision`

## 8) Update score implementation
- Prompt: "Use the tdd-feature skill to implement 'update score' from the README API contract, covering valid updates, invalid IDs, negative scores, lower-than-current scores, missing matches, and finished matches."
- What was generated: Added `Scoreboard.updateScore` and a small `finishMatch` helper to support the contract’s lifecycle rules, plus behavior-focused JUnit 5 / AssertJ tests for all requested edge cases.
- Decisions / trade-offs: Kept the implementation minimal and aligned with the README contract: score updates are increase-only, invalid inputs throw `IllegalArgumentException`, missing matches throw `IllegalStateException`, and updates to finished matches are rejected. Score correction remains intentionally out of scope.
- Related commit message: `b4d7fc4 test: complete updateScore edge case coverage; review pass clean` (bundled with entry 9's review pass)

## 9) Review pass for updateScore
- Prompt: "Run the review skill against the current updateScore implementation and tests."
- What was generated: A review pass confirming that the implementation and tests matched the README contract and that no follow-up fixes were needed.
- Decisions / trade-offs: This review completed cleanly; unlike the earlier startMatch review, it did not surface any gaps or required corrections.
- Related commit message: `b4d7fc4 test: complete updateScore edge case coverage; review pass clean`

## 10) Untrack Maven build output
- Prompt: "Run the commit-hygiene skill's pre-check before logging or moving on."
- What was generated: The repository was cleaned up so Maven build artifacts no longer appeared as false modifications in `git status`. The `target/` directory was added to `.gitignore` and removed from Git's index with `git rm -r --cached target/`.
- Decisions / trade-offs: The workflow initially kept `target/` tracked from the scaffold commit, which caused persistent noisy diffs after every test run. The fix prioritizes a clean working tree and clearer signal for real source changes over preserving the earlier build-output tracking.
- Related commit message: `8c0885d chore: stop tracking Maven build output (target/)`

## 11) Finish match test coverage
- Prompt: "Run the review skill against the current finishMatch implementation and tests."
- What was generated: Added test coverage for the finish-match behavior across the main contract cases: a valid finish, a missing match, and an already-finished match.
- Decisions / trade-offs: The implementation was already in place and passed review, so the work focused on locking in the expected behavior with tests rather than changing runtime behavior. This kept the change scoped and aligned with the TDD workflow.
- Related commit message: `8b0f4b6 test: add finish match coverage`

## 12) Get summary implementation
- Prompt: "Use the tdd-feature skill to implement 'get summary' from the README API contract."
- What was generated: Implemented `Scoreboard.getSummary()` so the scoreboard returns only in-progress matches ordered by total score descending, with most-recently-started matches first on ties. The implementation also excludes finished matches from the summary and includes a dedicated acceptance-style test for the full example scenario from the original brief.
- Decisions / trade-offs: The summary behavior stays simple and deterministic: it does not introduce extra state or special-case exceptions, and it treats the original brief’s example as the primary acceptance contract for ordering. The review pass was clean apart from this missing documentation step.
- Related commit message: `f722f65 feat: implement get summary with ordering rules`

## 13) Finalize getMatchById and concurrency contract
- Prompt: "Update README.md to remove the stale placeholder row and reflect the finalized Optional.empty() behavior for getMatchById, while also updating the Notes section to reflect implementation is underway."
- What was generated: Finalized the README contract for `getMatchById` and the concurrency section by removing the stale placeholder row from the main API table, resolving the contradiction between the old placeholder and the finalized `Optional.empty()` behavior, and updating the Notes section to reflect that the implementation is now underway and documented in the project history.
- Decisions / trade-offs: The contract now presents a consistent story: `getMatchById` returns `Optional.empty()` for missing matches rather than throwing, and the README no longer implies that the project is purely pre-implementation. This keeps the documentation aligned with the established implementation direction and the AI.md history.
- Related commit message: `680f5ca docs: finalize bonus feature contract, remove stale placeholder`

## 14) ConcurrentHashMap bonus feature redesign
- Prompt: "Use the tdd-feature skill to implement the bonus feature: getMatchById, plus a concurrency-safe redesign of the match storage."
- What was generated: Replaced the in-memory list storage with `ConcurrentHashMap<Long, Match>`, reimplemented `updateScore` and `finishMatch` with atomic `ConcurrentHashMap.compute(id, ...)` so concurrent updates to the same match cannot silently overwrite one another, added `getMatchById(long)` with `Optional<Match>` semantics, and kept `startMatch` lock-free except for a narrow synchronized block around the duplicate-check-and-insert for the cross-entry invariant. Added two concurrency tests using `ExecutorService` and `CountDownLatch` to verify concurrent score updates and concurrent starts for the same teams.
- Decisions / trade-offs: The redesign keeps the common paths lock-free while isolating the one genuinely cross-entry invariant in a narrow synchronized section. The implementation follows the README contract closely and keeps the tests focused on behavior rather than internals.
- Related commit message: `7b823c2 feat: implement getMatchById and concurrency-safe storage`

## 15) Fix updateScore check-ordering inconsistency for finished matches
- Prompt: "In Scoreboard.java's updateScore method, reorder the checks inside the compute() lambda so the 'already finished' check runs before the 'scores can only increase' check... Add one new test if there isn't coverage for 'decreasing update to a finished match throws IllegalStateException' specifically... Update README.md's API contract table..."
- What was found: `updateScore`'s compute lambda checked score-direction before finished-status, so a decreasing update to a finished match threw `IllegalArgumentException` ("scores can only increase") instead of `IllegalStateException`, while an increasing update to the same finished match correctly threw `IllegalStateException`. Separately, the README table didn't mention that `finishMatch` throws `IllegalArgumentException` for `matchId <= 0`, and didn't mention that `updateScore` throws `IllegalStateException` when the match doesn't exist (it only documented that exception for the already-finished case).
- What was changed: Reordered the checks in `Scoreboard.updateScore`'s compute lambda so `Finished` status is checked before the score-direction check. Added `rejectsDecreasingUpdateScoreForFinishedMatch` to `ScoreboardTest`, which increases a match's score, finishes it, then attempts a decreasing update and asserts `IllegalStateException` — the exact case that was previously inconsistent. Updated the README API contract table: the finish-match row now notes the `IllegalArgumentException` for non-positive `matchId`, the update-score row now notes `IllegalStateException` for a missing match, and both rows now state that match-existence and finished-status are validated before score-direction, so state invalidity always takes precedence over value invalidity.
- Decisions / trade-offs: Validating state before values means invalid state on a match (missing, finished) always takes precedence over invalid input values, regardless of what those values are — this keeps exception type a function of match state rather than an accident of which check happened to run first. Ran `mvn clean test`: 26 tests passed, including `rejectsUpdateScoreForFinishedMatch`, `rejectsUpdateScoreLowerThanCurrentScore`, and the new test.
- Related commit message: Related commits: f1f35cc fix: validate finished-match state before score-direction in updateScore; 8fc77e9 docs: log check-ordering fix and update contract table


## 16) Split review skill into review + contract-audit due to token cost
- Prompt: Discussed adding two new checks to the review skill (code→doc branch enumeration, check-ordering intent) after finding an undocumented exception-ordering inconsistency that neither the original review skill nor the TDD skill had caught. Initially bundled both new checks directly into the existing review skill.
- What changed: Reconsidered and split them out instead. The two new checks are meaningfully more expensive than the rest of the review checklist — they require reading full method bodies branch-by-branch rather than skimming the README table — so bundling them into review would make every routine post-commit review pay that cost, or rely on remembering to skip them, which is the same "hope I remember" failure mode the commit-hygiene and log-ai-md skills were built to eliminate elsewhere in this project. Reverted review skill to its original 7-item checklist. Created a new contract-audit skill containing the two new checks, intended to run once per feature before considering it done, rather than after every commit.
- Decisions / trade-offs: Chose an explicit two-skill split over a single skill with an internal frequency note, because the split makes the cheap/expensive boundary enforced by which skill is invoked, rather than dependent on remembering a note inside the checklist.
- Related commit message: 36ae320 chore: add contract-audit skill, split from review for cost reasons

## 17) Review, contract-audit, and commit-hygiene pass on current state
- Prompt: "hey buddy lets run review , contract audit and commit hygiene skills please"
- What was found: The review skill's edge-case-coverage check surfaced that `finishMatch(matchId <= 0)` had no test, even though the README contract table documents that exact `IllegalArgumentException`, and the equivalent check is tested for both `updateScore` and `getMatchById`. The contract-audit skill then re-read every exception-throwing branch in `Match.java` and `Scoreboard.java` branch-by-branch (11 `throw` sites total) and confirmed each maps to a documented README row, and confirmed the only case where two checks can apply to the same valid input — `updateScore`'s existence/finished/direction ordering — is already the one made explicit in entry 15. No new contract gaps found.
- What was changed: Added `rejectsFinishingAMatchWithNonPositiveMatchId` to `ScoreboardTest`. No production code or README changes were needed — this was a test-coverage gap, not a contract or behavior gap.
- Decisions / trade-offs: None beyond the fix itself; `mvn test` ran clean at 27 tests both before and after (26 before, 27 after adding the missing test).
- Related commit message: e113db1 test: add missing finishMatch non-positive matchId coverage