# AI prompt log

## 1) Project scaffold setup
- Prompt: "Set up a Maven skeleton for a Java 21 scoreboard project with JUnit 5 and AssertJ."
- What was generated: A new Maven-based project structure under the repository root with Java 21 configured in the build, JUnit 5 and AssertJ dependencies added, and the standard source/test directories prepared for future implementation.
- Decisions / trade-offs: Kept the setup minimal and conventional so the project would build cleanly with the default Maven layout, without introducing extra frameworks or custom configuration.
- Related commit message: `chore: scaffold Maven Java 21 scoreboard project`

## 2) README API contract draft
- Prompt: "Draft a README API contract for the scoreboard with 5 operations, including exceptions, a Match record, and a sealed MatchStatus interface."
- What was generated: A README section describing the public API contract for start match, update score, finish match, get summary, and a bonus placeholder operation, including inputs, return types, and the expected exceptions for each.
- Decisions / trade-offs: The contract was kept intentionally design-first and non-implementation-focused, with the exception behavior documented clearly and the Match/MatchStatus model described as a future-facing API shape rather than a fully implemented class hierarchy.
- Related commit message: `docs: draft scoreboard API contract in README`

## 3) TDD skill creation
- Prompt: "Create a Claude Code skill at .claude/skills/tdd-feature/SKILL.md for this project. It should define a repeatable loop for implementing each scoreboard operation: state the requirement, write one failing test at a time, implement the minimal code, run the full test suite, refactor if needed, and stop with a paste-ready summary for AI.md."
- What was generated: A concise Claude Code skill file at `.claude/skills/tdd-feature/SKILL.md` that defines a short, repeatable TDD workflow tailored to the scoreboard project.
- Decisions / trade-offs: Kept the skill intentionally brief and instructional so it can be invoked repeatedly without adding unnecessary prose or process overhead.
- Related commit message: `docs: add TDD feature skill for scoreboard`

## 4) Review checklist skill creation
- Prompt: "Create a Claude Code skill at .claude/skills/review/SKILL.md for this project. It should be a short checklist invoked before considering any feature done, covering responsibility, tests, exceptions, dependency discipline, docs, and compile cleanliness."
- What was generated: A concise review checklist skill file at `.claude/skills/review/SKILL.md` for fast scanning before marking work as complete.
- Decisions / trade-offs: Kept the checklist short and focused on the most important release gates so it can be used frequently without overhead.
- Related commit message: `docs: add review checklist skill for scoreboard`

## 5) Start match implementation
- Prompt: "Use the tdd-feature skill to implement 'start a new match' from the README API contract, covering valid start, duplicate match, and invalid input."
- What was generated: Added a minimal scoreboard implementation with `Scoreboard.startMatch`, a `Match` record with compact-constructor validation, and a sealed `MatchStatus` hierarchy, plus JUnit 5 / AssertJ tests for valid starts, duplicate active matches, reverse-order duplicates, and invalid same-team input.
- Decisions / trade-offs: Kept the implementation minimal and aligned with the README contract. Extra behavior beyond starting a match was intentionally left out until it is covered by additional tests.
- Related commit message: `feat: implement start match with TDD`

## 6) Review cycle for startMatch
- Prompt: "Run the review skill against the current startMatch implementation and its tests, including whether the blank-team-name case from the README contract has test coverage."
- What was generated: A review pass that checked the implementation against the checklist, identified two gaps, and confirmed the fixes for both.
- Decisions / trade-offs: The review surfaced that blank-team-name handling should be defined explicitly as `null`, empty string, or whitespace-only input, and that duplicate-match detection should be case-sensitive while remaining order-insensitive. These semantics were documented in the README.
- Related commit message: `docs: clarify startMatch contract semantics`

## 7) Planning decision for updateScore and bonus feature
- Prompt: "Document the planning decision around updateScore and the bonus feature for the scoreboard project."
- What was generated: A short design note capturing the decision to keep `updateScore` increase-only and to prioritize concurrency-safety as the bonus feature over score correction.
- Decisions / trade-offs: `updateScore` stays increase-only per the original contract because score correction is deferred as a future extension; concurrency-safety was chosen as the more valuable bonus feature for a live data system because it prevents silent data corruption. The trade-off accepted is that score correction remains documented as out-of-scope rather than implemented.
- Related commit message: `docs: record updateScore planning decision`

## 8) Update score implementation
- Prompt: "Use the tdd-feature skill to implement 'update score' from the README API contract, covering valid updates, invalid IDs, negative scores, lower-than-current scores, missing matches, and finished matches."
- What was generated: Added `Scoreboard.updateScore` and a small `finishMatch` helper to support the contract’s lifecycle rules, plus behavior-focused JUnit 5 / AssertJ tests for all requested edge cases.
- Decisions / trade-offs: Kept the implementation minimal and aligned with the README contract: score updates are increase-only, invalid inputs throw `IllegalArgumentException`, missing matches throw `IllegalStateException`, and updates to finished matches are rejected. Score correction remains intentionally out of scope.
- Related commit message: `feat: implement update score with TDD`
