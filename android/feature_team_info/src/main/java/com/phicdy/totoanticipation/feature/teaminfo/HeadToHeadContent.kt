package com.phicdy.totoanticipation.feature.teaminfo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.phicdy.totoanticipation.domain.HeadToHead
import com.phicdy.totoanticipation.domain.MatchResult
import java.time.format.DateTimeFormatter

private val drawColor = Color(0xFFBDBDBD)
private val awayColor = Color(0xFF37474F)
private val dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd")

/**
 * @param homeTeam Short name of [HeadToHead.homeTeam] to show
 * @param awayTeam Short name of [HeadToHead.awayTeam] to show
 */
@Composable
internal fun HeadToHeadContent(
    headToHead: HeadToHead,
    homeTeam: String,
    awayTeam: String,
    modifier: Modifier = Modifier
) {
    if (headToHead.matches.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.head_to_head_empty))
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        RecordSection(
            title = stringResource(R.string.head_to_head_latest, headToHead.record.games),
            record = headToHead.record,
            homeTeam = homeTeam,
            awayTeam = awayTeam
        )
        RecordSection(
            title = stringResource(
                R.string.head_to_head_at_home, homeTeam, headToHead.recordAtHome.games
            ),
            record = headToHead.recordAtHome,
            homeTeam = homeTeam,
            awayTeam = awayTeam
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(stringResource(R.string.head_to_head_matches))
            headToHead.matches.forEach { match ->
                MatchRow(match) { if (it == headToHead.homeTeam) homeTeam else awayTeam }
            }
        }
    }
}

@Composable
private fun RecordSection(
    title: String,
    record: HeadToHead.Record,
    homeTeam: String,
    awayTeam: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title)
        if (record.games == 0) {
            Text(stringResource(R.string.head_to_head_empty))
            return@Column
        }
        RecordBar(record)
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.head_to_head_wins, homeTeam, record.homeTeamWins),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.head_to_head_draws, record.draws),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.head_to_head_wins, awayTeam, record.awayTeamWins),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** The numbers are shown as texts below the bar, so it has no content description */
@Composable
private fun RecordBar(record: HeadToHead.Record) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(4.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(
            record.homeTeamWins to MaterialTheme.colorScheme.primary,
            record.draws to drawColor,
            record.awayTeamWins to awayColor
        ).filter { (games, _) -> games > 0 }.forEach { (games, color) ->
            Spacer(
                Modifier
                    .weight(games.toFloat())
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun MatchRow(match: MatchResult, shortName: (String) -> String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = match.date.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(
                R.string.head_to_head_score,
                shortName(match.homeTeam),
                match.homeScore,
                match.awayScore,
                shortName(match.awayTeam)
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
