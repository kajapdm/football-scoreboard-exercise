package com.sportradar.scoreboard;

import java.util.ArrayList;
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
}
