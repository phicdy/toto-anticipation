package com.phicdy.totoanticipation.feature.teaminfo

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.phicdy.totoanticipation.domain.HeadToHead
import com.phicdy.totoanticipation.domain.MatchResult
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import java.time.LocalDate

/** The results are made up */
private val results = listOf(
    MatchResult(LocalDate.of(2024, 9, 1), "home", "away", 2, 1),
    MatchResult(LocalDate.of(2024, 4, 1), "away", "home", 0, 0),
    MatchResult(LocalDate.of(2023, 9, 1), "home", "away", 1, 3),
    MatchResult(LocalDate.of(2023, 4, 1), "away", "home", 0, 1),
    MatchResult(LocalDate.of(2022, 9, 1), "home", "away", 2, 0)
)

@PreviewTest
@Preview(widthDp = 360, heightDp = 560, locale = "ja", showBackground = true)
@Composable
fun HeadToHeadPreview() = HeadToHeadPreview(results)

@PreviewTest
@Preview(widthDp = 360, heightDp = 560, locale = "ja", showBackground = true)
@Composable
fun HeadToHeadOnlyAwayPreview() = HeadToHeadPreview(listOf(results[3]))

@PreviewTest
@Preview(widthDp = 360, heightDp = 560, locale = "ja", showBackground = true)
@Composable
fun HeadToHeadEmptyPreview() = HeadToHeadPreview(emptyList())

@Composable
private fun HeadToHeadPreview(results: List<MatchResult>) {
    TotoAnticipationTheme {
        HeadToHeadContent(
            headToHead = HeadToHead.from(results, homeTeam = "home", awayTeam = "away"),
            homeTeam = "鹿島",
            awayTeam = "浦和"
        )
    }
}
