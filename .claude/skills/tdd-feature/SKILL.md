# TDD feature loop for this project

Use this loop for each scoreboard operation.

1. State the requirement and edge cases in plain English before writing code.
2. Add one failing JUnit 5 + AssertJ test at a time. Use behavior-focused names such as `startsAMatchWithValidTeams` or `rejectsUpdatingAFinishedMatch`.
3. Implement the smallest code change needed to make that test pass. Do not add behavior that is not covered by a test.
4. Run the full test suite.
5. Refactor only if needed, then rerun the tests.
6. Stop and summarize the work in a paste-ready note with:
   - prompt intent
   - what was generated
   - what changed or was rejected
   - suggested commit message

## Working rules
- Keep tests aligned with the README API contract.
- Prefer clear, user-visible behavior over implementation details.
- If a requirement is ambiguous, write the assumption into the test name or test comment.
- Do not implement multiple operations at once.
