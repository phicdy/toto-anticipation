package com.phicdy.totoanticipation.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.LocalDate

class HeadToHeadTest {

    private val homeWin = match(2025, KASHIMA, URAWA, 2, 1)
    private val awayGameWin = match(2024, URAWA, KASHIMA, 0, 3)
    private val awayGameDraw = match(2023, URAWA, KASHIMA, 1, 1)
    private val homeLoss = match(2022, KASHIMA, URAWA, 0, 1)
    private val results = listOf(awayGameDraw, homeWin, homeLoss, awayGameWin)

    @Test
    fun `when results are not sorted then matches are newest first`() {
        assertThat(HeadToHead.from(results, KASHIMA, URAWA).matches)
            .containsExactly(homeWin, awayGameWin, awayGameDraw, homeLoss)
    }

    @Test
    fun `when teams won at home and away then count wins per team`() {
        assertThat(HeadToHead.from(results, KASHIMA, URAWA).record)
            .isEqualTo(HeadToHead.Record(homeTeamWins = 2, draws = 1, awayTeamWins = 1))
    }

    @Test
    fun `when next game is at the other stadium then wins are swapped`() {
        assertThat(HeadToHead.from(results, URAWA, KASHIMA).record)
            .isEqualTo(HeadToHead.Record(homeTeamWins = 1, draws = 1, awayTeamWins = 2))
    }

    @Test
    fun `when record at home is used then count only the games at the same stadium`() {
        assertThat(HeadToHead.from(results, KASHIMA, URAWA).recordAtHome)
            .isEqualTo(HeadToHead.Record(homeTeamWins = 1, draws = 0, awayTeamWins = 1))
        assertThat(HeadToHead.from(results, URAWA, KASHIMA).recordAtHome)
            .isEqualTo(HeadToHead.Record(homeTeamWins = 0, draws = 1, awayTeamWins = 1))
    }

    @Test
    fun `when results have other teams then ignore them`() {
        val others = listOf(
            match(2025, KASHIMA, KASHIWA, 1, 0),
            match(2025, KASHIWA, URAWA, 1, 0)
        )
        assertThat(HeadToHead.from(others + homeWin, KASHIMA, URAWA).matches).containsExactly(homeWin)
    }

    @Test
    fun `when there are more games than max then use only the latest ones`() {
        val headToHead = HeadToHead.from(results, KASHIMA, URAWA, maxMatches = 2)
        assertThat(headToHead.matches).containsExactly(homeWin, awayGameWin)
        assertThat(headToHead.record.games).isEqualTo(2)
    }

    @Test
    fun `when teams have never played then record is empty`() {
        val headToHead = HeadToHead.from(results, KASHIMA, KASHIWA)
        assertThat(headToHead.matches).isEmpty()
        assertThat(headToHead.record.games).isZero()
        assertThat(headToHead.recordAtHome.games).isZero()
    }

    private fun match(year: Int, home: String, away: String, homeScore: Int, awayScore: Int) =
        MatchResult(LocalDate.of(year, 5, 1), home, away, homeScore, awayScore)

    private companion object {
        const val KASHIMA = "鹿島アントラーズ"
        const val URAWA = "浦和レッズ"
        const val KASHIWA = "柏レイソル"
    }
}
