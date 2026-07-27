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
    void updatesAScoreForAnInProgressMatch() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");

        Match updatedMatch = scoreboard.updateScore(match.id(), 2, 1);

        assertThat(updatedMatch.id()).isEqualTo(match.id());
        assertThat(updatedMatch.homeScore()).isEqualTo(2);
        assertThat(updatedMatch.awayScore()).isEqualTo(1);
        assertThat(updatedMatch.status()).isInstanceOf(InProgress.class);
    }

    @Test
    void rejectsUpdateScoreWithNonPositiveMatchId() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.updateScore(0, 1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void rejectsUpdateScoreWithNegativeScores() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> scoreboard.updateScore(match.id(), -1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("non-negative");
    }

    @Test
    void rejectsUpdateScoreLowerThanCurrentScore() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore(match.id(), 2, 1);

        assertThatThrownBy(() -> scoreboard.updateScore(match.id(), 1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("increase");
    }

    @Test
    void rejectsUpdateScoreForMissingMatch() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.updateScore(99, 1, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not exist");
    }

    @Test
    void rejectsUpdateScoreForFinishedMatch() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        Match finishedMatch = new Match(match.id(), match.homeTeam(), match.awayTeam(), match.homeScore(), match.awayScore(), new Finished());
        scoreboard.finishMatch(match.id());

        assertThatThrownBy(() -> scoreboard.updateScore(match.id(), 1, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already finished");
    }

    @Test
    void finishesAnInProgressMatch() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");

        Match finishedMatch = scoreboard.finishMatch(match.id());

        assertThat(finishedMatch.id()).isEqualTo(match.id());
        assertThat(finishedMatch.status()).isInstanceOf(Finished.class);
    }

    @Test
    void rejectsFinishingAMatchThatDoesNotExist() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.finishMatch(99))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not exist");
    }

    @Test
    void rejectsFinishingAMatchThatIsAlreadyFinished() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.finishMatch(match.id());

        assertThatThrownBy(() -> scoreboard.finishMatch(match.id()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already finished");
    }

    @Test
    void rejectsStartingAMatchWithTheSameTeamOnBothSides() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.startMatch("Mexico", "Mexico"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("different");
    }
}
