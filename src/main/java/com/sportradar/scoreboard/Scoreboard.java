package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Scoreboard {
    private final List<Match> matches = new ArrayList<>();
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
        if (matches.stream().anyMatch(match -> match.status() instanceof InProgress
                && ((match.homeTeam().equals(homeTeam) && match.awayTeam().equals(awayTeam))
                        || (match.homeTeam().equals(awayTeam) && match.awayTeam().equals(homeTeam))))) {
            throw new IllegalArgumentException("an active match already exists for these teams");
        }

        Match match = new Match(nextId++, homeTeam, awayTeam, 0, 0, new InProgress());
        matches.add(match);
        return match;
    }

    public Match updateScore(long matchId, int homeScore, int awayScore) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("match id must be positive");
        }
        Match match = findMatch(matchId);
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("scores must be non-negative");
        }
        if (match.homeScore() > homeScore || match.awayScore() > awayScore) {
            throw new IllegalArgumentException("scores can only increase");
        }
        if (match.status() instanceof Finished) {
            throw new IllegalStateException("match is already finished");
        }

        Match updatedMatch = new Match(match.id(), match.homeTeam(), match.awayTeam(), homeScore, awayScore, match.status());
        replaceMatch(updatedMatch);
        return updatedMatch;
    }

    public Match finishMatch(long matchId) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("match id must be positive");
        }
        Match match = findMatch(matchId);
        if (match.status() instanceof Finished) {
            throw new IllegalStateException("match is already finished");
        }

        Match finishedMatch = new Match(match.id(), match.homeTeam(), match.awayTeam(), match.homeScore(), match.awayScore(), new Finished());
        replaceMatch(finishedMatch);
        return finishedMatch;
    }

    public List<Match> getSummary() {
        return matches.stream()
                .filter(match -> match.status() instanceof InProgress)
                .sorted(Comparator.comparingInt((Match match) -> match.homeScore() + match.awayScore()).reversed()
                        .thenComparing(Comparator.comparingLong(Match::id).reversed()))
                .toList();
    }

    private Match findMatch(long matchId) {
        return matches.stream()
                .filter(match -> match.id() == matchId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("match does not exist"));
    }

    private void replaceMatch(Match updatedMatch) {
        for (int i = 0; i < matches.size(); i++) {
            if (matches.get(i).id() == updatedMatch.id()) {
                matches.set(i, updatedMatch);
                return;
            }
        }
    }
}
