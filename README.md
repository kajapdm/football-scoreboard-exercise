# Live Football World Cup Scoreboard

A small Java library that tracks live football matches — start a match, 
update scores, finish a match, and get a live-ranked summary of matches 
in progress. Built as a coding exercise for Sportradar.

## What this is

An in-memory scoreboard library (no database, no server, no UI) — the 
kind of core logic that would sit behind a live sports data API. It's 
a plain Java package, not a runnable application on its own.

## How to run it

Requirements: Java 21, Maven.

```bash
mvn test
```
Runs the full test suite (27 tests) covering all operations and edge cases.

To try it interactively:
```bash
mvn compile
jshell --class-path target/classes
```
```java
import com.sportradar.scoreboard.*;
Scoreboard scoreboard = new Scoreboard();
Match m = scoreboard.startMatch("Mexico", "Canada");
scoreboard.updateScore(m.id(), 2, 1);
scoreboard.getSummary();
```

## What's included

- `src/main` — the library (Match, MatchStatus, Scoreboard)
- `src/test` — full test suite, including a concurrency test suite
- `README.md` (this file) — assumptions, reasoning, trade-offs, API contract
- `AI.md` — full development log: prompts used, decisions made, and 
  process corrections along the way (see the note at the top of AI.md)
- `.claude/skills/` — the Claude Code skills used to build this (TDD, 
  review, contract audit, commit hygiene, AI.md logging)

---


# Scoreboard API contract

The public API is described around a `Match` record and a sealed `MatchStatus` interface. The `Match` compact constructor should enforce validation for team names, score values, and status.

| Operation | Inputs | Return type | Exception(s) and when |
| --- | --- | --- | --- |
| Start match | `String homeTeam, String awayTeam` | `Match` | `IllegalArgumentException` when either team name is blank (including `null`, empty string, or whitespace-only values), the teams are identical, or the requested teams already have an active match. Duplicate-match detection is case-sensitive and order-insensitive: the same two team names in either home/away order are treated as duplicates. |
| Update score | `long matchId, int homeScore, int awayScore` | `Match` | `IllegalArgumentException` when `matchId <= 0`, either score is negative, or the requested score values are lower than the current scores; `IllegalStateException` when the match does not exist or is already finished. Match-existence and finished-status are checked before the score-direction check, so an invalid state on the match takes precedence over invalid score values — a decreasing update to a finished match throws `IllegalStateException`, not `IllegalArgumentException`. |
| Finish match | `long matchId` | `Match` | `IllegalArgumentException` when `matchId <= 0`; `IllegalStateException` when the match does not exist or is already finished. |
| Get summary | none | `List<Match>` | None; returns the current scoreboard ordered by total score descending, then by most recently started first on ties. |

## Bonus operation: getMatchById

| Operation | Inputs | Return type | Exception(s) and when |
| --- | --- | --- | --- |
| Get match by id | `long matchId` | `Optional<Match>` | `IllegalArgumentException` when `matchId <= 0`. Returns `Optional.empty()` when no match exists for the id — this is treated as an expected outcome of a lookup, not caller error, so it does not throw. |

## Concurrency

This library is designed to be safe when called concurrently from multiple threads — a realistic requirement for a live sports data platform, where score updates, match starts, and reads may arrive from different sources at the same time.

**Design:**
- Match storage uses `ConcurrentHashMap<Long, Match>` rather than a plain `HashMap`, so reads and writes to different matches never block each other and the map itself is never left in a corrupt state under concurrent access.
- `updateScore` and `finishMatch` use `ConcurrentHashMap.compute(id, ...)` to read-and-replace a match atomically. This closes the lost-update race: two concurrent score updates to the same match can no longer silently overwrite one another, because the read-check-write happens as one atomic step per key.
- `startMatch` additionally needs to check for an existing active match *across* the whole map (same two teams, either order) before inserting — an invariant that spans multiple keys, not just one. `ConcurrentHashMap` alone can't make that check-then-insert atomic, so this specific path is protected by a single `synchronized` block scoped to the duplicate-check-and-insert only. All other operations remain lock-free.

**Trade-off accepted:** this gives strong guarantees where they matter most — no silent score corruption under concurrent updates to the same match — while keeping the rest of the API lock-free. The one synchronized section (`startMatch`'s duplicate check) is a deliberate, narrow exception, not a sign the rest of the design is uneven; it exists only because that specific invariant genuinely spans multiple map entries.

**Read consistency:** `getSummary()` iterates the underlying `ConcurrentHashMap` while other threads may be concurrently mutating individual matches via `compute()`. The map's iterator is weakly consistent — it will never throw or corrupt, but under heavy concurrent load the returned snapshot may reflect a mix of pre- and post-update states across different matches. This is treated as an acceptable trade-off for a read/reporting operation, where eventual consistency is fine and full consistency would require locking reads against writes, adding contention for no real benefit.

**Out of scope:** true multi-node/distributed concurrency (e.g. two separate service instances sharing state) is not addressed — this library assumes a single JVM process, consistent with it being an in-memory library rather than a persisted service.

## Notes

- `Match` should be a record with compact-constructor validation so invalid values fail fast.
- `MatchStatus` should be a sealed interface with the supported states, such as `InProgress` and `Finished`.
- The implementation is now underway and documented in the project history, so this README serves as both the public contract and a living implementation reference.

## Trade-offs

- `updateScore` remains increase-only for now: the contract rejects lower scores than the current value, and score correction is treated as a future extension rather than an implemented feature.
- The planned bonus feature is concurrency-safety for live updates, rather than score correction, because concurrent edits are a higher-risk correctness issue in a live sports data system.
