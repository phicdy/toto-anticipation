package com.phicdy.totoanticipation.domain

import java.time.LocalDate

/** Result of a finished game. Teams are full names in the J League ranking. */
data class MatchResult(
    val date: LocalDate,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int,
    val awayScore: Int
)
