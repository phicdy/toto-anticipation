package com.phicdy.totoanticipation.feature.teaminfo

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme

/** WebView settings are not available in the preview renderer, so the news page is a placeholder. */
@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun TeamInfoScreenPreview() {
    TotoAnticipationTheme {
        TeamInfoContent(homeTeam = "浦和", awayTeam = "鹿島") { team, modifier ->
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Text(text = team)
            }
        }
    }
}
