package com.phicdy.totoanticipation.feature.gamelist

import com.phicdy.totoanticipation.domain.Game

data class GameListUiState(
    val title: Title? = null,
    val isLoading: Boolean = false,
    val isListVisible: Boolean = false,
    val isEmptyVisible: Boolean = false,
    val isErrorVisible: Boolean = false,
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
    data class ShowMessage(val message: GameListMessage) : GameListEvent
    data class OpenTeamInfo(val homeTeam: String, val awayTeam: String) : GameListEvent
    data object OpenSetting : GameListEvent
}

enum class GameListMessage {
    ANTICIPATION_STARTED, ANTICIPATION_FINISHED, ANTICIPATION_NOT_SUPPORTED, FOREIGN_LEAGUE_NOT_SUPPORTED
}
