package com.phicdy.totoanticipation.feature.gamelist

import androidx.annotation.StringRes
import com.phicdy.totoanticipation.domain.Game

data class GameListUiState(
    val title: Title? = null,
    val isLoading: Boolean = false,
    val isListVisible: Boolean = false,
    val isEmptyVisible: Boolean = false,
    val isAnticipationMenuVisible: Boolean = true,
    val isPrivacyPolicyDialogVisible: Boolean = false,
    val games: List<GameItem> = emptyList()
) {
    data class Title(val xxTh: String, val deadline: String)
}

/** Immutable snapshot of [Game] */
data class GameItem(
    val homeTeam: String,
    val awayTeam: String,
    val homeRanking: Int,
    val awayRanking: Int,
    val anticipation: Game.Anticipation
)

sealed interface GameListEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : GameListEvent
    data class OpenTeamInfo(val homeTeam: String, val awayTeam: String) : GameListEvent
    data object OpenSetting : GameListEvent
}
