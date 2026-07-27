package com.sportradar.scoreboard;

public record Match(long id, String homeTeam, String awayTeam, int homeScore, int awayScore, MatchStatus status) {
    public Match {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        if (homeTeam == null || homeTeam.isBlank()) {
            throw new IllegalArgumentException("home team must not be blank");
        }
        if (awayTeam == null || awayTeam.isBlank()) {
            throw new IllegalArgumentException("away team must not be blank");
        }
        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("home and away teams must be different");
        }
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("scores must be non-negative");
        }
    }
}
