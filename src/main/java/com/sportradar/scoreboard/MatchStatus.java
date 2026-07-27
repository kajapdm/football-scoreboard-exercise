package com.sportradar.scoreboard;

public sealed interface MatchStatus permits InProgress, Finished {
}

final class InProgress implements MatchStatus {
}

final class Finished implements MatchStatus {
}
