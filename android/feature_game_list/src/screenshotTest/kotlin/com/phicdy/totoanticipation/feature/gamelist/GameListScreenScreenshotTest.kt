package com.phicdy.totoanticipation.feature.gamelist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme

@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun GameListScreenListPreview() {
    GameListScreenPreview(
        GameListUiState(
            title = GameListUiState.Title("1500", "12/27 18:50"),
            isListVisible = true,
            // 13 games as in a real toto, so that the list is longer than the screen
            games = List(13) { GameItem("鹿島", "浦和", 1, 4, Game.Anticipation.HOME) }
        )
    )
}

@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun GameListScreenErrorPreview() {
    GameListScreenPreview(
        GameListUiState(isErrorVisible = true, isAnticipationMenuVisible = false)
    )
}

@Composable
private fun GameListScreenPreview(uiState: GameListUiState) {
    TotoAnticipationTheme {
        GameListContent(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onRetryClick = {},
            onAutoAnticipationClick = {},
            onSettingClick = {},
            onGameClick = {},
            onAnticipationSelect = { _, _ -> },
            ad = { modifier -> Box(modifier.size(320.dp, 50.dp).background(Color.LightGray)) }
        )
    }
}
