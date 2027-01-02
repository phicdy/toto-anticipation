package com.phicdy.totoanticipation.domain

/**
 * Past games between the teams of the next game.
 *
 * @property matches Latest games, newest first. They include the games at the stadium of [awayTeam].
 */
data class HeadToHead(
    val homeTeam: String,
    val awayTeam: String,
    val matches: List<MatchResult>
) {
    /** Record of all [matches] */
    val record: Record = recordOf(matches)

    /** Record of only the [matches] that [homeTeam] played at home, like the next game */
    val recordAtHome: Record = recordOf(matches.filter { it.homeTeam == homeTeam })

    private fun recordOf(matches: List<MatchResult>): Record {
        val homeTeamWins = matches.count { it.winner() == homeTeam }
        val awayTeamWins = matches.count { it.winner() == awayTeam }
        return Record(homeTeamWins, matches.size - homeTeamWins - awayTeamWins, awayTeamWins)
    }

    private fun MatchResult.winner(): String? = when {
        homeScore > awayScore -> homeTeam
        homeScore < awayScore -> awayTeam
        else -> null
    }

    /** Wins are counted for the home and away team of the next game, not of each past game */
    data class Record(val homeTeamWins: Int, val draws: Int, val awayTeamWins: Int) {
        val games: Int get() = homeTeamWins + draws + awayTeamWins
    }

    companion object {
        const val DEFAULT_MAX_MATCHES = 10

        /** Picks up the latest games between the teams from [results] in any order */
        fun from(
            results: List<MatchResult>,
            homeTeam: String,
            awayTeam: String,
            maxMatches: Int = DEFAULT_MAX_MATCHES
        ): HeadToHead {
            val teams = setOf(homeTeam, awayTeam)
            val matches = results
                .filter { setOf(it.homeTeam, it.awayTeam) == teams }
                .sortedByDescending { it.date }
                .take(maxMatches)
            return HeadToHead(homeTeam, awayTeam, matches)
        }
    }
}
