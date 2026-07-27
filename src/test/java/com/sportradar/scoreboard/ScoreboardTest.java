package com.sportradar.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ScoreboardTest {

    @Test
    void returnsAnEmptyListWhenThereAreNoMatchesInProgress() {
        Scoreboard scoreboard = new Scoreboard();

        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void returnsAMatchByIdWhenItExists() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");

        assertThat(scoreboard.getMatchById(match.id())).contains(match);
    }

    @Test
    void rejectsGetMatchByIdWhenMatchIdIsNotPositive() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.getMatchById(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void returnsEmptyOptionalForAMissingMatchId() {
        Scoreboard scoreboard = new Scoreboard();

        assertThat(scoreboard.getMatchById(99)).isEmpty();
    }

    @Test
    void updatesAScoreConcurrentlyWithoutLostUpdates() throws Exception {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        ExecutorService executorService = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Void>> futures = new ArrayList<>();
        AtomicInteger successfulUpdates = new AtomicInteger();
        for (int i = 0; i < 8; i++) {
            int score = i + 1;
            futures.add(executorService.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    scoreboard.updateScore(match.id(), score, 0);
                    successfulUpdates.incrementAndGet();
                } catch (IllegalArgumentException ignored) {
                    // Lower-than-current attempts are expected under contention; only the monotonic ones should succeed.
                }
                return null;
            }));
        }

        ready.await();
        start.countDown();
        for (Future<Void> future : futures) {
            future.get();
        }
        executorService.shutdown();

        Match updatedMatch = scoreboard.getMatchById(match.id()).orElseThrow();
        assertThat(successfulUpdates.get()).isGreaterThan(0);
        assertThat(updatedMatch.homeScore()).isEqualTo(8);
        assertThat(updatedMatch.awayScore()).isZero();
    }

    @Test
    void onlyOneConcurrentStartSucceedsForTheSameTeams() throws Exception {
        Scoreboard scoreboard = new Scoreboard();
        ExecutorService executorService = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Match>> futures = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            futures.add(executorService.submit(() -> {
                ready.countDown();
                start.await();
                return scoreboard.startMatch("Mexico", "Canada");
            }));
        }

        ready.await();
        start.countDown();

        List<Match> successfulStarts = new ArrayList<>();
        List<IllegalArgumentException> duplicateFailures = new ArrayList<>();
        for (Future<Match> future : futures) {
            try {
                successfulStarts.add(future.get());
            } catch (Exception exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof IllegalArgumentException illegalArgumentException) {
                    duplicateFailures.add(illegalArgumentException);
                }
            }
        }
        executorService.shutdown();

        assertThat(successfulStarts).hasSize(1);
        assertThat(duplicateFailures).hasSize(7);
        assertThat(successfulStarts.getFirst().homeTeam()).isEqualTo("Mexico");
        assertThat(successfulStarts.getFirst().awayTeam()).isEqualTo("Canada");
    }

    @Test
    void returnsASingleMatchWhenOnlyOneMatchIsInProgress() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");

        assertThat(scoreboard.getSummary()).containsExactly(match);
    }

    @Test
    void ordersMatchesByTotalScoreDescendingWhenTotalsDiffer() {
        Scoreboard scoreboard = new Scoreboard();
        Match lowerScoringMatch = scoreboard.startMatch("Mexico", "Canada");
        Match higherScoringMatch = scoreboard.startMatch("Spain", "Brazil");
        Match updatedLowerScoringMatch = scoreboard.updateScore(lowerScoringMatch.id(), 1, 0);
        Match updatedHigherScoringMatch = scoreboard.updateScore(higherScoringMatch.id(), 3, 1);

        assertThat(scoreboard.getSummary()).containsExactly(updatedHigherScoringMatch, updatedLowerScoringMatch);
    }

    @Test
    void ordersMatchesByMostRecentlyStartedFirstWhenTotalsTie() {
        Scoreboard scoreboard = new Scoreboard();
        Match firstMatch = scoreboard.startMatch("Mexico", "Canada");
        Match secondMatch = scoreboard.startMatch("Spain", "Brazil");
        Match updatedFirstMatch = scoreboard.updateScore(firstMatch.id(), 1, 0);
        Match updatedSecondMatch = scoreboard.updateScore(secondMatch.id(), 1, 0);

        assertThat(scoreboard.getSummary()).containsExactly(updatedSecondMatch, updatedFirstMatch);
    }

    @Test
    void excludesFinishedMatchesFromTheSummary() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.finishMatch(match.id());

        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void returnsTheExactExampleSummaryOrderFromTheOriginalBrief() {
        Scoreboard scoreboard = new Scoreboard();
        Match mexicoCanada = scoreboard.startMatch("Mexico", "Canada");
        Match spainBrazil = scoreboard.startMatch("Spain", "Brazil");
        Match germanyFrance = scoreboard.startMatch("Germany", "France");
        Match uruguayItaly = scoreboard.startMatch("Uruguay", "Italy");
        Match argentinaAustralia = scoreboard.startMatch("Argentina", "Australia");

        Match updatedMexicoCanada = scoreboard.updateScore(mexicoCanada.id(), 0, 5);
        Match updatedSpainBrazil = scoreboard.updateScore(spainBrazil.id(), 10, 2);
        Match updatedGermanyFrance = scoreboard.updateScore(germanyFrance.id(), 2, 2);
        Match updatedUruguayItaly = scoreboard.updateScore(uruguayItaly.id(), 6, 6);
        Match updatedArgentinaAustralia = scoreboard.updateScore(argentinaAustralia.id(), 3, 1);

        assertThat(scoreboard.getSummary()).containsExactly(
                updatedUruguayItaly,
                updatedSpainBrazil,
                updatedMexicoCanada,
                updatedArgentinaAustralia,
                updatedGermanyFrance);
    }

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
    void rejectsDecreasingUpdateScoreForFinishedMatch() {
        Scoreboard scoreboard = new Scoreboard();
        Match match = scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore(match.id(), 2, 1);
        scoreboard.finishMatch(match.id());

        assertThatThrownBy(() -> scoreboard.updateScore(match.id(), 1, 1))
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
    void rejectsFinishingAMatchWithNonPositiveMatchId() {
        Scoreboard scoreboard = new Scoreboard();

        assertThatThrownBy(() -> scoreboard.finishMatch(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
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
