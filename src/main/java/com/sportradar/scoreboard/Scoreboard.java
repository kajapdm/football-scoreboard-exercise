package com.sportradar.scoreboard;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class Scoreboard {
    private final ConcurrentMap<Long, Match> matches = new ConcurrentHashMap<>();
    private long nextId = 1L;

    public Match startMatch(String homeTeam, String awayTeam) {
        if (homeTeam == null || homeTeam.isBlank()) {
            throw new IllegalArgumentException("home team must not be blank");
        }
        if (awayTeam == null || awayTeam.isBlank()) {
            throw new IllegalArgumentException("away team must not be blank");
        }
        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("home and away teams must be different");
        }
        synchronized (this) {
            if (matches.values().stream().anyMatch(match -> match.status() instanceof InProgress
                    && ((match.homeTeam().equals(homeTeam) && match.awayTeam().equals(awayTeam))
                            || (match.homeTeam().equals(awayTeam) && match.awayTeam().equals(homeTeam))))) {
                throw new IllegalArgumentException("an active match already exists for these teams");
            }

            Match match = new Match(nextId++, homeTeam, awayTeam, 0, 0, new InProgress());
            matches.put(match.id(), match);
            return match;
        }
    }

    public Match updateScore(long matchId, int homeScore, int awayScore) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("match id must be positive");
        }
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("scores must be non-negative");
        }

        return matches.compute(matchId, (id, match) -> {
            if (match == null) {
                throw new IllegalStateException("match does not exist");
            }
            if (match.homeScore() > homeScore || match.awayScore() > awayScore) {
                throw new IllegalArgumentException("scores can only increase");
            }
            if (match.status() instanceof Finished) {
                throw new IllegalStateException("match is already finished");
            }
            return new Match(match.id(), match.homeTeam(), match.awayTeam(), homeScore, awayScore, match.status());
        });
    }

    public Match finishMatch(long matchId) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("match id must be positive");
        }

        return matches.compute(matchId, (id, match) -> {
            if (match == null) {
                throw new IllegalStateException("match does not exist");
            }
            if (match.status() instanceof Finished) {
                throw new IllegalStateException("match is already finished");
            }
            return new Match(match.id(), match.homeTeam(), match.awayTeam(), match.homeScore(), match.awayScore(), new Finished());
        });
    }

    public Optional<Match> getMatchById(long matchId) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("match id must be positive");
        }
        return Optional.ofNullable(matches.get(matchId));
    }

    public List<Match> getSummary() {
        return matches.values().stream()
                .filter(match -> match.status() instanceof InProgress)
                .sorted(Comparator.comparingInt((Match match) -> match.homeScore() + match.awayScore()).reversed()
                        .thenComparing(Comparator.comparingLong(Match::id).reversed()))
                .toList();
    }
}
