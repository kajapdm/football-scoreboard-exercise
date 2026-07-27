package com.sportradar.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ScoreboardTest {

    @Test
    void startsAMatchWithValidTeams() {
        Scoreboard scoreboard = new Scoreboard();

        Match match = scoreboard.startMatch("Mexico", "Canada");

        assertThat(match.id()).isPositive();
        assertThat(match.homeTeam()).isEqualTo("Mexico");
        assertThat(match.awayTeam()).isEqualTo("Canada");
        assertThat(match.homeScore()).isZero();
        assertThat(match.awayScore()).isZero();
        assertThat(match.status()).isInstanceOf(InProgress.class);
    }

    @Test
    void rejectsStartingADuplicateActiveMatchForTheSameTeams() {
        Scoreboard scoreboard = new Scoreboard();
        scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "Canada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("active match");
    }

    @Test
    void rejectsStartingADuplicateActiveMatchForTheSameTeamsInReverseOrder() {
        Scoreboard scoreboard = new Scoreboard();
        scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.startMatch("Canada", "Mexico"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("active match");
    }

    @Test
    void rejectsStartingAMatchWithBlankHomeOrAwayTeamName() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.startMatch("   ", "Canada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");

        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void rejectsStartingAMatchWithTheSameTeamOnBothSides() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "Mexico"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("different");
    }
}
