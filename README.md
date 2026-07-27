# Scoreboard API contract

The public API is described around a `Match` record and a sealed `MatchStatus` interface. The `Match` compact constructor should enforce validation for team names, score values, and status.

| Operation | Inputs | Return type | Exception(s) and when |
| --- | --- | --- | --- |
| Start match | `String homeTeam, String awayTeam` | `Match` | `IllegalArgumentException` when either team name is blank, the teams are identical, or the requested teams already have an active match. |
| Update score | `long matchId, int homeScore, int awayScore` | `Match` | `IllegalArgumentException` when `matchId <= 0`, either score is negative, or the requested score values are lower than the current scores; `IllegalStateException` when the match is already finished. |
| Finish match | `long matchId` | `Match` | `IllegalStateException` when the match does not exist or is already finished. |
| Get summary | none | `List<Match>` | None; returns the current scoreboard ordered by total score descending, then by most recently started first on ties. |
| Bonus operation (placeholder: `getMatchById`) | `long matchId` | `Optional<Match>` | `IllegalArgumentException` when `matchId <= 0`; `NoSuchElementException` when no match exists for the provided id. |

## Notes

- `Match` should be a record with compact-constructor validation so invalid values fail fast.
- `MatchStatus` should be a sealed interface with the supported states, such as `InProgress` and `Finished`.
- No implementation is included yet; this file is a design contract only.
