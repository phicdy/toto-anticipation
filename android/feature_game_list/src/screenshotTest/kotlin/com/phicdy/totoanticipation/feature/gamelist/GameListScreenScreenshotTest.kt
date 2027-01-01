package com.phicdy.totoanticipation.feature.gamelist

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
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
            games = listOf(
                GameItem("鹿島", "浦和", 1, 4, Game.Anticipation.HOME),
                GameItem("柏", "Ｇ大阪", 7, 10, Game.Anticipation.AWAY)
            )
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
            ad = {}
        )
    }
}
