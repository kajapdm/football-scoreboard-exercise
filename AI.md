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
